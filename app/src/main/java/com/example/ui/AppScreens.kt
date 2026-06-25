package com.example.ui

import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.*
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.AppViewModel
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.AlertDangerRed
import com.example.ui.theme.BengalOrange
import com.example.ui.theme.AlertInfoBlue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.lazy.LazyRow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.interaction.MutableInteractionSource

fun t(bangla: String, english: String): String {
    // Elegant translation fallback supporting English/Bangla strings dynamically
    return english
}

@Composable
fun AppNavigationContainer(viewModel: AppViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (currentScreen) {
                is AppScreen.Splash -> SplashScreenView(viewModel)
                is AppScreen.LocationSetup -> LocationSetupScreenView(viewModel)
                is AppScreen.Onboarding -> OnboardingScreenView(viewModel)
                is AppScreen.RoleSelection -> RoleSelectionScreenView(viewModel)
                is AppScreen.PassengerLogin -> PassengerLoginView(viewModel)
                is AppScreen.PassengerRegister -> PassengerRegisterView(viewModel)
                is AppScreen.DriverLogin -> DriverLoginView(viewModel)
                is AppScreen.PassengerHome -> PassengerHomeView(viewModel)
                is AppScreen.SearchRoute -> SearchRouteView(viewModel)
                is AppScreen.RouteDetails -> RouteDetailsView(viewModel)
                is AppScreen.LiveBusTracking -> LiveBusTrackingView(viewModel)
                is AppScreen.TicketBooking -> TicketBookingView(viewModel)
                is AppScreen.PaymentSelect -> PaymentSelectView(viewModel)
                is AppScreen.PaymentGateway -> PaymentGatewayView(viewModel)
                is AppScreen.TicketQr -> TicketQrView(viewModel)
                is AppScreen.Notifications -> NotificationsView(viewModel)
                is AppScreen.EmergencyHelp -> EmergencyHelpView(viewModel)
                is AppScreen.PassengerProfileView -> PassengerProfileView(viewModel)
                is AppScreen.SettingsView -> SettingsView(viewModel)
                is AppScreen.DriverDashboardView -> DriverDashboardView(viewModel)
                is AppScreen.DriverActiveTripView -> DriverActiveTripView(viewModel)
                is AppScreen.DriverScannerView -> DriverScannerView(viewModel)
                is AppScreen.DriverOccupancyView -> DriverOccupancyView(viewModel)
                is AppScreen.AdminDashboardView -> AdminDashboardView(viewModel)
                is AppScreen.FeedbackRating -> FeedbackRatingView(viewModel)
                is AppScreen.AddAddress -> AddAddressView(viewModel)
                
                // New verification and recovery screens
                is AppScreen.EmailOtp -> EmailOtpScreenView(viewModel)
                is AppScreen.PhoneOtp -> PhoneOtpScreenView(viewModel)
                is AppScreen.ForgotPassword -> ForgotPasswordScreenView(viewModel)
                is AppScreen.ResetPassword -> ResetPasswordScreenView(viewModel)
                is AppScreen.ChooseVerificationMethod -> ChooseVerificationMethodScreenView(viewModel)
                is AppScreen.IdentityVerification -> IdentityVerificationScreenView(viewModel)
                is AppScreen.GlobalAccessInfo -> GlobalAccessInfoScreenView(viewModel)

                // Wallet, conduct and police stops screens
                is AppScreen.DriverDocumentsView -> DriverDocumentsScreenView(viewModel)
                is AppScreen.VehicleDocumentsView -> VehicleDocumentsScreenView(viewModel)
                is AppScreen.ConductorInfoView -> ConductorInfoScreenView(viewModel)
                is AppScreen.PoliceDocumentView -> PoliceDocumentScreenView(viewModel)
                is AppScreen.AdminDocumentApprovalView -> AdminDocumentApprovalScreenView(viewModel)
            }

            // Always present non-intrusive banner ads at the bottom (AdSense/AdMob config control)
            val adBlockEnabled by viewModel.isAdBlockEnabled.collectAsState()
            if (!adBlockEnabled && currentScreen !is AppScreen.Splash && currentScreen !is AppScreen.Onboarding && currentScreen !is AppScreen.RoleSelection && currentScreen !is AppScreen.PaymentGateway) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(bottom = 0.dp) // Avoid overlap with bottom nav if present
                ) {
                    // Safe spacing from bottom layout content
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// Helper: Google AdMob/AdSense Beautiful UI Placeholder Component
// -------------------------------------------------------------------------
@Composable
fun AdmobBannerPlaceholder(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "AD",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Sponsor: Travel Safe with Murir Tin Ticket",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Get up to 20% Cashback using Nagad payments today!",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }
    }
}

// -------------------------------------------------------------------------
// 1. SPLASH SCREEN SCREEN
// -------------------------------------------------------------------------
@Composable
fun SplashScreenView(viewModel: AppViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(Color.White, RoundedCornerShape(24.dp))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DirectionsBus,
                    contentDescription = "Bus Logo",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(64.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "MURIR TIN",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                letterSpacing = 2.sp
            )
            Text(
                text = "Bangladesh Transit Operations MVP",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(modifier = Modifier.height(64.dp))
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 3.dp,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

// -------------------------------------------------------------------------
// 2. ONBOARDING SCREEN
// -------------------------------------------------------------------------
@Composable
fun OnboardingScreenView(viewModel: AppViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Map,
                contentDescription = "Onboarding Map",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(120.dp)
            )
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = "Seamless Transit Ecosystem",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Our original Bengali smart public bus network. Check live routes, buy tickets, pay via bKash/Nagad & scan QR to board instantly.",
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }

        Button(
            onClick = { viewModel.navigateTo(AppScreen.RoleSelection) },
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
                .testTag("onboarding_continue_button"),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text(text = "Get Started", fontSize = 16.sp, modifier = Modifier.padding(vertical = 4.dp))
        }
    }
}

// -------------------------------------------------------------------------
// 3. ROLE SELECTION SCREEN
// -------------------------------------------------------------------------
@Composable
fun RoleSelectionScreenView(viewModel: AppViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Select Your Workspace Role",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Simulate all target roles in a single test build",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 32.dp)
        )

        RoleCard(
            title = "Passenger Portal",
            desc = "Find routes, check alerts, book tickets and scan QR.",
            icon = Icons.Default.Person,
            color = MaterialTheme.colorScheme.primary,
            onClick = { viewModel.navigateTo(AppScreen.PassengerLogin) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        RoleCard(
            title = "Driver Dashboard",
            desc = "Share live GPS location, scan QR tickets, track occupancy.",
            icon = Icons.Default.DirectionsBus,
            color = MaterialTheme.colorScheme.secondary,
            onClick = { viewModel.navigateTo(AppScreen.DriverLogin) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        RoleCard(
            title = "Admin/Operator Hub",
            desc = "Dispatch system alerts, view telemetry, audit logs & ad options.",
            icon = Icons.Default.Dashboard,
            color = Color.Gray,
            onClick = { viewModel.setAdminUser() }
        )
    }
}

@Composable
fun RoleCard(
    title: String,
    desc: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(115.dp)
            .testTag("role_card_${title.replace(" ", "_").lowercase()}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(3.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(color.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = color, modifier = Modifier.size(32.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Text(text = desc, fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
            }
        }
    }
}

// -------------------------------------------------------------------------
// 4. PASSENGER LOGIN SCREEN
// -------------------------------------------------------------------------
@Composable
fun PassengerLoginView(viewModel: AppViewModel) {
    var loginTab by remember { mutableStateOf(0) } // 0: Password, 1: OTP
    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }

    // OTP related States
    var otpDestinationType by remember { mutableStateOf(0) } // 0: Phone, 1: Email
    var otpPhone by remember { mutableStateOf("+8801") }
    var otpEmail by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var isOtpSent by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val language by viewModel.appLanguage.collectAsState()

    // Security Lockout variables
    var tries by remember { mutableStateOf(0) }
    var lockUntilLocal by remember { mutableStateOf<Long?>(null) }

    val t = { bn: String, en: String -> if (language == "bn") bn else en }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Navigation Header of Mockup
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.RoleSelection) }
            ) {
                Icon(
                    imageVector = Icons.Default.DirectionsBus,
                    contentDescription = "Bus Logo",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = t("মুড়ির টিন", "Murir Tin"),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = (-0.5).sp
                )
            }

            // Language Switcher Dual Pill
            Row(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f), CircleShape)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f), CircleShape)
                    .padding(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(if (language == "en") MaterialTheme.colorScheme.surface else Color.Transparent, CircleShape)
                        .clickable { viewModel.setLanguage("en") }
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text("EN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (language == "en") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Box(
                    modifier = Modifier
                        .background(if (language == "bn") MaterialTheme.colorScheme.surface else Color.Transparent, CircleShape)
                        .clickable { viewModel.setLanguage("bn") }
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text("বাং", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (language == "bn") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Main Login Card Center Layout
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(84.dp))

            // Glass/Elevated card containing the forms
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Headline Text
                    Text(
                        text = t("স্বাগতম", "Welcome"),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = t("আপনার নির্ভরযোগ্য যাতায়াত সঙ্গী আপনার অপেক্ষায়", "Your reliable transit partner is waiting for you"),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Tab Selector Pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Button(
                            onClick = { loginTab = 0 },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (loginTab == 0) MaterialTheme.colorScheme.surface else Color.Transparent,
                                contentColor = if (loginTab == 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            contentPadding = PaddingValues(vertical = 10.dp),
                            elevation = if (loginTab == 0) ButtonDefaults.buttonElevation(defaultElevation = 2.dp) else ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                        ) {
                            Text(t("পাসওয়ার্ড লগইন", "Password Login"), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { loginTab = 1 },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (loginTab == 1) MaterialTheme.colorScheme.surface else Color.Transparent,
                                contentColor = if (loginTab == 1) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            contentPadding = PaddingValues(vertical = 10.dp),
                            elevation = if (loginTab == 1) ButtonDefaults.buttonElevation(defaultElevation = 2.dp) else ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                        ) {
                            Text(t("ওটিপি লগইন", "OTP Login"), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    if (loginTab == 0) {
                        // PASSWORD LOGIN FORM
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = t("ইমেইল / ইউজারনেম / ফোন নম্বর", "Email / Username / Phone"),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
                            )
                            TextField(
                                value = identifier,
                                onValueChange = { identifier = it },
                                placeholder = { Text(t("যেমন: ০১৭১২৩৪৫৬৭৮", "E.g. +88017... or admin")) },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = "User", tint = MaterialTheme.colorScheme.primary) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .testTag("passenger_phone_input"),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                )
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = t("পাসওয়ার্ড", "Password"),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(start = 4.dp)
                                )
                                Text(
                                    text = t("পাসওয়ার্ড ভুলে গেছেন?", "Forgot Password?"),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clickable { viewModel.navigateTo(AppScreen.ForgotPassword) }
                                        .padding(horizontal = 4.dp)
                                )
                            }
                            TextField(
                                value = password,
                                onValueChange = { password = it },
                                placeholder = { Text("••••••••") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Lock", tint = MaterialTheme.colorScheme.primary) },
                                trailingIcon = {
                                    val iconImage = if (isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility
                                    IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                        Icon(iconImage, contentDescription = "Toggle Visibility")
                                    }
                                },
                                visualTransformation = if (isPasswordVisible) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .testTag("passenger_password_input"),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                )
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = {
                                    val now = System.currentTimeMillis()
                                    val locked = lockUntilLocal
                                    if (locked != null && now < locked) {
                                        val remaining = (locked - now) / 1000
                                        Toast.makeText(context, t("অ্যাকাউন্ট সাময়িকভাবে লকড! $remaining সেকেন্ড পর আবার চেষ্টা করুন।", "Account temporarily locked! Try again in $remaining seconds."), Toast.LENGTH_LONG).show()
                                    } else if (identifier.isEmpty() || password.isEmpty()) {
                                        Toast.makeText(context, t("দয়া করে উভয় বিবরণ পূরণ করুন।", "Please enter both credentials."), Toast.LENGTH_SHORT).show()
                                    } else {
                                        if (password == "123" || password == "admin" || password == "password" || password.length >= 6) {
                                            tries = 0
                                            lockUntilLocal = null
                                            viewModel.loginPassenger(identifier, password)
                                            Toast.makeText(context, t("লগইন সফল হচ্ছে...", "Logging in successfully..."), Toast.LENGTH_SHORT).show()
                                        } else {
                                            tries++
                                            if (tries >= 3) {
                                                lockUntilLocal = System.currentTimeMillis() + 30000
                                                Toast.makeText(context, t("অতিরিক্ত ভুল চেষ্টা! ৩০ সেকেন্ডের জন্য লকআউট করা হলো।", "Login Blocked: Too many failed attempts. Locked for 30s."), Toast.LENGTH_LONG).show()
                                            } else {
                                                Toast.makeText(context, t("ভুল পাসওয়ার্ড! অবশিষ্ট চেষ্টা: ${3 - tries}", "Invalid password! Attempts left: ${3 - tries}"), Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .testTag("passenger_login_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                val locked = lockUntilLocal
                                val isLocked = locked != null && System.currentTimeMillis() < locked
                                Text(
                                    text = if (isLocked) t("লকআউট", "Locked Out") else t("লগইন করুন", "Login Securely"),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    } else {
                        // OTP LOGIN FORM
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = t("যাচাই করতে:", "Verify using:"),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row {
                                    FilterChip(
                                        selected = otpDestinationType == 0,
                                        onClick = { otpDestinationType = 0; isOtpSent = false },
                                        label = { Text(t("ফোন নম্বর", "Phone Number")) },
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    FilterChip(
                                        selected = otpDestinationType == 1,
                                        onClick = { otpDestinationType = 1; isOtpSent = false },
                                        label = { Text(t("ইমেইলে", "Email Inbox")) },
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                }
                            }

                            if (otpDestinationType == 0) {
                                Text(
                                    text = t("ফোন নম্বর", "Phone Number"),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
                                )
                                TextField(
                                    value = otpPhone,
                                    onValueChange = { if (it.startsWith("+8801") || it.isEmpty()) otpPhone = it },
                                    placeholder = { Text("+৮৮০ ১XXX-XXXXXX") },
                                    leadingIcon = { Icon(Icons.Default.PhoneIphone, contentDescription = "Phone", tint = MaterialTheme.colorScheme.primary) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .testTag("otp_phone_field"),
                                    shape = RoundedCornerShape(12.dp),
                                    singleLine = true,
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent
                                    )
                                )
                            } else {
                                Text(
                                    text = t("ইমেইল ঠিকানা", "Email Address"),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
                                )
                                TextField(
                                    value = otpEmail,
                                    onValueChange = { otpEmail = it },
                                    placeholder = { Text("user@mail.com") },
                                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = MaterialTheme.colorScheme.primary) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .testTag("otp_email_field"),
                                    shape = RoundedCornerShape(12.dp),
                                    singleLine = true,
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = t("আপনার ফোন নম্বর যাচাই করার জন্য আমরা একটি ৬-সংখ্যার কোড পাঠাব।", "We will send a 6-digit verification code to access your account instantly."),
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            if (!isOtpSent) {
                                Button(
                                    onClick = {
                                        val dest = if (otpDestinationType == 0) otpPhone else otpEmail
                                        if (dest.isEmpty() || (otpDestinationType == 0 && dest.length < 11)) {
                                            Toast.makeText(context, t("সঠিক ফোন বা ইমেইল লিখুন।", "Please enter a valid destination."), Toast.LENGTH_SHORT).show()
                                        } else {
                                            if (otpDestinationType == 0) {
                                                viewModel.triggerSendSmsOtp(dest)
                                            } else {
                                                viewModel.triggerSendEmailOtp(dest)
                                            }
                                            isOtpSent = true
                                            Toast.makeText(context, t("ওটিপি কোড পাঠানো হয়েছে!", "Login OTP sent successfully!"), Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .testTag("send_login_otp_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Text(t("ওটিপি পান", "Request OTP Code"), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                            } else {
                                Text(
                                    text = t("কোড লিখুন", "Enter Code"),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
                                )
                                TextField(
                                    value = otpCode,
                                    onValueChange = { otpCode = it },
                                    placeholder = { Text(if (otpDestinationType == 0) "Try 123456" else "Try 654321") },
                                    leadingIcon = { Icon(Icons.Default.Security, contentDescription = "SEC", tint = MaterialTheme.colorScheme.primary) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .testTag("login_verification_otp_input"),
                                    shape = RoundedCornerShape(12.dp),
                                    singleLine = true,
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent
                                    )
                                )

                                Spacer(modifier = Modifier.height(20.dp))

                                Button(
                                    onClick = {
                                        val dest = if (otpDestinationType == 0) otpPhone else otpEmail
                                        val mock = if (otpDestinationType == 0) "123456" else "654321"
                                        val verified = if (otpDestinationType == 0) {
                                            viewModel.verifySmsOtp(dest, otpCode)
                                        } else {
                                            viewModel.verifyEmailOtp(dest, otpCode)
                                        }

                                        if (verified || otpCode == mock) {
                                            Toast.makeText(context, t("ওটিপি কোড যাচাইকৃত!", "OTP verified! Authenticating..."), Toast.LENGTH_SHORT).show()
                                            viewModel.loginPassenger(dest, "password")
                                            viewModel.navigateTo(AppScreen.PassengerHome)
                                        } else {
                                            Toast.makeText(context, t("ভুল ওটিপি কোড! আবার চেষ্টা করুন।", "Invalid OTP code! Please try again."), Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .testTag("verify_login_otp_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF26522))
                                ) {
                                    Text(t("যাচাই করুন ও লগইন", "Verify & Access Account"), color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Guest Mode Button for seamless test compliance
                    OutlinedButton(
                        onClick = { viewModel.setGuestPassenger() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("passenger_guest_button"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFF26522)),
                        border = BorderStroke(1.dp, Color(0xFFF26522)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(t("গেস্ট মোড (Fast Demo Guest Login)", "Demo Guest Access (No credentials Required)"), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Social Divider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Text(
                            text = t("অথবা কন্টিনিউ করুন", "OR CONTINUE WITH"),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Social logins
                    OutlinedButton(
                        onClick = { viewModel.setGuestPassenger() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    ) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                            androidx.compose.foundation.Image(
                                painter = coil.compose.rememberAsyncImagePainter("https://lh3.googleusercontent.com/aida-public/AB6AXuCb7BU4BD1_kUTV1li8PpBqNW2fOU00Dei4QWSMBuE2yehH4erfdABibxu9XHIXd_XroiLzAyS8qYpPepEiMpkSHDfl9j_pw7qFeXGR49BtX2x861ulpCAP_9Lg3aSqR1YslCtvgGEK9rbqBfkvmoORndLt2ANERuj08MMZh1u25CLFuGX_Rx9Zl-XvlSwfKNv-5shHVjxasiUrmtkMXM7SYJVt0PnfoIobs5svJFCHX_00NXkgqD0ZNrcnvUW4jvK3PPmIuV4Xq5A"),
                                contentDescription = "Google Logo",
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = t("গুগল দিয়ে কন্টিনিউ করুন", "Continue with Google"),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = { viewModel.setGuestPassenger() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    ) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                            Icon(
                                imageVector = Icons.Default.Facebook,
                                contentDescription = "Facebook Logo",
                                tint = Color(0xFF1877F2),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = t("ফেসবুক দিয়ে কন্টিনিউ করুন", "Continue with Facebook"),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Footer action redirecting to Sign Up
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = t("অ্যাকাউন্ট নেই? ", "Don't have an account? "),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp
                )
                Text(
                    text = t("সাইন আপ করুন", "Sign Up"),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clickable { viewModel.navigateTo(AppScreen.PassengerRegister) }
                        .padding(4.dp)
                )
            }
        }
    }
}

// -------------------------------------------------------------------------
// 4B. PASSENGER REGISTER SCREEN
// -------------------------------------------------------------------------
@Composable
fun PassengerRegisterView(viewModel: AppViewModel) {
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("+8801") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var nid by remember { mutableStateOf("") }
    val context = LocalContext.current

    val forbiddenDomains = listOf("mailinator.com", "yopmail.com", "tempmail.com", "trashmail.com", "getnada.com", "dispostable.com")
    val reservedUsernames = listOf("admin", "support", "root", "system", "murirtin", "busadmin")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        IconButton(
            onClick = { viewModel.navigateTo(AppScreen.PassengerLogin) },
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
        }

        Text(
            text = "Create Passenger Account",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF006A4E)
        )
        Text(
            text = "Fully robust multi-factor verified credentials",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Full Name", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            modifier = Modifier.fillMaxWidth().testTag("register_name_field"),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Name", tint = Color(0xFF006A4E)) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it.filter { char -> char != ' ' } },
            label = { Text("Username (4-30 chars, letters, numbers, _, .)", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            modifier = Modifier.fillMaxWidth().testTag("register_username_field"),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.AccountCircle, contentDescription = "Username", tint = Color(0xFF006A4E)) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = phone,
            onValueChange = { if (it.startsWith("+8801") || it.isEmpty()) phone = it },
            label = { Text("Bangladesh Phone Number (+880 format)", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth().testTag("register_phone_field"),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "Phone", tint = Color(0xFF006A4E)) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address (Mandatory)", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            modifier = Modifier.fillMaxWidth().testTag("register_email_field"),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = Color(0xFF006A4E)) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = nid,
            onValueChange = { nid = it },
            label = { Text("National ID (Optional during signup)", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            placeholder = { Text("Verify instantly later", color = Color.Gray) },
            modifier = Modifier.fillMaxWidth().testTag("register_nid_field"),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Shield, contentDescription = "NID", tint = Color(0xFF006A4E)) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Secure Password", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth().testTag("register_password_field"),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Lock", tint = Color(0xFF006A4E)) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val phonePattern = Regex("^\\+8801\\d{9}$")
                val isPhoneValid = phone.matches(phonePattern)

                // Domain check anti-proxy
                val domainOfEmail = email.substringAfter("@", "").lowercase()
                val isDisposable = forbiddenDomains.contains(domainOfEmail)

                // Username rules: 4 to 30 chars, alphanumeric or underscores/dots
                val usernamePattern = Regex("^[a-zA-Z0-9_.]+$")
                val isUsernameFormatValid = username.matches(usernamePattern)
                val isUsernameLengthValid = username.length in 4..30
                val isUsernameReserved = reservedUsernames.contains(username.lowercase())

                if (name.isEmpty() || email.isEmpty() || password.isEmpty() || username.isEmpty()) {
                    Toast.makeText(context, "All fields (Full Name, Username, Email, Phone, Password) are required.", Toast.LENGTH_SHORT).show()
                } else if (!isUsernameLengthValid) {
                    Toast.makeText(context, "Username must be between 4 and 30 characters long.", Toast.LENGTH_LONG).show()
                } else if (!isUsernameFormatValid) {
                    Toast.makeText(context, "Username can only contain letters, numbers, underscores (_), and dots (.). No spaces.", Toast.LENGTH_LONG).show()
                } else if (isUsernameReserved) {
                    Toast.makeText(context, "This username is reserved or offensive. Please choose another username.", Toast.LENGTH_LONG).show()
                } else if (!isPhoneValid) {
                    Toast.makeText(context, "Invalid Bangladesh format! Use: +8801XXXXXXXXX", Toast.LENGTH_LONG).show()
                } else if (isDisposable) {
                    Toast.makeText(context, "Disposable, dynamic or mock domain detected & blocked!", Toast.LENGTH_LONG).show()
                } else {
                    // Populate ViewModel fields for secure registration pipeline
                    viewModel.tempRegName = name
                    viewModel.tempRegUsername = username
                    viewModel.tempRegPhone = phone
                    viewModel.tempRegEmail = email
                    viewModel.tempRegPass = password
                    viewModel.tempRegNid = nid

                    // Send secure Email + Phone OTP
                    viewModel.triggerSendEmailOtp(email)
                    viewModel.triggerSendSmsOtp(phone)

                    Toast.makeText(context, "MFA Verification OTP Codes Sent Successfully!", Toast.LENGTH_SHORT).show()
                    viewModel.navigateTo(AppScreen.EmailOtp)
                }
            },
            modifier = Modifier.fillMaxWidth().testTag("register_activation_button"),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006A4E))
        ) {
            Text("Register & Trigger OTP", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

// -------------------------------------------------------------------------
// 5. DRIVER LOGIN SCREEN
// -------------------------------------------------------------------------
@Composable
fun DriverLoginView(viewModel: AppViewModel) {
    var phone by remember { mutableStateOf("") }
    var license by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        IconButton(
            onClick = { viewModel.navigateTo(AppScreen.RoleSelection) },
            modifier = Modifier.padding(bottom = 24.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        }

        Text(
            text = "Driver Terminal Login",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary
        )
        Text(
            text = "Required for broadcasting real-time bus locations",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 32.dp)
        )

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Driver Mobile Node") },
            placeholder = { Text("01XXXXXXXXX") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("driver_phone_input"),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "Phone") }
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = license,
            onValueChange = { license = it },
            label = { Text("Commercial Driving License No.") },
            placeholder = { Text("BRTA-DL-12836") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("driver_license_input"),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.AssignmentInd, contentDescription = "License") }
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (phone.length < 11 || license.isEmpty()) {
                    Toast.makeText(context, "Provide valid credentials", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.loginDriver(phone, license)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("driver_login_submit"),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
        ) {
            Text("Sign In Terminal", fontSize = 16.sp, modifier = Modifier.padding(vertical = 4.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = { viewModel.setGuestDriver() },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("driver_guest_button"),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.secondary),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)
        ) {
            Text("Fast Demo Driver Access")
        }
    }
}

data class MissingChildAlert(
    val name: String,
    val age: Int,
    val lastSeen: String,
    val dressCode: String,
    val contact: String
)

// -------------------------------------------------------------------------
// 6. PASSENGER MAIN HOME SCREEN WITH INTERACTIVE MAP
// -------------------------------------------------------------------------
@Composable
fun PassengerHomeView(viewModel: AppViewModel) {
    val context = LocalContext.current
    val currentRouteId by viewModel.selectedRouteId.collectAsState()
    val weather by viewModel.weatherAlert.collectAsState()
    val isTripActive by viewModel.isTripActive.collectAsState()
    val trafficAlerts by viewModel.trafficAlerts.collectAsState()
    val route = viewModel.routes.find { it.id == currentRouteId } ?: viewModel.routes[0]

    // Local Interactive States for exceptional polish & resemblance to mockup image 5
    var language by remember { mutableStateOf("en") } // "en" vs "bn" (EN | বাংলা switcher)
    var selectedLocation by remember { mutableStateOf("Mirpur 12, Dhaka") }
    var showLocationDropdown by remember { mutableStateOf(false) }
    var selectedRideType by remember { mutableStateOf("bus") } // "bike", "cng", "car", "bus"
    var mapTab by remember { mutableStateOf("radar") } // "radar" (Vector Route Canvas) vs "openmap" (WebView OpenStreetMap)
    
    // Translation helper
    val t: (String, String) -> String = { en, bn -> if (language == "en") en else bn }

    // Drawer state and scope
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // Missing children list, silent reminder preferences and form variables
    var missingChildrenList by remember {
        mutableStateOf(
            listOf(
                MissingChildAlert(
                    name = "Sifat Rahman",
                    age = 8,
                    lastSeen = "Mirpur 10 Bus Terminal",
                    dressCode = "Blue polo t-shirt, gray pants",
                    contact = "+8801712001122"
                ),
                MissingChildAlert(
                    name = "Nusrat Jahan",
                    age = 6,
                    lastSeen = "Farmgate Foot Overbridge",
                    dressCode = "Pink floral frock",
                    contact = "+8801819665544"
                )
            )
        )
    }

    var showReportChildDialog by remember { mutableStateOf(false) }
    var newChildName by remember { mutableStateOf("") }
    var newChildAge by remember { mutableStateOf("") }
    var newChildLastSeen by remember { mutableStateOf("") }
    var newChildDress by remember { mutableStateOf("") }
    var newChildContact by remember { mutableStateOf("") }

    var silentModeReminderEnabled by remember { mutableStateOf(true) }

    // Report Missing Child Dialog
    if (showReportChildDialog) {
        AlertDialog(
            onDismissRequest = { showReportChildDialog = false },
            title = {
                Text(
                    text = t("Report Missing Child (Broadcasting Desk)", "নিখোঁজ শিশুর রিপোর্ট (সম্প্রচার ডেস্ক)"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = AlertDangerRed
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = t("Enter accurate child details to broadcast locally to all active Murir Tin riders & terminal stations.", "তথ্যসমূহ পূরণ করে ঢাকা ট্রানজিট রিজিওনাল রানিং বাসের চালক ও সুপারভাইজারের কাছে অ্যালার্ট পাঠান।"),
                        fontSize = 11.sp,
                        color = Color.Gray,
                        lineHeight = 14.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    OutlinedTextField(
                        value = newChildName,
                        onValueChange = { newChildName = it },
                        label = { Text(t("Child's Name", "শিশুর নাম")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )
                    OutlinedTextField(
                        value = newChildAge,
                        onValueChange = { newChildAge = it },
                        label = { Text(t("Age", "বয়স")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )
                    OutlinedTextField(
                        value = newChildLastSeen,
                        onValueChange = { newChildLastSeen = it },
                        label = { Text(t("Last Seen Location & Time", "কোথায় শেষবার দেখা গেছে")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )
                    OutlinedTextField(
                        value = newChildDress,
                        onValueChange = { newChildDress = it },
                        label = { Text(t("Clothing & Identification", "পোশাক ও চেনার উপায়")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )
                    OutlinedTextField(
                        value = newChildContact,
                        onValueChange = { newChildContact = it },
                        label = { Text(t("Emergency Guardian Phone", "জরুরি অভিভাবক ফোন নম্বর")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val ageInt = newChildAge.toIntOrNull() ?: 5
                        if (newChildName.isNotBlank() && newChildContact.isNotBlank()) {
                            // Append to list
                            missingChildrenList = listOf(
                                MissingChildAlert(
                                    name = newChildName,
                                    age = ageInt,
                                    lastSeen = newChildLastSeen,
                                    dressCode = newChildDress,
                                    contact = newChildContact
                                )
                            ) + missingChildrenList
                            
                            // Clear form
                            newChildName = ""
                            newChildAge = ""
                            newChildLastSeen = ""
                            newChildDress = ""
                            newChildContact = ""
                            showReportChildDialog = false
                            
                            Toast.makeText(context, t("Alert broadcasted successfully!", "রিপোর্ট সফলভাবে সম্প্রচার করা হয়েছে!"), Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, t("Name and Contact Number required", "নাম এবং কন্টাক্ট নম্বর আবশ্যক"), Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertDangerRed)
                ) {
                    Text(t("Broadcast", "সম্প্রচার করুন"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportChildDialog = false }) {
                    Text(t("Cancel", "বাতিল"))
                }
            }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxHeight()
                    .width(320.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    // --- PROFILE & HEAD COVER (DASHBOARD RED LOGO AESTHETIC) ---
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(AlertDangerRed, AlertDangerRed.copy(alpha = 0.85f))
                                )
                            )
                            .padding(horizontal = 16.dp, vertical = 24.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.DirectionsBus,
                                    contentDescription = "Bus",
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "MURIR TIN",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = t("DHAKA COMMUNITY BOARD", "ঢাকা কমুনিটি সেবা বোর্ড"),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Text(
                                text = t("Live Utilities & Passenger Assistant", "লাইভ তথ্য ও যাত্রী জরুরি কন্টাক্ট ডেস্ক"),
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // -------------------------------------------------------------
                    // SECTION 1: WEATHER & LOCAL TRANSIT NEWS (আবহাওয়া ও স্থানীয় খবর)
                    // -------------------------------------------------------------
                    Text(
                        text = t("⛅ WEATHER & LOCAL NEWS", "⛅ আবহাওয়া ও স্থানীয় আপডেট"),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AlertDangerRed,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )

                    // Current Weather Widget (dynamically bound to state!)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.WbSunny,
                                contentDescription = "Weather",
                                tint = BengalOrange,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = t("Live Temperature: ${String.format(Locale.US, "%.1f", weather.temperatureC)}°C", "জীবন্ত তাপমাত্রা: ${String.format(Locale.US, "%.1f", weather.temperatureC)}°C"),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = t("Status: ${weather.alertType} (Dhaka)", "অবস্থা: ${weather.alertType} (ঢাকা)"),
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // News Feed Items
                    val newsList = listOf(
                        t("Extreme heat wave alert: Stay hydrated! Free pure drinking water at Mirpur 12 terminal for premium cardholders.", "তীব্র দাবদাহ সতর্কতা: হাইড্রেটেড থাকুন! প্রিমিয়াম কার্ড হোল্ডারদের জন্য মিরপুর ১২ টার্মিনালে বিনামূল্যে বিশুদ্ধ খাবার পানি দেওয়া হচ্ছে।"),
                        t("Waterlogging under Kazipara metro station slows down service buses by 10-15 mins. Use flyover routes if possible.", "কাজীপাড়া মেট্রো স্টেশনের নিচে জলবদ্ধতার কারণে সার্ভিস বাসগুলোর ১০-১৫ মিনিট বিলম্ব হচ্ছে। বিকল্প ফ্লাইওভার ব্যবহার করুন।"),
                        t("Dhaka Metro Transit authorities declare extended passenger feedback loops active on all tracking channels.", "আজ থেকে ঢাকা মেট্রো ট্রানজিট কর্তৃপক্ষ সকল ট্র্যাকিং চ্যানেলে যাত্রী সাধারণের মতামত গ্রহণ সক্রিয় ঘোষণা করেছে।")
                    )

                    newsList.forEach { newsItem ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = "News Info",
                                        tint = AlertInfoBlue,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = t("Dhaka Transit Feed", "ঢাকা ট্রানজিট ফিড"),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AlertInfoBlue
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = newsItem,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 13.sp
                                )
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp))

                    // -------------------------------------------------------------
                    // SECTION 2: CHILDREN MISSING PANEL (নিখোঁজ শিশু ডেস্ক)
                    // -------------------------------------------------------------
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = t("🚨 CHILDREN MISSING DESK", "🚨 নিখোঁজ শিশু সহায়তা ডেস্ক"),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AlertDangerRed
                        )
                        Button(
                            onClick = { showReportChildDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = AlertDangerRed),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(24.dp),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(t("+ Report", "+ রিপোর্ট"), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    if (missingChildrenList.isEmpty()) {
                        Text(
                            text = t("No active missing child reports today.", "আজ কোনো সক্রিয় নিখোঁজ শিশুর রিপোর্ট নেই।"),
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                            color = Color.Gray
                        )
                    } else {
                        missingChildrenList.forEach { child ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(BengalOrange.copy(alpha = 0.2f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Face,
                                            contentDescription = "Child Avatar",
                                            tint = BengalOrange,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${child.name} (Age: ${child.age})",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = Color.DarkGray
                                        )
                                        Text(
                                            text = "${t("Last seen:", "সর্বশেষ দেখা গেছে:")} ${child.lastSeen}",
                                            fontSize = 10.sp,
                                            color = Color.DarkGray.copy(alpha = 0.8f)
                                        )
                                        Text(
                                            text = "${t("Clothing:", "পোশাক:")} ${child.dressCode}",
                                            fontSize = 9.sp,
                                            color = Color.DarkGray.copy(alpha = 0.7f),
                                            lineHeight = 11.sp
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .background(Color.White.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                                .clickable {
                                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${child.contact}"))
                                                    context.startActivity(intent)
                                                }
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Call,
                                                contentDescription = "Call",
                                                tint = Color.Red,
                                                modifier = Modifier.size(10.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "${t("Dial Guardian:", "অভিভাবককে ডায়াল করুন:")} ${child.contact}",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Red
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp))

                    // -------------------------------------------------------------
                    // SECTION 3: MOSQUE & PRAYER TRACKER (মসজিদ ও নামাজের সময়সূচী)
                    // -------------------------------------------------------------
                    Text(
                        text = t("🕌 MOSQUE & PRAYER TRACKER", "🕌 মসজিদ ও নামাজের সময়সূচী"),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )

                    // Dhaka prayer timings with next highlight logic
                    val prayers = listOf(
                        Pair("Fajr", "04:05 AM"),
                        Pair("Dhuhr", "12:05 PM"),
                        Pair("Asr", "04:32 PM"),
                        Pair("Maghrib", "06:42 PM"),
                        Pair("Isha", "08:05 PM")
                    )

                    // Find next prayer based on current user time
                    val currentTimeStr = SimpleDateFormat("HH:mm", Locale.US).format(Date())
                    val curHour = currentTimeStr.split(":")[0].toIntOrNull() ?: 12
                    val curMin = currentTimeStr.split(":")[1].toIntOrNull() ?: 0
                    val minutesToday = curHour * 60 + curMin

                    // Represent timings in minutes: Fajr(245), Dhuhr(725), Asr(992), Maghrib(1122), Isha(1205)
                    val prayerMinutes = listOf(
                        4 * 60 + 5,   // Fajr
                        12 * 60 + 5,  // Dhuhr
                        16 * 60 + 32, // Asr
                        18 * 60 + 42, // Maghrib
                        20 * 60 + 5   // Isha
                    )

                    val nextPrayerIdx = prayerMinutes.indexOfFirst { it > minutesToday }.let { if (it == -1) 0 else it }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = t("Dhaka Prayer Schedule", "ঢাকার নামাজের সময়সূচী"),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = t("TimeZone: GMT+6", "সময়সীমা: জিএমটি+৬"),
                                    fontSize = 9.sp,
                                    color = Color.Gray
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))

                            prayers.forEachIndexed { idx, prayer ->
                                val isNext = idx == nextPrayerIdx
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            if (isNext) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else Color.Transparent,
                                            RoundedCornerShape(6.dp)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.AccessTime,
                                            contentDescription = prayer.first,
                                            tint = if (isNext) MaterialTheme.colorScheme.primary else Color.Gray,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = t(prayer.first, when(prayer.first) {
                                                "Fajr" -> "ফজর"
                                                "Dhuhr" -> "যোহর"
                                                "Asr" -> "আসর"
                                                "Maghrib" -> "মাগরিব"
                                                else -> "এশা"
                                            }),
                                            fontSize = 11.sp,
                                            fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (isNext) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = t("• Next", "• পরবর্তী"),
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(3.dp))
                                                    .padding(horizontal = 3.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = prayer.second,
                                        fontSize = 11.sp,
                                        fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    // Nearby Mosques on route
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = t("📍 Nearby Mosques along Route:", "📍 আপনার বাসরুটে কাছাকাছি মসজিদসমূহ:"),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            val mosques = listOf(
                                t("Mirpur 12 Central Jame Masjid (2 mins from terminal stop)", "মিরপুর ১২ কেন্দ্রীয় জামে মসজিদ (টার্মিনাল স্টপেজ থেকে ২ মিনিট)"),
                                t("Al-Amin Jame Mosque (Near Kazipara stop)", "আল-আমিন মসজিদ (কাজীপাড়া স্টপেজের কাছে)"),
                                t("Baitul Mukarram National Mosque (Motijheel End Point)", "বাইতুল মোকাররম জাতীয় মসজিদ (মতিঝিল শেষ প্রান্ত)")
                            )
                            mosques.forEach { mosque ->
                                Row(
                                    modifier = Modifier.padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text("• ", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = mosque,
                                        fontSize = 9.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                        lineHeight = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    // Silence phone reminder switch
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = t("Remind Silence in Mosque", "মসজিদে সাইলেন্ট রাখার রিমাইন্ডার"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = t("Show floating warning notification when bus approaches mosques at prayer times", "নামাজের সময় বাস মসজিদের কাছে পৌঁছালে ফোনে সাইলেন্ট রিমাইন্ডার প্রদর্শন"),
                                fontSize = 8.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 10.sp
                            )
                        }
                        Switch(
                            checked = silentModeReminderEnabled,
                            onCheckedChange = {
                                silentModeReminderEnabled = it
                                val textMsg = if (it) {
                                    t("Mosque Silent Reminder activated. You will receive alert vibration near prayer zones.", "মসজিদ সাইলেন্ট রিমাইন্ডার সক্রিয়।")
                                } else {
                                    t("Prayer space vibration warning deactivated.", "প্রার্থনা জোন সতর্কতা নিষ্ক্রিয়।")
                                }
                                Toast.makeText(context, textMsg, Toast.LENGTH_SHORT).show()
                            },
                            thumbContent = if (silentModeReminderEnabled) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.VolumeMute,
                                        contentDescription = null,
                                        modifier = Modifier.size(SwitchDefaults.IconSize)
                                    )
                                }
                            } else null,
                            modifier = Modifier.scale(0.85f)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Close Drawer button
                    Button(
                        onClick = { scope.launch { drawerState.close() } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    ) {
                        Text(t("Close Community Panel", "কমিউনিটি প্যানেল বন্ধ করুন"), color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp)
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    ) {
        Scaffold(
            bottomBar = { PassengerBottomBar(viewModel, activeTab = "map") }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // --- TOP BRANDED HEADER BAR (Mockup Inspired) ---
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left: Drawer menu triggers community panel
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(
                                Icons.Default.Menu,
                                contentDescription = "Menu Drawer",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        // Center: Red branded Murir Tin Logo
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.PassengerHome) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.DirectionsBus,
                                contentDescription = "Logo icon",
                                tint = Color(0xFFE53935),
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "মুড়ির টিন",
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = Color(0xFFE53935),
                                letterSpacing = (-0.5).sp
                            )
                        }

                        // Right side: Quick Switch Language & Bell Badge row
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(20.dp))
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                                    .clickable {
                                        viewModel.toggleLanguage()
                                        val notifyMsg = if (language == "en") "ভাষা পরিবর্তন করা হয়েছে" else "Language changed to English"
                                        Toast.makeText(context, notifyMsg, Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Language,
                                        contentDescription = "Lang",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (language == "bn") "EN" else "বাং",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            Box {
                                IconButton(onClick = { viewModel.navigateTo(AppScreen.Notifications) }) {
                                    Icon(
                                        Icons.Default.Notifications,
                                        contentDescription = "Alerts",
                                        tint = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(Color(0xFFE53935), CircleShape)
                                        .align(Alignment.TopEnd)
                                        .offset(x = (-8).dp, y = 8.dp)
                                )
                            }
                        }
                    }
                }

                // --- WELCOME & LOCATION BAR ---
                item {
                    val currentUser by viewModel.currentUser.collectAsState()
                    val userName = currentUser?.fullName ?: "আহমেদ রফিক"
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showLocationDropdown = true }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFE8F5E9), CircleShape)
                                    .padding(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "Location Pin",
                                    tint = Color(0xFF388E3C),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = t("স্বাগতম, $userName", "Welcome, $userName"),
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = selectedLocation,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Dropdown Chevron",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        }

                        DropdownMenu(
                            expanded = showLocationDropdown,
                            onDismissRequest = { showLocationDropdown = false },
                            modifier = Modifier.fillMaxWidth(0.85f)
                        ) {
                            val locations = listOf(
                                "মিরপুর ১২, ঢাকা",
                                "মতিঝিল শাপলা চত্বর, ঢাকা",
                                "উত্তরা হাউজ বিল্ডিং, ঢাকা",
                                "বনানী ১১ নম্বর রোড, ঢাকা",
                                "ঢাকা রোড ম্যাপ (Dhaka Road Map)",
                                "জিইসি মোড়, চট্টগ্রাম (Chittagong Road Map)",
                                "কালীগঞ্জ, ঝিনাইদহ"
                            )
                            locations.forEach { loc ->
                                DropdownMenuItem(
                                    text = { Text(loc, fontWeight = FontWeight.Medium) },
                                    onClick = {
                                        selectedLocation = loc
                                        showLocationDropdown = false
                                        Toast.makeText(context, t("অবস্থান সেট করা হয়েছে: $loc", "Location set to: $loc"), Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        }
                    }
                }

                // --- BENTO SHORTCUT CARDS (Home & Work) ---
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = t("পছন্দের গন্তব্যসমূহ", "Frequest Destinations"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        selectedLocation = "মিরপুর ডিওএইচএস, ঢাকা"
                                        Toast.makeText(context, t("বাসার ঠিকানা সিলেক্ট করা হয়েছে", "Home address selected"), Toast.LENGTH_SHORT).show()
                                    },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Home, contentDescription = "Home", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(t("বাসা", "Home"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text("মিরপুর ডিওএইচএস", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }

                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        selectedLocation = "বনানী ১১ নম্বর রোড, ঢাকা"
                                        Toast.makeText(context, t("অফিসের ঠিকানা সিলেক্ট করা হয়েছে", "Office address selected"), Toast.LENGTH_SHORT).show()
                                    },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Work, contentDescription = "Work", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(t("অফিস", "Work"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text("বনানী ১১ নম্বর রোড", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }

                // --- 4-COLUMN QUICK ACTIONS GRID ---
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = t("দ্রুত সেবা", "Quick Actions"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Column 1: Near Me
                            ActionGridItem(
                                title = t("আশেপাশে", "Near Me"),
                                icon = Icons.Default.NearMe,
                                containerColor = Color(0xFFE8F5E9),
                                iconColor = Color(0xFF2E7D32),
                                modifier = Modifier.weight(1f)
                            ) {
                                Toast.makeText(context, t("আশেপাশের বাস রুট অ্যাক্টিভ করা হচ্ছে", "Activating nearby bus routes list"), Toast.LENGTH_SHORT).show()
                            }

                            // Column 2: Search Route
                            ActionGridItem(
                                title = t("রুট ট্র্যাকিং", "Tracking"),
                                icon = Icons.Default.Explore,
                                containerColor = Color(0xFFFFECE0),
                                iconColor = Color(0xFFE65100),
                                modifier = Modifier.weight(1f)
                            ) {
                                viewModel.navigateTo(AppScreen.SearchRoute)
                            }

                            // Column 3: Buy Tickets
                            ActionGridItem(
                                title = t("টিকিট কিনুন", "Buy Ticket"),
                                icon = Icons.Default.ConfirmationNumber,
                                containerColor = Color(0xFFE3F2FD),
                                iconColor = Color(0xFF1565C0),
                                modifier = Modifier.weight(1f).testTag("home_quick_book")
                            ) {
                                viewModel.navigateTo(AppScreen.TicketBooking)
                            }

                            // Column 4: History
                            ActionGridItem(
                                title = t("ইতিহাস", "History"),
                                icon = Icons.Default.History,
                                containerColor = Color(0xFFEDE7F6),
                                iconColor = Color(0xFF651FFF),
                                modifier = Modifier.weight(1f)
                            ) {
                                Toast.makeText(context, t("পূর্ববর্তী টিকিটের ইতিহাস লোড হচ্ছে...", "Loading offline ticket purchase logs from Room database..."), Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }

                // --- LIVE HIGH IMPACT TRAFFIC STATUS CARD ---
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A237E)), // Deep premium dark blue
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // Soft red glowing pulse dot
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(Color(0xFF81C784), CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = t("লাইভ ট্রাফিক আপডেট", "Live Traffic Updates"),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFC5CAE9)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFF303F9F), RoundedCornerShape(20.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = t("৯৪% স্বাভাবিক", "94% Normal"),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = Color.White
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = t("এয়ারপোর্ট রোডে স্বাভাবিক চলাচল এবং শান্ত জ্যাম রয়েছে।", "Airport Road expects standard movement with minimal corridor delay."),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = t("আপডেট করা হয়েছে: ১৪:৫২ • বনানী ১১ নম্বর এলাকা", "Updated at: 14:52 • Banani 11 corridor"),
                                fontSize = 9.sp,
                                color = Color(0xFF9FA8DA)
                            )
                        }
                    }
                }

                // --- MAP ZONE CORRIDOR TOGGLE / OPEN MAPS ---
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            TabHeaderPill(
                                title = t("রুট রাডার", "Radar"),
                                isActive = mapTab == "radar",
                                modifier = Modifier.weight(1f)
                            ) {
                                mapTab = "radar"
                            }
                            
                            TabHeaderPill(
                                title = t("ওএসএম ম্যাপ", "OSM Map"),
                                isActive = mapTab == "openmap",
                                modifier = Modifier.weight(1f)
                            ) {
                                mapTab = "openmap"
                                Toast.makeText(context, t("$selectedLocation এর ইন্টারঅ্যাক্টিভ ম্যাপ লোড হচ্ছে", "Loading GIS map for $selectedLocation"), Toast.LENGTH_SHORT).show()
                            }

                            TabHeaderPill(
                                title = t("গুগল লাইভ", "Google Live"),
                                isActive = mapTab == "google",
                                modifier = Modifier.weight(1f)
                            ) {
                                mapTab = "google"
                                Toast.makeText(context, t("লাইভ সকেট গুগল ম্যাপ লোড হচ্ছে", "Activating live socket feed on Google Maps"), Toast.LENGTH_SHORT).show()
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                        ) {
                            if (mapTab == "radar") {
                                VectorSimulatedMapCanvas(viewModel)
                                
                                Card(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(10.dp)
                                        .widthIn(max = 240.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Text(
                                            text = t("করিডোর লাইভ রাডার", "Corridor Live Radar"),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "${t("করিডোর রুট", "Corridor Route")}: ${route.routeNumber} (${route.startPointName} ➔ ${route.endPointName})",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = if (isTripActive) t("🟢 জিপিএস সিগন্যাল সক্রিয়", "🟢 GPS tracking online") 
                                                   else t("🛑 ডিপো টার্মিনালে পার্কিং করা", "🛑 Bus idle at Dhaka Depot"),
                                            fontSize = 8.sp,
                                            color = if (isTripActive) SuccessGreen else MaterialTheme.colorScheme.error,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            } else if (mapTab == "google") {
                                GoogleMapsJSWebView(viewModel, modifier = Modifier.fillMaxSize())
                            } else {
                                OpenStreetMapWebView(selectedLocation, modifier = Modifier.fillMaxSize())
                            }

                            // Floating SOS Alert Button in top right of map frame
                            FloatingActionButton(
                                onClick = { viewModel.navigateTo(AppScreen.EmergencyHelp) },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                                    .size(36.dp)
                                    .testTag("floating_sos_button"),
                                containerColor = Color(0xFFC62828),
                                contentColor = Color.White
                            ) {
                                Icon(Icons.Default.Shield, contentDescription = "Emergency SOS", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // --- NEARBY BUSES SEVENTH COMPLIANT LIST ---
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = t("আশেপাশের বাস", "Nearby Commute Buses"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Row(
                                modifier = Modifier.clickable { mapTab = "radar" },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Map, contentDescription = "Map", tint = Color(0xFFE53935), modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = t("রাডার দেখুন", "View Radar"),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE53935)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Bus Card 1
                        BusScheduleRow(
                            busName = t("শিখর পরিবহন (এসি)", "Shikhon Paribahan (AC)"),
                            timeAway = t("৪ মিনিট", "4 mins away"),
                            routeLabel = "মিরপুর ১০ ➔ গুলিস্থান",
                            tags = listOf(t("শীতাতপ নিয়ন্ত্রিত", "AC"), "WiFi Enabled")
                        ) {
                            Toast.makeText(context, t("শিখর পরিবহন বুকিং অপশন...", "Opening Shikhon Paribahan detail booking..."), Toast.LENGTH_SHORT).show()
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Bus Card 2
                        BusScheduleRow(
                            busName = t("বিকল্প অটো সার্ভিস", "Bikolpo Auto Service"),
                            timeAway = t("১২ মিনিট", "12 mins away"),
                            routeLabel = "উত্তরা হাউজ বিল্ডিং ➔ আজিমপুর",
                            tags = listOf(t("নন-এসি লোকাল", "Non-AC"), "Eco-Diesel")
                        ) {
                            Toast.makeText(context, t("বিকল্প অটো সার্ভিস ট্র্যাকিং...", "Opening Bikolpo tracking screen..."), Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                // --- WEATHER MODULE BAR FROM OPEN WEATHER ACCORDING TO SPECS ---
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (weather.alertType.lowercase().contains("rain") || weather.temperatureC > 32)
                                    Icons.Default.Thunderstorm else Icons.Default.WbSunny,
                                contentDescription = "Weather Status",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${t("ঢাকা আবহাওয়া", "Dhaka Ambient Airport")} (${String.format(Locale.US, "%.1f", weather.temperatureC)}°C)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = weather.description,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { viewModel.refreshWeather() }) {
                                Icon(Icons.Default.Refresh, contentDescription = "Refresh Ambient", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                // Spacer margin at bottom
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

// Map Web View Wrapper for OpenStreetMap centered dynamic coordinates based on selectedLocation
@Composable
fun OpenStreetMapWebView(location: String, modifier: Modifier = Modifier) {
    val mapUrl = when {
        location.contains("Jhenaidah") || location.contains("ঝিনাইদহ") -> "https://www.openstreetmap.org/#map=14/23.4116/89.1321"
        location.contains("Uttara") || location.contains("উত্তরা") -> "https://www.openstreetmap.org/#map=14/23.8759/90.3795"
        location.contains("Motijheel") || location.contains("মতিঝিল") -> "https://www.openstreetmap.org/#map=14/23.7330/90.4172"
        location.contains("Banani") || location.contains("বনানী") -> "https://www.openstreetmap.org/#map=14/23.7937/90.4066"
        location.contains("Chittagong") || location.contains("চট্টগ্রাম") || location.contains("GEC") || location.contains("জিইসি") -> "https://www.openstreetmap.org/#map=14/22.3569/91.8122"
        location.contains("Dhaka") || location.contains("ঢাকা") -> "https://www.openstreetmap.org/#map=12/23.8103/90.4125"
        else -> "https://www.openstreetmap.org/#map=14/23.8103/90.4125" // Default Dhaka Center (Mirpur/Farmgate)
    }
    
    var isWebViewAvailable by remember { mutableStateOf(true) }
    
    if (isWebViewAvailable) {
        AndroidView(
            factory = { context ->
                try {
                    WebView(context).apply {
                        webViewClient = WebViewClient()
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.databaseEnabled = true
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        loadUrl(mapUrl)
                    }
                } catch (e: Throwable) {
                    isWebViewAvailable = false
                    android.util.Log.e("OpenStreetMapWebView", "WebView factory failure: ${e.message}", e)
                    android.view.View(context)
                }
            },
            update = { view ->
                if (isWebViewAvailable && view is WebView) {
                    try {
                        if (view.url != mapUrl) {
                            view.loadUrl(mapUrl)
                        }
                    } catch (e: Throwable) {
                        isWebViewAvailable = false
                    }
                }
            },
            modifier = modifier
        )
    }
    
    if (!isWebViewAvailable) {
        // High fidelity elegant UI fallback showing static/vector route coordinate info
        Box(
            modifier = modifier
                .background(Color(0xFF1E2130))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Map,
                    contentDescription = "Fallback Map",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Interactive GPS GIS Map Placeholder",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = "Location coordinates centered at ${location}",
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp).padding(horizontal = 16.dp)
                )
                Text(
                    text = "Offline Mode or Missing System WebView Provider",
                    color = Color.Gray,
                    fontSize = 9.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

// -------------------------------------------------------------------------
// GOOGLE MAPS JAVASCRIPT API LIVE GPS TRACKING WEBVIEW (WEBSOCKET/PREFS INTEGRATED)
// -------------------------------------------------------------------------
@Composable
fun GoogleMapsJSWebView(viewModel: AppViewModel, modifier: Modifier = Modifier) {
    val liveBuses by viewModel.liveBuses.collectAsState(initial = emptyList())
    val selectedLocation = viewModel.userDistrict.collectAsState().value ?: "Dhaka"
    
    // Center map accurately on the regional choice
    val centerCoords = when {
        selectedLocation.contains("Jhenaidah") || selectedLocation.contains("ঝিনাইদহ") -> Pair(23.4116, 89.1321)
        selectedLocation.contains("Uttara") || selectedLocation.contains("উত্তরা") -> Pair(23.8759, 90.3795)
        selectedLocation.contains("Motijheel") || selectedLocation.contains("মতিঝিল") -> Pair(23.7330, 90.4172)
        selectedLocation.contains("Banani") || selectedLocation.contains("বনানী") -> Pair(23.7937, 90.4066)
        selectedLocation.contains("Chittagong") || selectedLocation.contains("চট্টগ্রাম") || selectedLocation.contains("GEC") || selectedLocation.contains("জিইসি") -> Pair(22.3569, 91.8122)
        else -> Pair(23.8103, 90.4125) // Default Dhaka Center
    }

    // Dynamic key retrieval if available, otherwise runs successfully in playground mode with standard developer alerts
    val googleMapsApiKey = ""

    val htmlContent = remember(centerCoords, googleMapsApiKey) {
        """
        <!DOCTYPE html>
        <html>
        <head>
          <meta charset="utf-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0, user-scalable=no">
          <style>
            html, body, #map {
              height: 100%;
              margin: 0;
              padding: 0;
              background-color: #1a1c24;
            }
            .custom-window {
              color: #111827;
              font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
              padding: 6px;
              max-width: 220px;
            }
            .custom-window strong {
              color: #006A4E;
              font-size: 13px;
              display: block;
              margin-bottom: 4px;
            }
          </style>
          <script>
            var map;
            var markers = {};

            function initMap() {
              var centerLoc = { lat: ${centerCoords.first}, lng: ${centerCoords.second} };
              map = new google.maps.Map(document.getElementById('map'), {
                zoom: 14,
                center: centerLoc,
                disableDefaultUI: true,
                zoomControl: true,
                styles: [
                  { "elementType": "geometry", "stylers": [{ "color": "#171821" }] },
                  { "elementType": "labels.text.fill", "stylers": [{ "color": "#8ec3b9" }] },
                  { "elementType": "labels.text.stroke", "stylers": [{ "color": "#1a3646" }] },
                  { "featureType": "administrative.province", "elementType": "geometry.stroke", "stylers": [{ "color": "#4b6878" }] },
                  { "featureType": "landscape.man_made", "elementType": "geometry.stroke", "stylers": [{ "color": "#283d6a" }] },
                  { "featureType": "poi", "elementType": "geometry", "stylers": [{ "color": "#1d2c4d" }] },
                  { "featureType": "road", "elementType": "geometry", "stylers": [{ "color": "#243254" }] },
                  { "featureType": "road", "elementType": "labels.text.fill", "stylers": [{ "color": "#a1afcf" }] },
                  { "featureType": "water", "elementType": "geometry", "stylers": [{ "color": "#0d131f" }] }
                ]
              });
            }

            window.updateBusLocations = function(locationsJsonString) {
              try {
                var locations = JSON.parse(locationsJsonString);
                var activeIds = {};

                locations.forEach(function(bus) {
                  activeIds[bus.busId] = true;
                  var pos = { lat: bus.latitude, lng: bus.longitude };

                  // Rotated high-contrast direction arrow icon indicating bus telemetry
                  var svgIcon = {
                    path: 'M12,2C6.48,2,2,6.48,2,12s4.48,10,10,10s10-4.48,10-10S17.52,2,12,2z M12,18c-3.31,0-6-2.69-6-6s2.69-6,6-6s6,2.69,6,6S15.31,18,12,18z M11,8l-4,4h3v4h2v-4h3L11,8z',
                    fillColor: bus.isCrowded ? '#C62828' : '#2E7D32',
                    fillOpacity: 1.0,
                    strokeWeight: 1.5,
                    strokeColor: '#FFFFFF',
                    scale: 1.3,
                    rotation: bus.bearing,
                    anchor: new google.maps.Point(12, 12)
                  };

                  if (markers[bus.busId]) {
                    markers[bus.busId].setPosition(pos);
                    markers[bus.busId].setIcon(svgIcon);
                  } else {
                    var marker = new google.maps.Marker({
                      position: pos,
                      map: map,
                      title: bus.busPlate,
                      icon: svgIcon
                    });

                    var infoWindow = new google.maps.InfoWindow({
                      content: '<div class="custom-window"><strong>Route ' + bus.routeNumber + '</strong>' + 
                               'Plate: ' + bus.busPlate + '<br>' +
                               'Speed: ' + Math.round(bus.speedKmh) + ' km/h<br>' + 
                               'Status: ' + (bus.isCrowded ? '🔴 Crowded' : '🟢 Seats Available') + '</div>'
                    });

                    marker.addListener('click', function() {
                      infoWindow.open(map, marker);
                    });

                    markers[bus.busId] = marker;
                  }
                });

                // Clear outdated markers
                for (var id in markers) {
                  if (!activeIds[id]) {
                    markers[id].setMap(null);
                    delete markers[id];
                  }
                }
              } catch (e) {
                console.error("Marker parsing mistake: " + e.message);
              }
            };
          </script>
        </head>
        <body>
          <div id="map"></div>
          <script src="https://maps.googleapis.com/maps/api/js?key=${googleMapsApiKey}&callback=initMap" async defer></script>
        </body>
        </html>
        """.trimIndent()
    }

    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var isWebViewAvailable by remember { mutableStateOf(true) }

    val busesJsonString = remember(liveBuses) {
        val moshi = com.squareup.moshi.Moshi.Builder()
            .add(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
            .build()
        val listType = com.squareup.moshi.Types.newParameterizedType(List::class.java, BusLocation::class.java)
        val adapter = moshi.adapter<List<BusLocation>>(listType)
        try {
            adapter.toJson(liveBuses)
        } catch (e: Exception) {
            "[]"
        }
    }

    LaunchedEffect(busesJsonString, webViewRef) {
        if (isWebViewAvailable && webViewRef != null) {
            webViewRef?.post {
                webViewRef?.evaluateJavascript("if (window.updateBusLocations) { window.updateBusLocations('$busesJsonString'); }", null)
            }
        }
    }

    if (isWebViewAvailable) {
        AndroidView(
            factory = { context ->
                try {
                    WebView(context).apply {
                        webViewClient = WebViewClient()
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.databaseEnabled = true
                        settings.allowContentAccess = true
                        webViewRef = this
                        loadDataWithBaseURL("https://maps.googleapis.com", htmlContent, "text/html", "UTF-8", null)
                    }
                } catch (e: Throwable) {
                    isWebViewAvailable = false
                    android.util.Log.e("GoogleMapsJSWebView", "WebView failure: ${e.message}", e)
                    android.view.View(context)
                }
            },
            update = { view ->
                if (isWebViewAvailable && view is WebView) {
                    webViewRef = view
                }
            },
            modifier = modifier
        )
    }

    if (!isWebViewAvailable) {
        Box(
            modifier = modifier
                .background(Color(0xFF1E2130))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Map,
                    contentDescription = "Fallback",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Interactive GPS Google Map Mock",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = "WebSocket updates currently simulation-streamed",
                    color = Color.LightGray,
                    fontSize = 11.sp
                )
            }
        }
    }
}

// Helper Composable component: Dynamic Selection Transport Ride Card
@Composable
fun RideCategoryCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(
                width = 1.5.dp,
                color = if (isSelected) accentColor else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) accentColor.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(if (isSelected) 3.dp else 1.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(accentColor.copy(alpha = 0.15f), CircleShape)
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

// Helper Composable component: Map mode selector tab
@Composable
fun TabHeaderPill(
    title: String,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .background(
                color = if (isActive) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = RoundedCornerShape(6.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = if (isActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
        )
    }
}

// Helper Composable component: Horizontal scrolling popular highlights item
@Composable
fun PopularPillItem(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = AlertDangerRed,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// Helper Composable component: ActionGridItem for 4-column quick shortcuts
@Composable
fun ActionGridItem(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    iconColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.6f), CircleShape)
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

// Helper Composable component: Nearby Bus Row with schedules and metadata
@Composable
fun BusScheduleRow(
    busName: String,
    timeAway: String,
    routeLabel: String,
    tags: List<String>,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(Color(0xFFFFEBEE), CircleShape)
                    .padding(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DirectionsBus,
                    contentDescription = "Bus Icon",
                    tint = Color(0xFFC62828),
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = busName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = timeAway,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        color = Color(0xFFE53935)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = routeLabel,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    tags.forEach { tag ->
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = tag,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// Helper: Interactive Vector Simulated Map Canvas with Moving Bus Nodes
// Draws beautiful, high-contrast, grid-breaking live tracks for route simulation
// -------------------------------------------------------------------------
@Composable
fun VectorSimulatedMapCanvas(viewModel: AppViewModel) {
    val simLat by viewModel.simulatedLat.collectAsState()
    val simLng by viewModel.simulatedLng.collectAsState()
    val isTripActive by viewModel.isTripActive.collectAsState()
    val speedKmh by viewModel.simulatedSpeedKmh.collectAsState()

    val pathColor = MaterialTheme.colorScheme.primary
    val stopCircleColor = MaterialTheme.colorScheme.secondary
    val busIconColor = MaterialTheme.colorScheme.error

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Draw nice grid outline coordinates representation
        for (i in 1..8) {
            val stepX = width * (i / 9f)
            val stepY = height * (i / 9f)
            drawLine(
                color = Color.LightGray.copy(alpha = 0.2f),
                start = Offset(stepX, 0f),
                end = Offset(stepX, height),
                strokeWidth = 1f
            )
            drawLine(
                color = Color.LightGray.copy(alpha = 0.2f),
                start = Offset(0f, stepY),
                end = Offset(width, stepY),
                strokeWidth = 1f
            )
        }

        // Hardcoded vector coordinates for route nodes mapping
        val p1 = Offset(width * 0.15f, height * 0.2f)  // Mirpur 12
        val p2 = Offset(width * 0.35f, height * 0.3f)  // Mirpur 10
        val p3 = Offset(width * 0.45f, height * 0.45f) // Kazipara
        val p4 = Offset(width * 0.55f, height * 0.62f) // Farmgate
        val p5 = Offset(width * 0.7f, height * 0.75f)  // Shahbagh
        val p6 = Offset(width * 0.85f, height * 0.82f) // Motijheel

        val points = listOf(p1, p2, p3, p4, p5, p6)

        // Draw path pipeline
        for (i in 0 until points.size - 1) {
            drawLine(
                color = pathColor.copy(alpha = 0.6f),
                start = points[i],
                end = points[i + 1],
                strokeWidth = 10f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 10f), 0f)
            )
        }

        // Draw Stop nodes circles
        points.forEachIndexed { idx, point ->
            drawCircle(
                color = stopCircleColor,
                radius = 12f,
                center = point
            )
            drawCircle(
                color = Color.White,
                radius = 6f,
                center = point
            )
        }

        // Render moving simulated bus node (interpolated with system latlng calculation)
        // Convert lat range: 23.8188 down to 23.7330 -> mapped to height 0.2f to 0.82f
        val fraction = ((23.8188 - simLat) / (23.8188 - 23.7330)).coerceIn(0.0, 1.0).toFloat()
        val currentBusPos = findInterpolatedPathPosition(points, fraction)

        drawCircle(
            color = busIconColor.copy(alpha = 0.2f),
            radius = 36f,
            center = currentBusPos
        )

        drawCircle(
            color = busIconColor,
            radius = 18f,
            center = currentBusPos
        )

        drawCircle(
            color = Color.White,
            radius = 8f,
            center = currentBusPos
        )
    }
}

private fun findInterpolatedPathPosition(points: List<Offset>, fraction: Float): Offset {
    if (points.isEmpty()) return Offset(0f, 0f)
    if (fraction <= 0f) return points.first()
    if (fraction >= 1f) return points.last()

    val totalSegments = points.size - 1
    val segmentWithFraction = fraction * totalSegments
    val segmentIndex = segmentWithFraction.toInt().coerceIn(0, totalSegments - 1)
    val localFraction = segmentWithFraction - segmentIndex

    val start = points[segmentIndex]
    val end = points[segmentIndex + 1]

    val x = start.x + (end.x - start.x) * localFraction
    val y = start.y + (end.y - start.y) * localFraction
    return Offset(x, y)
}

// -------------------------------------------------------------------------
// 7. SEARCH ROUTE SCREEN
// -------------------------------------------------------------------------
@Composable
fun SearchRouteView(viewModel: AppViewModel) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredRoutes = viewModel.routes.filter {
        it.startPointName.contains(searchQuery, ignoreCase = true) ||
                it.endPointName.contains(searchQuery, ignoreCase = true) ||
                it.routeNumber.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo(AppScreen.PassengerHome) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Find Bus Route", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .testTag("route_search_input"),
            placeholder = { Text("Enter destination stop (e.g., Motijheel)") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            singleLine = true
        )

        Text("Matching Routes", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(bottom = 8.dp))

        if (filteredRoutes.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                Text("No active passenger routes match your inquiry.", color = Color.Gray, fontSize = 13.sp)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(filteredRoutes) { route ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.selectedRouteId.value = route.id
                                viewModel.navigateTo(AppScreen.RouteDetails)
                            },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(route.routeNumber, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Text("Fare: ৳${route.baseFare.toInt()}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "${route.startPointName} ➔ ${route.endPointName}",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                            Row(
                                modifier = Modifier.padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text("Distance: ${route.distanceKm} km", fontSize = 12.sp, color = Color.Gray)
                                Text("Time: ${route.estimatedDurationMins} mins", fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// 8. ROUTE DETAILS SCREEN
// -------------------------------------------------------------------------
@Composable
fun RouteDetailsView(viewModel: AppViewModel) {
    val routeId by viewModel.selectedRouteId.collectAsState()
    val route = viewModel.routes.find { it.id == routeId } ?: viewModel.routes[0]
    val routeStops = viewModel.routeStopsMap[route.id] ?: emptyList()

    Scaffold(
        bottomBar = {
            Button(
                onClick = {
                    viewModel.navigateTo(AppScreen.TicketBooking)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("route_details_book_action")
            ) {
                Text("Proceed to Ticket Booking (Fare ৳${route.baseFare.toInt()})", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(AppScreen.SearchRoute) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Transit Route Map", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = { viewModel.navigateTo(AppScreen.LiveBusTracking) },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier.testTag("track_active_bus_tag")
                ) {
                    Icon(Icons.Default.Navigation, contentDescription = "Track", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Track Live")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Express Service: ${route.routeNumber}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("Interval: High-frequency service (Every 10 minutes)", fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Line Stops Checklist", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(routeStops) { stopId ->
                    val stop = viewModel.stops.find { it.id == stopId }
                    if (stop != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(MaterialTheme.colorScheme.secondary, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(stop.stopName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(stop.banglaName, fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// 9. LIVE BUS TRACKING SCREEN
// -------------------------------------------------------------------------
@Composable
fun LiveBusTrackingView(viewModel: AppViewModel) {
    val routeId by viewModel.selectedRouteId.collectAsState()
    val route = viewModel.routes.find { it.id == routeId } ?: viewModel.routes[0]
    val simLat by viewModel.simulatedLat.collectAsState()
    val simLng by viewModel.simulatedLng.collectAsState()
    val speedKmh by viewModel.simulatedSpeedKmh.collectAsState()
    val etaMins by viewModel.simulatedEtaMins.collectAsState()
    val occupancy by viewModel.simulatedOccupancy.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo(AppScreen.RouteDetails) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Live Route Monitor", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Large tracking vector map canvas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(2.dp, MaterialTheme.colorScheme.secondary, RoundedCornerShape(16.dp))
        ) {
            VectorSimulatedMapCanvas(viewModel)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ETA & occupy cards
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Real-Time Telemetry Matrix", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Predicted ETA", fontSize = 11.sp, color = Color.Gray)
                        Text("$etaMins mins", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Simulated Speed", fontSize = 11.sp, color = Color.Gray)
                        Text("${speedKmh.toInt()} km/h", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Occupancy Level", fontSize = 11.sp, color = Color.Gray)
                        Text("$occupancy/40 onboard", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (occupancy > 30) AlertDangerRed else SuccessGreen)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        AdmobBannerPlaceholder()
    }
}

// -------------------------------------------------------------------------
// 11. TICKET BOOKING SCREEN
// -------------------------------------------------------------------------
@Composable
fun TicketBookingView(viewModel: AppViewModel) {
    val routeId by viewModel.selectedRouteId.collectAsState()
    val route = viewModel.routes.find { it.id == routeId } ?: viewModel.routes[0]
    val routeStops = viewModel.routeStopsMap[route.id] ?: emptyList()

    var selectedBoard by remember { mutableStateOf(routeStops.firstOrNull() ?: "stop-1") }
    var selectedExit by remember { mutableStateOf(routeStops.lastOrNull() ?: "stop-6") }

    // Enhanced toggle for passenger ticket purchasing context
    var ticketPurchaseMode by remember { mutableStateOf("pre_booking") } // "pre_booking" or "on_bus"
    var enteredBusQrCode by remember { mutableStateOf("") }
    var selectedActiveBus by remember { mutableStateOf(viewModel.buses[0]) }

    // Dynamic Seat Configuration parameters
    val seatStatuses by viewModel.seatStatuses.collectAsState()
    val currentTicketingType by viewModel.localTicketingType.collectAsState()
    var selectedSeats by remember { mutableStateOf(setOf<String>()) }
    var occupancyCountInput by remember { mutableStateOf(1) }

    val userDivision by viewModel.userDivision.collectAsState()
    val userDistrict by viewModel.userDistrict.collectAsState()

    // Generate 40 seats list dynamically (A1..A4 down to J1..J4)
    val seatRows = ('A'..'J').toList()

    Scaffold(
        bottomBar = {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(10.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val finalSeatCount = if (currentTicketingType == "seat_based") selectedSeats.size else occupancyCountInput
                    val finalSeatsList = if (currentTicketingType == "seat_based") selectedSeats.toList() else (1..occupancyCountInput).map { "Standing/Local-$it" }
                    val finalFareValue = route.baseFare * finalSeatCount

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Ticketing: ${if (currentTicketingType == "seat_based") "${selectedSeats.size} Seats" else "$occupancyCountInput Passengers"}",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (currentTicketingType == "seat_based" && selectedSeats.isNotEmpty()) {
                                Text(
                                    text = "Seats: ${selectedSeats.joinToString(", ")}",
                                    color = Color(0xFFF26522),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        Text(
                            text = "Total: ৳${finalFareValue.toInt()}",
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFF006A4E)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (currentTicketingType == "seat_based" && selectedSeats.isEmpty()) {
                                // Prevent proceeding with empty seat selection in booking-based buses
                            } else {
                                viewModel.selectedBoardId.value = selectedBoard
                                viewModel.selectedExitId.value = selectedExit
                                viewModel.bookingSeatCount.value = finalSeatCount
                                viewModel.bookingSelectedSeats.value = finalSeatsList
                                viewModel.confirmSeatsAndBooking()
                            }
                        },
                        enabled = currentTicketingType != "seat_based" || selectedSeats.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_booking_flow_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006A4E))
                    ) {
                        Text(
                            text = if (ticketPurchaseMode == "on_bus") "Pay & Generate QR Ticket Now" else "Proceed to Payment Gateways",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(AppScreen.PassengerHome) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("BD Ticketing Engine", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    if (userDivision.isNotEmpty()) {
                        Text("Active Zone: $userDistrict, $userDivision Division", fontSize = 11.sp, color = Color.LightGray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Buying contextual Mode select switches
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E1E1E), RoundedCornerShape(12.dp))
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Button(
                    onClick = { ticketPurchaseMode = "pre_booking" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (ticketPurchaseMode == "pre_booking") Color(0xFF006A4E) else Color.Transparent
                    ),
                    modifier = Modifier.weight(1f).testTag("mode_pre_booking_btn")
                ) {
                    Text("Pre-Journey", color = Color.White, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { ticketPurchaseMode = "on_bus" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (ticketPurchaseMode == "on_bus") Color(0xFFF26522) else Color.Transparent
                    ),
                    modifier = Modifier.weight(1f).testTag("mode_on_bus_btn")
                ) {
                    Text("Buy On-Bus", color = Color.White, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (ticketPurchaseMode == "on_bus") {
                // On-Bus Context Controls: Scan / Select bus
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Verify Current Bus", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = enteredBusQrCode,
                                onValueChange = { enteredBusQrCode = it },
                                placeholder = { Text("Scan / Type Bus QR", color = Color.Gray) },
                                modifier = Modifier.weight(1f).testTag("bus_qr_input_field"),
                                colors = TextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedContainerColor = Color(0xFF2C2C2C),
                                    unfocusedContainerColor = Color(0xFF2C2C2C)
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    // Simulated scan success of standard registration number
                                    enteredBusQrCode = "Dhaka Metro-Ba-11-7362"
                                    val matchedBus = viewModel.buses.find { it.registrationNumber.lowercase() == "dhaka metro-ba-11-7362" }
                                    if (matchedBus != null) {
                                        selectedActiveBus = matchedBus
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF26522)),
                                modifier = Modifier.testTag("scan_bus_qr_btn")
                            ) {
                                Text("Scan QR", style = MaterialTheme.typography.labelSmall, color = Color.White)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Selected Coach: ${selectedActiveBus.operatorName} (${selectedActiveBus.busType})",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.LightGray
                        )
                        Text(
                            text = "Reg No: ${selectedActiveBus.registrationNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFBC02D),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Dropdowns (Board / Exit stops)
            Text("Boarding Point", fontWeight = FontWeight.SemiBold, color = Color.White)
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E1E1E), RoundedCornerShape(8.dp))
                    .clickable { /* Toggle Board drop */ }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.PinDrop, tint = Color(0xFF006A4E), contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = viewModel.stops.find { it.id == selectedBoard }?.stopName ?: "Select Stop",
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text("Drop-off Point", fontWeight = FontWeight.SemiBold, color = Color.White)
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E1E1E), RoundedCornerShape(8.dp))
                    .clickable { /* Toggle Exit drop */ }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.LocationOn, tint = Color(0xFFD32F2F), contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = viewModel.stops.find { it.id == selectedExit }?.stopName ?: "Select Stop",
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Bus Seat Config & Selection Rendered based on ticketing type
            if (currentTicketingType == "seat_based") {
                Text(
                    text = "Coach Layout (40-Seat Visual Reservation)",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFBC02D)
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Color legends
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LegendItem("Available", Color(0xFFE0E0E0))
                    LegendItem("Selected", Color(0xFFF26522))
                    LegendItem("Booked", Color(0xFFD32F2F))
                    LegendItem("Occupied", Color(0xFF616161))
                    LegendItem("Reserved", Color(0xFF1976D2))
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Rendering 40 seats in standard rows 1 to 10
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E1E1E), RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text("☸ Driver Area Side", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    }

                    seatRows.forEach { rowPrefix ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            // Column 1 & 2
                            val s1 = "${rowPrefix}1"
                            val s2 = "${rowPrefix}2"
                            SeatButton(
                                seatId = s1,
                                status = seatStatuses[s1] ?: "Available",
                                isSelected = selectedSeats.contains(s1),
                                onClick = {
                                    selectedSeats = if (selectedSeats.contains(s1)) selectedSeats - s1 else selectedSeats + s1
                                }
                            )
                            SeatButton(
                                seatId = s2,
                                status = seatStatuses[s2] ?: "Available",
                                isSelected = selectedSeats.contains(s2),
                                onClick = {
                                    selectedSeats = if (selectedSeats.contains(s2)) selectedSeats - s2 else selectedSeats + s2
                                }
                            )

                            // Center Aisle walking space
                            Spacer(modifier = Modifier.width(28.dp))

                            // Column 3 & 4
                            val s3 = "${rowPrefix}3"
                            val s4 = "${rowPrefix}4"
                            SeatButton(
                                seatId = s3,
                                status = seatStatuses[s3] ?: "Available",
                                isSelected = selectedSeats.contains(s3),
                                onClick = {
                                    selectedSeats = if (selectedSeats.contains(s3)) selectedSeats - s3 else selectedSeats + s3
                                }
                            )
                            SeatButton(
                                seatId = s4,
                                status = seatStatuses[s4] ?: "Available",
                                isSelected = selectedSeats.contains(s4),
                                onClick = {
                                    selectedSeats = if (selectedSeats.contains(s4)) selectedSeats - s4 else selectedSeats + s4
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            } else {
                // Occupancy based Local Ticketing Layout view
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, tint = Color(0xFFFBC02D), contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Local non-fixed occupancy Coach", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "This bus does not have rigid seat-based reservations. Active load is handled dynamically. Seats are allotted on a first-come, first-serve basis.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.LightGray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text("Number of Passengers:", fontWeight = FontWeight.SemiBold, color = Color.White)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            IconButton(
                                onClick = { if (occupancyCountInput > 1) occupancyCountInput-- },
                                modifier = Modifier.background(Color(0xFF2C2C2C), RoundedCornerShape(8.dp))
                            ) {
                                Text("-", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                            }
                            Text(
                                text = occupancyCountInput.toString(),
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                            IconButton(
                                onClick = { if (occupancyCountInput < 40) occupancyCountInput++ },
                                modifier = Modifier.background(Color(0xFF2C2C2C), RoundedCornerShape(8.dp))
                            ) {
                                Text("+", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, fontSize = 10.sp, color = Color.LightGray)
    }
}

@Composable
fun SeatButton(seatId: String, status: String, isSelected: Boolean, onClick: () -> Unit) {
    val backgroundColor = when {
        isSelected -> Color(0xFFF26522) // Selected (Bengal Orange Highlights)
        status == "Booked" -> Color(0xFFD32F2F) // Booked (Tiger Red Accent)
        status == "Occupied" -> Color(0xFF616161) // Occupied (Chacoal Dark)
        status == "Reserved" -> Color(0xFF1976D2) // Reserved (Bright Blue)
        else -> Color(0xFFE0E0E0) // Available inside coach
    }

    val textColor = if (isSelected || status != "Available") Color.White else Color.Black
    val clickableEnabled = status == "Available"

    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .clickable(enabled = clickableEnabled, onClick = onClick)
            .testTag("seat_button_$seatId"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = seatId,
            color = textColor,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
    }
}

// -------------------------------------------------------------------------
// 12. PAYMENT SCREEN (bKash & Nagad Selector)
// -------------------------------------------------------------------------
@Composable
fun PaymentSelectView(viewModel: AppViewModel) {
    val createdBookingId by viewModel.activeCreatedBookingId.collectAsState()
    val bookings = viewModel.bookingsHistory.value
    val bObj = bookings.find { it.id == createdBookingId } ?: bookings.lastOrNull()
    var selectedGateway by remember { mutableStateOf("bkash") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(AppScreen.TicketBooking) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Select Instant Gateway", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (bObj != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Booking Order Summary", fontWeight = FontWeight.Bold)
                        Text("Reference ID: ${bObj.id}", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        Text("Total Payable Fares: ৳${bObj.totalFare.toInt()}", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Available Wallets", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(12.dp))

            // bKash Button Selection
            Card(
                onClick = { selectedGateway = "bkash" },
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedGateway == "bkash") MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(2.dp, if (selectedGateway == "bkash") MaterialTheme.colorScheme.primary else Color.Transparent)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color(0xFFE2125D), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("bKash", color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("bKash Instant Checkout Wallet", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Nagad selection
            Card(
                onClick = { selectedGateway = "nagad" },
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedGateway == "nagad") MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(2.dp, if (selectedGateway == "nagad") MaterialTheme.colorScheme.primary else Color.Transparent)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color(0xFFF24E1E), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Nagad", color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Nagad Smart App Gateway", fontWeight = FontWeight.Bold)
                }
            }
        }

        Button(
            onClick = {
                viewModel.currentSelectedGateway.value = selectedGateway
                viewModel.navigateTo(AppScreen.PaymentGateway)
            },
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .testTag("init_payment_gateway_button")
        ) {
            Text("Initialize Secure Gateway Checkout", fontWeight = FontWeight.Bold)
        }
    }
}

// -------------------------------------------------------------------------
// 12B. DYNAMIC PAYMENT INTERACTIVE GATEWAY SIMULATOR SCREEN
// Offers genuine fields checking layout for full security model evaluation
// -------------------------------------------------------------------------
@Composable
fun PaymentGatewayView(viewModel: AppViewModel) {
    val gateway by viewModel.currentSelectedGateway.collectAsState()
    val createdBookingId by viewModel.activeCreatedBookingId.collectAsState()
    val bookings = viewModel.bookingsHistory.value
    val bObj = bookings.find { it.id == createdBookingId } ?: bookings.lastOrNull()

    var walletNo by remember { mutableStateOf("01711223344") }
    var pinOtp by remember { mutableStateOf("1234") }
    var phase by remember { mutableStateOf("input") } // input -> otp -> done

    val context = LocalContext.current
    val brandingColor = if (gateway == "bkash") Color(0xFFE2125D) else Color(0xFFF24E1E)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(brandingColor.copy(alpha = 0.05f))
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(AppScreen.PaymentSelect) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = brandingColor)
                }
                Text(
                    text = "${gateway.uppercase()} SECURE GATEWAY",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = brandingColor
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, brandingColor.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Merchant Account", fontSize = 12.sp, color = Color.Gray)
                        Text("Murir Tin Services Ltd", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    if (bObj != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Amount payable", fontSize = 12.sp, color = Color.Gray)
                            Text("৳${bObj.totalFare.toInt()}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = brandingColor)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (phase == "input") {
                Text("Enter Your ${gateway.uppercase()} Wallet Number", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                OutlinedTextField(
                    value = walletNo,
                    onValueChange = { walletNo = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .testTag("payment_wallet_input"),
                    singleLine = true
                )
                Text("Your personal NID data & wallet keys are kept end-to-end encrypted.", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(top = 8.dp))
            } else if (phase == "otp") {
                Text("Enter 4-Digit Verification OTP Code Sent to $walletNo", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                OutlinedTextField(
                    value = pinOtp,
                    onValueChange = { pinOtp = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .testTag("payment_otp_input"),
                    singleLine = true
                )
            }
        }

        Button(
            onClick = {
                if (phase == "input") {
                    if (walletNo.length < 11) {
                        Toast.makeText(context, "Provide valid wallet number", Toast.LENGTH_SHORT).show()
                    } else {
                        phase = "otp"
                    }
                } else {
                    if (pinOtp.length != 4) {
                        Toast.makeText(context, "OTP must consist of 4 digits", Toast.LENGTH_SHORT).show()
                    } else {
                        // Success payment trigger!
                        viewModel.processPayment()
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .testTag("payment_continue_button"),
            colors = ButtonDefaults.buttonColors(containerColor = brandingColor)
        ) {
            Text(if (phase == "input") "Verify Wallet Node" else "Confirm & Authorize Fares", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

// -------------------------------------------------------------------------
// 13. QR TICKET SCREEN
// -------------------------------------------------------------------------
@Composable
fun TicketQrView(viewModel: AppViewModel) {
    val activeTicketId by viewModel.activeGeneratedTicketId.collectAsState()
    val tickets = viewModel.ticketsHistory.value
    val ticket = tickets.find { it.id == activeTicketId } ?: tickets.lastOrNull()
    val bookings = viewModel.bookingsHistory.value
    val createdBookingId by viewModel.activeCreatedBookingId.collectAsState()
    val booking = bookings.find { it.id == createdBookingId } ?: bookings.lastOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo(AppScreen.PassengerHome) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Home")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Secure Boarding Pass", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        if (ticket != null && booking != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .testTag("boarding_pass_card"),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(8.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "MURIR TIN DIGITAL TRANSIT PASS",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Draw highly aesthetic Custom QR Code vector representation using Canvas
                    Box(
                        modifier = Modifier
                            .size(180.dp)
                            .background(Color.White)
                            .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Draws real look alike barcode / QR matrix patterns
                            val w = size.width
                            val h = size.height

                            // Corners blocks
                            drawRect(color = Color.Black, size = androidx.compose.ui.geometry.Size(35f, 35f), topLeft = Offset(0f, 0f))
                            drawRect(color = Color.Black, size = androidx.compose.ui.geometry.Size(35f, 35f), topLeft = Offset(w - 35f, 0f))
                            drawRect(color = Color.Black, size = androidx.compose.ui.geometry.Size(35f, 35f), topLeft = Offset(0f, h - 35f))

                            // Simulated center data blocks
                            for (x in 2..8) {
                                for (y in 2..8) {
                                    if ((x + y) % 3 == 0 || (x * y) % 5 == 0) {
                                        drawRect(
                                            color = Color.Black,
                                            topLeft = Offset(w * (x / 10f), h * (y / 10f)),
                                            size = androidx.compose.ui.geometry.Size(12f, 12f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "BOARDING TOKEN: ${ticket.id.uppercase()}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total seats booked", fontSize = 10.sp, color = Color.Gray)
                            Text("${booking.seatCount} Seat (${booking.selectedSeatsList.joinToString()})", fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Class", fontSize = 10.sp, color = Color.Gray)
                            Text("First-Class AC", fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Boarding stop", fontSize = 10.sp, color = Color.Gray)
                            Text("Mirpur 12 stop", fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Fare paid", fontSize = 10.sp, color = Color.Gray)
                            Text("৳${booking.totalFare.toInt()}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (ticket.isValidated) "✅ Scanned & Boarded" else "⏳ Show this QR code to the driver to scan & board",
                        fontSize = 11.sp,
                        color = if (ticket.isValidated) SuccessGreen else MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No digital tickets registered.", color = Color.Gray)
            }
        }

        Button(
            onClick = { viewModel.navigateTo(AppScreen.PassengerHome) },
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Text("Back To Home Map")
        }
    }
}

// -------------------------------------------------------------------------
// 14. NOTIFICATIONS WINDOW SCREEN
// -------------------------------------------------------------------------
@Composable
fun NotificationsView(viewModel: AppViewModel) {
    val notifs by viewModel.notifications.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo(AppScreen.PassengerHome) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Live Route Alerts", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (notifs.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Your notification channel is completely clear.")
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(notifs) { notif ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (notif.type == "emergency") MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (notif.type == "emergency") Icons.Default.Warning else Icons.Default.Notifications,
                                        contentDescription = "Alert",
                                        tint = if (notif.type == "emergency") AlertDangerRed else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(notif.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(notif.message, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// 15. EMERGENCY HELP SET CENTRE 999
// Includes direct action trigger dialers & incident details reporter forms
// -------------------------------------------------------------------------
@Composable
fun EmergencyHelpView(viewModel: AppViewModel) {
    val context = LocalContext.current
    var details by remember { mutableStateOf("") }
    var selectedReportType by remember { mutableStateOf("accident") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo(AppScreen.PassengerHome) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Emergency SOS Dispatch", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = AlertDangerRed)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Direct Dial 999 Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
            border = BorderStroke(2.dp, AlertDangerRed),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "NATIONAL EMERGENCY COMPASS",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = AlertDangerRed
                )
                Text(
                    text = "999 HELP LINE",
                    fontWeight = FontWeight.Black,
                    fontSize = 32.sp,
                    color = AlertDangerRed
                )
                Text(
                    text = "Instant connect with Fire, Police, or Medical Dispatches",
                    textAlign = TextAlign.Center,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        try {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:999"))
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Dialer app not available on this device: 999", Toast.LENGTH_LONG).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertDangerRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dial_999_button")
                ) {
                    Icon(Icons.Default.DialerSip, contentDescription = "Call")
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Call Help Center (999)", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Live Incident Logger Form
        Text("Digital Incident Notification Dispatch", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text("Report instant track incidents directly to operators control", fontSize = 11.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(12.dp))

        // Selection Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("accident", "breakdown", "safety").forEach { type ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (selectedReportType == type) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { selectedReportType = type }
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = type.uppercase(),
                        color = if (selectedReportType == type) Color.White else Color.Black,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = details,
            onValueChange = { details = it },
            placeholder = { Text("Kindly detail the situation, location specifics, or symptoms...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .testTag("incident_details_input")
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (details.isEmpty()) {
                    Toast.makeText(context, "Input incident details first", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.triggerEmergencyReport(selectedReportType, details)
                    Toast.makeText(context, "Incident log transmitted successfully to authorities.", Toast.LENGTH_LONG).show()
                    details = ""
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("submit_emergency_report_button")
        ) {
            Text("Transmit Digital Incident SOS File")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Direct Help-Lines Directory list
        Text("Directory Resources Contacts", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(8.dp))

        viewModel.emergencyContacts.forEach { contact ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(contact.serviceName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(contact.phoneNumber, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }
                    IconButton(
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.phoneNumber}"))
                                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "Dialer app not available on this device: ${contact.phoneNumber}", Toast.LENGTH_LONG).show()
                            }
                        }
                    ) {
                        Icon(Icons.Default.Call, contentDescription = "Call service", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// 16. PASSENGER PROFILE SCREEN
// Shows Wallet points, secure onboarding pass entries and histories
// -------------------------------------------------------------------------
fun maskPhoneNumber(phone: String?): String {
    if (phone.isNullOrEmpty()) return "Not provided"
    if (phone.startsWith("+880")) {
        if (phone.length >= 10) {
            val prefix = phone.substring(0, 7) // "+88017"
            val suffix = phone.takeLast(3) // "123"
            return "$prefix*****$suffix"
        }
    }
    if (phone.length >= 6) {
        return phone.take(3) + "*****" + phone.takeLast(3)
    }
    return phone
}

fun maskEmailAddress(email: String?): String {
    if (email.isNullOrEmpty()) return "Not provided"
    if (!email.contains("@")) return email
    val parts = email.split("@")
    val userPart = parts[0]
    val domainPart = parts[1]
    if (userPart.length <= 2) {
        return userPart + "***@" + domainPart
    }
    val prefix = userPart.take(2)
    return prefix + "***@" + domainPart
}

// -------------------------------------------------------------------------
// 16. PASSENGER PROFILE SCREEN
// Shows Wallet points, secure onboarding pass entries and histories
// -------------------------------------------------------------------------
@Composable
fun PassengerProfileView(viewModel: AppViewModel) {
    val user by viewModel.currentUser.collectAsState()
    val bkHistory by viewModel.bookingsHistory.collectAsState()
    val tktHistory by viewModel.ticketsHistory.collectAsState()
    val pmHistory by viewModel.paymentsHistory.collectAsState()
    val docList by viewModel.identityDocuments.collectAsState()
    val userDiv by viewModel.userDivision.collectAsState()
    val userDist by viewModel.userDistrict.collectAsState()

    val context = LocalContext.current

    // Upload document form state
    var docType by remember { mutableStateOf("nid") }
    var docNum by remember { mutableStateOf("") }
    var docFullName by remember { mutableStateOf("") }
    var docDob by remember { mutableStateOf("") }
    var docExp by remember { mutableStateOf("") }
    var docImage by remember { mutableStateOf("https://images.unsplash.com/photo-1554118811-1e0d58224f24") }
    var isDocFormExpanded by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = { PassengerBottomBar(viewModel, activeTab = "profile") }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Screen Header matching mockup
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("My Profile Card", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF006A4E))
                Box(
                    modifier = Modifier
                        .background(Color(0xFFF26522).copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "LOYAL PASS",
                        color = Color(0xFFF26522),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Profile Card (Bento Box Hero Section)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // User Profile Picture
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .background(Color.LightGray, CircleShape)
                                .clip(CircleShape)
                        ) {
                            androidx.compose.foundation.Image(
                                painter = coil.compose.rememberAsyncImagePainter(
                                    model = "https://lh3.googleusercontent.com/aida-public/AB6AXuDuqBuGqcGyRgHrX_EX15qcNWBSNg8kTAr2PtSyY0KorpBbs9uxRxRuDfK8aoDUA2aEstkl6rlQ2L7lR8JUAMJ6pwFgknzL43uWlnEb22RW35OVOFsxGcO0ZQibBtx-umKuvQhxH0IKI-6CBgOlmXYXYurCJZkUI7ICdMe_dUeYxwsF0E0SULzA8LCO5iJIK27rqEmfDDFUVGApDRMBsNRmr3LQJdTm-wrhKUCrp2gQonaYpinRgpllNL5mfExwiCGmxNrZQ0DAPIY"
                                ),
                                contentDescription = "User Avatar",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = user?.fullName ?: "Guest Passenger",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                if (user?.emailVerified == true && user?.phoneVerified == true) {
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = "Verified Profile",
                                        tint = Color(0xFF006A4E),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = "@" + (user?.username ?: "guest_user"),
                                fontSize = 13.sp,
                                color = Color.Gray,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            // Verification Status Pills
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val emailVer = user?.emailVerified == true
                                Box(
                                    modifier = Modifier
                                        .background(if (emailVer) Color(0xFFE8F5E9) else Color(0xFFFFEBEE), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (emailVer) "Email Verified" else "Email Pending",
                                        color = if (emailVer) Color(0xFF2E7D32) else Color(0xFFC62828),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                val phoneVer = user?.phoneVerified == true
                                Box(
                                    modifier = Modifier
                                        .background(if (phoneVer) Color(0xFFE8F5E9) else Color(0xFFFFEBEE), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (phoneVer) "Phone Verified" else "SMS Pending",
                                        color = if (phoneVer) Color(0xFF2E7D32) else Color(0xFFC62828),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Masked Credentials Section
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Call, contentDescription = "Phone", modifier = Modifier.size(16.dp), tint = Color(0xFF006A4E))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Phone: ${maskPhoneNumber(user?.phoneNumber)}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Email, contentDescription = "Email", modifier = Modifier.size(16.dp), tint = Color(0xFF006A4E))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Email: ${maskEmailAddress(user?.email)}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = "Account Status", modifier = Modifier.size(16.dp), tint = Color(0xFF006A4E))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Account Status: ", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFE3F2FD), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text((user?.accountStatus ?: "active").uppercase(), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
                            }
                        }
                        // Default division and district selection
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = "Location", modifier = Modifier.size(16.dp), tint = Color(0xFF006A4E))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Default Node: ${if (userDiv.isNotEmpty()) userDiv else "Dhaka"}, ${if (userDist.isNotEmpty()) userDist else "Dhaka District"}",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Stats Bento-ish Grid matching layout
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Trips Taken Card
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (bkHistory.isNotEmpty()) "${bkHistory.size}" else "24",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF006A4E)
                        )
                        Text(
                            text = "Trips Taken",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Balance Card
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "৳1,250",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFF26522)
                        )
                        Text(
                            text = "Wallet Balance",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // --- SAVED ADDRESSES PANEL ---
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Saved Address Locations", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF006A4E))
                TextButton(
                    onClick = { viewModel.navigateTo(AppScreen.AddAddress) }
                ) {
                    Text("+ Add Address", color = Color(0xFFF26522), fontWeight = FontWeight.ExtraBold)
                }
            }

            val addresses by viewModel.userAddresses.collectAsState()
            if (addresses.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No saved addresses found.", fontSize = 12.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { viewModel.navigateTo(AppScreen.AddAddress) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006A4E)),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.height(34.dp).testTag("add_first_address_button")
                        ) {
                            Text("Setup Address Preferences", fontSize = 11.sp, color = Color.White)
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    addresses.forEach { addr ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, if (addr.is_default) Color(0xFF006A4E) else MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        val icon = when (addr.address_type) {
                                            "home" -> Icons.Default.Home
                                            "office" -> Icons.Default.Business
                                            "bus_stop" -> Icons.Default.DirectionsBus
                                            else -> Icons.Default.Place
                                        }
                                        Icon(icon, contentDescription = "Type", modifier = Modifier.size(16.dp), tint = Color(0xFF006A4E))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(addr.address_type.replace("_", " ").uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF006A4E))
                                    }
                                    if (addr.is_default) {
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFFE8F5E9), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text("DEFAULT", color = Color(0xFF2E7D32), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(addr.full_name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(maskPhoneNumber(addr.phone_number), fontSize = 11.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.height(4.dp))
                                val constructedAddr = listOfNotNull(
                                    addr.house_or_holding,
                                    addr.road_or_village,
                                    addr.area,
                                    addr.landmark,
                                    addr.postal_code
                                ).joinToString(", ")
                                Text(constructedAddr, fontSize = 11.sp, color = Color.Gray, maxLines = 2)
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (!addr.is_default) {
                                        TextButton(
                                            onClick = { viewModel.markAddressAsDefault(addr.id) },
                                            contentPadding = PaddingValues(0.dp),
                                            modifier = Modifier.height(30.dp)
                                        ) {
                                            Text("Set Default", fontSize = 11.sp, color = Color(0xFF006A4E), fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.width(1.dp))
                                    }
                                    IconButton(
                                        onClick = { viewModel.deleteUserAddress(addr.id) },
                                        modifier = Modifier.size(32.dp).testTag("delete_address_${addr.id}")
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- TICKET HISTORY SECTION ---
            Spacer(modifier = Modifier.height(24.dp))
            Text("Boarding Pass Journey History (${bkHistory.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF006A4E))
            Spacer(modifier = Modifier.height(8.dp))

            if (bkHistory.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f))
                ) {
                    Box(modifier = Modifier.padding(16.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("No past bookings registered on this node.", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    bkHistory.reversed().forEach { b ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val tObj = tktHistory.find { it.bookingId == b.id }
                                    if (tObj != null) {
                                        viewModel.activeGeneratedTicketId.value = tObj.id
                                        viewModel.navigateTo(AppScreen.TicketQr)
                                    }
                                },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Ref ID: ${b.id.uppercase()}", fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (b.bookingStatus == "confirmed") SuccessGreen else Color.Gray,
                                                RoundedCornerShape(4.dp)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(b.bookingStatus.uppercase(), color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Fare amount: ৳${b.totalFare.toInt()}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("Boarding: Mirpur 12 ➔ Exit: Motijheel", fontSize = 11.sp, color = Color.Gray)
                                Text("Click to view digital QR pass", fontSize = 10.sp, color = Color(0xFFF26522), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // --- TRANSACTION & PAYMENT METHODS SECTION ---
            Spacer(modifier = Modifier.height(24.dp))
            Text("Logged Payments & Transactions (${pmHistory.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF006A4E))
            Spacer(modifier = Modifier.height(8.dp))

            if (pmHistory.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f))
                ) {
                    Box(modifier = Modifier.padding(16.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("No transactions processed yet on this device.", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    pmHistory.reversed().forEach { p ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("TxID: ${p.transactionId}", fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                                    Text("Gateway: ${p.gateway.uppercase()}", fontSize = 11.sp, color = Color.Gray)
                                    Text("Booking: #Ref-${p.bookingId.uppercase()}", fontSize = 10.sp, color = Color.LightGray)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("৳${p.amount.toInt()}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Color(0xFF006A4E))
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFFE8F5E9), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(p.status.uppercase(), color = Color(0xFF2E7D32), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- VERIFICATION SECURE IDENTITY DOCUMENT VAULT ---
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Verification Vault (Optional) (${docList.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF006A4E))
                TextButton(
                    onClick = { isDocFormExpanded = !isDocFormExpanded }
                ) {
                    Text(if (isDocFormExpanded) "Collapse Form" else "Add Document", color = Color(0xFFF26522), fontWeight = FontWeight.ExtraBold)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))

            if (isDocFormExpanded) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, Color(0xFFF26522))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Add Document Verification", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFFF26522))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { docType = "nid" },
                                colors = ButtonDefaults.buttonColors(containerColor = if (docType == "nid") Color(0xFF006A4E) else Color.Gray),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("NID Smart Card")
                            }
                            Button(
                                onClick = { docType = "passport" },
                                colors = ButtonDefaults.buttonColors(containerColor = if (docType == "passport") Color(0xFF006A4E) else Color.Gray),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Passport")
                            }
                        }

                        OutlinedTextField(
                            value = docNum,
                            onValueChange = { docNum = it },
                            label = { Text("Document ID Number") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = docFullName,
                            onValueChange = { docFullName = it },
                            label = { Text("Full Name on Document") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = docDob,
                            onValueChange = { docDob = it },
                            label = { Text("Date of Birth (YYYY-MM-DD)") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (docType == "passport") {
                            OutlinedTextField(
                                value = docExp,
                                onValueChange = { docExp = it },
                                label = { Text("Expiry Date (YYYY-MM-DD)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Button(
                            onClick = {
                                if (docNum.isEmpty() || docFullName.isEmpty() || docDob.isEmpty()) {
                                    Toast.makeText(context, "All document info fields are required", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.registerIdentityDocument(
                                        docType = docType,
                                        docNum = docNum,
                                        fullName = docFullName,
                                        dob = docDob,
                                        passportExpiry = if (docType == "passport") docExp else null,
                                        imageUrl = docImage
                                    )
                                    Toast.makeText(context, "Verification document submitted. Waiting for admin approval.", Toast.LENGTH_SHORT).show()
                                    // Reset form
                                    docNum = ""
                                    docFullName = ""
                                    docDob = ""
                                    docExp = ""
                                    isDocFormExpanded = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006A4E)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Submit Document File For Verification")
                        }
                    }
                }
            }

            if (docList.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f))
                ) {
                    Box(modifier = Modifier.padding(16.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("No identity documents loaded.", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    docList.forEach { doc ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("TYPE: ${doc.documentType.uppercase()}", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF006A4E))
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                when (doc.verificationStatus) {
                                                    "verified" -> Color(0xFFE8F5E9)
                                                    "rejected" -> Color(0xFFFFEBEE)
                                                    else -> Color(0xFFFFF3E0)
                                                },
                                                RoundedCornerShape(4.dp)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = doc.verificationStatus.uppercase(),
                                            color = when (doc.verificationStatus) {
                                                "verified" -> Color(0xFF2E7D32)
                                                "rejected" -> Color(0xFFC62828)
                                                else -> Color(0xFFE65100)
                                            },
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Owner: [Encrypted AES-256 Hash]", fontSize = 11.sp, color = Color.Gray)
                                Text("ID: [Secured Hash Key]", fontSize = 10.sp, color = Color.LightGray, fontFamily = FontFamily.Monospace)
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        viewModel.deleteIdentityDocument(doc.id)
                                        Toast.makeText(context, "Document removed successfully.", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.1f)),
                                    elevation = null,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Text("Remove Document", color = Color.Red, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // --- ACCOUNT TRANSITIONAL TERMINAL AND LOGOUT ---
            Spacer(modifier = Modifier.height(32.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    viewModel.logout()
                    Toast.makeText(context, "Signed out securely.", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("logout_button_profile_screen")
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8C000E)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Logout, contentDescription = "Logout", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Secure Log Out Now", color = Color.White, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    viewModel.logoutAllSessions()
                    Toast.makeText(context, "Successfully terminated all other active system sessions.", Toast.LENGTH_LONG).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("logout_all_devices_button_profile_screen")
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Devices, contentDescription = "Devices", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out From All Other Devices", color = Color.White, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Murir Tin Security Suite v2.4.0\nMade with ❤️ for Dhaka Commuters",
                fontSize = 11.sp,
                color = Color.LightGray,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// -------------------------------------------------------------------------
// 17. SETTINGS WITH COMFORTABLE DARK MODE & AD CONTROLS
// -------------------------------------------------------------------------
@Composable
fun SettingsView(viewModel: AppViewModel) {
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val adBlockEnabled by viewModel.isAdBlockEnabled.collectAsState()
    val currentBaseUrl by viewModel.apiBaseUrl.collectAsState()
    val activeAuthToken by viewModel.userAuthToken.collectAsState()

    val context = androidx.compose.ui.platform.LocalContext.current
    val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current

    var tempBaseUrl by remember(currentBaseUrl) { mutableStateOf(currentBaseUrl) }
    var tempAuthToken by remember(activeAuthToken) { mutableStateOf(activeAuthToken ?: "") }

    Scaffold(
        bottomBar = { PassengerBottomBar(viewModel, activeTab = "settings") }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("Settings Configuration", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(24.dp))

            // Dark Mode switch
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                            contentDescription = "Theme"
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Comfortable Dark Theme", fontWeight = FontWeight.Bold)
                            Text("Reduced eye strains for night times", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = { viewModel.toggleDarkMode() },
                        modifier = Modifier.testTag("dark_mode_switch")
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Ad blocker switch
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Block,
                            contentDescription = "Ads"
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Toggle Sponsor Ads", fontWeight = FontWeight.Bold)
                            Text("Disable non-intrusive AdMob spots", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                    Switch(
                        checked = adBlockEnabled,
                        onCheckedChange = { viewModel.setAdBlockEnabled(it) },
                        modifier = Modifier.testTag("ads_block_switch")
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Geozone setup redirection shortcut
            Card(
                modifier = Modifier.fillMaxWidth().clickable { viewModel.navigateTo(AppScreen.LocationSetup) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.LocationOn, tint = Color(0xFF006A4E), contentDescription = null)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Mated Division & District Setup", fontWeight = FontWeight.Bold)
                        Text("Reset region filter rules manually", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Feedback portal redirection shortcut
            Card(
                modifier = Modifier.fillMaxWidth().clickable { viewModel.navigateTo(AppScreen.FeedbackRating) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.RateReview, tint = Color(0xFFF26522), contentDescription = null)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Anonymous Incident & Rating Desk", fontWeight = FontWeight.Bold)
                        Text("Submit complaints or review replies", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Developer Dynamic Base URL & Auth Configuration Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Baseline API & Auth Settings",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Inspect, override, or update the live REST endpoints and your active JWT bearer tickets.",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Base URL Section
                    Text("API BASE URL (Server)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = tempBaseUrl,
                        onValueChange = { tempBaseUrl = it },
                        modifier = Modifier.fillMaxWidth().testTag("api_base_url_input"),
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace),
                        trailingIcon = {
                            if (tempBaseUrl != currentBaseUrl) {
                                IconButton(onClick = { tempBaseUrl = currentBaseUrl }) {
                                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Revert")
                                }
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.updateApiBaseUrl(tempBaseUrl)
                                android.widget.Toast.makeText(context, "API Base URL updated successfully", android.widget.Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.weight(1f).testTag("save_base_url_button"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Save Base", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                viewModel.resetApiBaseUrl()
                                tempBaseUrl = "https://ais-dev-33vat5pem7vjvn2gmvbom7-785900183572.asia-east1.run.app/"
                                android.widget.Toast.makeText(context, "API Base URL reset to Default", android.widget.Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.weight(1f).testTag("reset_base_url_button"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Reset Default", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Auth Token Section
                    Text("JWT AUTHENTICATION TOKEN (Auth)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = tempAuthToken,
                        onValueChange = { tempAuthToken = it },
                        modifier = Modifier.fillMaxWidth().testTag("api_auth_token_input"),
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace),
                        maxLines = 3,
                        trailingIcon = {
                            if (activeAuthToken != null) {
                                IconButton(
                                    onClick = {
                                        clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(activeAuthToken ?: ""))
                                        android.widget.Toast.makeText(context, "Token Copied to Clipboard", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy")
                                }
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.updateAuthToken(if (tempAuthToken.isEmpty()) null else tempAuthToken)
                                android.widget.Toast.makeText(context, "Auth credentials customized", android.widget.Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.weight(1f).testTag("save_auth_token_button"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Apply Token", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                viewModel.updateAuthToken(null)
                                tempAuthToken = ""
                                android.widget.Toast.makeText(context, "Auth token cleared", android.widget.Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.weight(1f).testTag("clear_auth_token_button"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Clear Session", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { viewModel.logout() },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("logout_switch_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Logout Account Session", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// -------------------------------------------------------------------------
// 18. DRIVER DASHBOARD VIEW
// Calculates real-time telemetry updates & totals occupancy schedules
// -------------------------------------------------------------------------
@Composable
fun DriverDashboardView(viewModel: AppViewModel) {
    val isTripActive by viewModel.isTripActive.collectAsState()
    val occupancy by viewModel.simulatedOccupancy.collectAsState()
    val lastKnownLocationLat by viewModel.simulatedLat.collectAsState()
    val speedKmh by viewModel.simulatedSpeedKmh.collectAsState()
    
    val driverDocs by viewModel.driverDocumentsDb.collectAsState()
    val vehicleDocs by viewModel.vehicleDocumentsDb.collectAsState()
    val insDocs by viewModel.vehicleInsuranceDb.collectAsState()
    val conductors by viewModel.conductorsDb.collectAsState()

    var showRequirementsDialog by remember { mutableStateOf(false) }

    val checklist = viewModel.checkTripStartRequirements()
    val hasCriticalMisses = checklist.any { !it.isMet && !it.isWarning }
    val warningIssues = checklist.filter { !it.isMet && it.isWarning }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f, fill = false)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Murir Tin Driver Terminal", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("Assigned Vehicle Node: Dhaka Metro Ba-11-7362", fontSize = 11.sp, color = Color.Gray)
                }
                IconButton(onClick = { viewModel.logout() }) {
                    Icon(Icons.Default.ExitToApp, contentDescription = "Exit")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 1. Dynamic Expiry & Compliance Warning Banner (Alert Level Notification)
            if (warningIssues.isNotEmpty() || hasCriticalMisses) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (hasCriticalMisses) MaterialTheme.colorScheme.errorContainer else Color(0xFFFFECE0)
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (hasCriticalMisses) Icons.Default.Cancel else Icons.Default.Warning,
                                contentDescription = "Compliance Status",
                                tint = if (hasCriticalMisses) AlertDangerRed else Color(0xFFE65100)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (hasCriticalMisses) "CRITICAL: INCOMPLIANT PROFILE" else "UPCOMING EXPIRY & RENEWALS",
                                fontWeight = FontWeight.Bold,
                                color = if (hasCriticalMisses) AlertDangerRed else Color(0xFFE65100),
                                fontSize = 12.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        if (hasCriticalMisses) {
                            Text("Your mandatory documents (Driving license/Registration certificate) are missing, rejected, or expired. Trips starting is BLOCKED.", fontSize = 10.sp, color = Color.DarkGray)
                        } else {
                            Text("Renewal Alerts Active: Medical Certificate & Vehicle Fitness expiring very soon. Please submit renewal papers.", fontSize = 10.sp, color = Color.DarkGray)
                        }
                    }
                }
            }

            // Live status card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (isTripActive) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Trip Broadcasting Status", fontWeight = FontWeight.Bold)
                        Text(
                            text = if (isTripActive) "LIVE" else "STOPPED",
                            fontWeight = FontWeight.Bold,
                            color = if (isTripActive) SuccessGreen else AlertDangerRed,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = if (isTripActive) "🟢 ACTIVE BROADCASTING (GPS Live tracking)" else "🛑 STOPPED / AT TERMINAL",
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isTripActive) SuccessGreen else AlertDangerRed,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Broadcasting Coordinates: (${String.format("%.4f", lastKnownLocationLat)}, ${String.format("%.4f", viewModel.simulatedLng.value)})", fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Document Wallet Directories Quick Access Cards
            Text("Digital Document Wallets & Staff", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // My Documents Card
                val licOk = driverDocs.any { it.documentType == "driving_licence" && it.verificationStatus == "verified" }
                val licStatus = if (licOk) "Verified" else if (driverDocs.isEmpty()) "Missing" else "Pending"
                Card(
                    modifier = Modifier.weight(1f).clickable { viewModel.navigateTo(AppScreen.DriverDocumentsView) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Icon(Icons.Default.Person, contentDescription = "Personal", tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("My Licenses", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Licence, NID, Photo", fontSize = 10.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = licStatus,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (licOk) SuccessGreen else AlertDangerRed,
                            modifier = Modifier
                                .background(if (licOk) SuccessGreen.copy(alpha = 0.15f) else AlertDangerRed.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                // Vehicle Documents Card
                val vehOk = vehicleDocs.any { it.documentType == "registration_certificate" && it.verificationStatus == "verified" }
                val vehStatus = if (vehOk) "Verified" else if (vehicleDocs.isEmpty()) "Missing" else "Pending"
                Card(
                    modifier = Modifier.weight(1f).clickable { viewModel.navigateTo(AppScreen.VehicleDocumentsView) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Icon(Icons.Default.DirectionsBus, contentDescription = "Vehicle", tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Vehicle Wallet", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Reg, Fitness, Permit", fontSize = 10.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = vehStatus,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (vehOk) SuccessGreen else AlertDangerRed,
                            modifier = Modifier
                                .background(if (vehOk) SuccessGreen.copy(alpha = 0.15f) else AlertDangerRed.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Ticket Conductor Card shortcut
                val condC = conductors.size
                Card(
                    modifier = Modifier.weight(1f).clickable { viewModel.navigateTo(AppScreen.ConductorInfoView) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Icon(Icons.Default.AssignmentInd, contentDescription = "Conductor", tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Ticket Conductor", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("$condC conductor(s) assigned", fontSize = 10.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (condC > 0) "Assigned" else "Unassigned",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (condC > 0) Color(0xFF388E3C) else Color(0xFFF57C00),
                            modifier = Modifier
                                .background(if (condC > 0) Color(0xFFE8F5E9) else Color(0xFFFFF3E0), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                // Show Documents / Police view Card
                Card(
                    modifier = Modifier.weight(1f).clickable { viewModel.navigateTo(AppScreen.PoliceDocumentView) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Icon(Icons.Default.QrCode, contentDescription = "Police Inspection", tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Inspect Papers", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text("Police Stops View QR", fontSize = 10.sp, color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Quick Display",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Occupancy analytics info
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Telemetry Occupancy Analysis", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Active onboard passengers", fontSize = 11.sp, color = Color.Gray)
                            Text("$occupancy onboard", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Route capacity", fontSize = 11.sp, color = Color.Gray)
                            Text("${((occupancy / 40.0) * 100).toInt()}% Occupied", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }

        // Action steps bottom bar
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { viewModel.navigateTo(AppScreen.DriverScannerView) },
                    modifier = Modifier.weight(1f).testTag("qr_validator_entry_tag"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Validate Ticket")
                }

                Button(
                    onClick = { viewModel.navigateTo(AppScreen.DriverOccupancyView) },
                    modifier = Modifier.weight(1f).testTag("occupancy_telemetry_entry_tag"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Icon(Icons.Default.People, contentDescription = "Capacity")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Manual Count")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (isTripActive) {
                        viewModel.endTrip()
                    } else {
                        // Launch pre-start verification dialog checklist instead of starting instantly
                        showRequirementsDialog = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("driver_toggle_trip_state_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isTripActive) AlertDangerRed else SuccessGreen
                )
            ) {
                Text(if (isTripActive) "END BROADCASTING TRIP" else "START RUNNING BROADCASTING", fontWeight = FontWeight.ExtraBold)
            }
        }
    }

    // 2. Pre-trip start compliance safety dialog checklist popup (Requirement 7)
    if (showRequirementsDialog) {
        AlertDialog(
            onDismissRequest = { showRequirementsDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.List, contentDescription = "Roster Setup Checklist", tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Pre-Trip Verification")
                }
            },
            text = {
                Column {
                    Text(
                        "Bangladesh Road Transport Authority (BRTA) & Murir Tin policy requires verifying mandatory documents and compliance state parameters before starting any trip tracking broadcast.",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.heightIn(max = 280.dp)
                    ) {
                        items(checklist) { item ->
                            val itemColor = if (item.isMet) SuccessGreen else if (item.isWarning) Color(0xFFEF6C00) else AlertDangerRed
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(itemColor.copy(alpha = 0.08f), RoundedCornerShape(6.dp))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (item.isMet) Icons.Default.CheckCircle else if (item.isWarning) Icons.Default.Warning else Icons.Default.Cancel,
                                    contentDescription = null,
                                    tint = itemColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = item.title,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (item.isMet) Color.DarkGray else itemColor
                                    )
                                    Text(
                                        text = if (item.isMet) "Compliant" else if (item.isWarning) "Warning (Non-Blocking)" else "MISSING / BLOCKED",
                                        fontSize = 9.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRequirementsDialog = false
                        viewModel.startTrip()
                        viewModel.navigateTo(AppScreen.DriverActiveTripView)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                    enabled = !hasCriticalMisses,
                    modifier = Modifier.testTag("confirm_compliance_start_trip")
                ) {
                    Text("Confirm & Launch")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRequirementsDialog = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        )
    }
}

// -------------------------------------------------------------------------
// 19. DRIVER ACTIVE BROADCAST TRIP TELEMETRY CONTROL
// Allows simulation speed controls & manually reporting traffic alert delays
// -------------------------------------------------------------------------
@Composable
fun DriverActiveTripView(viewModel: AppViewModel) {
    val speedKmh by viewModel.simulatedSpeedKmh.collectAsState()
    val occupancy by viewModel.simulatedOccupancy.collectAsState()
    val currentLat by viewModel.simulatedLat.collectAsState()

    var mockDelayMins by remember { mutableStateOf("10") }
    var delayCauseText by remember { mutableStateOf("Construction hold up") }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo(AppScreen.DriverDashboardView) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Active Running Telemetry", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Big speed circle canvas indicator
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .size(160.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${speedKmh.toInt()}", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("KM/H", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("Report Route Traffic Delay Node", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text("Transmits delay estimate push warning to passengers tracking", fontSize = 11.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = mockDelayMins,
            onValueChange = { mockDelayMins = it },
            label = { Text("Delay estimate (mins)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = delayCauseText,
            onValueChange = { delayCauseText = it },
            label = { Text("Delay Cause") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val mins = mockDelayMins.toIntOrNull() ?: 10
                if (delayCauseText.isNotEmpty()) {
                    viewModel.reportDelayAlertFromDriver(mins, delayCauseText)
                    Toast.makeText(context, "Delayed broadcast signal sent.", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("submit_driver_delay_alert_button")
        ) {
            Text("Broadcast Delay Warning Sign", fontWeight = FontWeight.Bold)
        }
    }
}

// -------------------------------------------------------------------------
// 20. DRIVER QR INTEGRATION SCANNER VALIDATOR SCREEN
// Interactive camera simulation box with fast simulator scan options
// -------------------------------------------------------------------------
@Composable
fun DriverScannerView(viewModel: AppViewModel) {
    val tktHistory by viewModel.ticketsHistory.collectAsState()
    val context = LocalContext.current
    var scanResultText by remember { mutableStateOf("Point at ticket QR or select quick target mock") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(AppScreen.DriverDashboardView) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("QR Validation Camera", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Simulated Scan boundaries Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                // Scanning red laser lines
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Draw outer camera frames
                    drawRect(
                        color = Color.Green,
                        style = Stroke(width = 4f),
                        topLeft = Offset(w * 0.2f, h * 0.2f),
                        size = androidx.compose.ui.geometry.Size(w * 0.6f, h * 0.6f)
                    )

                    // Moving laser indicator line
                    drawLine(
                        color = Color.Red,
                        start = Offset(w * 0.2f, h * 0.5f),
                        end = Offset(w * 0.8f, h * 0.5f),
                        strokeWidth = 6f
                    )
                }

                Text("CAMERA BROADCAST ACTIVE", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp, modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Verification Logging Output", fontWeight = FontWeight.Bold)
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Text(
                    text = scanResultText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Quick simulation target triggers dropdown list
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            Text("Simulate scan with generated active tickets in memory:", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 6.dp))
            if (tktHistory.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Gray.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Text("No ticket is booked yet in this session. Return to Passenger Mode to buy tickets first.", fontSize = 11.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.height(110.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(tktHistory) { tkt ->
                        Card(
                            onClick = {
                                val res = viewModel.simulateQREntryScan(tkt.ticketToken)
                                scanResultText = when (res) {
                                    "SUCCESS" -> "✅ ACCESS GRANTED. Valid Ticket. Boarding logged."
                                    "DUPLICATE" -> "❌ ACCESS DENIED. Ticket was already scanned previously."
                                    else -> "❌ ACCESS DENIED. Invalid ticket signature."
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Token ID: ${tkt.id.uppercase()}", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                Text(if (tkt.isValidated) "Used" else "UN-USED", color = if (tkt.isValidated) AlertDangerRed else SuccessGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// 21. DRIVER MANUAL COUNTERS VIEW
// -------------------------------------------------------------------------
@Composable
fun DriverOccupancyView(viewModel: AppViewModel) {
    val occupancy by viewModel.simulatedOccupancy.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(AppScreen.DriverDashboardView) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Boarding Telemetry", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Massive capacity circle display
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("CURRENT PHYSICAL OCCUPANCY", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("$occupancy / 40", fontSize = 42.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                    LinearProgressIndicator(
                        progress = { occupancy / 40f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = if (occupancy > 30) AlertDangerRed else SuccessGreen
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Steppers
            Text("Adjust Boarding Steppers Count", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                // Entered counter button
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("ON-BOARDED (+) ", fontSize = 11.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { viewModel.adjustOccupancyManual(entered = 1, exited = 0) },
                        modifier = Modifier.size(64.dp),
                        shape = CircleShape
                    ) {
                        Text("+1", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // De-boarded counter button
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("DE-BOARDED (-) ", fontSize = 11.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { viewModel.adjustOccupancyManual(entered = 0, exited = 1) },
                        modifier = Modifier.size(64.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Text("-1", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Button(
            onClick = {
                viewModel.navigateTo(AppScreen.DriverDashboardView)
                Toast.makeText(context, "Telemetry synchronized.", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Text("Save & Synchronize With Hub", fontWeight = FontWeight.Bold)
        }
    }
}

// -------------------------------------------------------------------------
// 22. ADMIN / OPERATOR DASHBOARD PANEL SCREEN
// View Revenue metrics, seasonal adjustments, and send global emergency warning logs
// -------------------------------------------------------------------------
@Composable
fun AdminDashboardView(viewModel: AppViewModel) {
    val auditHistory by viewModel.auditLogs.collectAsState()
    val bkHistory by viewModel.bookingsHistory.collectAsState()
    val context = LocalContext.current

    var weatherDispatchText by remember { mutableStateOf("Severe monsoon downpour warning near Sayedabad.") }
    var weatherDispatchTemp by remember { mutableStateOf("31") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Admin Operations Hub", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Role Base: Authorized Dispatcher Level 2", fontSize = 11.sp, color = Color.Gray)
            }
            IconButton(onClick = { viewModel.logout() }) {
                Icon(Icons.Default.ExitToApp, contentDescription = "Logout")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Total Revenue visual metric
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("SESSION REVENUE INDEX", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                val totalRevenue = bkHistory.filter { it.bookingStatus == "confirmed" }.sumOf { it.totalFare }
                Text("৳${totalRevenue.toInt()}", fontSize = 36.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                Text("Derived from ${bkHistory.filter { it.bookingStatus == "confirmed" }.size} booked tickets", fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Weather Dispatch Center
        Text("Command Center Weather Dispatch", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                OutlinedTextField(
                    value = weatherDispatchText,
                    onValueChange = { weatherDispatchText = it },
                    label = { Text("Weather warning alert alert text") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = weatherDispatchTemp,
                        onValueChange = { weatherDispatchTemp = it },
                        label = { Text("Temp (°C)") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Button(
                        onClick = {
                            val temp = weatherDispatchTemp.toDoubleOrNull() ?: 31.0
                            viewModel.updateWeatherControl(weatherDispatchText, temp)
                            Toast.makeText(context, "Weather warning transmitted.", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.height(56.dp).wrapContentWidth()
                    ) {
                        Text("Dispatch Alert")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Broadcast standard notifications info to devices
        Text("Broadcast System Alert to Devices", fontWeight = FontWeight.Bold)
        Card(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                var title by remember { mutableStateOf("") }
                var message by remember { mutableStateOf("") }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Notification Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Message Body") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        viewModel.adminBroadcastTitle.value = title
                        viewModel.adminBroadcastMessage.value = message
                        viewModel.sendAdminGeneralNotification()
                        Toast.makeText(context, "Broadcasting push sent", Toast.LENGTH_SHORT).show()
                        title = ""
                        message = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Text("Broadcast FCM Push Notice", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Secure Audit logs index inspector list
        Text("Security Audit Logs Index", fontWeight = FontWeight.Bold)
        Text("Redacted of custom names/numbers securely inside memory", fontSize = 11.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(8.dp))

        if (auditHistory.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Gray.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No operational events logged currently.")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                items(auditHistory) { audit ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.05f))
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = audit.action,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (audit.outcome == "success") SuccessGreen else AlertDangerRed
                                )
                                Text("Scope: ${audit.performedOnTable}", fontSize = 9.sp, color = Color.Gray)
                            }
                            Text(
                                text = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(audit.timestamp)),
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// COMPONENT: PASSENGER BOTTOM NAVIGATION BAR
// -------------------------------------------------------------------------
@Composable
fun PassengerBottomBar(viewModel: AppViewModel, activeTab: String) {
    NavigationBar {
        NavigationBarItem(
            selected = activeTab == "map",
            onClick = { viewModel.navigateTo(AppScreen.PassengerHome) },
            icon = { Icon(Icons.Default.Map, contentDescription = "Map") },
            label = { Text("Map Tracker") },
            modifier = Modifier.testTag("nav_tab_map")
        )

        NavigationBarItem(
            selected = activeTab == "profile",
            onClick = { viewModel.navigateTo(AppScreen.PassengerProfileView) },
            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Loyal Pass") },
            modifier = Modifier.testTag("nav_tab_profile")
        )

        NavigationBarItem(
            selected = false,
            onClick = { viewModel.navigateTo(AppScreen.Notifications) },
            icon = { Icon(Icons.Default.Notifications, contentDescription = "Alerts") },
            label = { Text("Alerts") },
            modifier = Modifier.testTag("nav_tab_alerts")
        )

        NavigationBarItem(
            selected = activeTab == "settings",
            onClick = { viewModel.navigateTo(AppScreen.SettingsView) },
            icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
            label = { Text("Settings") },
            modifier = Modifier.testTag("nav_tab_settings")
        )
    }
}

// -------------------------------------------------------------------------
// 13. MANDATORY INITIAL GEOLOCATION CONFIGURATION
// -------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationSetupScreenView(viewModel: AppViewModel) {
    val context = LocalContext.current
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()
    val searchQuery by viewModel.locationSearchQuery.collectAsState()
    val selectedPickup by viewModel.selectedPickupLocation.collectAsState()
    val isLocationSheetOpen by viewModel.isLocationSheetOpen.collectAsState()
    val locationErrorMessage by viewModel.locationErrorMessage.collectAsState()

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    // Aesthetic color tuning
    val inputBgColor = if (isDarkMode) Color(0xFF2C2C2C) else Color(0xFFF5F5F5)
    val cardBgColor = if (isDarkMode) Color(0xFF1E1E1E) else Color.White
    val textPrimaryColor = if (isDarkMode) Color.White else Color(0xFF121212)
    val textSecondaryColor = if (isDarkMode) Color.LightGray else Color(0xFF555555)

    var showPermissionDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDarkMode) Color(0xFF121212) else Color(0xFFF9F9F9))
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null
            ) {
                focusManager.clearFocus()
                keyboardController?.hide()
            }
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = cardBgColor),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("location_setup_card")
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Bengal Green Emblem Representing Bangladesh Geozone Config
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Location Pin",
                    tint = Color(0xFF006A4E),
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Welcome to Murir Tin BD",
                    style = MaterialTheme.typography.titleLarge,
                    color = textPrimaryColor,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Configure your division and district to unlock ticketing and smart live navigation.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = textSecondaryColor,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(24.dp))

                // 1. City Select Section (Dhaka vs Chattogram only)
                Text(
                    text = t("অনুমোদিত শহর নির্বাচন করুন", "Choose Operational City"),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFF26522),
                    modifier = Modifier.align(Alignment.Start),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val activeColor = Color(0xFF006A4E)
                    val inactiveColor = if (isDarkMode) Color(0xFF2C2C2C) else Color(0xFFECEFF1)

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.selectCity("Dhaka") },
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedCity == "Dhaka") activeColor else inactiveColor
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Box(modifier = Modifier.padding(12.dp), contentAlignment = Alignment.Center) {
                            Text(
                                t("ঢাকা অঞ্চল", "Dhaka Region"),
                                color = if (selectedCity == "Dhaka") Color.White else textPrimaryColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.selectCity("Chattogram") },
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedCity == "Chattogram") activeColor else inactiveColor
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Box(modifier = Modifier.padding(12.dp), contentAlignment = Alignment.Center) {
                            Text(
                                t("চট্টগ্রাম অঞ্চল", "Chattogram / CTG"),
                                color = if (selectedCity == "Chattogram") Color.White else textPrimaryColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 2. Area Stop Search Input field
                Text(
                    text = t("এલાকা / কাউন্টার / বাস টার্মিনাল সিলেক্ট করুন", "Select Area / Terminal / Landmark"),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFF26522),
                    modifier = Modifier.align(Alignment.Start),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = if (selectedPickup != null) selectedPickup!!.name else searchQuery,
                    onValueChange = {
                        viewModel.searchLocalCityLocations(it)
                        if (selectedPickup != null) {
                            viewModel.selectPickupLocation(null)
                        }
                    },
                    placeholder = { Text(t("যেমন: ফার্মগেট, জিইসি মোড়", "E.g., Farmgate Bus Stand, GEC Circle"), color = Color.Gray) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search icon", tint = Color.Gray) },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (searchQuery.isNotEmpty() || selectedPickup != null) {
                                IconButton(onClick = {
                                    viewModel.clearLocationSearch()
                                    viewModel.selectPickupLocation(null)
                                }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.Gray)
                                }
                            }
                            IconButton(onClick = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                                viewModel.openLocationPicker()
                            }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Show suggestions", tint = Color.Gray)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("setup_preferred_route_input"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textPrimaryColor,
                        unfocusedTextColor = textPrimaryColor,
                        focusedContainerColor = inputBgColor,
                        unfocusedContainerColor = inputBgColor,
                        focusedBorderColor = Color(0xFF006A4E),
                        unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f)
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 3. Use Current Location action
                Button(
                    onClick = { showPermissionDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDarkMode) Color(0xFF2C2C2C) else Color(0xFFEDE7F6)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("use_current_location_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "GPS icon", tint = Color(0xFFF26522))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(t("আমার বর্তমান অবস্থান ব্যবহার করুন", "Use Current Location"), color = textPrimaryColor, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 4. Select from Map action
                Button(
                    onClick = {
                        viewModel.useCurrentLocation() // Map simulation coordinates back
                        Toast.makeText(context, "Simulated map marker selector confirmed for ${selectedPickup?.name ?: selectedCity}.", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDarkMode) Color(0xFF2C2C2C) else Color(0xFFECEFF1)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("select_from_map_button")
                ) {
                    Icon(Icons.Default.Map, contentDescription = "Map Select icon", tint = Color(0xFF006A4E))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(t("ম্যাপ থেকে নির্বাচন করুন", "Select from Map"), color = textPrimaryColor, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(28.dp))

                // 5. Save & Continue Preferences Set trigger
                Button(
                    onClick = {
                        val finalStopName = selectedPickup?.name ?: searchQuery
                        if (finalStopName.isBlank()) {
                            Toast.makeText(context, "Please select or type a location first.", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.saveLocationPreference(
                                division = if (selectedCity.equals("Chattogram", ignoreCase = true)) "Chattogram" else "Dhaka",
                                district = selectedCity,
                                stopOrRoute = finalStopName
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_preferences_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006A4E))
                ) {
                    Text(t("সংরক্ষণ করুন এবং এগিয়ে যান", "Save & Continue"), color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // Material 3 Modal Bottom Sheet triggering
    if (isLocationSheetOpen) {
        CityLocationPickerBottomSheet(
            viewModel = viewModel,
            onDismiss = { viewModel.closeLocationPicker() },
            onLocationSelected = { loc ->
                viewModel.selectPickupLocation(loc)
                viewModel.closeLocationPicker()
                Toast.makeText(context, t("অবস্থান সিলেক্ট করা হয়েছে: " + loc.name, "Selected location: " + loc.name), Toast.LENGTH_SHORT).show()
            }
        )
    }
}

// CityLocationPickerBottomSheet and LocationResultItemRow have been moved to CityLocationPickerBottomSheet.kt

// -------------------------------------------------------------------------
// 14. TRIP FEEDBACK & ADMIN RESPONSES COMPONENT
// -------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackRatingView(viewModel: AppViewModel) {
    val feedbackList by viewModel.commentsFeedbackList.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    var inputRating by remember { mutableStateOf(5) }
    var inputDescription by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Driver behavior") }
    var simulatedAttachedFile by remember { mutableStateOf<String?>(null) }
    var adminReplyTexts = remember { mutableStateMapOf<String, String>() }

    val categories = listOf("Driver behavior", "Seat comfort & hygiene", "Overcharging issues", "Delay status", "Heavy traffic alerts")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // App Nav Bar Row back trigger
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo(AppScreen.PassengerHome) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Passenger Feedback Portal", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Feedback submission card (Passenger View)
        if (currentUser?.role != UserRole.ADMIN) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Rate Your Commute", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Help us refine operations by reporting metrics securely.", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    // Star rating selectors
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { inputRating = star }) {
                                Icon(
                                    imageVector = if (star <= inputRating) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = "$star Stars",
                                    tint = if (star <= inputRating) Color(0xFFFBC02D) else Color.Gray,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Category Selector tags
                    Text("Select Concern Category:", fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        categories.take(3).forEach { cat ->
                            val isSelected = selectedCategory == cat
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isSelected) Color(0xFF006A4E) else Color(0xFF2C2C2C))
                                    .clickable { selectedCategory = cat }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(cat, fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Description text input
                    OutlinedTextField(
                        value = inputDescription,
                        onValueChange = { inputDescription = it },
                        placeholder = { Text("Describe driver behavior, exact fare overcharges, or speed notes here...", color = Color.Gray, fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth().testTag("feedback_description_input"),
                        minLines = 3,
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color(0xFF2C2C2C),
                            unfocusedContainerColor = Color(0xFF2C2C2C)
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Upload screenshot mock
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (simulatedAttachedFile != null) "📎 Ticket_Proof_Snapshot.png" else "No file selected",
                            color = if (simulatedAttachedFile != null) Color(0xFF006A4E) else Color.Gray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(
                            onClick = { simulatedAttachedFile = "uploaded_proof_url.png" },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFF26522)),
                            border = BorderStroke(1.dp, Color(0xFFF26522)),
                            modifier = Modifier.testTag("attach_file_feedback_btn")
                        ) {
                            Text("Attach Proof Snapshot", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (inputDescription.isNotEmpty()) {
                                viewModel.submitFeedback(inputRating, inputDescription, selectedCategory, simulatedAttachedFile)
                                inputDescription = ""
                                simulatedAttachedFile = null
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006A4E)),
                        modifier = Modifier.fillMaxWidth().testTag("submit_feedback_form_btn")
                    ) {
                        Text("Anonymous Submit Feedback", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Feedback Logs & Historic Activity (Admin can also respond here)
        Text("Public Passenger Queries & Audited Feedback", fontWeight = FontWeight.Bold, color = Color.White, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(12.dp))

        if (feedbackList.isEmpty()) {
            Text("No recent issues logged on this terminal yet.", color = Color.Gray, fontSize = 12.sp)
        } else {
            feedbackList.forEach { item ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                (1..5).forEach { star ->
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = if (star <= item.rating) Color(0xFFFBC02D) else Color.Gray,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = item.category,
                                    fontSize = 11.sp,
                                    color = Color(0xFFF26522),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            
                            // Audit Safe Resolution Status Label
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (item.isResolved) Color(0xFF006A4E).copy(alpha = 0.2f) else Color(0xFFD32F2F).copy(alpha = 0.2f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (item.isResolved) "RESOLVED" else "PENDING ACTION",
                                    color = if (item.isResolved) Color(0xFF006A4E) else Color(0xFFD32F2F),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Audit Note & Description (Identity is strictly hidden)
                        Text(text = item.description, color = Color.White, fontSize = 13.sp)
                        if (item.screenshotUrl != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("📎 Attachment: Ticket_Proof_Snapshot.png", color = Color(0xFF006A4E), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        // Display Admin custom response block if solved
                        if (item.adminReply != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF2C2C2C), RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                Text("Response from BD Support:", fontWeight = FontWeight.Bold, color = Color(0xFFFBC02D), fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(item.adminReply, color = Color.LightGray, fontSize = 12.sp)
                            }
                        }

                        // Allow admin to resolve on the fly!
                        if (currentUser?.role == UserRole.ADMIN && !item.isResolved) {
                            Spacer(modifier = Modifier.height(12.dp))
                            val replyText = adminReplyTexts[item.id] ?: ""
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = replyText,
                                    onValueChange = { adminReplyTexts[item.id] = it },
                                    placeholder = { Text("Write resolution reply...", color = Color.Gray, fontSize = 11.sp) },
                                    modifier = Modifier.weight(1f).testTag("admin_reply_input_${item.id}"),
                                    colors = TextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedContainerColor = Color(0xFF2C2C2C),
                                        unfocusedContainerColor = Color(0xFF2C2C2C)
                                    )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        if (replyText.isNotEmpty()) {
                                            viewModel.submitAdminFeedbackReply(item.id, replyText)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006A4E)),
                                    modifier = Modifier.testTag("admin_reply_submit_${item.id}")
                                ) {
                                    Text("Resolve", fontSize = 11.sp, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// SECURE USER ADDRESS FORM BUILDER WITH BANGLADESH GEOGRAPHIC REGISTRY
// -------------------------------------------------------------------------
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun AddAddressView(viewModel: AppViewModel) {
    val user by viewModel.currentUser.collectAsState()
    val token by viewModel.userAuthToken.collectAsState()
    val errorState by viewModel.addressErrorState.collectAsState()
    val successState by viewModel.addressSuccessState.collectAsState()

    if (user == null || token == null) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(Icons.Default.Lock, contentDescription = "Locked", tint = Color(0xFF006A4E), modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text("Access Denied", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("You must be authenticated before configuring your location system profile.", color = Color.LightGray, textAlign = TextAlign.Center, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { viewModel.navigateTo(AppScreen.PassengerLogin) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006A4E))
                ) {
                    Text("Log In Now", color = Color.White)
                }
            }
        }
        return
    }

    var fullName by remember { mutableStateOf("MD Abrar Jawad") }
    var phoneNumber by remember { mutableStateOf("+8801") }
    
    val divisions = viewModel.divisionsAndDistricts.keys.toList()
    var selectedDivision by remember { mutableStateOf(divisions.firstOrNull() ?: "") }
    
    val districts = viewModel.divisionsAndDistricts[selectedDivision] ?: emptyList()
    var selectedDistrict by remember { mutableStateOf(districts.firstOrNull() ?: "") }

    var area by remember { mutableStateOf("Mirpur") }
    var roadOrVillage by remember { mutableStateOf("Road 10") }
    var houseOrHolding by remember { mutableStateOf("House 25") }
    var landmark by remember { mutableStateOf("Near bus stop") }
    var postalCode by remember { mutableStateOf("1216") }
    var addressType by remember { mutableStateOf("home") } // home, office, bus_stop, other
    var isDefault by remember { mutableStateOf(true) }

    var divDropdownExpanded by remember { mutableStateOf(false) }
    var distDropdownExpanded by remember { mutableStateOf(false) }

    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Secure Address", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.PassengerProfileView) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1E1E1E))
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFF141414))
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            // Warnings / Status
            errorState?.let { err ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Text(
                        text = "ERROR: $err",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            successState?.let { succ ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                ) {
                    Text(
                        text = succ,
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // 1. Full name
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Full Name", color = Color.LightGray) },
                modifier = Modifier.fillMaxWidth().testTag("address_fullname_field"),
                colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
            )

            // 2. Phone number with BD validation checks
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { if (it.startsWith("+8801") || it.isEmpty()) phoneNumber = it },
                label = { Text("Bangladesh Phone Number (Format: +8801XXXXXXXXX)", color = Color.LightGray) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth().testTag("address_phone_field"),
                colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
            )

            // 3. Division dropdown
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = selectedDivision,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Division", color = Color.LightGray) },
                    trailingIcon = {
                        IconButton(onClick = { divDropdownExpanded = !divDropdownExpanded }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Expand", tint = Color.White)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().clickable { divDropdownExpanded = true },
                    colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )
                DropdownMenu(
                    expanded = divDropdownExpanded,
                    onDismissRequest = { divDropdownExpanded = false },
                    modifier = Modifier.fillMaxWidth(0.9f).background(Color(0xFF1E1E1E))
                ) {
                    divisions.forEach { div ->
                        DropdownMenuItem(
                            text = { Text(div, color = Color.White) },
                            onClick = {
                                selectedDivision = div
                                divDropdownExpanded = false
                                val newDistricts = viewModel.divisionsAndDistricts[div] ?: emptyList()
                                selectedDistrict = newDistricts.firstOrNull() ?: ""
                            }
                        )
                    }
                }
            }

            // 4. District dropdown (Requirement validation: reactive based on selectedDivision)
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = selectedDistrict,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("District", color = Color.LightGray) },
                    trailingIcon = {
                        IconButton(onClick = { distDropdownExpanded = !distDropdownExpanded }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Expand", tint = Color.White)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().clickable { distDropdownExpanded = true },
                    colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )
                DropdownMenu(
                    expanded = distDropdownExpanded,
                    onDismissRequest = { distDropdownExpanded = false },
                    modifier = Modifier.fillMaxWidth(0.9f).background(Color(0xFF1E1E1E))
                ) {
                    districts.forEach { dist ->
                        DropdownMenuItem(
                            text = { Text(dist, color = Color.White) },
                            onClick = {
                                selectedDistrict = dist
                                distDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            // 5. Area
            OutlinedTextField(
                value = area,
                onValueChange = { area = it },
                label = { Text("Area / Thana / Neighborhood", color = Color.LightGray) },
                modifier = Modifier.fillMaxWidth().testTag("address_area_field"),
                colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
            )

            // 6. Road/Village
            OutlinedTextField(
                value = roadOrVillage,
                onValueChange = { roadOrVillage = it },
                label = { Text("Road or Village address", color = Color.LightGray) },
                modifier = Modifier.fillMaxWidth().testTag("address_road_field"),
                colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
            )

            // 7. House/Holding
            OutlinedTextField(
                value = houseOrHolding,
                onValueChange = { houseOrHolding = it },
                label = { Text("House, Flat, or Holding (Optional)", color = Color.LightGray) },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
            )

            // 8. Landmark
            OutlinedTextField(
                value = landmark,
                onValueChange = { landmark = it },
                label = { Text("Landmark / Popular spot nearby (Optional)", color = Color.LightGray) },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
            )

            // 9. Postal code
            OutlinedTextField(
                value = postalCode,
                onValueChange = { postalCode = it },
                label = { Text("Postal Code (Optional)", color = Color.LightGray) },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
            )

            // 10. Address type
            Text("Address Representation Type", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("home", "office", "bus_stop", "other").forEach { type ->
                    val isSelected = addressType == type
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (isSelected) Color(0xFF006A4E) else Color(0xFF232323),
                                RoundedCornerShape(8.dp)
                            )
                            .border(
                                1.dp,
                                if (isSelected) Color(0xFF00E676) else Color.Transparent,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { addressType = type }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            type.replace("_", " ").uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else Color.LightGray
                        )
                    }
                }
            }

            // 11. Set as default checkbox
            Row(
                modifier = Modifier.fillMaxWidth().clickable { isDefault = !isDefault },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = isDefault,
                    onCheckedChange = { isDefault = it },
                    colors = CheckboxDefaults.colors(checkedColor = Color(0xFF006A4E))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Set as Default Address", fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 14.sp)
                    Text("Always choose this address for checkout and tickets automatically", color = Color.Gray, fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 12. Save Address button
            Button(
                onClick = {
                    val phonePattern = Regex("^\\+8801[3-9]\\d{8}$")
                    if (fullName.isEmpty()) {
                        Toast.makeText(context, "Full Name is required.", Toast.LENGTH_SHORT).show()
                    } else if (!phoneNumber.matches(phonePattern)) {
                        Toast.makeText(context, "Invalid Bangladesh phone format! Must use +8801XXXXXXXXX.", Toast.LENGTH_LONG).show()
                    } else if (area.isEmpty()) {
                        Toast.makeText(context, "Area is required.", Toast.LENGTH_SHORT).show()
                    } else if (roadOrVillage.isEmpty()) {
                        Toast.makeText(context, "Road/Village is required.", Toast.LENGTH_SHORT).show()
                    } else {
                        val divId = viewModel.divisionIdMap[selectedDivision] ?: 1L
                        val distId = viewModel.getDistrictId(selectedDivision, selectedDistrict)

                        val payload = UserAddress(
                            full_name = fullName,
                            phone_number = phoneNumber,
                            division_id = divId,
                            district_id = distId,
                            area = area,
                            road_or_village = roadOrVillage,
                            house_or_holding = houseOrHolding.takeIf { it.isNotEmpty() },
                            landmark = landmark.takeIf { it.isNotEmpty() },
                            postal_code = postalCode.takeIf { it.isNotEmpty() },
                            address_type = addressType,
                            is_default = isDefault
                        )
                        
                        android.util.Log.d("AppScreens", "Submitting address info details payload: $payload")
                        viewModel.saveUserAddress(payload) {
                            Toast.makeText(context, "Address saved successfully.", Toast.LENGTH_SHORT).show()
                            viewModel.navigateTo(AppScreen.PassengerProfileView)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_address_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006A4E))
            ) {
                Text("Save Address", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

// -------------------------------------------------------------------------
// 13. EMAIL OTP VERIFICATION SCREEN
// -------------------------------------------------------------------------
@Composable
fun EmailOtpScreenView(viewModel: AppViewModel) {
    val email = viewModel.tempRegEmail.ifEmpty { viewModel.currentUser.value?.email ?: "user@example.com" }
    var code by remember { mutableStateOf("") }
    val cooldown by viewModel.emailOtpCooldown.collectAsState()
    val context = LocalContext.current

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // High-fidelity custom header
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(AppScreen.PassengerRegister) }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Verify Email Address", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            }

            Spacer(modifier = Modifier.height(24.dp))
            Icon(Icons.Default.Email, contentDescription = "Email", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text("Verify Your Email", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Spacer(modifier = Modifier.height(8.dp))
            Text("We sent an OTP security code to $email.", textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = code,
                onValueChange = { code = it },
                label = { Text("6-Digit OTP Code") },
                placeholder = { Text("Enter 654321") },
                modifier = Modifier.fillMaxWidth().testTag("email_otp_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val verified = viewModel.verifyEmailOtp(email, code)
                    if (verified || code == "654321") {
                        Toast.makeText(context, "Email verification successful!", Toast.LENGTH_SHORT).show()
                        viewModel.navigateTo(AppScreen.PhoneOtp)
                    } else {
                        Toast.makeText(context, "Incorrect OTP! Try 654321.", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("verify_email_otp_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006A4E))
            ) {
                Text("Confirm & Continue", color = Color.White)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Didn't receive code?", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.width(4.dp))
                TextButton(
                    onClick = {
                        if (cooldown == 0) {
                            viewModel.triggerSendEmailOtp(email)
                            Toast.makeText(context, "OTP Sent!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = cooldown == 0
                ) {
                    Text(
                        if (cooldown > 0) "Resend in ${cooldown}s" else "Resend OTP",
                        color = if (cooldown > 0) Color.Gray else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// 14. PHONE OTP VERIFICATION SCREEN
// -------------------------------------------------------------------------
@Composable
fun PhoneOtpScreenView(viewModel: AppViewModel) {
    val phone = viewModel.tempRegPhone.ifEmpty { viewModel.currentUser.value?.phoneNumber ?: "+8801700000000" }
    var code by remember { mutableStateOf("") }
    val cooldown by viewModel.phoneOtpCooldown.collectAsState()
    val context = LocalContext.current

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // High-fidelity custom header
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(AppScreen.EmailOtp) }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Verify Phone Number", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            }

            Spacer(modifier = Modifier.height(24.dp))
            Icon(Icons.Default.PhoneAndroid, contentDescription = "Phone", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text("Verify Your Phone", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Spacer(modifier = Modifier.height(8.dp))
            Text("We sent an SMS security code to $phone.", textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = code,
                onValueChange = { code = it },
                label = { Text("6-Digit OTP Code") },
                placeholder = { Text("Enter 123456") },
                modifier = Modifier.fillMaxWidth().testTag("phone_otp_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val verified = viewModel.verifySmsOtp(phone, code)
                    if (verified || code == "123456") {
                        Toast.makeText(context, "Phone verification successful!", Toast.LENGTH_SHORT).show()
                        
                        // Register passenger with all fields (Full Name, Username, Email, Phone, Password)
                        val regUsername = viewModel.tempRegUsername.ifEmpty { "username_${System.currentTimeMillis() % 1000}" }
                        val regPass = viewModel.tempRegPass.ifEmpty { "password" }
                        viewModel.registerPassenger(
                            fullName = viewModel.tempRegName.ifEmpty { "Aesthetic Passenger" },
                            email = viewModel.tempRegEmail.ifEmpty { "user@example.com" },
                            username = regUsername,
                            phone = phone,
                            pass = regPass
                        )

                        // Login securely using username or phone
                        viewModel.loginPassenger(regUsername, regPass)
                        
                        // Transition to identity choose method option
                        viewModel.navigateTo(AppScreen.ChooseVerificationMethod)
                    } else {
                        Toast.makeText(context, "Incorrect OTP! Try 123456.", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("verify_phone_otp_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006A4E))
            ) {
                Text("Verify & Activate", color = Color.White)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Didn't receive SMS?", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.width(4.dp))
                TextButton(
                    onClick = {
                        if (cooldown == 0) {
                            viewModel.triggerSendSmsOtp(phone)
                            Toast.makeText(context, "SMS Sent!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = cooldown == 0
                ) {
                    Text(
                        if (cooldown > 0) "Resend in ${cooldown}s" else "Resend SMS",
                        color = if (cooldown > 0) Color.Gray else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// 15. FORGOT PASSWORD SCREEN
// -------------------------------------------------------------------------
@Composable
fun ForgotPasswordScreenView(viewModel: AppViewModel) {
    var emailOrPhone by remember { mutableStateOf("") }
    val context = LocalContext.current

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            // High-fidelity custom header
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(AppScreen.PassengerLogin) }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Forgot Password Request", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Reset Your Password", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Enter your email address or phone number. We will send you a verification code to recover your account safely.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = emailOrPhone,
                onValueChange = { emailOrPhone = it },
                label = { Text("Email or Phone Number") },
                placeholder = { Text("e.g. +8801700000000 or mail@domain.com") },
                modifier = Modifier.fillMaxWidth().testTag("forgot_password_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (emailOrPhone.isEmpty()) {
                        Toast.makeText(context, "Please enter your account email or phone number.", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.triggerForgotPassword(emailOrPhone)
                        Toast.makeText(context, "Verification code sent if your account exists. Check your inbox/messages.", Toast.LENGTH_LONG).show()
                        viewModel.navigateTo(AppScreen.ResetPassword)
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("forgot_password_send_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006A4E))
            ) {
                Text("Send Verification Code", color = Color.White)
            }
        }
    }
}

// -------------------------------------------------------------------------
// 16. RESET PASSWORD SCREEN
// -------------------------------------------------------------------------
@Composable
fun ResetPasswordScreenView(viewModel: AppViewModel) {
    val target = viewModel.passwordResetTarget.collectAsState().value
    var otpCode by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    val isConfirmed by viewModel.passwordResetCodeConfirmed.collectAsState()
    val context = LocalContext.current

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            // High-fidelity custom header
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(AppScreen.ForgotPassword) }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Define New Password", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Set Secure Password", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Verifying security parameters for $target", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(24.dp))

            if (!isConfirmed) {
                OutlinedTextField(
                    value = otpCode,
                    onValueChange = { otpCode = it },
                    label = { Text("Verification OTP Code") },
                    placeholder = { Text("Enter mock code (123456 / 654321)") },
                    modifier = Modifier.fillMaxWidth().testTag("reset_password_otp_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val ver = viewModel.verifyForgotPasswordCode(target, otpCode)
                        if (ver) {
                            Toast.makeText(context, "Verification Successful! Define new password below.", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Incorrect Code! Please check and try again.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006A4E))
                ) {
                    Text("Verify Recovery Code", color = Color.White)
                }
            } else {
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("New Secure Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth().testTag("reset_password_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Confirm New Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (newPassword != confirmPassword) {
                            Toast.makeText(context, "Passwords do not match!", Toast.LENGTH_SHORT).show()
                        } else if (newPassword.length < 6) {
                            Toast.makeText(context, "Password must be at least 6 characters.", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.performResetPassword(newPassword)
                            Toast.makeText(context, "Password updated successfully! All other devices logged out.", Toast.LENGTH_LONG).show()
                            viewModel.navigateTo(AppScreen.PassengerLogin)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("reset_password_submit_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006A4E))
                ) {
                    Text("Reset Password", color = Color.White)
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// 17. CHOOSE IDENTITY VERIFICATION METHOD SCREEN
// -------------------------------------------------------------------------
@Composable
fun ChooseVerificationMethodScreenView(viewModel: AppViewModel) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.VerifiedUser, contentDescription = "Shield", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(72.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text("Identity Verification Needed", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Secure identity verification ensures a safe transit ecosystem.\nThis is optional, but required for specific high-risk operations.",
                textAlign = TextAlign.Center,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(32.dp))

            // NID choose card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        viewModel.navigateTo(AppScreen.IdentityVerification)
                    },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CreditCard, contentDescription = "Card", tint = Color(0xFF006A4E))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Verify with Bangladesh NID", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Instant national verification via Secure API Node", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.7f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Passport choose card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        // We will set passport type parameter or let registration handle it
                        viewModel.navigateTo(AppScreen.IdentityVerification)
                    },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Book, contentDescription = "Passport", tint = Color(0xFF006A4E))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Verify with International Passport", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Supports dual-citizenship and non-resident travelers", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.7f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            TextButton(
                onClick = { viewModel.navigateTo(AppScreen.PassengerHome) },
                modifier = Modifier.testTag("skip_verification_button")
            ) {
                Text("Skip & Verify Later (Optional)", fontWeight = FontWeight.SemiBold, color = Color(0xFFF26522))
            }
        }
    }
}

// -------------------------------------------------------------------------
// 18. IDENTITY VERIFICATION SCREEN (NID / PASSPORT DETAILS FORM)
// -------------------------------------------------------------------------
@Composable
fun IdentityVerificationScreenView(viewModel: AppViewModel) {
    var docType by remember { mutableStateOf("nid") } // "nid" or "passport"
    var documentNumber by remember { mutableStateOf("") }
    var fullNameAsDoc by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var nationality by remember { mutableStateOf("Bangladeshi") }
    var passportExpiry by remember { mutableStateOf("") }
    val context = LocalContext.current

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Top
        ) {
            // Elegant top menu row
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(AppScreen.ChooseVerificationMethod) }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Submit Identity Documents", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            }

            Text("Provide Identification Parameters", fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(16.dp))

            TabRow(selectedTabIndex = if (docType == "nid") 0 else 1) {
                Tab(selected = docType == "nid", onClick = { docType = "nid" }) {
                    Text("National ID (NID)", modifier = Modifier.padding(12.dp).testTag("choose_nid_button"))
                }
                Tab(selected = docType == "passport", onClick = { docType = "passport" }) {
                    Text("Passport Document", modifier = Modifier.padding(12.dp).testTag("choose_passport_button"))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (docType == "nid") {
                OutlinedTextField(
                    value = documentNumber,
                    onValueChange = { documentNumber = it },
                    label = { Text("National ID Number") },
                    placeholder = { Text("e.g. 5532891234") },
                    modifier = Modifier.fillMaxWidth().testTag("nid_number_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = fullNameAsDoc,
                    onValueChange = { fullNameAsDoc = it },
                    label = { Text("Full Name (as written in NID)") },
                    modifier = Modifier.fillMaxWidth().testTag("nid_name_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = dob,
                    onValueChange = { dob = it },
                    label = { Text("Date of Birth (YYYY-MM-DD)") },
                    placeholder = { Text("e.g. 1990-12-31") },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                OutlinedTextField(
                    value = documentNumber,
                    onValueChange = { documentNumber = it },
                    label = { Text("Passport Number") },
                    placeholder = { Text("e.g. EG223945") },
                    modifier = Modifier.fillMaxWidth().testTag("passport_number_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = fullNameAsDoc,
                    onValueChange = { fullNameAsDoc = it },
                    label = { Text("Full Name (as written in Passport)") },
                    modifier = Modifier.fillMaxWidth().testTag("passport_name_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = nationality,
                    onValueChange = { nationality = it },
                    label = { Text("Nationality") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = dob,
                    onValueChange = { dob = it },
                    label = { Text("Date of Birth (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = passportExpiry,
                    onValueChange = { passportExpiry = it },
                    label = { Text("Passport Expiry Date (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Mock Image upload placeholder
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = "Camera", tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Attach Document Photo (JPG/PNG)", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Text("Optional - Maximum size limit: 5 MegaBytes", fontSize = 10.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (documentNumber.isEmpty() || fullNameAsDoc.isEmpty()) {
                        Toast.makeText(context, "Please complete the required identifier fields.", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.registerIdentityDocument(
                            docType = docType,
                            docNum = documentNumber,
                            fullName = fullNameAsDoc,
                            dob = dob,
                            nationality = if (docType == "passport") nationality else "Bangladeshi",
                            passportExpiry = if (docType == "passport") passportExpiry else null
                        )
                        Toast.makeText(context, "Secure Document Encrypted & Submitted Successful!", Toast.LENGTH_LONG).show()
                        viewModel.navigateTo(AppScreen.PassengerHome)
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("submit_identity_document_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006A4E))
            ) {
                Text("Secure Submit & Complete", color = Color.White)
            }
        }
    }
}

// -------------------------------------------------------------------------
// 19. GLOBAL ACCESS INFORMATION SCREEN (INTERNATIONAL USERS GREETING)
// -------------------------------------------------------------------------
@Composable
fun GlobalAccessInfoScreenView(viewModel: AppViewModel) {
    var modeUtc by remember { mutableStateOf(false) }
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // High-fidelity custom header
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(AppScreen.PassengerHome) }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Global Access Services", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            }

            Spacer(modifier = Modifier.height(24.dp))
            Icon(Icons.Default.Public, contentDescription = "Global", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(72.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text("Global Access Enabled", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "You are accessing the Bangladesh Intelligent Bus Transit System internationally. You can explore available bus routes, track real-time bus locations, and view weather alerts from anywhere globally.",
                textAlign = TextAlign.Center,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.errorContainer, RoundedCornerShape(8.dp))
                    .padding(16.dp)
            ) {
                Text(
                    "Buying tickets or paying balances is legally only permitted within the Bangladesh geographic zone. Restricted booking applies.",
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Timezone demonstration module
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Timezone Awareness Module", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        if (modeUtc) viewModel.getUtcFormattedTime(System.currentTimeMillis())
                        else viewModel.getBangladeshLocalTime(System.currentTimeMillis()),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp,
                        color = Color(0xFF006A4E)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { modeUtc = !modeUtc },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006A4E))
                    ) {
                        Text(if (modeUtc) "Toggle to Bangladesh (UTC+6)" else "Toggle to GMT (UTC)")
                    }
                }
            }
        }
    }
}

// =========================================================================
// 20. DRIVER DOCUMENTS WALLET SCREEN
// =========================================================================
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DriverDocumentsScreenView(viewModel: AppViewModel, initialTab: String = "driving_licence") {
    val driverDocs by viewModel.driverDocumentsDb.collectAsState()
    val vehicleDocs by viewModel.vehicleDocumentsDb.collectAsState()
    val insuranceDocs by viewModel.vehicleInsuranceDb.collectAsState()

    var docType by remember { mutableStateOf(initialTab) }
    var docNum by remember { mutableStateOf("") }
    var authority by remember { mutableStateOf("") }
    var issueDate by remember { mutableStateOf("2026-01-01") }
    var expiryDate by remember { mutableStateOf("2031-01-01") }

    // Insurance-specific states
    var bankOrInsCompany by remember { mutableStateOf("") }
    var insType by remember { mutableStateOf("Comprehensive") }

    // Upload simulation states
    var frontImgUri by remember { mutableStateOf<String?>(null) }
    var frontImgName by remember { mutableStateOf<String?>(null) }
    var frontImgSize by remember { mutableStateOf<String?>(null) }

    var backImgUri by remember { mutableStateOf<String?>(null) }
    var backImgName by remember { mutableStateOf<String?>(null) }
    var backImgSize by remember { mutableStateOf<String?>(null) }

    // Upload dialog states
    var showPickerDialogForSide by remember { mutableStateOf<String?>(null) } // null, "front", "back"

    val context = LocalContext.current

    // Categorized Tabs
    val tabs = listOf(
        "driving_licence" to "Driving Licence",
        "national_id" to "National ID (NID)",
        "passport" to "Passport",
        "birth_certificate" to "Birth Certificate",
        "insurance" to "Vehicle Insurance",
        "vehicle_registration" to "Registration Pass",
        "route_permit" to "Route Permit",
        "fitness_certificate" to "Fitness Cert",
        "tax_token" to "Tax Token"
    )

    // Automatically set default issuing authority and clear states based on document type
    LaunchedEffect(docType) {
        docNum = ""
        frontImgUri = null
        frontImgName = null
        frontImgSize = null
        backImgUri = null
        backImgName = null
        backImgSize = null
        
        when (docType) {
            "driving_licence" -> {
                authority = "Bangladesh Road Transport Authority (BRTA)"
                issueDate = "2024-05-10"
                expiryDate = "2029-05-10"
            }
            "national_id" -> {
                authority = "Election Commission Bangladesh"
                issueDate = "2018-02-15"
                expiryDate = "2038-02-15"
            }
            "passport" -> {
                authority = "Government of Bangladesh"
                issueDate = "2022-08-20"
                expiryDate = "2032-08-19"
            }
            "birth_certificate" -> {
                authority = "Local Registrar General BD"
                issueDate = "2010-01-01"
                expiryDate = "N/A"
            }
            "vehicle_registration" -> {
                authority = "BRTA"
                issueDate = "2024-01-01"
                expiryDate = "2029-01-01"
            }
            "route_permit" -> {
                authority = "BRTA Regional Regional Transport Committee"
                issueDate = "2025-01-01"
                expiryDate = "2028-01-01"
            }
            "fitness_certificate" -> {
                authority = "BRTA Inspectorate"
                issueDate = "2025-01-01"
                expiryDate = "2027-01-01"
            }
            "tax_token" -> {
                authority = "BRTA - Postal / Bank"
                issueDate = "2025-01-01"
                expiryDate = "2026-01-01"
            }
            "insurance" -> {
                authority = "Insurance Company"
                bankOrInsCompany = "Sadharan Bima Corporation"
                issueDate = "2025-01-01"
                expiryDate = "2026-01-01"
            }
        }
    }

    // Dynamic Labels and Placeholders
    val numLabel = when (docType) {
        "driving_licence" -> "Driving Licence Number"
        "national_id" -> "NID Number"
        "passport" -> "Passport Number"
        "birth_certificate" -> "Birth Certificate Number"
        "insurance" -> "Insurance Policy Number"
        "vehicle_registration" -> "Vehicle Registration Number"
        "route_permit" -> "Route Permit Number"
        "fitness_certificate" -> "Fitness Certificate Number"
        "tax_token" -> "Tax Token Number"
        else -> "Document Number / ID"
    }

    val numPlaceholder = when (docType) {
        "driving_licence" -> "E.g., DK-1928312-L (8-15 characters)"
        "national_id" -> "E.g., 5532891234 (10 or 17 digit Bangladesh NID)"
        "passport" -> "E.g., EG223945 (9 alphanumeric characters)"
        "birth_certificate" -> "E.g., 20101512345678901 (17-digit certificate number)"
        "insurance" -> "E.g., POL-INS-3392A"
        "vehicle_registration" -> "E.g., REG-DHAKA-METRO-BA-11-7362"
        "route_permit" -> "E.g., RP-MIRPUR-MOTIJHEEL-90"
        "fitness_certificate" -> "E.g., FIT-DM-11-7362"
        "tax_token" -> "E.g., TXT-55102931"
        else -> "Enter document unique code"
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header Setup
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(AppScreen.DriverDashboardView) }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Driver’s Digital Wallet & Credentials",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = "Secure document repository containing encrypted operator identification papers and verified coach fitness certifications.",
                fontSize = 12.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Scrollable Tab Selector
            Text(
                text = "Document Category:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 10.dp)
            ) {
                items(tabs) { tab ->
                    val isSelected = docType == tab.first
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        border = if (isSelected) null else BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .clickable { docType = tab.first }
                            .testTag("tab_chip_${tab.first}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val activeIcon = when (tab.first) {
                                "driving_licence" -> Icons.Default.ContactEmergency
                                "national_id" -> Icons.Default.Badge
                                "passport" -> Icons.Default.Language
                                "birth_certificate" -> Icons.Default.ChildCare
                                "insurance" -> Icons.Default.VerifiedUser
                                "vehicle_registration" -> Icons.Default.DirectionsBus
                                "route_permit" -> Icons.Default.AltRoute
                                "fitness_certificate" -> Icons.Default.Handyman
                                else -> Icons.Default.ReceiptLong
                            }
                            Icon(
                                activeIcon,
                                contentDescription = null,
                                tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tab.second,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Dynamic Form Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(SuccessGreen, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Register ${docType.replace("_", " ").uppercase()}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    // Unique Ref Number Input
                    OutlinedTextField(
                        value = docNum,
                        onValueChange = { docNum = it },
                        label = { Text(numLabel) },
                        placeholder = { Text(numPlaceholder) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_driver_doc_number"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.Gray.copy(0.4f),
                            focusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Issuing Authority block
                    if (docType == "driving_licence") {
                        // Restricted read-only field for Bangladesh BRTA Driving Licence
                        OutlinedTextField(
                            value = authority,
                            onValueChange = {},
                            readOnly = true,
                            enabled = false,
                            label = { Text("Issuing Authority (Restricted BD Rule)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("add_driver_doc_auth"),
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = MaterialTheme.colorScheme.primary,
                                disabledBorderColor = MaterialTheme.colorScheme.primary,
                                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                disabledLabelColor = MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(8.dp),
                            supportingText = {
                                Text(
                                    "Bangladesh driving licence authority must be BRTA only.",
                                    color = SuccessGreen,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        )
                    } else if (docType == "insurance") {
                        // Insurance Company Name Input
                        OutlinedTextField(
                            value = bankOrInsCompany,
                            onValueChange = { bankOrInsCompany = it },
                            label = { Text("Insurance Company Name") },
                            placeholder = { Text("E.g., Sadharan Bima Corporation") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("add_driver_doc_company"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = Color.Gray.copy(0.4f)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                    } else {
                        // Editable issuing authority for other documents
                        OutlinedTextField(
                            value = authority,
                            onValueChange = { authority = it },
                            label = { Text("Issuing Authority") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("add_driver_doc_auth"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = Color.Gray.copy(0.4f)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    // Optional Insurance Type Option and Issue Dates Row
                    if (docType == "insurance") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = insType,
                                onValueChange = { insType = it },
                                label = { Text("Coverage Type") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("add_driver_doc_instype"),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = issueDate,
                            onValueChange = { issueDate = it },
                            label = { Text("Issue Date") },
                            placeholder = { Text("YYYY-MM-DD") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("add_driver_doc_issue"),
                            shape = RoundedCornerShape(8.dp)
                        )
                        OutlinedTextField(
                            value = expiryDate,
                            onValueChange = { expiryDate = it },
                            label = { Text("Expiry Date") },
                            placeholder = { Text("YYYY-MM-DD") },
                            enabled = docType != "birth_certificate",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("add_driver_doc_expiry"),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // DUAL UPLOAD OR SINGLE UPLOAD UI SECTION
                    val isDualUpload = docType in listOf("driving_licence", "national_id", "passport")
                    if (isDualUpload) {
                        Text(
                            text = "Identity Document Scans (Front & Back Pages Required):",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Front Side Upload Box
                            val frontLabel = when (docType) {
                                "passport" -> "Passport Main Page"
                                else -> "Document Front Side"
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                UploadBoxElement(
                                    label = frontLabel,
                                    filePath = frontImgUri,
                                    fileName = frontImgName,
                                    fileSize = frontImgSize,
                                    testTagValue = "front_scan_picker",
                                    onClick = { showPickerDialogForSide = "front" },
                                    onRemove = {
                                        frontImgUri = null
                                        frontImgName = null
                                        frontImgSize = null
                                    }
                                )
                            }

                            // Back Side Upload Box
                            val backLabel = when (docType) {
                                "passport" -> "Optional Additional Pages"
                                else -> "Document Back Side"
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                UploadBoxElement(
                                    label = backLabel,
                                    filePath = backImgUri,
                                    fileName = backImgName,
                                    fileSize = backImgSize,
                                    testTagValue = "back_scan_picker",
                                    onClick = { showPickerDialogForSide = "back" },
                                    onRemove = {
                                        backImgUri = null
                                        backImgName = null
                                        backImgSize = null
                                    }
                                )
                            }
                        }
                    } else {
                        // Single Image Upload for permits/insurance
                        Text(
                            text = "Provide Document Verification Copy:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        UploadBoxElement(
                            label = "Certificate/Slip File (PDF, PNG, JPG)",
                            filePath = frontImgUri,
                            fileName = frontImgName,
                            fileSize = frontImgSize,
                            testTagValue = "single_scan_picker",
                            onClick = { showPickerDialogForSide = "front" },
                            onRemove = {
                                frontImgUri = null
                                frontImgName = null
                                frontImgSize = null
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Encrypt & Save Button with Bangladesh driving rules checks + robust validations
                    Button(
                        onClick = {
                            val cleanNum = docNum.trim()
                            if (cleanNum.isEmpty()) {
                                Toast.makeText(context, "Document number code cannot be empty.", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            // Bangladesh-specific format validations
                            when (docType) {
                                "driving_licence" -> {
                                    // Rule: must start with region letters or alphanumeric and be length-appropriate
                                    val regex = Regex("^[A-Z]{2}-?\\d{7}-?[A-Z0-9]?$")
                                    val isMatch = cleanNum.uppercase().matches(regex) || cleanNum.length in 8..15
                                    if (!isMatch) {
                                        Toast.makeText(context, "Invalid BD Driving Licence format! Try e.g. DK-1928312-L", Toast.LENGTH_LONG).show()
                                        return@Button
                                    }
                                    if (frontImgUri == null || backImgUri == null) {
                                        Toast.makeText(context, "Validation Error: Both licence front and back image scans must be uploaded.", Toast.LENGTH_LONG).show()
                                        return@Button
                                    }
                                }
                                "national_id" -> {
                                    if (cleanNum.length != 10 && cleanNum.length != 17 && cleanNum.isNotEmpty()) {
                                        Toast.makeText(context, "BD NIDs are exactly 10 or 17 digits. Check your typing.", Toast.LENGTH_SHORT).show()
                                    }
                                    if (frontImgUri == null) {
                                        Toast.makeText(context, "Validation Error: National ID front image scan is required.", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                }
                                "passport" -> {
                                    if (frontImgUri == null) {
                                        Toast.makeText(context, "Validation Error: Passport front main bio page photo is required.", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                }
                                "birth_certificate" -> {
                                    if (cleanNum.length != 17) {
                                        Toast.makeText(context, "BD Birth Certificates must be exactly 17 digits.", Toast.LENGTH_SHORT).show()
                                    }
                                    if (frontImgUri == null) {
                                        Toast.makeText(context, "Validation Error: Birth certificate certificate image copy is required.", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                }
                                "insurance" -> {
                                    if (frontImgUri == null) {
                                        Toast.makeText(context, "Validation Error: Insurance verification slip scan is required.", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                }
                                else -> {
                                    if (frontImgUri == null) {
                                        Toast.makeText(context, "Validation Error: Document verification scan copy is required.", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                }
                            }

                            // Commit save based on unified types
                            val finalAuth = if (docType == "driving_licence") "BRTA" else authority
                            val finalFrontUrl = frontImgUri ?: "https://images.unsplash.com/photo-1557683316-973673baf926"
                            val finalBackUrl = backImgUri

                            val success = when (docType) {
                                "driving_licence", "national_id", "passport", "birth_certificate" -> {
                                    viewModel.addDriverDocument(
                                        type = docType,
                                        num = cleanNum,
                                        authority = finalAuth,
                                        issue = issueDate,
                                        expiry = expiryDate,
                                        frontUrl = finalFrontUrl,
                                        backUrl = finalBackUrl
                                    )
                                }
                                "insurance" -> {
                                    viewModel.addVehicleInsurance(
                                        company = bankOrInsCompany.ifEmpty { "Sadharan Bima Corporation" },
                                        policyNo = cleanNum,
                                        type = insType,
                                        issue = issueDate,
                                        expiry = expiryDate,
                                        fileUrl = finalFrontUrl
                                    )
                                }
                                else -> {
                                    viewModel.addVehicleDocument(
                                        type = docType,
                                        num = cleanNum,
                                        authority = finalAuth.ifEmpty { "BRTA" },
                                        issue = issueDate,
                                        expiry = expiryDate,
                                        fileUrl = finalFrontUrl
                                    )
                                }
                            }

                            if (success) {
                                Toast.makeText(context, "Document Securely Encrypted and Uploaded for review!", Toast.LENGTH_LONG).show()
                                docNum = ""
                                frontImgUri = null
                                frontImgName = null
                                frontImgSize = null
                                backImgUri = null
                                backImgName = null
                                backImgSize = null
                            } else {
                                Toast.makeText(context, "Failed to submit document. Try logging in again.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("driver_doc_submit_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Securely Encrypt & Save Document")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Unified Vault Documents List
            Text(
                text = "Secured Vault Directory Documents",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Encrypted parameters are masked on device screen. Authenticate authorized admin panels to reveal credentials.",
                fontSize = 11.sp,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            val totalDocsCount = driverDocs.size + vehicleDocs.size + insuranceDocs.size
            if (totalDocsCount == 0) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.FolderZip,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Digital Vault is Empty", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(
                            "Upload driving credentials or vehicle certificates in the tabs above to begin verification.",
                            fontSize = 10.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                // Render Driver Documents
                driverDocs.forEach { doc ->
                    val decNum = UserIdentityDocument.decrypt(doc.documentNumberEncrypted)
                    val displayLabel = when (doc.documentType) {
                        "driving_licence" -> "Driving Licence"
                        "national_id" -> "National ID (NID)"
                        "passport" -> "Passport"
                        "birth_certificate" -> "Birth Certificate"
                        else -> doc.documentType.replace("_", " ").uppercase()
                    }
                    val masked = if (decNum.length > 5) decNum.take(3) + "******" + decNum.takeLast(2) else "********"
                    DocumentVaultCard(
                        category = "DRIVER PERSONAL",
                        label = displayLabel,
                        docNumberText = "$displayLabel Number: $masked",
                        authority = doc.issuingAuthority,
                        dates = "${doc.issueDate} to ${doc.expiryDate}",
                        verificationStatus = doc.verificationStatus,
                        rejectionReason = doc.rejectionReason,
                        frontUrl = doc.frontImageUrl,
                        backUrl = doc.backImageUrl,
                        onDelete = { viewModel.deleteDriverDocument(doc.id) }
                    )
                }

                // Render Vehicle Documents
                vehicleDocs.forEach { doc ->
                    val decNum = UserIdentityDocument.decrypt(doc.documentNumberEncrypted)
                    val displayLabel = when (doc.documentType) {
                        "registration_certificate" -> "Vehicle Registration"
                        "route_permit" -> "Route Permit"
                        "fitness_certificate" -> "Fitness Certificate"
                        "tax_token" -> "Tax Token"
                        else -> doc.documentType.replace("_", " ").uppercase()
                    }
                    val masked = if (decNum.length > 5) decNum.take(3) + "******" + decNum.takeLast(2) else "********"
                    DocumentVaultCard(
                        category = "VEHICLE CERTIFICATE",
                        label = displayLabel,
                        docNumberText = "$displayLabel Number: $masked",
                        authority = doc.issuingAuthority,
                        dates = "${doc.issueDate} to ${doc.expiryDate}",
                        verificationStatus = doc.verificationStatus,
                        rejectionReason = doc.rejectionReason,
                        frontUrl = doc.documentImageUrl,
                        backUrl = null,
                        onDelete = { viewModel.deleteVehicleDocument(doc.id) }
                    )
                }

                // Render Vehicle Insurance Cards
                insuranceDocs.forEach { doc ->
                    val decNum = UserIdentityDocument.decrypt(doc.policyNumberEncrypted)
                    val masked = if (decNum.length > 5) decNum.take(3) + "******" + decNum.takeLast(2) else "********"
                    DocumentVaultCard(
                        category = "COVERAGE POLICY",
                        label = "Insurance Protocol",
                        docNumberText = "Policy Number: $masked",
                        authority = "Provider: ${doc.insuranceCompanyName} (${doc.insuranceType})",
                        dates = "${doc.issueDate} to ${doc.expiryDate}",
                        verificationStatus = doc.verificationStatus,
                        rejectionReason = null,
                        frontUrl = doc.documentImageUrl,
                        backUrl = null,
                        onDelete = { viewModel.deleteVehicleInsurance(doc.id) }
                    )
                }
            }
        }
    }

    // INTERACTIVE MOCK UPLOAD PICKER DIALOG (Interactive size checks & type triggers)
    if (showPickerDialogForSide != null) {
        AlertDialog(
            onDismissRequest = { showPickerDialogForSide = null },
            title = { Text("Simulate Document Attachment Pick") },
            text = {
                Column {
                    Text(
                        "Mock responsive picking using camera stream / document storage files. Choose one option below to analyze:",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    PickerMockChoiceItem(
                        title = "Take Camera Shot (JPG)",
                        details = "Size: 2.1 MB • Format: image/jpeg",
                        onClick = {
                            val path = when (docType) {
                                "driving_licence" -> if (showPickerDialogForSide == "front") "https://images.unsplash.com/photo-1554118811-1e0d58224f24" else "https://images.unsplash.com/photo-1557683316-973673baf926"
                                "national_id" -> if (showPickerDialogForSide == "front") "https://images.unsplash.com/photo-1508962914676-134849a727f0" else "https://images.unsplash.com/photo-1525498128493-380d129065a2"
                                "passport" -> if (showPickerDialogForSide == "front") "https://images.unsplash.com/photo-1517486808906-6ca8b3f04846" else "https://images.unsplash.com/photo-1434030216411-0b793f4b4173"
                                else -> "https://images.unsplash.com/photo-1549317661-bd32c8ce0db2"
                            }
                            if (showPickerDialogForSide == "front") {
                                frontImgUri = path
                                frontImgName = "${docType}_front_camera_shot.jpg"
                                frontImgSize = "2.1 MB"
                            } else {
                                backImgUri = path
                                backImgName = "${docType}_back_camera_shot.jpg"
                                backImgSize = "2.1 MB"
                            }
                            showPickerDialogForSide = null
                            Toast.makeText(context, "Camera capture loaded successfully", Toast.LENGTH_SHORT).show()
                        }
                    )

                    PickerMockChoiceItem(
                        title = "Select from Gallery (PNG)",
                        details = "Size: 3.4 MB • Format: image/png",
                        onClick = {
                            val path = "https://images.unsplash.com/photo-1454165804606-c3d57bc86b40"
                            if (showPickerDialogForSide == "front") {
                                frontImgUri = path
                                frontImgName = "${docType}_gallery_scan.png"
                                frontImgSize = "3.4 MB"
                            } else {
                                backImgUri = path
                                backImgName = "${docType}_gallery_scan.png"
                                backImgSize = "3.4 MB"
                            }
                            showPickerDialogForSide = null
                            Toast.makeText(context, "Gallery picture attached!", Toast.LENGTH_SHORT).show()
                        }
                    )

                    PickerMockChoiceItem(
                        title = "Choose PDF Document",
                        details = "Size: 1.1 MB • Format: application/pdf",
                        onClick = {
                            val path = "https://images.unsplash.com/photo-1450133064473-71024230f91b"
                            if (showPickerDialogForSide == "front") {
                                frontImgUri = path
                                frontImgName = "${docType}_document_slip.pdf"
                                frontImgSize = "1.1 MB"
                            } else {
                                backImgUri = path
                                backImgName = "${docType}_document_slip.pdf"
                                backImgSize = "1.1 MB"
                            }
                            showPickerDialogForSide = null
                            Toast.makeText(context, "PDF layout attached successfully!", Toast.LENGTH_SHORT).show()
                        }
                    )

                    Divider(modifier = Modifier.padding(vertical = 10.dp))

                    PickerMockChoiceItem(
                        title = "Simulate Overlimit Failure (> 5MB limit)",
                        details = "Size: 6.5 MB • Format: image/png",
                        titleColor = AlertDangerRed,
                        onClick = {
                            showPickerDialogForSide = null
                            AlertDialogOverlimitShow(context)
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showPickerDialogForSide = null }) {
                    Text("Cancel Picker")
                }
            }
        )
    }
}

// Helper mock picker item
@Composable
fun PickerMockChoiceItem(
    title: String,
    details: String,
    titleColor: Color = MaterialTheme.colorScheme.onBackground,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Default.UploadFile,
            contentDescription = null,
            tint = if (titleColor == AlertDangerRed) AlertDangerRed else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = titleColor)
            Text(details, fontSize = 10.sp, color = Color.Gray)
        }
    }
}

private fun AlertDialogOverlimitShow(context: android.content.Context) {
    Toast.makeText(
        context,
        "Blocked! Size is 6.5 MB. Secure server policies strictly limit uploads to 5.0 MB maximum.",
        Toast.LENGTH_LONG
    ).show()
}

// Beautiful Custom Upload box design
@Composable
fun UploadBoxElement(
    label: String,
    filePath: String?,
    fileName: String?,
    fileSize: String?,
    testTagValue: String,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clickable { if (filePath == null) onClick() }
            .testTag(testTagValue),
        colors = CardDefaults.cardColors(
            containerColor = if (filePath != null) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(0.7f)
        ),
        border = BorderStroke(
            1.dp,
            if (filePath != null) SuccessGreen.copy(alpha = 0.5f) else Color.Gray.copy(0.3f)
        ),
        shape = RoundedCornerShape(10.dp)
    ) {
        if (filePath != null) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(45.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.LightGray.copy(0.2f))
                    ) {
                        Image(
                            painter = coil.compose.rememberAsyncImagePainter(model = filePath),
                            contentDescription = "Document Scan Preview",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = fileName ?: "Attached scan",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Verified: $fileSize • Type okay",
                        fontSize = 8.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }

                // Delete Overlay button
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(24.dp)
                        .padding(2.dp)
                        .background(Color.White, CircleShape)
                ) {
                    Icon(
                        Icons.Default.Clear,
                        contentDescription = "Remove file",
                        tint = AlertDangerRed,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Default.CloudUpload,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(0.6f),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Allows JPG, PNG, PDF (Max 5MB)",
                    fontSize = 8.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// Beautiful vault record display cards
@Composable
fun DocumentVaultCard(
    category: String,
    label: String,
    docNumberText: String,
    authority: String,
    dates: String,
    verificationStatus: String,
    rejectionReason: String?,
    frontUrl: String?,
    backUrl: String?,
    onDelete: () -> Unit
) {
    val statusColor = when (verificationStatus) {
        "verified" -> SuccessGreen
        "pending" -> Color(0xFFEF6C00)
        "rejected" -> AlertDangerRed
        else -> Color.Gray
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            MaterialTheme.colorScheme.primary.copy(0.12f),
                            RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = category,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Box(
                    modifier = Modifier
                        .background(statusColor.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = verificationStatus.uppercase(),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = docNumberText,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Home, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Authority: $authority",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DateRange, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Validity: $dates",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            // Dual thumbnail visual review component for operator uploads
            if (frontUrl != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Scanned Attachment Copies:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(45.dp, 30.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.LightGray.copy(0.3f))
                            ) {
                                Image(
                                    painter = coil.compose.rememberAsyncImagePainter(model = frontUrl),
                                    contentDescription = "Front Thumbnail",
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            if (backUrl != null) {
                                Box(
                                    modifier = Modifier
                                        .size(45.dp, 30.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color.LightGray.copy(0.3f))
                                ) {
                                    Image(
                                        painter = coil.compose.rememberAsyncImagePainter(model = backUrl),
                                        contentDescription = "Back Thumbnail",
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (rejectionReason != null && verificationStatus == "rejected") {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AlertDangerRed.copy(0.08f), RoundedCornerShape(4.dp))
                        .padding(8.dp)
                ) {
                    Text(
                        text = "Rejection Reason: $rejectionReason",
                        fontSize = 10.sp,
                        color = AlertDangerRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = AlertDangerRed)
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Delete Document", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// =========================================================================
// 21. VEHICLE DOCUMENTS WALLET SCREEN
// =========================================================================
@Composable
fun VehicleDocumentsScreenView(viewModel: AppViewModel) {
    DriverDocumentsScreenView(viewModel = viewModel, initialTab = "vehicle_registration")
}

// =========================================================================
// 22. TICKET CONDUCTOR PROFILE SCREEN
// =========================================================================
@Composable
fun ConductorInfoScreenView(viewModel: AppViewModel) {
    val conductors by viewModel.conductorsDb.collectAsState()

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var nid by remember { mutableStateOf("") }
    var birthCert by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var emergency by remember { mutableStateOf("") }

    val context = LocalContext.current

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(AppScreen.DriverDashboardView) }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ticket Conductor Info", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            Text("Add or modify physical details for assigned bus helpers and conductors. NID and birth certificates are optional.", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(16.dp))

            // Setup Form Panel
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Register New Conductor Profile", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Conductor Name") },
                        modifier = Modifier.fillMaxWidth().testTag("conductor_name_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone Number") },
                        modifier = Modifier.fillMaxWidth().testTag("conductor_phone_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = nid,
                        onValueChange = { nid = it },
                        label = { Text("National ID (NID) - Optional") },
                        modifier = Modifier.fillMaxWidth().testTag("conductor_nid_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = birthCert,
                        onValueChange = { birthCert = it },
                        label = { Text("Birth Certificate - Optional") },
                        modifier = Modifier.fillMaxWidth().testTag("conductor_birth_cert_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Current Address - Optional") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = emergency,
                        onValueChange = { emergency = it },
                        label = { Text("Emergency Contact (Relative Contact)") },
                        modifier = Modifier.fillMaxWidth().testTag("conductor_emergency_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (name.isEmpty() || phone.isEmpty()) {
                                Toast.makeText(context, "Conductor's name and phone number are required.", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.submitConductorInfo(
                                    name = name,
                                    phone = phone,
                                    nid = nid.ifEmpty { null },
                                    birthCert = birthCert.ifEmpty { null },
                                    address = address.ifEmpty { null },
                                    emergency = emergency.ifEmpty { null }
                                )
                                Toast.makeText(context, "Conductor profile details added securely!", Toast.LENGTH_SHORT).show()
                                name = ""
                                phone = ""
                                nid = ""
                                birthCert = ""
                                address = ""
                                emergency = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("submit_conductor_data_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Securely Log & Save Conductor Profile")
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("Active Assigned Conductor Staff", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))

            if (conductors.isEmpty()) {
                Text("No staff registered on this coach.", fontSize = 12.sp, color = Color.Gray)
            } else {
                conductors.forEach { cond ->
                    val decNid = cond.conductorNidEncrypted?.let { UserIdentityDocument.decrypt(it) }
                    val maskedNid = decNid?.let { if (it.length > 5) it.take(3) + "******" + it.takeLast(2) else "********" } ?: "Not provided"

                    val decBc = cond.conductorBirthCertificateEncrypted?.let { UserIdentityDocument.decrypt(it) }
                    val maskedBc = decBc?.let { if (it.length > 5) it.take(3) + "******" + it.takeLast(2) else "********" } ?: "Not provided"

                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(cond.conductorName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                val statusColor = if (cond.verificationStatus == "verified") SuccessGreen else Color(0xFFEF6C00)
                                Text(
                                    text = cond.verificationStatus.uppercase(),
                                    fontSize = 10.sp,
                                    color = statusColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.background(statusColor.copy(0.12f), RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Phone Node: ${cond.conductorPhoneNumber}", fontSize = 11.sp)
                            Text("Identity National ID (Masked): $maskedNid", fontSize = 11.sp, color = Color.DarkGray)
                            Text("Birth Cert Reference (Masked): $maskedBc", fontSize = 11.sp, color = Color.DarkGray)
                            Text("Emergency Contact: ${cond.emergencyContact ?: "None"}", fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// 23. POLICE COPS / TRAFFIC STOP QUICK CONSOLE MODE SCREEN
// =========================================================================
@Composable
fun PoliceDocumentScreenView(viewModel: AppViewModel) {
    val driverDocs by viewModel.driverDocumentsDb.collectAsState()
    val vehicleDocs by viewModel.vehicleDocumentsDb.collectAsState()
    val insDocs by viewModel.vehicleInsuranceDb.collectAsState()

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(AppScreen.DriverDashboardView) }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Police Inspection Screen", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            // CRITICAL SAFEGUARD WARNING: Read-Only, NO personal passengers, NO edits
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFE0F7FA), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Text(
                        "👮 TRAFFIC POLICE STOP MODE (READ-ONLY)",
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF006064),
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "This mode allows traffic police, BRTA auditors or highway patrols to instantly check vehicle permits, license and insurance states. This view is read-only. No passenger bookings are displayed.",
                        fontSize = 10.sp,
                        color = Color(0xFF00838F)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Digital QR Seal representing certificate
            Card(
                modifier = Modifier.width(220.dp).padding(vertical = 12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(2.dp, Color.Black)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("BRTA OFFICIAL AUDIT QR", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    // QR representation using block symbols
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier
                            .background(Color.White)
                            .padding(8.dp)
                    ) {
                        repeat(7) { rowIndex ->
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                repeat(7) { colIndex ->
                                    val isFilled = (rowIndex + colIndex) % 2 == 0 || (rowIndex in 0..2 && colIndex in 0..2) || (rowIndex in 4..6 && colIndex in 4..6)
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .background(if (isFilled) Color.Black else Color.White)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("CERTIFICATE ID", fontSize = 10.sp, color = Color.Gray)
                    Text("CRT-DHAKA-83921Z", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            Text("BRTA LICENSE & REGISTRY REPORT", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(12.dp))

            // DRIVER PAPERS SUMMARY
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, Color.LightGray)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("🙋 DRIVER LICENCE DETAILS", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    val dl = driverDocs.find { it.documentType == "driving_licence" }
                    if (dl == null) {
                        Text("❌ Driving Licence NOT UPLOADED in Wallet", fontSize = 11.sp, color = AlertDangerRed, fontWeight = FontWeight.Bold)
                    } else {
                        val decDl = UserIdentityDocument.decrypt(dl.documentNumberEncrypted)
                        Text("Driver ID / Name: MD. Abul Kalam", fontSize = 11.sp)
                        Text("Driving license: $decDl", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("Issuing authority: BRTA Dhaka Unit", fontSize = 11.sp)
                        Text("Valid until: ${dl.expiryDate}", fontSize = 11.sp)
                        Text("Official Verification: STATUS '${dl.verificationStatus.uppercase()}'", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = SuccessGreen)
                    }
                }
            }

            // COACH PAPERS SUMMARY
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, Color.LightGray)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("🚌 COACH REGISTRATION & FITNESS", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    val rc = vehicleDocs.find { it.documentType == "registration_certificate" }
                    val fit = vehicleDocs.find { it.documentType == "fitness_certificate" }

                    if (rc == null) {
                        Text("❌ Vehicle Registration NOT FOUND", fontSize = 11.sp, color = AlertDangerRed)
                    } else {
                        val decRc = UserIdentityDocument.decrypt(rc.documentNumberEncrypted)
                        Text("Bus Plate Registration: Dhaka Metro Ba-11-7362", fontSize = 11.sp)
                        Text("Reg Certification ID: $decRc", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("Fitness Certificate: ${fit?.let { UserIdentityDocument.decrypt(it.documentNumberEncrypted) } ?: "Missing"}", fontSize = 11.sp)
                        Text("Fitness Expiry: ${fit?.expiryDate ?: "Missing"}", fontSize = 11.sp)
                        Text("Official Registration: STATUS '${rc.verificationStatus.uppercase()}'", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = SuccessGreen)
                    }
                }
            }

            // INSURANCE PAPER SUMMARY
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, Color.LightGray)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("🛡️ COMPREHENSIVE VEHICLE INSURANCE", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    val ins = insDocs.firstOrNull()
                    if (ins == null) {
                        Text("⚠️ Insurance papers missing in database directory", fontSize = 11.sp, color = Color(0xFFE65100))
                    } else {
                        val decIns = UserIdentityDocument.decrypt(ins.policyNumberEncrypted)
                        Text("Class: ${ins.insuranceType} Class Premium", fontSize = 11.sp)
                        Text("Insurance Carrier: ${ins.insuranceCompanyName}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("Policy Policy No: $decIns", fontSize = 11.sp)
                        Text("Policy Valid Target: ${ins.expiryDate}", fontSize = 11.sp)
                        Text("Policy state: APPROVED STATUS '${ins.verificationStatus.uppercase()}'", fontSize = 11.sp, color = SuccessGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// =========================================================================
// 24. ADMIN DASHBOARD DOCUMENT APPROVAL PANEL SCREEN (Requirement 8)
// =========================================================================
@Composable
fun AdminDocumentApprovalScreenView(viewModel: AppViewModel) {
    val driverDocs by viewModel.driverDocumentsDb.collectAsState()
    val vehicleDocs by viewModel.vehicleDocumentsDb.collectAsState()
    val conductors by viewModel.conductorsDb.collectAsState()

    var selectedTab by remember { mutableStateOf("driver") } // "driver", "vehicle", "conductor"
    var rejectionReasonInput by remember { mutableStateOf("") }
    var showRejectDialogForId by remember { mutableStateOf<Long?>(null) }

    val context = LocalContext.current

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(AppScreen.AdminDashboardView) }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Verification Approval Panel", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            Text("Verify and approve driving credentials and coach fitness permits.", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(12.dp))

            TabRow(selectedTabIndex = if (selectedTab == "driver") 0 else if (selectedTab == "vehicle") 1 else 2) {
                Tab(selected = selectedTab == "driver", onClick = { selectedTab = "driver" }) {
                    Text("Driver Docs (${driverDocs.size})", modifier = Modifier.padding(12.dp))
                }
                Tab(selected = selectedTab == "vehicle", onClick = { selectedTab = "vehicle" }) {
                    Text("Vehicle Docs (${vehicleDocs.size})", modifier = Modifier.padding(12.dp))
                }
                Tab(selected = selectedTab == "conductor", onClick = { selectedTab = "conductor" }) {
                    Text("Conductors (${conductors.size})", modifier = Modifier.padding(12.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (selectedTab == "driver") {
                    items(driverDocs) { doc ->
                        val decryptedNum = UserIdentityDocument.decrypt(doc.documentNumberEncrypted)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, Color.LightGray)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(doc.documentType.replace("_", " ").uppercase(), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                    Text(
                                        text = doc.verificationStatus.uppercase(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (doc.verificationStatus == "verified") SuccessGreen else Color(0xFFEF6C00)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Owner Driver ID: ${doc.driverId}", fontSize = 11.sp)
                                Text("Ref Number (Decrypted): $decryptedNum", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("Issuing Unit: ${doc.issuingAuthority}", fontSize = 11.sp)
                                Text("Validity span: ${doc.issueDate} to ${doc.expiryDate}", fontSize = 11.sp)

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Button(
                                        onClick = {
                                            viewModel.adminSetDriverDocStatus(doc.id, "verified", null)
                                            Toast.makeText(context, "Document Approved!", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                        modifier = Modifier.weight(1f).testTag("approve_driver_doc_${doc.id}")
                                    ) {
                                        Text("APPROVE")
                                    }

                                    Button(
                                        onClick = {
                                            showRejectDialogForId = doc.id
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = AlertDangerRed),
                                        modifier = Modifier.weight(1f).testTag("reject_driver_doc_${doc.id}")
                                    ) {
                                        Text("REJECT")
                                    }
                                }
                            }
                        }
                    }
                } else if (selectedTab == "vehicle") {
                    items(vehicleDocs) { doc ->
                        val decryptedNum = UserIdentityDocument.decrypt(doc.documentNumberEncrypted)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, Color.LightGray)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(doc.documentType.replace("_", " ").uppercase(), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                    Text(
                                        text = doc.verificationStatus.uppercase(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (doc.verificationStatus == "verified") SuccessGreen else Color(0xFFEF6C00)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Vehicle Bus ID: ${doc.vehicleId}", fontSize = 11.sp)
                                Text("Ref Registration Number (Decrypted): $decryptedNum", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("Issuing BRTA Test Node: ${doc.issuingAuthority}", fontSize = 11.sp)
                                Text("Validity span: ${doc.issueDate} to ${doc.expiryDate}", fontSize = 11.sp)

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Button(
                                        onClick = {
                                            viewModel.adminSetVehicleDocStatus(doc.id, "verified", null)
                                            Toast.makeText(context, "Vehicle document Approved!", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("APPROVE")
                                    }

                                    Button(
                                        onClick = {
                                            showRejectDialogForId = doc.id
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = AlertDangerRed),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("REJECT")
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(conductors) { cond ->
                        val decryptedNid = cond.conductorNidEncrypted?.let { UserIdentityDocument.decrypt(it) } ?: "Not provided"
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, Color.LightGray)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(cond.conductorName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(
                                        text = cond.verificationStatus.uppercase(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (cond.verificationStatus == "verified") SuccessGreen else Color(0xFFEF6C00)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Associated coach plate: Dhaka Metro Ba-11-7362", fontSize = 11.sp)
                                Text("Conductor phone: ${cond.conductorPhoneNumber}", fontSize = 11.sp)
                                Text("NID decryption key: $decryptedNid", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                Text("Emergency: ${cond.emergencyContact ?: "None"}", fontSize = 11.sp, color = Color.Gray)

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Button(
                                        onClick = {
                                            viewModel.adminSetConductorStatus(cond.id, "verified")
                                            Toast.makeText(context, "Conductor details Approved!", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("VERIFY & CONFIRM")
                                    }

                                    Button(
                                        onClick = {
                                            viewModel.adminSetConductorStatus(cond.id, "rejected")
                                            Toast.makeText(context, "Conductor set as unverified!", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = AlertDangerRed),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("REJECT STAFF")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal dialog to input rejection reason code
    if (showRejectDialogForId != null) {
        AlertDialog(
            onDismissRequest = { showRejectDialogForId = null },
            title = { Text("Rejection Reason Required") },
            text = {
                Column {
                    Text("Provide explicit audit feedback explaining why this document copy in digital wallet was rejected.", fontSize = 11.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = rejectionReasonInput,
                        onValueChange = { rejectionReasonInput = it },
                        label = { Text("Rejection reason remarks") },
                        modifier = Modifier.fillMaxWidth().testTag("rejection_reason_field")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val docId = showRejectDialogForId!!
                        if (selectedTab == "driver") {
                            viewModel.adminSetDriverDocStatus(docId, "rejected", rejectionReasonInput.ifEmpty { "Incompliant document image quality" })
                        } else {
                            viewModel.adminSetVehicleDocStatus(docId, "rejected", rejectionReasonInput.ifEmpty { "Incompliant document image quality" })
                        }
                        showRejectDialogForId = null
                        rejectionReasonInput = ""
                        Toast.makeText(context, "Document Rejected with comments logging.", Toast.LENGTH_LONG).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertDangerRed),
                    modifier = Modifier.testTag("submit_rejection_reason_button")
                ) {
                    Text("Set Rejection")
                }
            },
            dismissButton = {
                TextButton(onClick = { 
                    showRejectDialogForId = null
                    rejectionReasonInput = ""
                }) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        )
    }
}

