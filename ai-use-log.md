# AI Use Log & Team Declaration — Velora Spa (CSC 402)

---

## 1. PART C: AI Use Log & Team Declaration (Stage 1 & Stage 2)

| Stage / Week | Tool | Where used | Purpose, and what we did with the output |
| :--- | :--- | :--- | :--- |
| Stage 1, Wk 4 | ChatGPT | Overall UI Design (All Screens) | Generate the color palette to ensure consistency across the application. |
| Stage 1, Wk 4 | Gemini | Our Specialists & Admin Panel screens | Generated realistic staff avatars to represent the specialists professionally in the UI. |
| Stage 1, Wk 4 | Gemini | Browse Services & Service Details screens | Generated relevant contextual images for spa treatments (like massage and skincare) to visually enhance the service listings. |
| Stage 2, Wk 10 | Gemini | Jetpack Components | Assisted in selecting suitable Jetpack libraries and refining technical justifications for Velora Spa architecture. |

---

## 2. Milestone 3A — Database Design (Week 12)

| Tool | Where used | What it was used for | What we changed or checked ourselves |
| :--- | :--- | :--- | :--- |
| Gemini | Sections 1, 2, 3, 4, and 5 | Assisting with identifying the database entities, designing the ER diagram, preparing the relational schema and data dictionary, defining relationships, and mapping application screens to database operations. | The team reviewed the suggested content, checked the entities and database design against the Milestone 1 and Milestone 2 requirements, and verified consistency of table names, fields, keys, and relationships across sections. |
| ChatGPT | Section 5 (Screens 10-19) | Assisting with mapping screens 10–19 to database tables, identifying required read/write operations, and determining the related fields for each screen. | The team reviewed the suggested mappings and checked that the screens, table names, fields, and database operations matched the Milestone 2 navigation map and database design. |

---

## 3.1. Milestone 3B — UI Screens Implementation (Week 13, Tool: Gemini)

| Team Member | File / Screen | Prompt Given (Summary) | What the AI Produced | What We Changed or Checked Ourselves |
| :--- | :--- | :--- | :--- | :--- |
| **Team (All Members)** | `AppNavigation.kt` / `Routes.kt` | How to define navigation routes for 19 screens using a sealed class in Jetpack Compose, and fix a route naming error in `AppNavigation.kt`. | Suggested a clean sealed class `Screen` structure for the route strings and pointed out the mismatched route name. | Wrote the `NavHost` implementation ourselves, connected each screen with its exact parameters and navigation callbacks, and verified the navigation flow and clean build. |
| **Aseel Alsinan** | `SplashScreen.kt` (Splash & Start) | Create the Splash and Start screen (`SplashAndStartScreen` / `SplashScreen`) in Jetpack Compose matching our Velora Spa theme and branding, including get-started and login actions and navigation callbacks (`onGetStartedClick`, `onLoginClick`). | Jetpack Compose splash/start screen composable with Velora Spa branding layout, get-started and login buttons, and navigation callback parameters (`onGetStartedClick`, `onLoginClick`). | Verified the route (`Screen.Splash` / `"splash"`) and navigation callbacks inside `AppNavigation.kt`, checked visual layout and build stability in Android Studio, and confirmed smooth transitions to Sign-Up and Login. |
| **Aseel Alsinan** | `SignUpScreen.kt` (Customer Sign Up) | Create the Customer Sign-Up screen (`SignUpScreen`) in Jetpack Compose matching our Velora Spa theme and wireframe, with full name, email, password fields, terms agreement, and navigation callbacks (`onSignUpSuccess`, `onLoginClick`, `onTermsClick`). | Jetpack Compose `SignUpScreen` composable structure with form input fields, action buttons, and lambda callback parameters for sign-up completion, login redirection, and terms navigation. | Adjusted the composable function signature and callback parameters to match `AppNavigation.kt`, checked layout rendering and compilation in Android Studio, and verified navigation transitions between Sign-Up, Login, and Home. |
| **Aseel Alsinan** | `LoginScreen.kt` (Customer Login) | Create the Customer Login screen (`LoginScreen`) in Jetpack Compose matching our Velora Spa theme, including email/password fields, forgot password link, sign-up redirection, admin portal link, and navigation callbacks. | Complete `LoginScreen` composable with input fields, primary sign-in button, secondary navigation links, and callback parameters (`onLoginSuccess`, `onForgotPasswordClick`, `onSignUpClick`, `onAdminPortalClick`). | Verified parameter names and types inside `AppNavigation.kt`, wired navigation routes and `popUpTo` behavior, and confirmed clean project build in Android Studio. |
| **Aseel Alsinan** | `AdminStaffLoginScreen.kt` (Admin & Staff Login) | Create the Admin & Staff Login screen (`AdminStaffLoginScreen`) in Jetpack Compose matching our Velora Spa theme, including staff credentials fields, customer login switch, HR contact action, and staff sign-in callbacks. | Complete `AdminStaffLoginScreen` composable with staff authentication inputs, role-specific UI styling, and callback parameters (`onSwitchToCustomer`, `onSignInAsStaff`, `onContactHrClick`). | Connected `onSwitchToCustomer` to `Screen.Login` and `onSignInAsStaff` to `Screen.AdminDashboard` in `AppNavigation.kt`, verified back-stack clearing with `popUpTo`, and checked build stability. |
| **Jood AbdulWhab** | `HomeScreen.kt` | Create the Customer Home screen (`HomeScreen`) in Jetpack Compose matching our Velora Spa wireframe, colors, and theme, including greeting header, featured package banner, quick category chips, popular treatments list, and bottom navigation bar with navigation callbacks. | Complete `HomeScreen` composable with featured package banner (`featuredBannerRes`), category chips, popular treatment cards, bottom navigation bar, and navigation callback parameters. | Connected drawable assets (massage and treatment images), verified visual layout and theme colors in Android Studio `@Preview`, and integrated `HomeScreen` into `AppNavigation.kt`. |
| **Jood AbdulWhab** | `AdminDashboardScreen.kt` | Create the Admin Dashboard screen (`AdminDashboardScreen`) in Jetpack Compose matching our Velora Spa wireframe and theme, displaying daily appointment statistics, pending cancellations, staff roster metrics, and admin shortcut cards with navigation callbacks. | Complete `AdminDashboardScreen` composable with manager greeting header, metric summary counters, admin shortcut grid (Manage Services, All Bookings, Specialists, Tracker, Consumer), and navigation callbacks. | Adjusted shortcut layout and spacing to match our Milestone 2 wireframe, verified `@Preview` and emulator rendering, and connected the navigation callbacks inside `AppNavigation.kt`. |
| **Alhawraa Fahmi** | `BrowseServicesScreen.kt` | Create the Browse Services screen (`BrowseServicesScreen`) in Jetpack Compose matching our Velora Spa theme and wireframe, including a top back bar, search input field, category filter chips (All, Massage, Facials), interactive service cards with bookmark toggles, and navigation callbacks (`onBackClick`, `onBookService`). | Complete `BrowseServicesScreen` composable with search query state, category filter chips, `LazyColumn` of service cards using mock data, bookmark state toggling, and `@Preview`. | Generated initial UI structure using Gemini, then moved the file to `com.veloraspa.app.ui.screens` package, resolved merge conflicts, aligned colors and typography with `VeloraspaTheme`, verified `@Preview` rendering, and connected navigation callbacks in `AppNavigation.kt`. |
| **Alhawraa Fahmi** | `ServiceDetailsScreen.kt` | Create the Service Details screen in Jetpack Compose matching our Velora Spa wireframe, colors, and theme based on the mockup image, including service info, Book Now, and Favorite buttons. | Complete `ServiceDetailsScreen` composable with service image banner, title, price/duration metadata, description card, Book Now and Favorite action buttons, and `@Preview`. | Verified visual alignment and spacing in Android Studio Preview; adjusted description text/layout and theme colors (`VeloraspaTheme`) to match our Milestone 2 wireframe. |
| **Alhawraa Fahmi** | `ManageServicesScreen.kt` | Create the Admin Manage Services screen (`ManageServicesScreen`) in Jetpack Compose matching our Velora Spa theme and wireframe, featuring a top bar, Add New Service button with add/edit dialog, interactive service cards with active status switches, edit/delete actions, bottom navigation bar, and navigation callbacks. | Complete `ManageServicesScreen` composable with service list state, `AlertDialog` for adding and editing services, active toggle switches, delete confirmations, bottom navigation bar, and `@Preview`. | Generated initial screen layout using Gemini, then verified package `com.veloraspa.app.ui.screens`, tested interactive add/edit/toggle/delete states in `@Preview`, aligned styling with our Milestone 2 wireframe, and wired navigation routes and callbacks in `AppNavigation.kt`. |
| **Alhawraa Fahmi** | `EditAddServiceScreen.kt` | Create the Edit and Add Service screen in Jetpack Compose following our Velora Spa wireframe and theme colors, including image placeholder, form fields, switches, specialist selector, and Save/Preview buttons. | Full `EditAddServiceScreen` composable with service image box, Change Image button, `OutlinedTextFields` (name, price, duration, category, description), Featured/Active switches, specialist field, and action buttons. | Reduced description field height and vertical spacers so all buttons (including Preview) fit cleanly; adjusted header top padding, removed unresolved scale modifier, and verified `@Preview`. |
| **Nour Alhammadi** | `OurSpecialistsScreen.kt` | Create a Jetpack Compose screen for Our Specialists following our Velora Spa wireframe, theme, colors, and type, based on this image. | Initial `LazyColumn` layout, specialist card composable, and sample data list. | Adjusted card spacing, typography, and colors to match `VeloraspaTheme`; added `@Preview` and navigation callbacks. |
| **Nour Alhammadi** | `StaffAndReviewsScreen.kt` | Create the Admin Our Specialists screen in Jetpack Compose with Add, Edit, and Manage Schedule interactive dialogs following our Velora Spa wireframe, theme, colors, and typography, based on this image. | Full screen layout with `SpecialistAdminCard`, Active/Away status pills, and interactive `AlertDialog` forms using `mutableStateListOf`. | Renamed composable to `StaffAndReviewsScreen` to match our package plan, verified interactive dialogs in Preview, and aligned styling with our Milestone 2 wireframe. |
| **Layan Alasmri** | `BookAppointmentScreen.kt` | Create the Book Appointment screen in Jetpack Compose matching our Velora Spa wireframe, theme colors, and typography, with specialist/date/time selection and `onBookingConfirmed(date, time, specialist)` callback. | Complete `BookAppointmentScreen` composable with selection UI and booking confirmation callback passing date, time, and specialist. | Verified callback parameters (`date`, `time`, `specialist`) with `AppNavigation`, adjusted spacing and `VeloraspaTheme` styling, and checked `@Preview`. |
| **Layan Alasmri** | `BookingConfirmationScreen.kt` | Create the appointment confirmation screen in Jetpack Compose following our Velora Spa wireframe and theme, accepting `dateText`, `timeText`, `specialistName`, and `onGoMyBookingClick`. | Complete `AppointmentConfirmedScreen` composable displaying confirmed date, time, specialist name, and action button. | Matched parameter names (`dateText`, `timeText`, `specialistName`, `onGoMyBookingClick`) to `AppNavigation`, aligned theme styling, and verified in `@Preview`. |
| **Hawra Mughais** | `CustomerProfileScreen.kt` | Create the customer profile screen in Jetpack Compose following our Velora Spa wireframe, colors, and typography with `onBackClick` support. | Full `ProfileScreen` composable with customer profile layout, account details, and back navigation callback. | Verified `onBackClick` behavior with `AppNavigation`, refined spacing and `VeloraspaTheme` colors, and checked layout in `@Preview`. |
| **Hawra Mughais** | `StaffProfileScreen.kt` | Create the Staff Profile screen in Jetpack Compose following our Velora Spa wireframe and theme colors with `onBackClick`. | Complete `StaffProfileScreen` composable with staff profile details, theme styling, and back navigation callback. | Checked `onBackClick` integration in `AppNavigation`, adjusted spacing and colors to match `VeloraspaTheme`, and verified `@Preview`. |
| **Batool Muhanna** | `ManageBookingsScreen.kt` | Create the Manage Bookings screen in Jetpack Compose matching our Velora Spa theme colors, Booking data model, and `MockDataSource`, with Upcoming/History tabs and Cancel/Reschedule actions. | Complete `ManageBookingsScreen` composable with tab switcher, `LazyColumn` booking cards, status badges, and Cancel/Reschedule buttons. | Added `@Preview` annotation, verified layout and tab filtering in Android Studio Split Preview, and tested status state updates to Cancelled. |
| **Batool Muhanna** | `FavoritesScreen.kt` | Create the My Favorites screen in Jetpack Compose for Velora Spa using `MockDataSource` services and specialists, matching our palette (`PinkBackground`, `CardBackground`, `DarkBrown`). | Full `FavoritesScreen` composable with Services/Specialists tabs, `FavoriteServiceCard`, `FavoriteSpecialistCard`, remove-favorite heart buttons, and Book/Select buttons. | Added `@Preview`, verified both tabs and item removal behavior in Split Preview, and confirmed theme color and typography consistency. |
| **Hawra Mughais** | `AllAppointmentsScreen.kt` | Create the Admin All Appointments screen in Jetpack Compose for Velora Spa connected to `MockDataSource.bookingsList`, with status filter chips and Confirm/Complete/Cancel controls. | Complete `AllAppointmentsScreen` composable with horizontal `FilterChip` bar, `AdminAppointmentCard` items, status badges, and dynamic action buttons. | Added `@Preview`, verified status filtering and state transitions (Pending to Confirmed/Completed/Cancelled) in Preview, and ensured build success. |
## 3.2. Summary:
Across Milestone 3, our team used AI tools primarily to accelerate the 
initial Jetpack Compose UI boilerplate for our 19 screens—based on our 
Milestone 2 wireframes and VeloraspaTheme—and to structure the sealed 
class Screen route definitions. All integration and verification work was 
completed by the team: we implemented and wired the NavHost callbacks 
in AppNavigation.kt, connected MockDataSource and drawable assets, 
resolved merge conflicts and parameter mismatches, refined layout 
spacing and theme consistency, and verified every screen through Android 
Studio @Preview and clean project builds.

---
## 4. Room Data Layer Implementation — Week 14

| Team Member | AI Tool | Purpose (Auxiliary Assistance Only) | Affected Files | Validation Method |
| :--- | :--- | :--- | :--- | :--- |
| **Nour Mohammed Alhammadi** | Gemini | Assisted with Room/KSP Gradle setup and generating initial specialist seed data. | `build.gradle.kts`, `AppDatabase.kt`, `SpecialistRepository.kt` | Verified clean Gradle sync and checked pre-populated data on the emulator. |
| **Aseel Alsinan** | - | - | - | - |
| **Jood AbdulWhab** | - | - | - | - |
| **Alhawraa Fahmi** | - | - | - | - |
| **Batool Muhanna** | - | - | - | - |
| **Hawra Yasser Mughais** | - | - | - | - |
| **Layan** | - | - | - | - |  

---
## 5. Final Delivery — Week 15 

| Team Member | AI Tool | Purpose (Auxiliary Assistance Only) | Affected Files | Validation Method |
| :--- | :--- | :--- | :--- | :--- |
| **Team (All Members)** | Gemini | Assisted with Android 13+ (`API 33+`) broadcast compatibility flags (`ContextCompat.RECEIVER_EXPORTED`), filtering out the initial sticky connectivity broadcast on launch (`isInitialNetworkEvent`), and resolving navigation merge conflicts during app-wide notification integration. | `SpaNotificationHelper.kt`, `SpaBroadcastReceiver.kt`, `AppNavigation.kt` | Clean build (`Make Project`) and emulator testing across Airplane Mode, battery alerts, and Wi-Fi toggles. |
| **Nour Alhammadi** | Gemini | Assisted with generating realistic placeholder specialist seed records (names, specialties, schedules) and structuring local drawable image mapping by name for the two specialist screens. | `OurSpecialistsScreen.kt`, `StaffAndReviewsScreen.kt` | Verified UI rendering, image mapping, and list updates manually in Android Studio emulator. |
| **Aseel Alsinan** | - | - | - | - |
| **Jood AbdulWhab** | - | - | - | - |
| **Alhawraa Fahmi** | - | - | - | - |
| **Batool Muhanna** | - | - | - | - |
| **Hawra Mughais** | - | - | - | - |
| **Layan Alasmri** | - | - | - | - |
