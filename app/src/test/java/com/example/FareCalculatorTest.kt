package com.example

import com.example.model.FareCalculator
import com.example.model.FareRates
import com.example.ui.util.FormatUtils
import org.junit.Assert.assertEquals
import org.junit.Test

class FareCalculatorTest {

    @Test
    fun idleMeterReturnsZero() {
        val rates = FareRates(
            startingFareLkr = 100.0,
            baseDistanceKm = 1.0,
            perKmRateLkr = 90.0,
            waitingChargePerMinLkr = 5.0
        )
        val result = FareCalculator.calculate(
            distanceMeters = 500.0,
            waitingSeconds = 60L,
            rates = rates,
            meterActiveOrStopped = false
        )
        assertEquals(0.0, result.totalFareLkr, 0.001)
    }

    @Test
    fun withinBaseDistanceChargesStartingFarePlusWaiting() {
        val rates = FareRates(
            startingFareLkr = 100.0,
            baseDistanceKm = 1.0,
            perKmRateLkr = 90.0,
            waitingChargePerMinLkr = 6.0
        )
        val result = FareCalculator.calculate(
            distanceMeters = 800.0,
            waitingSeconds = 120L,
            rates = rates,
            meterActiveOrStopped = true
        )
        assertEquals(100.0, result.baseFareLkr, 0.001)
        assertEquals(0.0, result.distanceFareLkr, 0.001)
        assertEquals(12.0, result.waitingFareLkr, 0.001)
        assertEquals(112.0, result.totalFareLkr, 0.001)
    }

    @Test
    fun beyondBaseDistanceCalculatesPerKmAndNightMultiplier() {
        val rates = FareRates(
            startingFareLkr = 100.0,
            baseDistanceKm = 1.0,
            perKmRateLkr = 90.0,
            waitingChargePerMinLkr = 5.0,
            nightModeEnabled = true,
            nightMultiplier = 1.2
        )
        // 3.5 km => 1 km base (100) + 2.5 km * 90 (225) + 60s wait (5) = 330 * 1.2 = 396
        val result = FareCalculator.calculate(
            distanceMeters = 3500.0,
            waitingSeconds = 60L,
            rates = rates,
            meterActiveOrStopped = true
        )
        assertEquals(100.0, result.baseFareLkr, 0.001)
        assertEquals(225.0, result.distanceFareLkr, 0.001)
        assertEquals(5.0, result.waitingFareLkr, 0.001)
        assertEquals(66.0, result.surgeExtraLkr, 0.001)
        assertEquals(396.0, result.totalFareLkr, 0.001)
    }

    @Test
    fun routePointSerializationRoundTrip() {
        val raw = "6.9271,79.8612;6.9319,79.8478"
        val parsed = FormatUtils.deserializeRoutePoints(raw)
        assertEquals(2, parsed.size)
        assertEquals(6.9271, parsed[0].latitude, 0.0001)
        assertEquals(79.8478, parsed[1].longitude, 0.0001)
    }
}
