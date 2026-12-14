package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.TripEntity
import com.example.localization.AppStrings
import com.example.ui.components.RoutePathCanvas
import com.example.ui.theme.CarbonBlack
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MeterActiveGreen
import com.example.ui.theme.TaxiYellow
import com.example.ui.util.FormatUtils

@Composable
fun FareReceiptDialog(
    trip: TripEntity,
    strings: AppStrings,
    showResetAction: Boolean,
    onDismiss: () -> Unit,
    onShareReceipt: (TripEntity) -> Unit,
    onOpenInMaps: (Double, Double) -> Unit,
    onResetForNextTrip: () -> Unit
) {
    val routePoints = FormatUtils.deserializeRoutePoints(trip.routePointsSerialized)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .testTag("fare_receipt_dialog"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, TaxiYellow)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Band
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CarbonBlack)
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = TaxiYellow,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalTaxi,
                                        contentDescription = strings.appTitle,
                                        tint = CarbonBlack
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = strings.receiptTitle,
                                    color = TaxiYellow,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${strings.appTitle} • ${trip.tripCode}",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_receipt_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = strings.closeBtn,
                                tint = TaxiYellow
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Status + Total LKR Hero
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = strings.totalFareLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${strings.currencyLkr} ${FormatUtils.formatLkr(trip.totalFareLkr)}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 30.sp,
                                color = TaxiYellow,
                                modifier = Modifier.testTag("receipt_total_fare")
                            )
                        }

                        Surface(
                            color = MeterActiveGreen.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, MeterActiveGreen.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = strings.paidStatus,
                                    tint = MeterActiveGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = strings.paidStatus,
                                    color = MeterActiveGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Key Metrics Row
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ReceiptMetric(
                                label = strings.distanceLabel,
                                value = "${FormatUtils.formatKm(trip.distanceKm)} ${strings.unitKm}"
                            )
                            ReceiptMetric(
                                label = strings.durationLabel,
                                value = FormatUtils.formatDuration(trip.durationSeconds)
                            )
                            ReceiptMetric(
                                label = strings.waitingTimeLabel,
                                value = FormatUtils.formatShortDuration(trip.waitingSeconds)
                            )
                        }
                    }

                    if (routePoints.size >= 2) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(CarbonBlack)
                        ) {
                            RoutePathCanvas(
                                routePoints = routePoints,
                                hasFix = true,
                                modifier = Modifier.fillMaxWidth().height(100.dp)
                            )
                        }
                    }

                    // Journey Info
                    ReceiptDetailRow(strings.dateTimeLabel, FormatUtils.formatDateTime(trip.endedAtMillis))
                    ReceiptDetailRow(strings.driverLabel, trip.driverName)
                    ReceiptDetailRow(strings.vehicleLabel, "${trip.vehicleNumber} (${trip.vehicleModel})")
                    ReceiptDetailRow(
                        strings.pickupLabel,
                        trip.pickupAddress.ifBlank { strings.unknownLocation }
                    )
                    ReceiptDetailRow(
                        strings.dropoffLabel,
                        trip.dropoffAddress.ifBlank { strings.unknownLocation }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Itemized Fare Breakdown
                    ReceiptDetailRow(
                        strings.baseFareLabel,
                        "${strings.currencyLkr} ${FormatUtils.formatLkr(trip.baseFareLkr)}",
                        isMono = true
                    )
                    ReceiptDetailRow(
                        "${strings.distanceFareLabel} (${FormatUtils.formatKm(trip.distanceKm)} ${strings.unitKm})",
                        "${strings.currencyLkr} ${FormatUtils.formatLkr(trip.distanceFareLkr)}",
                        isMono = true
                    )
                    ReceiptDetailRow(
                        "${strings.waitingFareLabel} (${FormatUtils.formatShortDuration(trip.waitingSeconds)})",
                        "${strings.currencyLkr} ${FormatUtils.formatLkr(trip.waitingFareLkr)}",
                        isMono = true
                    )
                    if (trip.surgeExtraLkr > 0.0) {
                        ReceiptDetailRow(
                            "${strings.nightChargeLabel} (${trip.nightMultiplierApplied}x)",
                            "${strings.currencyLkr} ${FormatUtils.formatLkr(trip.surgeExtraLkr)}",
                            isMono = true
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                    // Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onShareReceipt(trip) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, TaxiYellow),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_receipt_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = strings.shareReceiptBtn,
                                tint = TaxiYellow,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.shareReceiptBtn,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        val mapLat = trip.dropoffLat ?: trip.pickupLat
                        val mapLng = trip.dropoffLng ?: trip.pickupLng
                        if (mapLat != null && mapLng != null) {
                            OutlinedButton(
                                onClick = { onOpenInMaps(mapLat, mapLng) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("receipt_maps_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Map,
                                    contentDescription = strings.btnOpenGoogleMaps,
                                    tint = TaxiYellow,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Maps", maxLines = 1)
                            }
                        }
                    }

                    if (showResetAction) {
                        Button(
                            onClick = onResetForNextTrip,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TaxiYellow,
                                contentColor = CarbonBlack
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("receipt_reset_next_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = strings.newTripResetBtn,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.newTripResetBtn,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceiptMetric(label: String, value: String) {
    Column {
        Text(
            text = label,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ReceiptDetailRow(
    label: String,
    value: String,
    isMono: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.95f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            fontFamily = if (isMono) JetBrainsMonoFontFamily else MaterialTheme.typography.bodyMedium.fontFamily,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1.1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
