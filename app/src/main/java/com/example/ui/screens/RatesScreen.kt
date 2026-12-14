package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.localization.AppStrings
import com.example.model.FareRates
import com.example.model.VehiclePreset
import com.example.ui.theme.CarbonBlack
import com.example.ui.theme.TaxiYellow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RatesScreen(
    currentRates: FareRates,
    strings: AppStrings,
    onSaveRates: (FareRates) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var startingFareText by remember(currentRates) {
        mutableStateOf(formatInputNumber(currentRates.startingFareLkr))
    }
    var baseDistanceText by remember(currentRates) {
        mutableStateOf(formatInputNumber(currentRates.baseDistanceKm))
    }
    var perKmRateText by remember(currentRates) {
        mutableStateOf(formatInputNumber(currentRates.perKmRateLkr))
    }
    var waitingRateText by remember(currentRates) {
        mutableStateOf(formatInputNumber(currentRates.waitingChargePerMinLkr))
    }
    var nightModeEnabled by remember(currentRates) {
        mutableStateOf(currentRates.nightModeEnabled)
    }
    var nightMultiplier by remember(currentRates) {
        mutableStateOf(currentRates.nightMultiplier)
    }
    var selectedPresetId by remember(currentRates) {
        mutableStateOf(currentRates.selectedPresetId)
    }

    LaunchedEffect(currentRates) {
        startingFareText = formatInputNumber(currentRates.startingFareLkr)
        baseDistanceText = formatInputNumber(currentRates.baseDistanceKm)
        perKmRateText = formatInputNumber(currentRates.perKmRateLkr)
        waitingRateText = formatInputNumber(currentRates.waitingChargePerMinLkr)
        nightModeEnabled = currentRates.nightModeEnabled
        nightMultiplier = currentRates.nightMultiplier
        selectedPresetId = currentRates.selectedPresetId
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text(
                    text = strings.ratesTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.ratesSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Quick Vehicle Presets
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = strings.vehiclePresetsTitle,
                            tint = TaxiYellow
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.vehiclePresetsTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = TaxiYellow
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val presets = listOf(
                            VehiclePreset.TUK_TUK to strings.presetTuk,
                            VehiclePreset.MINI_CAR to strings.presetMini,
                            VehiclePreset.SEDAN to strings.presetSedan,
                            VehiclePreset.VAN to strings.presetVan
                        )
                        presets.forEach { (preset, label) ->
                            val selected = selectedPresetId == preset.id
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedPresetId = preset.id
                                    startingFareText = formatInputNumber(preset.baseFare)
                                    baseDistanceText = formatInputNumber(preset.baseDistanceKm)
                                    perKmRateText = formatInputNumber(preset.perKmRate)
                                    waitingRateText = formatInputNumber(preset.waitingPerMin)
                                },
                                label = { Text(label, fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TaxiYellow,
                                    selectedLabelColor = CarbonBlack
                                ),
                                modifier = Modifier.testTag("preset_chip_${preset.id}")
                            )
                        }
                    }
                }
            }

            // Custom Rate Inputs
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RateTextField(
                        value = startingFareText,
                        onValueChange = {
                            startingFareText = it
                            selectedPresetId = VehiclePreset.CUSTOM.id
                        },
                        label = strings.startingFareInput,
                        testTag = "input_starting_fare"
                    )
                    RateTextField(
                        value = baseDistanceText,
                        onValueChange = {
                            baseDistanceText = it
                            selectedPresetId = VehiclePreset.CUSTOM.id
                        },
                        label = strings.baseDistanceInput,
                        testTag = "input_base_distance"
                    )
                    RateTextField(
                        value = perKmRateText,
                        onValueChange = {
                            perKmRateText = it
                            selectedPresetId = VehiclePreset.CUSTOM.id
                        },
                        label = strings.perKmRateInput,
                        testTag = "input_per_km_rate"
                    )
                    RateTextField(
                        value = waitingRateText,
                        onValueChange = {
                            waitingRateText = it
                            selectedPresetId = VehiclePreset.CUSTOM.id
                        },
                        label = strings.waitingRateInput,
                        testTag = "input_waiting_rate"
                    )
                }
            }

            // Night / Peak Tariff Multiplier Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NightsStay,
                                contentDescription = strings.nightTariffToggle,
                                tint = TaxiYellow
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = strings.nightTariffToggle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Switch(
                            checked = nightModeEnabled,
                            onCheckedChange = { nightModeEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = CarbonBlack,
                                checkedTrackColor = TaxiYellow
                            ),
                            modifier = Modifier.testTag("night_tariff_switch")
                        )
                    }

                    if (nightModeEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.nightMultiplierLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            listOf(1.15, 1.2, 1.3, 1.5).forEach { mult ->
                                FilterChip(
                                    selected = nightMultiplier == mult,
                                    onClick = { nightMultiplier = mult },
                                    label = { Text("${mult}x") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = TaxiYellow,
                                        selectedLabelColor = CarbonBlack
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Save & Reset Buttons
            Button(
                onClick = {
                    val startFare = startingFareText.toDoubleOrNull()
                    val baseDist = baseDistanceText.toDoubleOrNull()
                    val perKm = perKmRateText.toDoubleOrNull()
                    val waitRate = waitingRateText.toDoubleOrNull()
                    if (startFare == null || startFare < 0 ||
                        baseDist == null || baseDist < 0 ||
                        perKm == null || perKm < 0 ||
                        waitRate == null || waitRate < 0
                    ) {
                        onShowMessage(strings.invalidRateMsg)
                    } else {
                        onSaveRates(
                            FareRates(
                                startingFareLkr = startFare,
                                baseDistanceKm = baseDist,
                                perKmRateLkr = perKm,
                                waitingChargePerMinLkr = waitRate,
                                nightModeEnabled = nightModeEnabled,
                                nightMultiplier = nightMultiplier,
                                selectedPresetId = selectedPresetId
                            )
                        )
                        onShowMessage(strings.ratesSavedMsg)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = TaxiYellow,
                    contentColor = CarbonBlack
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("save_rates_button")
            ) {
                Icon(Icons.Rounded.Check, contentDescription = strings.saveRatesBtn)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.saveRatesBtn, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = {
                    val defaults = FareRates()
                    onSaveRates(defaults)
                    onShowMessage(strings.ratesSavedMsg)
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("reset_default_rates_button")
            ) {
                Icon(Icons.Rounded.Restore, contentDescription = strings.resetDefaultsBtn)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.resetDefaultsBtn)
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun RateTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    testTag: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d*$"))) {
                onValueChange(input)
            }
        },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}

private fun formatInputNumber(value: Double): String {
    return if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()
}
