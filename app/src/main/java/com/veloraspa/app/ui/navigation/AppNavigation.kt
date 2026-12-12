package com.veloraspa.app.ui.navigation

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.veloraspa.app.data.AuthRepository
import com.veloraspa.app.data.local.VeloraDatabase
import com.veloraspa.app.data.repository.BookingRepository
import com.veloraspa.app.data.repository.FavoriteRepository
import com.veloraspa.app.data.repository.ServiceRepository
import com.veloraspa.app.data.repository.SpecialistRepository
import com.veloraspa.app.ui.screens.AdminDashboardRoute
import com.veloraspa.app.ui.screens.AdminStaffLoginRoute
import com.veloraspa.app.ui.screens.AllAppointmentsRoute
import com.veloraspa.app.ui.screens.AppointmentConfirmedScreen
import com.veloraspa.app.ui.screens.BookAppointmentRoute
import com.veloraspa.app.ui.screens.BrowseServicesRoute
import com.veloraspa.app.ui.screens.EditAddServiceRoute
import com.veloraspa.app.ui.screens.FavoritesRoute
import com.veloraspa.app.ui.screens.HomeRoute
import com.veloraspa.app.ui.screens.LoginRole
import com.veloraspa.app.ui.screens.LoginRoute
import com.veloraspa.app.ui.screens.ManageBookingsRoute
import com.veloraspa.app.ui.screens.ManageServicesRoute
import com.veloraspa.app.ui.screens.OurSpecialistsRoute
import com.veloraspa.app.ui.screens.ProfileScreen
import com.veloraspa.app.ui.screens.ServiceDetailsRoute
import com.veloraspa.app.ui.screens.SignUpScreen
import com.veloraspa.app.ui.screens.SplashRoute
import com.veloraspa.app.ui.screens.StaffAndReviewsRoute
import com.veloraspa.app.ui.screens.StaffProfileScreen
import com.veloraspa.app.ui.viewmodel.AllAppointmentsViewModel
import com.veloraspa.app.ui.viewmodel.AuthViewModel
import com.veloraspa.app.ui.viewmodel.BookAppointmentViewModel
import com.veloraspa.app.ui.viewmodel.BookingsAndFavoritesViewModel
import com.veloraspa.app.ui.viewmodel.BrowseServicesViewModel
import com.veloraspa.app.ui.viewmodel.EditAddServiceViewModel
import com.veloraspa.app.ui.viewmodel.ManageServicesViewModel
import com.veloraspa.app.ui.viewmodel.ServiceDetailsViewModel
import com.veloraspa.app.util.ObserveSystemBroadcasts
import com.veloraspa.app.util.SpaNotificationHelper

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object SignUp : Screen("sign_up")
    object AdminStaffLogin : Screen("admin_staff_login")
    object Home : Screen("home")
    object BrowseServices : Screen("browse_services")
    object ServiceDetails : Screen("service_details")
    object OurSpecialists : Screen("our_specialists")
    object BookAppointment : Screen("book_appointment")
    object AppointmentConfirmed : Screen("appointment_confirmed")
    object ManageBookings : Screen("manage_bookings")
    object Favorites : Screen("favorites")
    object ProfileCustomer : Screen("profile_customer")
    object AdminDashboard : Screen("admin_dashboard")
    object AllAppointments : Screen("all_appointments")
    object ManageServices : Screen("manage_services")
    object EditAddService : Screen("edit_add_service")
    object StaffAndReviews : Screen("admin_specialists")
    object StaffProfile : Screen("staff_profile")
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val database = remember(context) { VeloraDatabase.getDatabase(context) }
    val authRepository = remember(database) { AuthRepository(database.userDao()) }
    val serviceRepository = remember(database) { ServiceRepository(database.serviceDao()) }
    val favoriteRepository = remember(database) { FavoriteRepository(database.favoriteDao()) }
    val bookingRepository = remember(database) { BookingRepository(database.bookingDao()) }
    val specialistRepository = remember(database) { SpecialistRepository(database.specialistDao()) }

    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.Factory(authRepository)
    )
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val currentUserId = authState.currentUser?.id ?: 0

    var isInitialNetworkEvent by remember { mutableStateOf(true) }
    var confirmedBookingDate by remember { mutableStateOf("Dec 2023") }
    var confirmedBookingTime by remember { mutableStateOf("12:30PM") }
    var confirmedBookingSpecialist by remember { mutableStateOf("Sophia Chen") }

    val performLogout: () -> Unit = {
        authViewModel.clearMessages()
        navController.navigate(Screen.Login.route) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        SpaNotificationHelper.createNotificationChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    ObserveSystemBroadcasts(
        onAirplaneModeChanged = { isAirplaneOn ->
            if (isAirplaneOn) {
                SpaNotificationHelper.showImportantNotification(
                    context = context,
                    title = "Velora Spa • Airplane Mode ON",
                    message = "Airplane mode enabled. Data is saved locally in Room.",
                    notificationId = 1001
                )
            } else {
                SpaNotificationHelper.showImportantNotification(
                    context = context,
                    title = "Velora Spa • Airplane Mode OFF",
                    message = "Airplane mode disabled. Device back to normal mode.",
                    notificationId = 1001
                )
            }
        },
        onBatteryStatusChanged = { isBatteryLow ->
            if (isBatteryLow) {
                SpaNotificationHelper.showImportantNotification(
                    context = context,
                    title = "Velora Spa • Low Battery",
                    message = "Battery is low. Please save your updates.",
                    notificationId = 1002
                )
            } else {
                SpaNotificationHelper.showImportantNotification(
                    context = context,
                    title = "Velora Spa • Battery Recovered",
                    message = "Battery level is back to normal.",
                    notificationId = 1002
                )
            }
        },
        onNetworkChanged = { isConnected ->
            if (isInitialNetworkEvent) {
                isInitialNetworkEvent = false
            } else if (!isConnected) {
                SpaNotificationHelper.showImportantNotification(
                    context = context,
                    title = "Velora Spa • No Internet",
                    message = "Internet connection lost. Working in offline mode.",
                    notificationId = 1003
                )
            } else {
                SpaNotificationHelper.showImportantNotification(
                    context = context,
                    title = "Velora Spa • Back Online",
                    message = "Internet connection restored.",
                    notificationId = 1003
                )
            }
        }
    )

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {

        composable(Screen.Splash.route) {
            SplashRoute(
                onGetStartedClick = {
                    navController.navigate(Screen.SignUp.route)
                },
                onLoginClick = {
                    navController.navigate(Screen.Login.route)
                }
            )
        }

        composable(Screen.Login.route) {
            LoginRoute(
                authViewModel = authViewModel,
                onLoginSuccess = { loginRole ->
                    val userRole = authViewModel.uiState.value.currentUser?.role.orEmpty()
                    val isAdminOrStaff = loginRole == LoginRole.ADMIN_STAFF ||
                            (userRole.isNotBlank() && !userRole.equals("customer", ignoreCase = true))
                    val targetRoute = if (isAdminOrStaff) {
                        Screen.AdminDashboard.route
                    } else {
                        Screen.Home.route
                    }
                    navController.navigate(targetRoute) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onForgotPasswordClick = {
                },
                onSignUpClick = {
                    navController.navigate(Screen.SignUp.route)
                },
                onAdminPortalClick = {
                    navController.navigate(Screen.AdminStaffLogin.route)
                }
            )
        }

        composable(Screen.SignUp.route) {
            SignUpScreen(
                authViewModel = authViewModel,
                onSignUpSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onLoginClick = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onTermsClick = {
                }
            )
        }

        composable(Screen.AdminStaffLogin.route) {
            AdminStaffLoginRoute(
                authViewModel = authViewModel,
                onSwitchToCustomer = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.AdminStaffLogin.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onSignInAsStaff = {
                    navController.navigate(Screen.AdminDashboard.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onContactHrClick = {
                }
            )
        }

        composable(Screen.OurSpecialists.route) {
            OurSpecialistsRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onSelectClick = { _ ->
                    navController.navigate(Screen.BookAppointment.route)
                }
            )
        }

        composable(Screen.StaffAndReviews.route) {
            StaffAndReviewsRoute(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = "${Screen.ServiceDetails.route}/{serviceId}",
            arguments = listOf(navArgument("serviceId") { type = NavType.StringType })
        ) { backStackEntry ->
            val serviceId = backStackEntry.arguments?.getString("serviceId").orEmpty().ifBlank { "1" }
            val detailsViewModel: ServiceDetailsViewModel = viewModel(
                key = "service_details_$serviceId",
                factory = ServiceDetailsViewModel.Factory(
                    serviceId = serviceId,
                    userId = currentUserId,
                    serviceRepository = serviceRepository,
                    favoriteRepository = favoriteRepository
                )
            )
            ServiceDetailsRoute(
                viewModel = detailsViewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onBookClick = { _ ->
                    navController.navigate(Screen.OurSpecialists.route)
                }
            )
        }

        composable(Screen.ServiceDetails.route) {
            val detailsViewModel: ServiceDetailsViewModel = viewModel(
                key = "service_details_default",
                factory = ServiceDetailsViewModel.Factory(
                    serviceId = "1",
                    userId = currentUserId,
                    serviceRepository = serviceRepository,
                    favoriteRepository = favoriteRepository
                )
            )
            ServiceDetailsRoute(
                viewModel = detailsViewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onBookClick = { _ ->
                    navController.navigate(Screen.OurSpecialists.route)
                }
            )
        }

        composable(
            route = "${Screen.EditAddService.route}?serviceId={serviceId}",
            arguments = listOf(
                navArgument("serviceId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val editServiceId = backStackEntry.arguments?.getString("serviceId")
            val editAddViewModel: EditAddServiceViewModel = viewModel(
                key = "edit_add_service_${editServiceId ?: "new"}",
                factory = EditAddServiceViewModel.Factory(
                    serviceId = editServiceId,
                    serviceRepository = serviceRepository
                )
            )
            EditAddServiceRoute(
                viewModel = editAddViewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onSavedSuccess = {
                    navController.popBackStack()
                },
                onPreviewClick = { previewId ->
                    if (!previewId.isNullOrBlank()) {
                        navController.navigate("${Screen.ServiceDetails.route}/$previewId")
                    } else {
                        navController.navigate(Screen.ServiceDetails.route)
                    }
                },
                onChangeImageClick = {
                }
            )
        }

        composable(Screen.EditAddService.route) {
            val editAddViewModel: EditAddServiceViewModel = viewModel(
                key = "edit_add_service_default",
                factory = EditAddServiceViewModel.Factory(
                    serviceId = null,
                    serviceRepository = serviceRepository
                )
            )
            EditAddServiceRoute(
                viewModel = editAddViewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onSavedSuccess = {
                    navController.popBackStack()
                },
                onPreviewClick = { previewId ->
                    if (!previewId.isNullOrBlank()) {
                        navController.navigate("${Screen.ServiceDetails.route}/$previewId")
                    } else {
                        navController.navigate(Screen.ServiceDetails.route)
                    }
                },
                onChangeImageClick = {
                }
            )
        }

        composable(Screen.ManageBookings.route) {
            val bookingsViewModel: BookingsAndFavoritesViewModel = viewModel(
                key = "bookings_$currentUserId",
                factory = BookingsAndFavoritesViewModel.Factory(
                    userId = currentUserId,
                    bookingRepository = bookingRepository,
                    favoriteRepository = favoriteRepository,
                    serviceRepository = serviceRepository,
                    specialistRepository = specialistRepository
                )
            )
            ManageBookingsRoute(
                viewModel = bookingsViewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onRescheduleClick = { _ ->
                    navController.navigate(Screen.BookAppointment.route)
                }
            )
        }

        composable(Screen.Favorites.route) {
            val favoritesViewModel: BookingsAndFavoritesViewModel = viewModel(
                key = "favorites_$currentUserId",
                factory = BookingsAndFavoritesViewModel.Factory(
                    userId = currentUserId,
                    bookingRepository = bookingRepository,
                    favoriteRepository = favoriteRepository,
                    serviceRepository = serviceRepository,
                    specialistRepository = specialistRepository
                )
            )
            FavoritesRoute(
                viewModel = favoritesViewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onBookServiceClick = { service ->
                    navController.navigate("${Screen.ServiceDetails.route}/${service.id}")
                },
                onSelectSpecialistClick = { _ ->
                    navController.navigate(Screen.BookAppointment.route)
                }
            )
        }

        composable(Screen.AllAppointments.route) {
            val appointmentsViewModel: AllAppointmentsViewModel = viewModel(
                factory = AllAppointmentsViewModel.Factory(
                    bookingRepository = bookingRepository,
                    favoriteRepository = favoriteRepository,
                    serviceRepository = serviceRepository,
                    specialistRepository = specialistRepository
                )
            )
            AllAppointmentsRoute(
                viewModel = appointmentsViewModel,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Home.route) {
            HomeRoute(
                serviceRepository = serviceRepository,
                onNavigateToServices = { _ ->
                    navController.navigate(Screen.BrowseServices.route)
                },
                onNavigateToServiceDetails = { serviceId ->
                    val targetId = serviceId.ifBlank { "1" }
                    navController.navigate("${Screen.ServiceDetails.route}/$targetId")
                },
                onNavigateToBookAppointment = {
                    navController.navigate(Screen.BookAppointment.route)
                },
                onNavigateToBookings = {
                    navController.navigate(Screen.ManageBookings.route)
                },
                onNavigateToFavorites = {
                    navController.navigate(Screen.Favorites.route)
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.ProfileCustomer.route)
                }
            )
        }

        composable(Screen.AdminDashboard.route) {
            AdminDashboardRoute(
                onNavigateToManageServices = { navController.navigate(Screen.ManageServices.route) },
                onNavigateToAllAppointments = { navController.navigate(Screen.AllAppointments.route) },
                onNavigateToSpecialists = { navController.navigate(Screen.StaffAndReviews.route) },
                onNavigateToConsumer = { navController.navigate(Screen.Home.route) },
                onNavigateToStaffProfile = { navController.navigate(Screen.StaffProfile.route) }
            )
        }

        composable(Screen.BrowseServices.route) {
            val browseViewModel: BrowseServicesViewModel = viewModel(
                key = "browse_services_$currentUserId",
                factory = BrowseServicesViewModel.Factory(
                    userId = currentUserId,
                    serviceRepository = serviceRepository,
                    favoriteRepository = favoriteRepository
                )
            )
            BrowseServicesRoute(
                viewModel = browseViewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onBookService = { service ->
                    navController.navigate("${Screen.ServiceDetails.route}/${service.id}")
                }
            )
        }

        composable(Screen.ManageServices.route) {
            val manageViewModel: ManageServicesViewModel = viewModel(
                factory = ManageServicesViewModel.Factory(
                    serviceRepository = serviceRepository
                )
            )
            ManageServicesRoute(
                viewModel = manageViewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onAddServiceClick = {
                    navController.navigate(Screen.EditAddService.route)
                },
                onEditServiceClick = { service ->
                    navController.navigate("${Screen.EditAddService.route}?serviceId=${service.id}")
                },
                onNavigateHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = false }
                    }
                },
                onNavigateBookings = {
                    navController.navigate(Screen.AllAppointments.route)
                },
                onNavigateFavorites = {
                    navController.navigate(Screen.Favorites.route)
                },
                onNavigateProfile = {
                    navController.navigate(Screen.StaffProfile.route)
                }
            )
        }

        composable(Screen.BookAppointment.route) {
            val bookAppointmentViewModel: BookAppointmentViewModel = viewModel(
                key = "book_appointment_$currentUserId",
                factory = BookAppointmentViewModel.Factory(
                    userId = currentUserId,
                    bookingRepository = bookingRepository
                )
            )
            BookAppointmentRoute(
                viewModel = bookAppointmentViewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onBookingConfirmed = { date, time, specialist ->
                    if (date.isNotBlank()) confirmedBookingDate = date
                    if (time.isNotBlank()) confirmedBookingTime = time
                    if (specialist.isNotBlank()) confirmedBookingSpecialist = specialist
                    navController.navigate(Screen.AppointmentConfirmed.route)
                }
            )
        }

        composable(Screen.AppointmentConfirmed.route) {
            AppointmentConfirmedScreen(
                dateText = confirmedBookingDate,
                timeText = confirmedBookingTime,
                specialistName = confirmedBookingSpecialist,
                onGoMyBookingClick = {
                    navController.navigate(Screen.ManageBookings.route) {
                        popUpTo(Screen.BookAppointment.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.ProfileCustomer.route) {
            val currentUser = authState.currentUser
            val displayHandle = currentUser?.email?.takeIf { it.isNotBlank() } ?: "@customer.velora"
            val displayName = currentUser?.email
                ?.substringBefore("@")
                ?.replace(".", " ")
                ?.replaceFirstChar { it.uppercase() }
                ?.takeIf { it.isNotBlank() }
                ?: "Customer"

            ProfileScreen(
                userName = displayName,
                userHandle = displayHandle,
                onBackClick = {
                    navController.popBackStack()
                },
                onCancelClick = {
                    navController.popBackStack()
                },
                onSubmitClick = { _, _, _ ->
                    SpaNotificationHelper.showImportantNotification(
                        context = context,
                        title = "Velora Spa • Profile Updated",
                        message = "Your profile changes have been saved."
                    )
                },
                onLogoutClick = performLogout
            )
        }

        composable(Screen.StaffProfile.route) {
            StaffProfileScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onViewScheduleClick = {
                    navController.navigate(Screen.AllAppointments.route)
                },
                onEditProfileClick = {
                },
                onLogoutClick = performLogout
            )
        }
    }
}