package com.goldtech.app.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goldtech.app.core.utils.AppConstants
import com.goldtech.app.domain.model.AuthSession
import com.goldtech.app.domain.model.Listing
import com.goldtech.app.domain.model.Product
import com.goldtech.app.domain.model.ServiceCategory
import com.goldtech.app.domain.repository.AuthRepository
import com.goldtech.app.domain.repository.MarketplaceRepository
import com.goldtech.app.domain.repository.NotificationRepository
import com.goldtech.app.domain.repository.ProductRepository
import com.goldtech.app.domain.repository.ServiceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HomeUiState(
    val loading: Boolean = true,
    val featuredProducts: List<Product> = emptyList(),
    val newProducts: List<Product> = emptyList(),
    val listings: List<Listing> = emptyList(),
    val recentlyViewed: List<Product> = emptyList(),
    val serviceCategories: List<ServiceCategory> = emptyList(),
    val unreadCount: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    productRepository: ProductRepository,
    marketplaceRepository: MarketplaceRepository,
    serviceRepository: ServiceRepository,
    notificationRepository: NotificationRepository,
    authRepository: AuthRepository
) : ViewModel() {

    private val session = authRepository.session

    val state: StateFlow<HomeUiState> = combine(
        productRepository.observeProducts(),
        marketplaceRepository.observeApprovedListings(),
        serviceRepository.observeServiceCategories(),
        session.flatMapLatest { s: AuthSession ->
            if (s.user != null) notificationRepository.observeUnreadCount(s.user.id) else flowOf(0)
        },
        session.flatMapLatest { s: AuthSession ->
            productRepository.observeRecentlyViewed(s.user?.id ?: AppConstants.GUEST_USER_ID)
        }
    ) { products, listings, services, unread, recent ->
        val active = products.filter { it.isActive }
        HomeUiState(
            loading = false,
            featuredProducts = active.filter { it.isFeatured }.sortedByDescending { it.salesCount }.take(8),
            newProducts = active.sortedByDescending { it.createdAt }.take(6),
            listings = listings.take(6),
            recentlyViewed = recent,
            serviceCategories = services,
            unreadCount = unread
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}
