package com.clinemetrica.track

import android.content.ContentValues.TAG
import android.content.Context
import android.util.Log
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.request.AggregateGroupByDurationRequest
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import java.time.LocalDateTime
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Duration


class HealthConnectSteps(private val context: Context) {
    private val healthConnectClient by lazy { HealthConnectClient.getOrCreate(context) }

        fun stepsCount(
            startTime: LocalDateTime, endTime: LocalDateTime
        ): HashMap<Long, Int> {
            Log.d(TAG, "HealthConnectManager Enter")

            val data: HashMap<Long, Int> = runBlocking {
                try {
                    withTimeoutOrNull(2000) {
                        Log.d(
                            TAG,
                            "HealthConnectManager calling client.permissionController getGrantedPermissions.containsAll"
                        )
                        val response = healthConnectClient.aggregateGroupByDuration(
                            AggregateGroupByDurationRequest(
                                metrics = setOf(StepsRecord.COUNT_TOTAL),
                                timeRangeFilter = TimeRangeFilter.between(startTime, endTime),
                                timeRangeSlicer = Duration.ofDays(1)
                            )
                        )
                        Log.d(
                            TAG,
                            "response"
                        )
                        Log.d(
                            TAG,
                            response.toString()
                        )
                        val data = HashMap<Long, Int>()
                        for (durationResult in response) {
                            // The result may be null if no data is available in the time range
                            data[durationResult.startTime.toEpochMilli()] =
                                durationResult.result[StepsRecord.COUNT_TOTAL]?.toInt() ?: 0

                        }

                        data

                    } ?: HashMap()

                } catch (e: TimeoutCancellationException) {
                    Log.d(
                        TAG,
                        "HealthConnectManager hasPermissions time out waiting for the result.. will return false"
                    )
                    return@runBlocking HashMap<Long, Int>()
                }
            }

            return data
        }

    }
