package com.goldtech.app.domain

import com.goldtech.app.domain.model.CartItem
import com.goldtech.app.domain.model.ListingStatus
import com.goldtech.app.domain.model.OrderStatus
import com.goldtech.app.domain.model.ServiceStatus
import com.goldtech.app.domain.model.UserRole
import com.goldtech.app.domain.model.VerificationStatus
import com.goldtech.app.domain.usecase.AcceptServiceRequestUseCase
import com.goldtech.app.domain.usecase.DeleteListingUseCase
import com.goldtech.app.domain.usecase.PlaceOrderUseCase
import com.goldtech.app.domain.usecase.RejectServiceRequestUseCase
import com.goldtech.app.domain.usecase.ReviewListingUseCase
import com.goldtech.app.domain.usecase.ReviewTechnicianUseCase
import com.goldtech.app.domain.usecase.SaveListingUseCase
import com.goldtech.app.domain.usecase.SubmitServiceRequestUseCase
import com.goldtech.app.domain.usecase.SubmitTechnicianVerificationUseCase
import com.goldtech.app.domain.usecase.UpdateOrderStatusUseCase
import com.goldtech.app.domain.usecase.UpdateServiceStatusUseCase
import com.goldtech.app.domain.usecase.CancelServiceRequestUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UseCaseRulesTest {

    private val customer = Samples.user(id = "u1", role = UserRole.CUSTOMER)
    private val otherTechnician = Samples.user(id = "t2", role = UserRole.TECHNICIAN, name = "رضا احمدی", phone = "09120000004")
    private val approvedTechnician = Samples.user(id = "t1", role = UserRole.TECHNICIAN, name = "مهدی کریمی", phone = "09120000003")
    private val admin = Samples.user(id = "a1", role = UserRole.ADMIN, name = "امیرحسین نادری", phone = "09120000001")
    private val guest = Samples.user(id = "g1", role = UserRole.GUEST, name = "مهمان", phone = "")

    // ---------- Service acceptance & single-technician assignment ----------

    @Test
    fun customer_cannot_accept_service_request() = runTest {
        val serviceRepo = FakeServiceRepository()
        val techRepo = FakeTechnicianRepository(Samples.profile("u1", VerificationStatus.APPROVED))
        val result = AcceptServiceRequestUseCase(serviceRepo, techRepo)(Samples.request(), customer)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is SecurityException)
        assertEquals(0, serviceRepo.acceptCalls)
    }

    @Test
    fun unverified_technician_cannot_accept_service_request() = runTest {
        val serviceRepo = FakeServiceRepository()
        for (status in listOf(VerificationStatus.NOT_SUBMITTED, VerificationStatus.PENDING, VerificationStatus.REJECTED)) {
            val techRepo = FakeTechnicianRepository(Samples.profile("t1", status))
            val result = AcceptServiceRequestUseCase(serviceRepo, techRepo)(Samples.request(), approvedTechnician)
            assertTrue(result.isFailure)
            assertTrue(result.exceptionOrNull() is SecurityException)
        }
        val noProfile = FakeTechnicianRepository(profile = null)
        assertTrue(AcceptServiceRequestUseCase(serviceRepo, noProfile)(Samples.request(), approvedTechnician).isFailure)
        assertEquals(0, serviceRepo.acceptCalls)
    }

    @Test
    fun technician_cannot_accept_own_request() = runTest {
        val serviceRepo = FakeServiceRepository()
        val techRepo = FakeTechnicianRepository(Samples.profile("t1", VerificationStatus.APPROVED))
        val ownRequest = Samples.request(userId = "t1")
        val result = AcceptServiceRequestUseCase(serviceRepo, techRepo)(ownRequest, approvedTechnician)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalStateException)
        assertEquals(0, serviceRepo.acceptCalls)
    }

    @Test
    fun approved_technician_accepts_pending_request_exactly_once_even_with_stale_snapshots() = runTest {
        val serviceRepo = FakeServiceRepository()
        val techRepo = FakeTechnicianRepository(Samples.profile("t1", VerificationStatus.APPROVED))
        val useCase = AcceptServiceRequestUseCase(serviceRepo, techRepo)
        val staleSnapshot = Samples.request()

        // First technician wins.
        val first = useCase(staleSnapshot, approvedTechnician)
        assertTrue(first.isSuccess)
        assertEquals("t1", serviceRepo.acceptedBy)
        assertEquals(1, serviceRepo.acceptCalls)

        // Second technician holds the same stale PENDING snapshot; the atomic repository rejects it.
        val repoForSecond = FakeTechnicianRepository(Samples.profile("t2", VerificationStatus.APPROVED))
        val second = AcceptServiceRequestUseCase(serviceRepo, repoForSecond)(staleSnapshot, otherTechnician)
        assertTrue(second.isFailure)
        assertEquals("t1", serviceRepo.acceptedBy)
        assertEquals(2, serviceRepo.acceptCalls)

        // A fresh snapshot shows the request is already accepted.
        val freshSnapshot = Samples.request(status = ServiceStatus.ACCEPTED, technicianId = "t1")
        val third = useCase(freshSnapshot, approvedTechnician) // same tech cannot accept again either
        assertTrue(third.isFailure)
    }

    @Test
    fun request_not_pending_cannot_be_accepted() = runTest {
        val serviceRepo = FakeServiceRepository()
        val techRepo = FakeTechnicianRepository(Samples.profile("t1", VerificationStatus.APPROVED))
        val useCase = AcceptServiceRequestUseCase(serviceRepo, techRepo)
        for (status in listOf(ServiceStatus.ACCEPTED, ServiceStatus.IN_PROGRESS, ServiceStatus.COMPLETED, ServiceStatus.CANCELLED, ServiceStatus.REJECTED)) {
            val result = useCase(Samples.request(status = status, technicianId = if (status == ServiceStatus.ACCEPTED) "t2" else null), approvedTechnician)
            assertTrue(result.isFailure)
        }
        assertEquals(0, serviceRepo.acceptCalls)
    }

    @Test
    fun technician_status_updates_require_assignment_and_valid_transition() = runTest {
        val serviceRepo = FakeServiceRepository()
        val useCase = UpdateServiceStatusUseCase(serviceRepo)

        val notAssigned = Samples.request(status = ServiceStatus.ACCEPTED, technicianId = "t1")
        val foreign = useCase(notAssigned, ServiceStatus.IN_PROGRESS, otherTechnician)
        assertTrue(foreign.isFailure && foreign.exceptionOrNull() is SecurityException)

        val accepted = Samples.request(status = ServiceStatus.ACCEPTED, technicianId = "t1")
        val skip = useCase(accepted, ServiceStatus.COMPLETED, approvedTechnician)
        assertTrue(skip.isFailure)
        assertEquals(0, serviceRepo.updateCalls)

        assertTrue(useCase(accepted, ServiceStatus.IN_PROGRESS, approvedTechnician).isSuccess)
        val inProgress = Samples.request(status = ServiceStatus.IN_PROGRESS, technicianId = "t1")
        assertTrue(useCase(inProgress, ServiceStatus.COMPLETED, approvedTechnician).isSuccess)
        assertEquals(2, serviceRepo.updateCalls)
        assertTrue(useCase(inProgress, ServiceStatus.ACCEPTED, approvedTechnician).isFailure)
        assertTrue(useCase(Samples.request(status = ServiceStatus.PENDING), ServiceStatus.IN_PROGRESS, approvedTechnician).isFailure)
    }

    @Test
    fun customer_cancel_and_admin_reject_follow_workflow_rules() = runTest {
        val serviceRepo = FakeServiceRepository()
        val cancel = CancelServiceRequestUseCase(serviceRepo)
        assertTrue(cancel(Samples.request(), customer).isSuccess)
        assertEquals(1, serviceRepo.cancelCalls)
        assertTrue(cancel(Samples.request(), guest).isFailure)
        assertTrue(cancel(Samples.request(userId = "u2"), customer).failureIsSecurity())
        assertTrue(cancel(Samples.request(status = ServiceStatus.IN_PROGRESS), customer).isFailure)
        assertTrue(cancel(Samples.request(), admin).isSuccess)

        val reject = RejectServiceRequestUseCase(serviceRepo)
        assertTrue(reject(Samples.request(), customer, "دلیل").failureIsSecurity())
        assertTrue(reject(Samples.request(), admin, "  ").isFailure)
        assertTrue(reject(Samples.request(status = ServiceStatus.ACCEPTED), admin, "دلیل").isFailure)
        assertEquals(0, serviceRepo.rejectCalls)
        assertTrue(reject(Samples.request(), admin, "  اطلاعات نادرست  ").isSuccess)
        assertEquals(1, serviceRepo.rejectCalls)
        assertEquals("اطلاعات نادرست", serviceRepo.lastRejectReason)
    }

    @Test
    fun submit_service_request_validates_fields_and_sets_pending() = runTest {
        val repo = FakeServiceRepository()
        val useCase = SubmitServiceRequestUseCase(repo)
        suspend fun submit(
            user: com.goldtech.app.domain.model.User = customer,
            category: String = "svc_repair",
            equipment: String = "کمپرسور",
            description: String = "توضیح کامل مشکل دستگاه برای ثبت درخواست",
            address: String = "تهران، خیابان ولیعصر، پلاک ۱۲",
            date: Long = 1_760_000_000_000L,
            time: String = "۹ تا ۱۲"
        ) = useCase(user, category, equipment, "Atlas Copco", "GA 7.5", description, emptyList(), address, date, time, 500_000L)

        assertTrue(submit(user = guest).failureIsSecurity())
        assertTrue(submit(user = Samples.user(role = UserRole.GUEST)).isFailure)
        assertTrue(submit(category = "").isFailure)
        assertTrue(submit(equipment = "").isFailure)
        assertTrue(submit(description = "کوتاه").isFailure)
        assertTrue(submit(address = "تهران").isFailure)
        assertTrue(submit(date = 0L).isFailure)
        assertTrue(submit(time = "").isFailure)
        assertEquals(0, repo.submitCalls)

        assertTrue(submit().isSuccess)
        assertEquals(1, repo.submitCalls)
        assertNotNull(repo.lastSubmitted)
        assertEquals(ServiceStatus.PENDING, repo.lastSubmitted?.status)
        assertEquals(500_000L, repo.lastSubmitted?.priceEstimate)
    }

    // ---------- Orders ----------

    @Test
    fun order_status_updates_are_admin_only_and_validated() = runTest {
        val repo = FakeOrderRepository()
        val useCase = UpdateOrderStatusUseCase(repo)
        val order = Samples.order(status = OrderStatus.PAID)

        assertTrue(useCase(order, OrderStatus.PROCESSING, customer).failureIsSecurity())
        assertTrue(useCase(order, OrderStatus.DELIVERED, admin).isFailure)
        assertEquals(0, repo.updateStatusCalls)

        assertTrue(useCase(order, OrderStatus.PROCESSING, admin).isSuccess)
        assertEquals(1, repo.updateStatusCalls)
        assertEquals(Triple(order.id, OrderStatus.PAID, OrderStatus.PROCESSING), repo.lastTransition)
        assertTrue(useCase(order, OrderStatus.CANCELLED, admin).isSuccess)
        assertTrue(useCase(Samples.order(status = OrderStatus.SHIPPED), OrderStatus.DELIVERED, admin).isSuccess)
    }

    @Test
    fun place_order_validates_cart_address_and_idempotency_key() = runTest {
        val repo = FakeOrderRepository()
        val useCase = PlaceOrderUseCase(repo)
        val items = listOf(CartItem(com.goldtech.app.domain.model.Product(
            id = "prod_1", categoryId = "cat", name = "کمپرسور", brand = "b", model = "m",
            description = "d", priceToman = 10_000_000L, stock = 5
        ), 1))
        val address = Samples.address()

        assertTrue(useCase("u1", emptyList(), address, true, "key-1").isFailure)
        assertTrue(useCase("u1", items, address.copy(recipientName = ""), true, "key-1").isFailure)
        assertTrue(useCase("u1", items, address.copy(street = ""), true, "key-1").isFailure)
        assertTrue(useCase("u1", items, address, true, " ").isFailure)
        assertEquals(0, repo.placeCalls)

        assertTrue(useCase("u1", items, address, true, "key-1").isSuccess)
        assertEquals(1, repo.placeCalls)
        assertEquals("key-1", repo.lastKey)
        assertEquals(true, repo.lastSimulate)

        assertTrue(useCase("u1", items, address, false, "key-2").isSuccess)
        assertEquals(false, repo.lastSimulate)
    }

    // ---------- Listings ----------

    @Test
    fun save_listing_enforces_owner_rules_and_resets_status_to_pending() = runTest {
        val repo = FakeMarketplaceRepository()
        val useCase = SaveListingUseCase(repo)
        val listing = Samples.listing(status = ListingStatus.PENDING)

        assertTrue(useCase(listing, guest, isEdit = false).failureIsSecurity())
        assertEquals(0, repo.savedIsEdit?.let { 1 } ?: 0)

        // New listing: seller fields come from the session user and status must be PENDING.
        assertTrue(useCase(listing.copy(sellerId = "spoofed"), customer, isEdit = false).isSuccess)
        assertEquals("u1", repo.saved?.sellerId)
        assertEquals(ListingStatus.PENDING, repo.saved?.status)
        assertEquals(false, repo.savedIsEdit)

        // Validation error blocks saving.
        val callsBefore = repo.saved
        assertTrue(useCase(listing.copy(title = "کم"), customer, isEdit = false).isFailure)
        assertEquals(callsBefore, repo.saved)

        // Editing someone else's listing is forbidden.
        repo.listingsFlow.value = listOf(Samples.listing(id = "lst_other", sellerId = "u2", status = ListingStatus.APPROVED))
        val foreign = useCase(listing.copy(id = "lst_other"), customer, isEdit = true)
        assertTrue(foreign.failureIsSecurity())

        // Editing own approved listing forces it back to PENDING for re-moderation.
        repo.listingsFlow.value = listOf(Samples.listing(id = "lst_1", sellerId = "u1", status = ListingStatus.APPROVED))
        assertTrue(useCase(listing.copy(title = "عنوان ویرایش‌شده آگهی"), customer, isEdit = true).isSuccess)
        assertEquals(ListingStatus.PENDING, repo.saved?.status)
        assertEquals(true, repo.savedIsEdit)

        // Archived listings cannot be edited.
        repo.listingsFlow.value = listOf(Samples.listing(id = "lst_1", sellerId = "u1", status = ListingStatus.ARCHIVED))
        assertTrue(useCase(listing, customer, isEdit = true).isFailure)

        // Missing listing on edit.
        repo.listingsFlow.value = emptyList()
        assertTrue(useCase(listing, customer, isEdit = true).isFailure)
    }

    @Test
    fun delete_listing_requires_owner_or_admin() = runTest {
        val repo = FakeMarketplaceRepository()
        repo.listingsFlow.value = listOf(Samples.listing(id = "lst_1", sellerId = "u1"))
        val useCase = DeleteListingUseCase(repo)

        assertTrue(useCase("lst_1", Samples.user(id = "u2")).failureIsSecurity())
        assertEquals(0, repo.deleteCalls)
        assertTrue(useCase("missing", customer).isFailure)
        assertTrue(useCase("lst_1", customer).isSuccess)
        assertEquals(1, repo.deleteCalls)
        assertTrue(useCase("lst_1", admin).isSuccess)
        assertEquals(2, repo.deleteCalls)
    }

    @Test
    fun review_listing_is_admin_only_and_rejection_needs_reason() = runTest {
        val repo = FakeMarketplaceRepository()
        val useCase = ReviewListingUseCase(repo)

        assertTrue(useCase("lst_1", true, "", customer).failureIsSecurity())
        assertTrue(useCase("lst_1", false, " ", admin).isFailure)
        assertEquals(0, repo.reviewCalls)
        assertTrue(useCase("lst_1", true, "", admin).isSuccess)
        assertEquals(Triple("lst_1", true, ""), repo.lastReview)
        assertTrue(useCase("lst_1", false, " تصاویر نامعتبر است ", admin).isSuccess)
        assertEquals(Triple("lst_1", false, "تصاویر نامعتبر است"), repo.lastReview)
    }

    // ---------- Technician verification ----------

    @Test
    fun submit_technician_verification_validates_and_normalizes_national_id() = runTest {
        val repo = FakeTechnicianRepository()
        val useCase = SubmitTechnicianVerificationUseCase(repo)
        val bio = "۸ سال سابقه تعمیر کمپرسورهای صنعتی و نصب خطوط هوای فشرده"
        val docs = listOf("کارت ملی" to "file:///id.jpg", "گواهی مهارت" to "file:///cert.jpg")

        suspend fun submit(
            user: com.goldtech.app.domain.model.User = customer,
            specialty: String = "تعمیر کمپرسور",
            experience: Int = 8,
            nationalId: String = "0012345678",
            docs: List<Pair<String, String>> = listOf("کارت ملی" to "file:///id.jpg", "گواهی مهارت" to "file:///cert.jpg")
        ) = useCase(user, specialty, experience, bio, "تهران", nationalId, "TH-4521", docs)

        assertTrue(submit(user = admin).isFailure)
        assertTrue(submit(nationalId = "123").isFailure)
        assertTrue(submit(docs = docs.take(1)).isFailure)
        assertTrue(submit(experience = 70).isFailure)
        assertTrue(submit(specialty = "ت").isFailure)
        assertEquals(0, repo.submitCalls)

        assertTrue(submit(nationalId = "۰۰۱۲۳۴۵۶۷۸").isSuccess)
        assertEquals(1, repo.submitCalls)
        assertEquals("0012345678", repo.lastNationalId)
        assertTrue(repo.lastDocs?.size == 2)
    }

    @Test
    fun review_technician_is_admin_only_and_rejection_needs_reason() = runTest {
        val repo = FakeTechnicianRepository()
        val useCase = ReviewTechnicianUseCase(repo)

        assertTrue(useCase("t1", true, "", approvedTechnician).failureIsSecurity())
        assertTrue(useCase("t1", false, " ", admin).isFailure)
        assertEquals(0, repo.reviewCalls)
        assertTrue(useCase("t1", true, "", admin).isSuccess)
        assertEquals(Triple("t1", true, ""), repo.lastReview)
        assertTrue(useCase("t1", false, "مدارک ناقص است", admin).isSuccess)
        assertEquals(Triple("t1", false, "مدارک ناقص است"), repo.lastReview)
    }

    private fun Result<*>.failureIsSecurity(): Boolean = isFailure && exceptionOrNull() is SecurityException
}
