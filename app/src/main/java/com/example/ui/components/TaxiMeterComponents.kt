package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsNotFixed
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.AppStrings
import com.example.model.FareRates
import com.example.model.LatLngPoint
import com.example.model.LocationError
import com.example.model.LocationTelemetry
import com.example.model.MeterStatus
import com.example.ui.theme.CarbonBlack
import com.example.ui.theme.CarbonBorder
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CarbonSurfaceElevated
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DarkTextMuted
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MeterActiveGreen
import com.example.ui.theme.MeterStopRed
import com.example.ui.theme.MeterWaitOrange
import com.example.ui.theme.TaxiYellow
import com.example.ui.theme.TaxiYellowBright
import com.example.ui.util.FormatUtils

@Composable
fun DigitalTaxiMeterCard(
    status: MeterStatus,
    totalFareLkr: Double,
    distanceKm: Double,
    durationSeconds: Long,
    waitingSeconds: Long,
    rates: FareRates,
    strings: AppStrings,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "meter_anim")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    val checkerOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 28f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "checker_offset"
    )

    val fareScale by animateFloatAsState(
        targetValue = if (status == MeterStatus.RUNNING) 1.02f else 1.0f,
        animationSpec = spring(),
        label = "fare_scale"
    )

    val borderColor by animateColorAsState(
        targetValue = when (status) {
            MeterStatus.RUNNING -> TaxiYellow
            MeterStatus.PAUSED_WAITING -> MeterWaitOrange
            MeterStatus.STOPPED -> CrispWhite.copy(alpha = 0.45f)
            MeterStatus.IDLE -> CarbonBorder
        },
        label = "meter_border"
    )

    val statusText = when (status) {
        MeterStatus.IDLE -> strings.statusVacant
        MeterStatus.RUNNING -> strings.statusHired
        MeterStatus.PAUSED_WAITING -> strings.statusWaiting
        MeterStatus.STOPPED -> strings.statusEnded
    }

    val statusColor = when (status) {
        MeterStatus.IDLE -> DarkTextMuted
        MeterStatus.RUNNING -> MeterActiveGreen
        MeterStatus.PAUSED_WAITING -> MeterWaitOrange
        MeterStatus.STOPPED -> TaxiYellow
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("digital_taxi_meter_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CarbonBlack),
        border = BorderStroke(1.5.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Animated Taxi Checkered Roof Accent Strip
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
            ) {
                val cellWidth = 14.dp.toPx()
                val cellHeight = size.height / 2f
                val activeShift = if (status == MeterStatus.RUNNING) checkerOffset else 0f
                val cols = (size.width / cellWidth).toInt() + 4
                for (row in 0..1) {
                    for (col in -2..cols) {
                        val isYellow = (col + row) % 2 == 0
                        drawRect(
                            color = if (isYellow) TaxiYellow else CarbonSurfaceElevated,
                            topLeft = Offset(col * cellWidth + activeShift % (cellWidth * 2), row * cellHeight),
                            size = Size(cellWidth, cellHeight)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                CarbonSurface,
                                CarbonBlack
                            )
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                // Status Pill & Night Tariff Tag
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = statusColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (status == MeterStatus.RUNNING || status == MeterStatus.PAUSED_WAITING) {
                                            statusColor.copy(alpha = pulseAlpha)
                                        } else {
                                            statusColor
                                        }
                                    )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            AnimatedContent(
                                targetState = statusText,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "status_text_anim"
                            ) { label ->
                                Text(
                                    text = label,
                                    color = statusColor,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (rates.nightModeEnabled) {
                            Surface(
                                color = TaxiYellow.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${rates.nightMultiplier}x NIGHT",
                                    color = TaxiYellow,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = strings.currentFareLabel,
                            color = DarkTextMuted,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Main Digital Fare Display
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(fareScale),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.currencyLkr,
                        color = TaxiYellow,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    val formattedFare = FormatUtils.formatLkr(totalFareLkr)
                    val fareFontSize = when {
                        formattedFare.length > 9 -> 34.sp
                        formattedFare.length > 7 -> 40.sp
                        else -> 48.sp
                    }
                    Text(
                        text = formattedFare,
                        color = if (status == MeterStatus.IDLE) CrispWhite.copy(alpha = 0.72f) else TaxiYellowBright,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = fareFontSize,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("digital_fare_text")
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = CarbonBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(14.dp))

                // 3-Column Digital Sub-Readouts: Distance, Duration, Waiting
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MeterMetricCell(
                        label = strings.distanceLabel,
                        value = "${FormatUtils.formatKm(distanceKm)} ${strings.unitKm}",
                        accentColor = CrispWhite,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("meter_distance_text")
                    )
                    MeterMetricCell(
                        label = strings.durationLabel,
                        value = FormatUtils.formatDuration(durationSeconds),
                        accentColor = CrispWhite,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("meter_duration_text")
                    )
                    MeterMetricCell(
                        label = strings.waitingTimeLabel,
                        value = FormatUtils.formatShortDuration(waitingSeconds),
                        accentColor = if (status == MeterStatus.PAUSED_WAITING) MeterWaitOrange else TaxiYellow,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("meter_waiting_text")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Active Tariff Strip
                Surface(
                    color = CarbonSurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${strings.baseFareLabel}: ${rates.startingFareLkr.toInt()} (${rates.baseDistanceKm} km)",
                            color = DarkTextMuted,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "${rates.perKmRateLkr.toInt()}/km • ${rates.waitingChargePerMinLkr.toInt()}/m",
                            color = TaxiYellow,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MeterMetricCell(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = label,
            color = DarkTextMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            color = accentColor,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun GpsStatusBanner(
    telemetry: LocationTelemetry,
    strings: AppStrings,
    onRequestPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val error = telemetry.errorReason ?: return
    if (error == LocationError.WAITING_FOR_SIGNAL) return

    val (message, buttonText, onAction) = when (error) {
        LocationError.PERMISSION_REQUIRED -> Triple(
            strings.gpsPermissionMsg,
            strings.btnGrantPermission,
            onRequestPermission
        )
        LocationError.PERMISSION_DENIED -> Triple(
            strings.gpsDeniedMsg,
            strings.btnOpenSettings,
            onOpenAppSettings
        )
        LocationError.GPS_DISABLED -> Triple(
            strings.gpsDisabledMsg,
            strings.btnEnableLocation,
            onOpenLocationSettings
        )
        LocationError.WAITING_FOR_SIGNAL -> return
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("gps_status_banner"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (error == LocationError.GPS_DISABLED) Icons.Rounded.GpsOff else Icons.Rounded.Settings,
                contentDescription = message,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = TaxiYellow,
                    contentColor = CarbonBlack
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("gps_banner_action_button")
            ) {
                Text(
                    text = buttonText,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun LiveRouteMapCard(
    telemetry: LocationTelemetry,
    routePoints: List<LatLngPoint>,
    strings: AppStrings,
    onOpenGoogleMaps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "gps_radar")
    val radarScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_scale"
    )
    val radarAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_alpha"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("live_route_map_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (telemetry.hasFix) Icons.Rounded.GpsFixed else Icons.Rounded.GpsNotFixed,
                        contentDescription = strings.liveRouteTitle,
                        tint = if (telemetry.hasFix) MeterActiveGreen else TaxiYellow,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.liveRouteTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Speed & Accuracy Chip
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = TaxiYellow.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Speed,
                                contentDescription = strings.speedLabel,
                                tint = TaxiYellow,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${telemetry.speedKmh.toInt()} ${strings.unitKmh}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Route Path Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CarbonBlack),
                contentAlignment = Alignment.Center
            ) {
                RoutePathCanvas(
                    routePoints = routePoints,
                    hasFix = telemetry.hasFix,
                    radarScale = radarScale,
                    radarAlpha = radarAlpha,
                    modifier = Modifier.fillMaxSize()
                )

                if (routePoints.size < 2) {
                    Surface(
                        color = CarbonSurface.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = if (telemetry.hasFix) strings.noRouteYet else strings.gpsSearching,
                            color = DarkTextMuted,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                if (telemetry.accuracyMeters != null) {
                    Surface(
                        color = CarbonSurface.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "±${telemetry.accuracyMeters.toInt()}m • ${routePoints.size} ${strings.routePointsLabel}",
                            color = TaxiYellow,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Current Location Row + Google Maps Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = strings.currentLocationLabel,
                    tint = TaxiYellow,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.currentLocationLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val locationText = when {
                        telemetry.addressLabel.isNotBlank() -> telemetry.addressLabel
                        telemetry.latitude != null && telemetry.longitude != null ->
                            "${"%.5f".format(telemetry.latitude)}, ${"%.5f".format(telemetry.longitude)}"
                        else -> strings.gpsSearching
                    }
                    Text(
                        text = locationText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("current_location_text")
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = onOpenGoogleMaps,
                    enabled = telemetry.latitude != null && telemetry.longitude != null,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, TaxiYellow),
                    modifier = Modifier.testTag("open_google_maps_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Map,
                        contentDescription = strings.btnOpenGoogleMaps,
                        tint = TaxiYellow,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Maps",
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
fun RoutePathCanvas(
    routePoints: List<LatLngPoint>,
    hasFix: Boolean,
    radarScale: Float = 1.4f,
    radarAlpha: Float = 0.4f,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val gridStep = 24.dp.toPx()
        var x = 0f
        while (x < size.width) {
            drawLine(
                color = Color(0xFF1F222A),
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1f
            )
            x += gridStep
        }
        var y = 0f
        while (y < size.height) {
            drawLine(
                color = Color(0xFF1F222A),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1f
            )
            y += gridStep
        }

        if (routePoints.size >= 2) {
            val padding = 24.dp.toPx()
            val minLat = routePoints.minOf { it.latitude }
            val maxLat = routePoints.maxOf { it.latitude }
            val minLng = routePoints.minOf { it.longitude }
            val maxLng = routePoints.maxOf { it.longitude }

            val latSpan = (maxLat - minLat).coerceAtLeast(0.0004)
            val lngSpan = (maxLng - minLng).coerceAtLeast(0.0004)

            val drawW = (size.width - padding * 2).coerceAtLeast(10f)
            val drawH = (size.height - padding * 2).coerceAtLeast(10f)

            val mapped = routePoints.map { pt ->
                val nx = ((pt.longitude - minLng) / lngSpan).toFloat()
                val ny = 1f - ((pt.latitude - minLat) / latSpan).toFloat()
                Offset(padding + nx * drawW, padding + ny * drawH)
            }

            val path = Path().apply {
                moveTo(mapped.first().x, mapped.first().y)
                for (i in 1 until mapped.size) {
                    lineTo(mapped[i].x, mapped[i].y)
                }
            }

            drawPath(
                path = path,
                color = TaxiYellow.copy(alpha = 0.35f),
                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = path,
                color = TaxiYellow,
                style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Pickup marker
            drawCircle(
                color = MeterActiveGreen,
                radius = 6.dp.toPx(),
                center = mapped.first()
            )
            drawCircle(
                color = CrispWhite,
                radius = 2.5.dp.toPx(),
                center = mapped.first()
            )

            // Current / Drop-off marker
            val last = mapped.last()
            drawCircle(
                color = TaxiYellow.copy(alpha = radarAlpha),
                radius = 8.dp.toPx() * radarScale,
                center = last
            )
            drawCircle(
                color = TaxiYellow,
                radius = 7.dp.toPx(),
                center = last
            )
            drawCircle(
                color = CarbonBlack,
                radius = 3.dp.toPx(),
                center = last
            )
        } else if (hasFix) {
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = TaxiYellow.copy(alpha = radarAlpha),
                radius = 12.dp.toPx() * radarScale,
                center = center
            )
            drawCircle(
                color = TaxiYellow,
                radius = 7.dp.toPx(),
                center = center
            )
            drawCircle(
                color = CarbonBlack,
                radius = 2.5.dp.toPx(),
                center = center
            )
        }
    }
}
