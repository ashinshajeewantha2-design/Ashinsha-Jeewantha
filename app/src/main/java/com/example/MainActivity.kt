package com.example

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.TripEntity
import com.example.localization.AppStrings
import com.example.localization.stringsFor
import com.example.model.AppLanguage
import com.example.ui.screens.FareReceiptDialog
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.MeterScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RatesScreen
import com.example.ui.theme.ADrovingTheme
import com.example.ui.theme.CarbonBlack
import com.example.ui.theme.TaxiYellow
import com.example.ui.util.FormatUtils
import com.example.viewmodel.TaxiMeterViewModel
import kotlinx.coroutines.launch

const val ROUTE_METER = "meter"
const val ROUTE_HISTORY = "history"
const val ROUTE_RATES = "rates"
const val ROUTE_PROFILE = "profile"

data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ADrovingApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ADrovingApp(viewModel: TaxiMeterViewModel = viewModel()) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val meterState by viewModel.meterState.collectAsStateWithLifecycle()
    val trips by viewModel.tripHistory.collectAsStateWithLifecycle()

    val strings = remember(prefs.language) { stringsFor(prefs.language) }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var selectedHistoryTrip by remember { mutableStateOf<TripEntity?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        val activity = context as? ComponentActivity
        val permanentlyDenied = !granted && activity != null &&
            !ActivityCompat.shouldShowRequestPermissionRationale(
                activity,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) &&
            !ActivityCompat.shouldShowRequestPermissionRationale(
                activity,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        viewModel.refreshGpsStatus(permanentlyDenied = permanentlyDenied)
    }

    // Request location permission on first launch if not granted, and refresh on resume
    LaunchedEffect(Unit) {
        if (!meterState.telemetry.hasPermission) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshGpsStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val tabs = listOf(
        NavTab(ROUTE_METER, strings.navMeter, Icons.Rounded.Speed, Icons.Outlined.Speed, "nav_meter"),
        NavTab(ROUTE_HISTORY, strings.navHistory, Icons.Rounded.History, Icons.Outlined.History, "nav_history"),
        NavTab(ROUTE_RATES, strings.navRates, Icons.Rounded.Tune, Icons.Outlined.Tune, "nav_rates"),
        NavTab(ROUTE_PROFILE, strings.navProfile, Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
    )

    ADrovingTheme(darkTheme = prefs.isDarkMode) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = TaxiYellow,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalTaxi,
                                            contentDescription = strings.appTitle,
                                            tint = CarbonBlack,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.appTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        navigationIcon = {
                            // 1-Tap Sinhala / English Language Toggle
                            Surface(
                                onClick = {
                                    val next = if (prefs.language == AppLanguage.EN) AppLanguage.SI else AppLanguage.EN
                                    viewModel.setLanguage(next)
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .padding(start = 12.dp)
                                    .testTag("topbar_language_toggle")
                            ) {
                                Text(
                                    text = if (prefs.language == AppLanguage.EN) "සිං" else "EN",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = TaxiYellow,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { viewModel.setDarkMode(!prefs.isDarkMode) },
                                modifier = Modifier.testTag("topbar_theme_toggle")
                            ) {
                                Icon(
                                    imageVector = if (prefs.isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                    contentDescription = strings.darkModeLabel,
                                    tint = TaxiYellow
                                )
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        )
                    )
                },
                bottomBar = {
                    if (!useNavRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 4.dp
                        ) {
                            tabs.forEach { tab ->
                                val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, fontWeight = FontWeight.SemiBold) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CarbonBlack,
                                        selectedTextColor = TaxiYellow,
                                        indicatorColor = TaxiYellow
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(modifier = Modifier.height(16.dp))
                            tabs.forEach { tab ->
                                val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = CarbonBlack,
                                        selectedTextColor = TaxiYellow,
                                        indicatorColor = TaxiYellow
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_METER,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        composable(ROUTE_METER) {
                            MeterScreen(
                                meterState = meterState,
                                rates = prefs.rates,
                                driverProfile = prefs.driverProfile,
                                strings = strings,
                                onStartTrip = {
                                    if (!meterState.telemetry.hasPermission) {
                                        permissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    }
                                    viewModel.startTrip()
                                },
                                onStopTrip = { viewModel.stopTrip() },
                                onResetMeter = { viewModel.resetMeter() },
                                onToggleWait = { viewModel.toggleWaitMode() },
                                onOpenReceipt = { viewModel.openLastReceipt() },
                                onOpenGoogleMaps = {
                                    val lat = meterState.telemetry.latitude
                                    val lng = meterState.telemetry.longitude
                                    if (lat != null && lng != null) {
                                        openInGoogleMaps(context, lat, lng, strings.appTitle)
                                    }
                                },
                                onRequestLocationPermission = {
                                    permissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                },
                                onOpenAppSettings = {
                                    val intent = Intent(
                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        Uri.fromParts("package", context.packageName, null)
                                    )
                                    context.startActivity(intent)
                                },
                                onOpenLocationSettings = {
                                    context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                                }
                            )
                        }

                        composable(ROUTE_HISTORY) {
                            HistoryScreen(
                                trips = trips,
                                strings = strings,
                                onSelectTrip = { selectedHistoryTrip = it },
                                onDeleteTrip = { viewModel.deleteTrip(it) },
                                onClearAllTrips = { viewModel.clearAllTrips() }
                            )
                        }

                        composable(ROUTE_RATES) {
                            RatesScreen(
                                currentRates = prefs.rates,
                                strings = strings,
                                onSaveRates = { viewModel.saveFareRates(it) },
                                onShowMessage = { msg ->
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(msg)
                                    }
                                }
                            )
                        }

                        composable(ROUTE_PROFILE) {
                            ProfileScreen(
                                driverProfile = prefs.driverProfile,
                                isDarkMode = prefs.isDarkMode,
                                language = prefs.language,
                                strings = strings,
                                onSaveProfile = { viewModel.saveDriverProfile(it) },
                                onToggleDarkMode = { viewModel.setDarkMode(it) },
                                onSelectLanguage = { viewModel.setLanguage(it) },
                                onShowMessage = { msg ->
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(msg)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // Trip Summary / Fare Receipt Dialog (just completed trip)
        if (meterState.showTripSummaryDialog && meterState.lastCompletedTrip != null) {
            val completed = meterState.lastCompletedTrip!!
            FareReceiptDialog(
                trip = completed,
                strings = strings,
                showResetAction = true,
                onDismiss = { viewModel.dismissTripSummary() },
                onShareReceipt = { shareTripReceipt(context, it, strings) },
                onOpenInMaps = { lat, lng -> openInGoogleMaps(context, lat, lng, completed.tripCode) },
                onResetForNextTrip = { viewModel.resetMeter() }
            )
        }

        // Historical Trip Fare Receipt Dialog
        selectedHistoryTrip?.let { trip ->
            FareReceiptDialog(
                trip = trip,
                strings = strings,
                showResetAction = false,
                onDismiss = { selectedHistoryTrip = null },
                onShareReceipt = { shareTripReceipt(context, it, strings) },
                onOpenInMaps = { lat, lng -> openInGoogleMaps(context, lat, lng, trip.tripCode) },
                onResetForNextTrip = { selectedHistoryTrip = null }
            )
        }
    }
}

private fun openInGoogleMaps(context: Context, lat: Double, lng: Double, label: String) {
    val uri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(label)})")
    val mapsIntent = Intent(Intent.ACTION_VIEW, uri).apply {
        setPackage("com.google.android.apps.maps")
    }
    try {
        context.startActivity(mapsIntent)
    } catch (_: Exception) {
        val webUri = Uri.parse("https://maps.google.com/?q=$lat,$lng")
        val fallbackIntent = Intent(Intent.ACTION_VIEW, webUri)
        try {
            context.startActivity(fallbackIntent)
        } catch (_: Exception) {
            // No browser or maps app available
        }
    }
}

private fun shareTripReceipt(context: Context, trip: TripEntity, strings: AppStrings) {
    val receiptText = buildString {
        appendLine("🚕 ${strings.appTitle} — ${strings.receiptTitle}")
        appendLine("${strings.tripIdLabel}: ${trip.tripCode}")
        appendLine("${strings.dateTimeLabel}: ${FormatUtils.formatDateTime(trip.endedAtMillis)}")
        appendLine("${strings.driverLabel}: ${trip.driverName} (${trip.vehicleNumber})")
        appendLine("--------------------------------")
        appendLine("${strings.pickupLabel}: ${trip.pickupAddress.ifBlank { strings.unknownLocation }}")
        appendLine("${strings.dropoffLabel}: ${trip.dropoffAddress.ifBlank { strings.unknownLocation }}")
        appendLine("${strings.distanceLabel}: ${FormatUtils.formatKm(trip.distanceKm)} ${strings.unitKm}")
        appendLine("${strings.durationLabel}: ${FormatUtils.formatDuration(trip.durationSeconds)}")
        appendLine("${strings.waitingTimeLabel}: ${FormatUtils.formatShortDuration(trip.waitingSeconds)}")
        appendLine("--------------------------------")
        appendLine("${strings.baseFareLabel}: ${strings.currencyLkr} ${FormatUtils.formatLkr(trip.baseFareLkr)}")
        appendLine("${strings.distanceFareLabel}: ${strings.currencyLkr} ${FormatUtils.formatLkr(trip.distanceFareLkr)}")
        appendLine("${strings.waitingFareLabel}: ${strings.currencyLkr} ${FormatUtils.formatLkr(trip.waitingFareLkr)}")
        if (trip.surgeExtraLkr > 0.0) {
            appendLine("${strings.nightChargeLabel}: ${strings.currencyLkr} ${FormatUtils.formatLkr(trip.surgeExtraLkr)}")
        }
        appendLine("--------------------------------")
        appendLine("${strings.totalFareLabel}: ${strings.currencyLkr} ${FormatUtils.formatLkr(trip.totalFareLkr)}")
    }
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "${strings.appTitle} ${strings.receiptTitle} (${trip.tripCode})")
        putExtra(Intent.EXTRA_TEXT, receiptText)
    }
    context.startActivity(Intent.createChooser(sendIntent, strings.shareReceiptBtn))
}
