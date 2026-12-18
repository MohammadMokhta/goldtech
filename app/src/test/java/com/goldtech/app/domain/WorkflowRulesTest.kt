package com.goldtech.app.domain

import com.goldtech.app.domain.model.ListingStatus
import com.goldtech.app.domain.model.OrderItem
import com.goldtech.app.domain.model.OrderStatus
import com.goldtech.app.domain.model.ServiceStatus
import com.goldtech.app.domain.model.UserRole
import com.goldtech.app.domain.model.VerificationStatus
import com.goldtech.app.domain.usecase.AccessPolicy
import com.goldtech.app.domain.usecase.ListingRules
import com.goldtech.app.domain.usecase.OrderPricing
import com.goldtech.app.domain.usecase.OrderWorkflow
import com.goldtech.app.domain.usecase.ServiceWorkflow
import com.goldtech.app.domain.usecase.TechnicianRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkflowRulesTest {

    @Test
    fun access_policy_enforces_roles_and_technician_approval() {
        val guest = Samples.user(id = "g", role = UserRole.GUEST)
        val customer = Samples.user(id = "c", role = UserRole.CUSTOMER)
        val technician = Samples.user(id = "t", role = UserRole.TECHNICIAN)
        val admin = Samples.user(id = "a", role = UserRole.ADMIN)

        assertFalse(AccessPolicy.isAdmin(customer))
        assertTrue(AccessPolicy.isAdmin(admin))
        assertTrue(AccessPolicy.canManageCatalog(admin))
        assertFalse(AccessPolicy.canManageCatalog(technician))
        assertFalse(AccessPolicy.canRequestService(guest))
        assertTrue(AccessPolicy.canRequestService(customer))
        assertTrue(AccessPolicy.canPublishListing(customer))
        assertFalse(AccessPolicy.canPublishListing(guest))

        assertTrue(AccessPolicy.canAcceptJobs(technician, Samples.profile("t", VerificationStatus.APPROVED)))
        assertFalse(AccessPolicy.canAcceptJobs(technician, Samples.profile("t", VerificationStatus.PENDING)))
        assertFalse(AccessPolicy.canAcceptJobs(technician, Samples.profile("t", VerificationStatus.REJECTED)))
        assertFalse(AccessPolicy.canAcceptJobs(technician, null))
        assertFalse(AccessPolicy.canAcceptJobs(customer, Samples.profile("t", VerificationStatus.APPROVED)))
        assertFalse(AccessPolicy.canAcceptJobs(admin, Samples.profile("t", VerificationStatus.APPROVED)))
    }

    @Test
    fun listing_permissions_follow_ownership_and_status() {
        val owner = Samples.user(id = "u1", role = UserRole.CUSTOMER)
        val stranger = Samples.user(id = "u2", role = UserRole.CUSTOMER)
        val admin = Samples.user(id = "a", role = UserRole.ADMIN)
        val pending = Samples.listing(sellerId = "u1", status = ListingStatus.PENDING)
        val approved = Samples.listing(sellerId = "u1", status = ListingStatus.APPROVED)
        val sold = Samples.listing(sellerId = "u1", status = ListingStatus.SOLD)

        assertTrue(AccessPolicy.canEditListing(owner, pending))
        assertTrue(AccessPolicy.canEditListing(owner, approved))
        assertFalse(AccessPolicy.canEditListing(owner, sold))
        assertFalse(AccessPolicy.canEditListing(stranger, pending))
        assertTrue(AccessPolicy.canEditListing(admin, pending))
        assertFalse(AccessPolicy.canEditListing(null, pending))

        assertTrue(AccessPolicy.canDeleteListing(owner, pending))
        assertTrue(AccessPolicy.canDeleteListing(admin, sold))
        assertFalse(AccessPolicy.canDeleteListing(stranger, pending))
        assertFalse(AccessPolicy.canDeleteListing(null, pending))
    }

    @Test
    fun service_workflow_transitions_are_strict() {
        assertTrue(ServiceWorkflow.canTechnicianTransition(ServiceStatus.ACCEPTED, ServiceStatus.IN_PROGRESS))
        assertTrue(ServiceWorkflow.canTechnicianTransition(ServiceStatus.IN_PROGRESS, ServiceStatus.COMPLETED))
        assertFalse(ServiceWorkflow.canTechnicianTransition(ServiceStatus.PENDING, ServiceStatus.IN_PROGRESS))
        assertFalse(ServiceWorkflow.canTechnicianTransition(ServiceStatus.ACCEPTED, ServiceStatus.COMPLETED))
        assertFalse(ServiceWorkflow.canTechnicianTransition(ServiceStatus.COMPLETED, ServiceStatus.IN_PROGRESS))

        assertTrue(ServiceWorkflow.canCustomerCancel(ServiceStatus.PENDING))
        assertTrue(ServiceWorkflow.canCustomerCancel(ServiceStatus.ACCEPTED))
        assertFalse(ServiceWorkflow.canCustomerCancel(ServiceStatus.IN_PROGRESS))
        assertFalse(ServiceWorkflow.canCustomerCancel(ServiceStatus.COMPLETED))

        assertTrue(ServiceWorkflow.canAdminReject(ServiceStatus.PENDING))
        assertFalse(ServiceWorkflow.canAdminReject(ServiceStatus.ACCEPTED))
        assertFalse(ServiceWorkflow.canAdminReject(ServiceStatus.COMPLETED))

        assertTrue(ServiceWorkflow.canTechnicianAccept(ServiceStatus.PENDING, null))
        assertFalse(ServiceWorkflow.canTechnicianAccept(ServiceStatus.PENDING, "t1"))
        assertFalse(ServiceWorkflow.canTechnicianAccept(ServiceStatus.ACCEPTED, null))

        assertTrue(ServiceWorkflow.isTerminal(ServiceStatus.COMPLETED))
        assertTrue(ServiceWorkflow.isTerminal(ServiceStatus.REJECTED))
        assertTrue(ServiceWorkflow.isTerminal(ServiceStatus.CANCELLED))
        assertFalse(ServiceWorkflow.isTerminal(ServiceStatus.IN_PROGRESS))
    }

    @Test
    fun order_workflow_allows_only_admin_forward_transitions() {
        assertTrue(OrderWorkflow.canAdminTransition(OrderStatus.PAID, OrderStatus.PROCESSING))
        assertTrue(OrderWorkflow.canAdminTransition(OrderStatus.PAID, OrderStatus.CANCELLED))
        assertFalse(OrderWorkflow.canAdminTransition(OrderStatus.PAID, OrderStatus.DELIVERED))
        assertTrue(OrderWorkflow.canAdminTransition(OrderStatus.PROCESSING, OrderStatus.SHIPPED))
        assertTrue(OrderWorkflow.canAdminTransition(OrderStatus.PROCESSING, OrderStatus.CANCELLED))
        assertTrue(OrderWorkflow.canAdminTransition(OrderStatus.SHIPPED, OrderStatus.DELIVERED))
        assertFalse(OrderWorkflow.canAdminTransition(OrderStatus.SHIPPED, OrderStatus.CANCELLED))
        assertFalse(OrderWorkflow.canAdminTransition(OrderStatus.DELIVERED, OrderStatus.CANCELLED))
        assertFalse(OrderWorkflow.canAdminTransition(OrderStatus.PAYMENT_FAILED, OrderStatus.PROCESSING))
        assertFalse(OrderWorkflow.canAdminTransition(OrderStatus.CANCELLED, OrderStatus.PAID))
        assertFalse(OrderWorkflow.canAdminTransition(OrderStatus.PAID, OrderStatus.PAID))
    }

    @Test
    fun order_pricing_applies_shipping_threshold() {
        val small = listOf(OrderItem("p1", "کالا", "", 2_000_000L, 2))
        assertEquals(4_000_000L, OrderPricing.subtotal(small))
        assertEquals(350_000L, OrderPricing.shipping(4_000_000L))
        assertEquals(4_350_000L, OrderPricing.total(small))

        val large = listOf(OrderItem("p2", "کالا", "", 20_000_000L, 1))
        assertEquals(0L, OrderPricing.shipping(20_000_000L))
        assertEquals(20_000_000L, OrderPricing.total(large))
        assertEquals(0L, OrderPricing.shipping(0L))
        assertEquals(0L, OrderPricing.total(emptyList()))
    }

    @Test
    fun listing_validation_rejects_incomplete_ads() {
        val valid = Samples.listing()
        assertNull(ListingRules.validate(valid))

        assertNotNull(ListingRules.validate(valid.copy(title = "کمپ")))
        assertNotNull(ListingRules.validate(valid.copy(brand = "")))
        assertNotNull(ListingRules.validate(valid.copy(model = " ")))
        assertNotNull(ListingRules.validate(valid.copy(description = "کوتاه")))
        assertNotNull(ListingRules.validate(valid.copy(priceToman = 0)))
        assertNotNull(ListingRules.validate(valid.copy(year = 1970)))
        assertNotNull(ListingRules.validate(valid.copy(city = "")))

        assertEquals(ListingStatus.PENDING, ListingRules.statusAfterOwnerEdit())
        assertEquals(
            setOf(ListingStatus.PENDING, ListingStatus.REJECTED, ListingStatus.APPROVED),
            ListingRules.editableStatuses()
        )
    }

    @Test
    fun technician_validation_requires_identity_and_two_documents() {
        val bio = "۸ سال سابقه تعمیر کمپرسورهای صنعتی و نصب خطوط هوای فشرده"
        assertNull(TechnicianRules.validate("تعمیر کمپرسور", 8, "تهران", "0012345678", "TH-4521", 2, bio))
        assertNotNull(TechnicianRules.validate("تعمیر کمپرسور", 8, "تهران", "12345", "TH-4521", 2, bio))
        assertNotNull(TechnicianRules.validate("تعمیر کمپرسور", 8, "تهران", "0012345678", "TH-4521", 1, bio))
        assertNotNull(TechnicianRules.validate("تعمیر کمپرسور", 8, "تهران", "0012345678", "TH-4521", 5, bio))
        assertNotNull(TechnicianRules.validate("ت", 8, "تهران", "0012345678", "TH-4521", 2, bio))
        assertNotNull(TechnicianRules.validate("تعمیر کمپرسور", 8, "تهران", "0012345678", "TH-4521", 2, "کوتاه"))
        assertNotNull(TechnicianRules.validate("تعمیر کمپرسور", 99, "تهران", "0012345678", "TH-4521", 2, bio))
    }
}
