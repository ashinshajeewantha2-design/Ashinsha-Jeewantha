package com.example.data.local

import kotlinx.coroutines.flow.Flow

class TripRepository(private val tripDao: TripDao) {
    val allTrips: Flow<List<TripEntity>> = tripDao.getAllTrips()

    fun getTripById(id: Long): Flow<TripEntity?> = tripDao.getTripById(id)

    suspend fun insertTrip(trip: TripEntity): Long = tripDao.insertTrip(trip)

    suspend fun deleteTripById(id: Long) = tripDao.deleteTripById(id)

    suspend fun deleteAllTrips() = tripDao.deleteAllTrips()
}
