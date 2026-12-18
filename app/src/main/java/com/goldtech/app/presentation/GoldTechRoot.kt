package com.goldtech.app.presentation

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.goldtech.app.domain.model.AuthSession
import com.goldtech.app.domain.model.NotificationType
import com.goldtech.app.domain.repository.AuthRepository
import com.goldtech.app.presentation.components.GoldCard
import com.goldtech.app.presentation.screens.admin.AdminAnalyticsScreen
import com.goldtech.app.presentation.screens.admin.AdminDashboardScreen
import com.goldtech.app.presentation.screens.admin.AdminListingsScreen
import com.goldtech.app.presentation.screens.admin.AdminOrdersScreen
import com.goldtech.app.presentation.screens.admin.AdminProductFormScreen
import com.goldtech.app.presentation.screens.admin.AdminProductsScreen
import com.goldtech.app.presentation.screens.admin.AdminReportsScreen
import com.goldtech.app.presentation.screens.admin.AdminServicesScreen
import com.goldtech.app.presentation.screens.admin.AdminTechniciansScreen
import com.goldtech.app.presentation.screens.admin.AdminUsersScreen
import com.goldtech.app.presentation.screens.auth.AuthScreen
import com.goldtech.app.presentation.screens.auth.SplashScreen
import com.goldtech.app.presentation.screens.cart.CartScreen
import com.goldtech.app.presentation.screens.cart.CheckoutScreen
import com.goldtech.app.presentation.screens.home.HomeScreen
import com.goldtech.app.presentation.screens.marketplace.ListingDetailScreen
import com.goldtech.app.presentation.screens.marketplace.ListingFormScreen
import com.goldtech.app.presentation.screens.marketplace.MarketplaceScreen
import com.goldtech.app.presentation.screens.marketplace.MyListingsScreen
import com.goldtech.app.presentation.screens.orders.OrderDetailScreen
import com.goldtech.app.presentation.screens.orders.OrdersScreen
import com.goldtech.app.presentation.screens.products.ProductDetailScreen
import com.goldtech.app.presentation.screens.products.StoreScreen
import com.goldtech.app.presentation.screens.profile.AddressesScreen
import com.goldtech.app.presentation.screens.profile.EditProfileScreen
import com.goldtech.app.presentation.screens.profile.FavoritesScreen
import com.goldtech.app.presentation.screens.profile.NotificationsScreen
import com.goldtech.app.presentation.screens.profile.PaymentsScreen
import com.goldtech.app.presentation.screens.profile.ProfileScreen
import com.goldtech.app.presentation.screens.services.ServiceDetailScreen
import com.goldtech.app.presentation.screens.services.ServiceRequestFormScreen
import com.goldtech.app.presentation.screens.services.ServicesScreen
import com.goldtech.app.presentation.screens.technician.TechnicianApplyScreen
import com.goldtech.app.presentation.screens.technician.TechnicianDashboardScreen
import com.goldtech.app.presentation.theme.CreamBackground
import com.goldtech.app.presentation.theme.CreamDeep
import com.goldtech.app.presentation.theme.GoldDark
import com.goldtech.app.presentation.theme.GoldPrimary
import com.goldtech.app.presentation.theme.GoldSecondary
import com.goldtech.app.presentation.theme.GoldSoft
import com.goldtech.app.presentation.theme.InkText
import com.goldtech.app.presentation.theme.MutedText
import com.goldtech.app.presentation.theme.SurfaceWhite
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RootViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _session = MutableStateFlow(AuthSession())
    val session: StateFlow<AuthSession> = _session.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.session.onEach { _session.value = it }.collect()
            authRepository.initialize()
        }
    }

    fun continueAsGuest() {
        viewModelScope.launch { authRepository.continueAsGuest() }
    }

    fun leaveGuest() {
        viewModelScope.launch { authRepository.logout() }
    }
}

// Route constants
private const val ROUTE_HOME = "home"
private const val ROUTE_STORE = "store?query={query}"
private const val ROUTE_PROFILE = "profile"
private const val ROUTE_ORDERS = "orders"

private val TOP_LEVEL_ROUTES = setOf(ROUTE_HOME, ROUTE_STORE, ROUTE_PROFILE, ROUTE_ORDERS)

@Composable
fun GoldTechRoot(viewModel: RootViewModel = hiltViewModel()) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    when {
        !session.initialized -> SplashScreen()
        session.user == null && !session.isGuest -> AuthScreen(onGuest = viewModel::continueAsGuest)
        else -> MainScaffold(session = session, onRequireLogin = viewModel::leaveGuest)
    }
}

@Composable
private fun MainScaffold(
    session: AuthSession,
    onRequireLogin: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in TOP_LEVEL_ROUTES
    val isGuest = session.user == null && session.isGuest
    var showAddSheet by rememberSaveable { mutableStateOf(false) }

    fun navigateTop(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        Scaffold(
            containerColor = CreamBackground,
            bottomBar = {
                if (showBottomBar) {
                    GoldBottomBar(
                        currentRoute = currentRoute,
                        onHome = { navigateTop(ROUTE_HOME) },
                        onStore = { navigateTop("store") },
                        onAdd = { showAddSheet = true },
                        onProfile = { navigateTop(ROUTE_PROFILE) },
                        onOrders = { navigateTop(ROUTE_ORDERS) }
                    )
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = ROUTE_HOME,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(ROUTE_HOME) {
                    HomeScreen(
                        onSearch = { query ->
                            navigateTop(if (query.isBlank()) "store" else "store?query=${Uri.encode(query)}")
                        },
                        onNotifications = { if (isGuest) onRequireLogin() else navController.navigate("notifications") },
                        onCart = { navController.navigate("cart") },
                        onStore = { navigateTop("store") },
                        onServices = { navController.navigate("services") },
                        onServiceCategory = { categoryId -> navController.navigate("services?categoryId=$categoryId") },
                        onMarketplace = { navController.navigate("marketplace") },
                        onProduct = { productId -> navController.navigate("product/$productId") },
                        onListing = { listingId -> navController.navigate("listing-detail/$listingId") },
                        onRequireLogin = onRequireLogin
                    )
                }

                composable(
                    route = ROUTE_STORE,
                    arguments = listOf(navArgument("query") { type = NavType.StringType; defaultValue = "" })
                ) { entry ->
                    StoreScreen(
                        initialQuery = entry.arguments?.getString("query").orEmpty(),
                        onBack = null,
                        onCart = { navController.navigate("cart") },
                        onProduct = { productId -> navController.navigate("product/$productId") },
                        onRequireLogin = onRequireLogin
                    )
                }

                composable(
                    route = "product/{productId}",
                    arguments = listOf(navArgument("productId") { type = NavType.StringType })
                ) {
                    ProductDetailScreen(
                        onBack = { navController.popBackStack() },
                        onCart = { navController.navigate("cart") },
                        onProduct = { productId -> navController.navigate("product/$productId") { launchSingleTop = true } },
                        onRequireLogin = onRequireLogin
                    )
                }

                composable("cart") {
                    CartScreen(
                        onBack = { navController.popBackStack() },
                        onContinueShopping = { navigateTop("store") },
                        onCheckout = { navController.navigate("checkout") },
                        onRequireLogin = onRequireLogin
                    )
                }

                composable("checkout") {
                    CheckoutScreen(
                        onBack = { navController.popBackStack() },
                        onManageAddresses = { navController.navigate("addresses") },
                        onOrderPlaced = { orderId ->
                            navController.navigate("order/$orderId") {
                                popUpTo("checkout") { inclusive = true }
                            }
                        }
                    )
                }

                composable(ROUTE_ORDERS) {
                    OrdersScreen(
                        onOrder = { orderId -> navController.navigate("order/$orderId") },
                        onContinueShopping = { navigateTop("store") },
                        onRequireLogin = onRequireLogin,
                        isGuest = isGuest
                    )
                }

                composable(
                    route = "order/{orderId}",
                    arguments = listOf(navArgument("orderId") { type = NavType.StringType })
                ) {
                    OrderDetailScreen(
                        onBack = { navController.popBackStack() },
                        onCart = { navController.navigate("cart") }
                    )
                }

                composable(ROUTE_PROFILE) {
                    ProfileScreen(
                        isGuest = isGuest,
                        onRequireLogin = onRequireLogin,
                        onEditProfile = { navController.navigate("edit-profile") },
                        onOrders = { navigateTop(ROUTE_ORDERS) },
                        onPayments = { navController.navigate("payments") },
                        onFavorites = { navController.navigate("favorites") },
                        onAddresses = { navController.navigate("addresses") },
                        onNotifications = { navController.navigate("notifications") },
                        onServices = { navController.navigate("services") },
                        onMyListings = { navController.navigate("my-listings") },
                        onTechnicianApply = { navController.navigate("technician-apply") },
                        onTechnicianDashboard = { navController.navigate("technician-dashboard") },
                        onAdmin = { navController.navigate("admin") },
                        onProduct = { productId -> navController.navigate("product/$productId") },
                        onLogout = onRequireLogin
                    )
                }

                composable("edit-profile") { EditProfileScreen(onBack = { navController.popBackStack() }) }
                composable("favorites") {
                    FavoritesScreen(
                        onBack = { navController.popBackStack() },
                        onProduct = { productId -> navController.navigate("product/$productId") }
                    )
                }
                composable("addresses") { AddressesScreen(onBack = { navController.popBackStack() }) }
                composable("payments") { PaymentsScreen(onBack = { navController.popBackStack() }) }
                composable("notifications") {
                    NotificationsScreen(
                        onBack = { navController.popBackStack() },
                        onOpenRelated = { type, relatedId ->
                            when (type) {
                                NotificationType.ORDER, NotificationType.PAYMENT -> navController.navigate("order/$relatedId")
                                NotificationType.SERVICE, NotificationType.SERVICE_STATUS -> navController.navigate("service-detail/$relatedId")
                                NotificationType.LISTING -> navController.navigate("listing-detail/$relatedId")
                                NotificationType.TECHNICIAN -> navController.navigate("technician-apply")
                                NotificationType.SYSTEM -> Unit
                            }
                        }
                    )
                }

                composable(
                    route = "services?categoryId={categoryId}",
                    arguments = listOf(navArgument("categoryId") { type = NavType.StringType; defaultValue = "" })
                ) {
                    ServicesScreen(
                        onBack = { navController.popBackStack() },
                        onNewRequest = { categoryId ->
                            if (isGuest) onRequireLogin()
                            else navController.navigate(
                                if (categoryId.isNullOrBlank()) "service-form" else "service-form?categoryId=$categoryId"
                            )
                        },
                        onRequestDetail = { requestId -> navController.navigate("service-detail/$requestId") },
                        onTechnicianDashboard = { navController.navigate("technician-dashboard") },
                        onRequireLogin = onRequireLogin,
                        isGuest = isGuest
                    )
                }

                composable(
                    route = "service-form?categoryId={categoryId}",
                    arguments = listOf(navArgument("categoryId") { type = NavType.StringType; defaultValue = "" })
                ) {
                    ServiceRequestFormScreen(
                        onBack = { navController.popBackStack() },
                        onCreated = { requestId ->
                            navController.navigate("service-detail/$requestId") {
                                popUpTo("service-form?categoryId={categoryId}") { inclusive = true }
                            }
                        }
                    )
                }

                composable(
                    route = "service-detail/{requestId}",
                    arguments = listOf(navArgument("requestId") { type = NavType.StringType })
                ) {
                    ServiceDetailScreen(
                        onBack = { navController.popBackStack() },
                        onRequireLogin = onRequireLogin
                    )
                }

                composable("marketplace") {
                    MarketplaceScreen(
                        onNewListing = {
                            if (isGuest) onRequireLogin() else navController.navigate("listing-form?listingId=new")
                        },
                        onMyListings = { if (isGuest) onRequireLogin() else navController.navigate("my-listings") },
                        onListing = { listingId -> navController.navigate("listing-detail/$listingId") },
                        onRequireLogin = onRequireLogin,
                        isGuest = isGuest
                    )
                }

                composable(
                    route = "listing-detail/{listingId}",
                    arguments = listOf(navArgument("listingId") { type = NavType.StringType })
                ) {
                    ListingDetailScreen(
                        onBack = { navController.popBackStack() },
                        onEdit = { listingId -> navController.navigate("listing-form?listingId=$listingId") },
                        onListing = { listingId -> navController.navigate("listing-detail/$listingId") },
                        onDeleted = { navController.popBackStack() },
                        onRequireLogin = onRequireLogin
                    )
                }

                composable(
                    route = "listing-form?listingId={listingId}",
                    arguments = listOf(navArgument("listingId") { type = NavType.StringType; defaultValue = "new" })
                ) {
                    ListingFormScreen(
                        onBack = { navController.popBackStack() },
                        onSaved = { listingId ->
                            navController.navigate("listing-detail/$listingId") {
                                popUpTo("listing-form?listingId={listingId}") { inclusive = true }
                            }
                        }
                    )
                }

                composable("my-listings") {
                    MyListingsScreen(
                        onBack = { navController.popBackStack() },
                        onListing = { listingId -> navController.navigate("listing-detail/$listingId") },
                        onEdit = { listingId -> navController.navigate("listing-form?listingId=$listingId") },
                        onNewListing = { navController.navigate("listing-form?listingId=new") }
                    )
                }

                composable("technician-apply") {
                    TechnicianApplyScreen(onBack = { navController.popBackStack() })
                }

                composable("technician-dashboard") {
                    TechnicianDashboardScreen(
                        onBack = { navController.popBackStack() },
                        onRequestDetail = { requestId -> navController.navigate("service-detail/$requestId") },
                        onApply = { navController.navigate("technician-apply") }
                    )
                }

                composable("admin") {
                    AdminDashboardScreen(
                        onBack = { navController.popBackStack() },
                        onUsers = { navController.navigate("admin/users") },
                        onTechnicians = { navController.navigate("admin/technicians") },
                        onProducts = { navController.navigate("admin/products") },
                        onOrders = { navController.navigate("admin/orders") },
                        onServices = { navController.navigate("admin/services") },
                        onListings = { navController.navigate("admin/listings") },
                        onAnalytics = { navController.navigate("admin/analytics") },
                        onReports = { navController.navigate("admin/reports") }
                    )
                }
                composable("admin/users") { AdminUsersScreen(onBack = { navController.popBackStack() }) }
                composable("admin/technicians") { AdminTechniciansScreen(onBack = { navController.popBackStack() }) }
                composable("admin/products") {
                    AdminProductsScreen(
                        onBack = { navController.popBackStack() },
                        onAdd = { navController.navigate("admin/product-form?productId=new") },
                        onEdit = { productId -> navController.navigate("admin/product-form?productId=$productId") }
                    )
                }
                composable(
                    route = "admin/product-form?productId={productId}",
                    arguments = listOf(navArgument("productId") { type = NavType.StringType; defaultValue = "new" })
                ) {
                    AdminProductFormScreen(
                        onBack = { navController.popBackStack() },
                        onSaved = { navController.popBackStack() }
                    )
                }
                composable("admin/orders") { AdminOrdersScreen(onBack = { navController.popBackStack() }) }
                composable("admin/services") {
                    AdminServicesScreen(
                        onBack = { navController.popBackStack() },
                        onServiceDetail = { requestId -> navController.navigate("service-detail/$requestId") }
                    )
                }
                composable("admin/listings") { AdminListingsScreen(onBack = { navController.popBackStack() }) }
                composable("admin/analytics") { AdminAnalyticsScreen(onBack = { navController.popBackStack() }) }
                composable("admin/reports") { AdminReportsScreen(onBack = { navController.popBackStack() }) }
            }
        }

        if (showAddSheet) {
            AddMenuSheet(
                isGuest = isGuest,
                onDismiss = { showAddSheet = false },
                onServiceRequest = {
                    showAddSheet = false
                    if (isGuest) onRequireLogin() else navController.navigate("service-form")
                },
                onListing = {
                    showAddSheet = false
                    if (isGuest) onRequireLogin() else navController.navigate("listing-form?listingId=new")
                }
            )
        }
    }
}

@Composable
private fun GoldBottomBar(
    currentRoute: String?,
    onHome: () -> Unit,
    onStore: () -> Unit,
    onAdd: () -> Unit,
    onProfile: () -> Unit,
    onOrders: () -> Unit
) {
    Surface(
        color = SurfaceWhite,
        shadowElevation = 14.dp,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            BottomBarItem("خانه", Icons.Rounded.Home, currentRoute == ROUTE_HOME, onHome, Modifier.weight(1f))
            BottomBarItem("فروشگاه", Icons.Rounded.Storefront, currentRoute == ROUTE_STORE, onStore, Modifier.weight(1f))
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(GoldPrimary, GoldSecondary)))
                        .clickable(onClick = onAdd),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Add, "افزودن", tint = Color.White, modifier = Modifier.size(30.dp))
                }
                Spacer(Modifier.height(2.dp))
                Text("ثبت", style = MaterialTheme.typography.labelSmall, color = GoldDark, fontWeight = FontWeight.Bold)
            }
            BottomBarItem("پروفایل", Icons.Rounded.Person, currentRoute == ROUTE_PROFILE, onProfile, Modifier.weight(1f))
            BottomBarItem("سفارش‌ها", Icons.Rounded.ReceiptLong, currentRoute == ROUTE_ORDERS, onOrders, Modifier.weight(1f))
        }
    }
}

@Composable
private fun BottomBarItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(if (selected) GoldSoft else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, label, tint = if (selected) GoldDark else MutedText, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(2.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) GoldDark else MutedText,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1
        )
    }
}

@Composable
private fun AddMenuSheet(
    isGuest: Boolean,
    onDismiss: () -> Unit,
    onServiceRequest: () -> Unit,
    onListing: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        )
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = SurfaceWhite,
            shadowElevation = 18.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(44.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(CreamDeep)
                )
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("چه کاری انجام دهیم؟", style = MaterialTheme.typography.titleLarge, color = InkText)
                        Text("یکی از گزینه‌های زیر را انتخاب کنید", style = MaterialTheme.typography.bodySmall, color = MutedText)
                    }
                    Surface(
                        shape = CircleShape,
                        color = CreamBackground,
                        modifier = Modifier.size(36.dp).clickable(onClick = onDismiss)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Close, "بستن", tint = MutedText, modifier = Modifier.size(19.dp))
                        }
                    }
                }
                if (isGuest) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "برای ثبت درخواست خدمات یا انتشار آگهی ابتدا وارد حساب کاربری خود شوید.",
                        style = MaterialTheme.typography.bodySmall, color = GoldDark
                    )
                }
                Spacer(Modifier.height(14.dp))
                GoldCard(modifier = Modifier.fillMaxWidth(), onClick = onServiceRequest) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(50.dp).clip(RoundedCornerShape(16.dp)).background(GoldSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Build, null, tint = GoldDark, modifier = Modifier.size(25.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ثبت درخواست خدمات", style = MaterialTheme.typography.titleMedium, color = InkText)
                            Text("تعمیر، نصب، کالیبراسیون یا نگهداری تجهیزات صنعتی", style = MaterialTheme.typography.bodySmall, color = MutedText)
                        }
                        Text("‹", style = MaterialTheme.typography.headlineMedium, color = GoldPrimary)
                    }
                }
                Spacer(Modifier.height(10.dp))
                GoldCard(modifier = Modifier.fillMaxWidth(), onClick = onListing) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(50.dp).clip(RoundedCornerShape(16.dp)).background(GoldSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Sell, null, tint = GoldDark, modifier = Modifier.size(25.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ثبت آگهی دست‌دوم", style = MaterialTheme.typography.titleMedium, color = InkText)
                            Text("فروش تجهیزات کارکرده با تأیید کارشناسان گلدتک", style = MaterialTheme.typography.bodySmall, color = MutedText)
                        }
                        Text("‹", style = MaterialTheme.typography.headlineMedium, color = GoldPrimary)
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
