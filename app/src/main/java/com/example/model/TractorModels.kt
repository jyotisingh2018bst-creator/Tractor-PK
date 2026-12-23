package com.example.model

import java.io.Serializable

data class TractorEntry(
    val id: String,
    val customerName: String,
    val phone: String,
    val village: String,
    val date: String,
    val workType: String,
    val totalMinutes: Int,
    val rate: Double,
    val totalAmount: Double,
    val paidAmount: Double,
    val onlinePaid: Double,
    val offlinePaid: Double,
    val bakaya: Double,
    val notes: String,
    val createdAt: Long
) : Serializable

data class OwnerSettings(
    val ownerName: String = "Mera Tractor Service",
    val ownerPhone: String = "",
    val upiId: String = "",
    val defaultRate: Double = 800.0
) : Serializable

data class TimerState(
    val running: Boolean = false,
    val startTime: Long = 0L,
    val elapsedMs: Long = 0L,
    val workType: String = "Rotavator",
    val rate: Double = 800.0
) : Serializable
