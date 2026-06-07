package com.nebrasapps.otlb.ui.navigation

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.google.android.gms.maps.model.LatLng
import com.nebrasapps.otlb.ui.screens.home.HomeScreen
import com.nebrasapps.otlb.ui.screens.home.HomeCustomerScreen
import com.nebrasapps.otlb.ui.screens.profile.ProfileScreen
import com.nebrasapps.otlb.ui.screens.wallet.WalletScreen
import com.nebrasapps.otlb.ui.screens.auth.LoginScreen
import com.nebrasapps.otlb.ui.screens.auth.SignUpScreen
import com.nebrasapps.otlb.ui.screens.auth.viewmodel.AuthState
import com.nebrasapps.otlb.ui.screens.auth.viewmodel.AuthViewModel
import com.nebrasapps.otlb.ui.screens.notifications.NotificationsScreen
import com.nebrasapps.otlb.ui.screens.services.ServiceSelectionScreen
import com.nebrasapps.otlb.ui.screens.chat.ChatScreen
import com.nebrasapps.otlb.ui.screens.wallet.DepositScreen
import com.nebrasapps.otlb.ui.screens.wallet.WithdrawalScreen
import com.nebrasapps.otlb.ui.screens.wallet.BankAccountScreen
import com.nebrasapps.otlb.ui.screens.home.viewmodel.HomeViewModel
import com.nebrasapps.otlb.ui.screens.orders.CreateOrderScreen
import com.nebrasapps.otlb.ui.screens.orders.BiddingScreen
import com.nebrasapps.otlb.ui.screens.orders.LiveTrackingScreen
import com.nebrasapps.otlb.ui.screens.orders.OrderExecutionScreen

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object HomeDriver : Screen("home_driver")
    object HomeCustomer : Screen("home_customer")
    object Wallet : Screen("wallet")
    object Profile : Screen("profile")
    object Notifications : Screen("notifications")
    object ServiceSelection : Screen("services")
    object Chat : Screen("chat/{chatId}/{recipientName}") {
        fun createRoute(chatId: String, recipientName: String) = "chat/$chatId/$recipientName"
    }
    object Deposit : Screen("deposit")
    object Withdrawal : Screen("withdrawal")
    object BankAccount : Screen("bank_account")
    object CreateOrder : Screen("create_order/{categoryName}") {
        fun createRoute(category: String) = "create_order/$category"
    }
    object Bidding : Screen("bidding/{orderId}/{isCustomer}") {
        fun createRoute(orderId: String, isCustomer: Boolean) = "bidding/$orderId/$isCustomer"
    }
    object LiveTracking : Screen("live_tracking/{orderId}") {
        fun createRoute(orderId: String) = "live_tracking/$orderId"
    }
    object OrderExecution : Screen("order_execution/{orderId}") {
        fun createRoute(orderId: String) = "order_execution/$orderId"
    }
}

@Composable
fun AppNavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Login.route
) {
    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Login.route) {
            val viewModel: AuthViewModel = hiltViewModel()
            val state by viewModel.authState.collectAsState()

            if (state is AuthState.Success) {
                val user = (state as AuthState.Success).user
                LaunchedEffect(Unit) {
                    val route = if (user.role == "driver") Screen.HomeDriver.route else Screen.HomeCustomer.route
                    navController.navigate(route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            }

            LoginScreen(
                state = state,
                onLoginClick = { email, pass -> viewModel.login(email, pass) },
                onSignUpClick = { navController.navigate(Screen.SignUp.route) }
            )
        }
        composable(Screen.SignUp.route) {
            val viewModel: AuthViewModel = hiltViewModel()
            val state by viewModel.authState.collectAsState()

            LaunchedEffect(state) {
                if (state is AuthState.Success) {
                    val user = (state as AuthState.Success).user
                    val route = if (user.role == "driver") Screen.HomeDriver.route else Screen.HomeCustomer.route
                    navController.navigate(route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            }

            SignUpScreen(
                authState = state,
                onSignUpClick = { name, email, phone, pass, role, address -> 
                    viewModel.signUp(name, email, phone, pass, role, address)
                },
                onBackToLogin = { navController.popBackStack() }
            )
        }
        composable(
            Screen.ServiceSelection.route + "?isDriver={isDriver}",
            arguments = listOf(navArgument("isDriver") { type = NavType.BoolType; defaultValue = true })
        ) { backStackEntry ->
            val isDriver = backStackEntry.arguments?.getBoolean("isDriver") ?: true
            ServiceSelectionScreen(
                isDriver = isDriver,
                onNextClick = {
                    val route = if (isDriver) Screen.HomeDriver.route else Screen.HomeCustomer.route
                    navController.navigate(route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.HomeDriver.route) {
            HomeScreen(onNavigate = { route ->
                when (route) {
                    "profile" -> navController.navigate(Screen.Profile.route)
                    "wallet" -> navController.navigate(Screen.Wallet.route)
                    "notifications" -> navController.navigate(Screen.Notifications.route)
                    "chat" -> navController.navigate(Screen.Chat.createRoute("support", "الدعم الفني"))
                    "bank" -> navController.navigate(Screen.BankAccount.route)
                    "logout" -> navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.HomeDriver.route) { inclusive = true }
                    }
                }
            })
        }
        composable(Screen.HomeCustomer.route) {
            val viewModel: HomeViewModel = hiltViewModel()
            val user by viewModel.userState.collectAsState()
            
            HomeCustomerScreen(
                userName = user?.name ?: "تحميل...",
                profileImageUrl = user?.profileImageUrl ?: "",
                onCategoryClick = { category ->
                    navController.navigate(Screen.CreateOrder.createRoute(category))
                },
                onNavigate = { route ->
                    when (route) {
                        "profile" -> navController.navigate(Screen.Profile.route)
                        "wallet" -> navController.navigate(Screen.Wallet.route)
                        "notifications" -> navController.navigate(Screen.Notifications.route)
                        "chat" -> navController.navigate(Screen.Chat.createRoute("support", "الدعم الفني"))
                        "bank" -> navController.navigate(Screen.BankAccount.route)
                        "logout" -> navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.HomeCustomer.route) { inclusive = true }
                        }
                    }
                }
            )
        }
        composable(
            Screen.CreateOrder.route,
            arguments = listOf(navArgument("categoryName") { type = NavType.StringType })
        ) { backStackEntry ->
            val category = backStackEntry.arguments?.getString("categoryName") ?: ""
            val homeViewModel: HomeViewModel = hiltViewModel()
            val currentLocation by homeViewModel.currentLocation.collectAsState()
            val user by homeViewModel.userState.collectAsState()
            val isPosting by homeViewModel.orderCreationState.collectAsState()
            
            CreateOrderScreen(
                categoryName = category,
                currentLocation = currentLocation?.let { LatLng(it.latitude, it.longitude) },
                onBackClick = { navController.popBackStack() },
                isPosting = isPosting,
                onCreateOrder = { pickup, delivery, price, pickupName, deliveryDetails ->
                    Log.d("NavGraph", "onCreateOrder triggered: $pickupName, Price: $price")
                    if (isPosting) {
                        Log.d("NavGraph", "Order is already posting, ignoring click")
                        return@CreateOrderScreen
                    }
                    val order = com.nebrasapps.otlb.domain.model.Order(
                        customerId = user?.uid ?: "",
                        customerName = user?.name ?: "عميل",
                        category = category,
                        pickupLatitude = pickup.latitude,
                        pickupLongitude = pickup.longitude,
                        pickupAddress = pickupName,
                        deliveryLatitude = delivery.latitude,
                        deliveryLongitude = delivery.longitude,
                        deliveryAddress = deliveryDetails,
                        price = price,
                        distanceKm = android.location.Location("").apply {
                            latitude = pickup.latitude
                            longitude = pickup.longitude
                        }.distanceTo(android.location.Location("").apply {
                            latitude = delivery.latitude
                            longitude = delivery.longitude
                        }).toDouble() / 1000.0,
                        status = "pending"
                    )
                    Log.d("NavGraph", "Attempting to create order: $order")
                    homeViewModel.createOrder(order) { orderId ->
                        Log.d("NavGraph", "Order created successfully with ID: $orderId")
                        navController.navigate(Screen.Bidding.createRoute(orderId, true))
                    }
                }
            )
        }
        composable(
            Screen.Bidding.route,
            arguments = listOf(
                navArgument("orderId") { type = NavType.StringType },
                navArgument("isCustomer") { type = NavType.BoolType }
            )
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
            val isCustomer = backStackEntry.arguments?.getBoolean("isCustomer") ?: true
            BiddingScreen(
                orderId = orderId,
                isCustomer = isCustomer,
                onBackClick = { navController.popBackStack() },
                onAcceptBid = {
                    navController.navigate(Screen.LiveTracking.createRoute(orderId))
                }
            )
        }
        composable(
            Screen.LiveTracking.route,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
            LiveTrackingScreen(
                orderId = orderId,
                onBackClick = { navController.popBackStack() },
                onChatClick = { navController.navigate(Screen.Chat.createRoute(orderId, "المحادثة")) }
            )
        }
        composable(
            Screen.OrderExecution.route,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
            OrderExecutionScreen(
                orderId = orderId,
                onOrderCompleted = {
                    navController.navigate(Screen.HomeDriver.route) {
                        popUpTo(Screen.HomeDriver.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Wallet.route) {
            WalletScreen(
                onBackClick = { navController.popBackStack() },
                onDepositClick = { navController.navigate(Screen.Deposit.route) },
                onWithdrawClick = { navController.navigate(Screen.Withdrawal.route) }
            )
        }
        composable(Screen.Deposit.route) {
            DepositScreen(onBackClick = { navController.popBackStack() })
        }
        composable(Screen.Withdrawal.route) {
            WithdrawalScreen(onBackClick = { navController.popBackStack() })
        }
        composable(Screen.BankAccount.route) {
            BankAccountScreen(onBackClick = { navController.popBackStack() })
        }
        composable(Screen.Profile.route) {
            ProfileScreen(
                onBackClick = { navController.popBackStack() },
                onUpdateProfile = {},
                onUpdateCar = {},
                onUpdatePhone = {}
            )
        }
        composable(Screen.Notifications.route) {
            NotificationsScreen(onBackClick = { navController.popBackStack() })
        }
        composable(
            Screen.Chat.route,
            arguments = listOf(
                navArgument("chatId") { type = NavType.StringType },
                navArgument("recipientName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val chatId = backStackEntry.arguments?.getString("chatId") ?: ""
            val recipientName = backStackEntry.arguments?.getString("recipientName") ?: "المحادثة"
            ChatScreen(
                chatId = chatId,
                recipientName = recipientName,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
