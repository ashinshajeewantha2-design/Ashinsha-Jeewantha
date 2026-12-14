package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.localization.AppStrings
import com.example.model.DriverProfile
import com.example.model.FareRates
import com.example.model.MeterStatus
import com.example.ui.components.DigitalTaxiMeterCard
import com.example.ui.components.GpsStatusBanner
import com.example.ui.components.LiveRouteMapCard
import com.example.ui.theme.CarbonBlack
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MeterActiveGreen
import com.example.ui.theme.MeterStopRed
import com.example.ui.theme.MeterWaitOrange
import com.example.ui.theme.TaxiYellow
import com.example.ui.util.FormatUtils
import com.example.viewmodel.MeterUiState

@Composable
fun MeterScreen(
    meterState: MeterUiState,
    rates: FareRates,
    driverProfile: DriverProfile,
    strings: AppStrings,
    onStartTrip: () -> Unit,
    onStopTrip: () -> Unit,
    onResetMeter: () -> Unit,
    onToggleWait: () -> Unit,
    onOpenReceipt: () -> Unit,
    onOpenGoogleMaps: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val isRunning = meterState.status == MeterStatus.RUNNING || meterState.status == MeterStatus.PAUSED_WAITING

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Driver & Vehicle Header Strip
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_driver_avatar_1797258966118),
                        contentDescription = driverProfile.driverName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, TaxiYellow, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = driverProfile.driverName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.DirectionsCar,
                                contentDescription = driverProfile.vehicleModel,
                                tint = TaxiYellow,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${driverProfile.vehicleNumber} • ${driverProfile.vehicleModel}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // GPS Signal Badge
                    val gpsColor = if (meterState.telemetry.hasFix) MeterActiveGreen else MeterWaitOrange
                    Surface(
                        color = gpsColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, gpsColor.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = if (meterState.telemetry.hasFix) strings.gpsReady else strings.gpsSearching,
                            color = gpsColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // GPS Permission / Hardware Warning Banner
            GpsStatusBanner(
                telemetry = meterState.telemetry,
                strings = strings,
                onRequestPermission = onRequestLocationPermission,
                onOpenAppSettings = onOpenAppSettings,
                onOpenLocationSettings = onOpenLocationSettings
            )

            // Hero Animated Digital Taxi Meter
            DigitalTaxiMeterCard(
                status = meterState.status,
                totalFareLkr = meterState.fareBreakdown.totalFareLkr,
                distanceKm = meterState.distanceMeters / 1000.0,
                durationSeconds = meterState.durationSeconds,
                waitingSeconds = meterState.waitingSeconds,
                rates = rates,
                strings = strings
            )

            // Primary Meter Action Controls (START TRIP, STOP TRIP, RESET, WAIT)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!isRunning) {
                    Button(
                        onClick = onStartTrip,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TaxiYellow,
                            contentColor = CarbonBlack
                        ),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(vertical = 16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .testTag("start_trip_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = strings.btnStartTrip,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.btnStartTrip,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onToggleWait,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                1.5.dp,
                                if (meterState.status == MeterStatus.PAUSED_WAITING) MeterActiveGreen else MeterWaitOrange
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(58.dp)
                                .testTag("wait_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (meterState.status == MeterStatus.PAUSED_WAITING) {
                                    Icons.Rounded.PlayArrow
                                } else {
                                    Icons.Rounded.Pause
                                },
                                contentDescription = strings.btnWaitToggle,
                                tint = if (meterState.status == MeterStatus.PAUSED_WAITING) MeterActiveGreen else MeterWaitOrange
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (meterState.status == MeterStatus.PAUSED_WAITING) {
                                    strings.btnResumeDrive
                                } else {
                                    strings.btnWaitToggle
                                },
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = onStopTrip,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MeterStopRed,
                                contentColor = CrispWhite
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1.4f)
                                .height(58.dp)
                                .testTag("stop_trip_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = strings.btnStopTrip,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.btnStopTrip,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Secondary Row: RESET button (always functional) + View Receipt when trip ended
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onResetMeter,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("reset_meter_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = strings.btnReset,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.btnReset,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (meterState.lastCompletedTrip != null) {
                        Button(
                            onClick = onOpenReceipt,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("view_last_receipt_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                                contentDescription = strings.btnViewReceipt,
                                tint = TaxiYellow,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.btnViewReceipt,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Live Fare Breakdown Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = strings.fareBreakdownTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = TaxiYellow
                    )
                    FareLineRow(
                        label = strings.baseFareLabel,
                        amountLkr = meterState.fareBreakdown.baseFareLkr,
                        currency = strings.currencyLkr
                    )
                    FareLineRow(
                        label = strings.distanceFareLabel,
                        amountLkr = meterState.fareBreakdown.distanceFareLkr,
                        currency = strings.currencyLkr
                    )
                    FareLineRow(
                        label = strings.waitingFareLabel,
                        amountLkr = meterState.fareBreakdown.waitingFareLkr,
                        currency = strings.currencyLkr
                    )
                    if (meterState.fareBreakdown.surgeExtraLkr > 0.0) {
                        FareLineRow(
                            label = strings.nightChargeLabel,
                            amountLkr = meterState.fareBreakdown.surgeExtraLkr,
                            currency = strings.currencyLkr
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.totalFareLabel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${strings.currencyLkr} ${FormatUtils.formatLkr(meterState.fareBreakdown.totalFareLkr)}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = TaxiYellow
                        )
                    }
                }
            }

            // Live Route Telemetry & Google Maps Integration Card
            LiveRouteMapCard(
                telemetry = meterState.telemetry,
                routePoints = meterState.routePoints,
                strings = strings,
                onOpenGoogleMaps = onOpenGoogleMaps
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun FareLineRow(
    label: String,
    amountLkr: Double,
    currency: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "$currency ${FormatUtils.formatLkr(amountLkr)}",
            fontFamily = JetBrainsMonoFontFamily,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
