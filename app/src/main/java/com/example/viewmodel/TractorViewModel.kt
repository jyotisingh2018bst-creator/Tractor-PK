package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.example.model.OwnerSettings
import com.example.model.TimerState
import com.example.model.TractorEntry
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TractorViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("tractor_book_prefs", Context.MODE_PRIVATE)
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    private val entriesAdapter = moshi.adapter<List<TractorEntry>>(
        Types.newParameterizedType(List::class.java, TractorEntry::class.java)
    )
    private val settingsAdapter = moshi.adapter(OwnerSettings::class.java)
    private val timerAdapter = moshi.adapter(TimerState::class.java)

    private val _entries = MutableStateFlow<List<TractorEntry>>(loadEntries())
    val entries: StateFlow<List<TractorEntry>> = _entries.asStateFlow()

    private val _ownerSettings = MutableStateFlow<OwnerSettings>(loadSettings())
    val ownerSettings: StateFlow<OwnerSettings> = _ownerSettings.asStateFlow()

    private val _timerState = MutableStateFlow<TimerState>(loadTimer())
    val timerState: StateFlow<TimerState> = _timerState.asStateFlow()

    private val _currentTab = MutableStateFlow("home")
    val currentTab: StateFlow<String> = _currentTab.asStateFlow()

    private val _hisabFilter = MutableStateFlow("all")
    val hisabFilter: StateFlow<String> = _hisabFilter.asStateFlow()

    private val _kisanFilter = MutableStateFlow("all")
    val kisanFilter: StateFlow<String> = _kisanFilter.asStateFlow()

    private val _hisabSearch = MutableStateFlow("")
    val hisabSearch: StateFlow<String> = _hisabSearch.asStateFlow()

    private val _kisanSearch = MutableStateFlow("")
    val kisanSearch: StateFlow<String> = _kisanSearch.asStateFlow()

    fun switchTab(tab: String) {
        _currentTab.value = tab
    }

    fun setHisabFilter(filter: String) {
        _hisabFilter.value = filter
    }

    fun setKisanFilter(filter: String) {
        _kisanFilter.value = filter
    }

    fun setHisabSearch(query: String) {
        _hisabSearch.value = query
    }

    fun setKisanSearch(query: String) {
        _kisanSearch.value = query
    }

    fun saveSettings(settings: OwnerSettings) {
        _ownerSettings.value = settings
        try {
            prefs.edit().putString("settings", settingsAdapter.toJson(settings)).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun updateTimer(state: TimerState) {
        _timerState.value = state
        try {
            prefs.edit().putString("timer", timerAdapter.toJson(state)).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun saveEntry(
        id: String?,
        customerName: String,
        phone: String,
        village: String,
        date: String,
        workType: String,
        totalMinutes: Int,
        rate: Double,
        paidAmount: Double,
        paymentMode: String,
        notes: String
    ) {
        val totalAmount = Math.round((totalMinutes / 60.0) * rate)
        val currentList = _entries.value.toMutableList()

        if (!id.isNullOrBlank()) {
            val idx = currentList.indexOfFirst { it.id == id }
            if (idx != -1) {
                val old = currentList[idx]
                val paid = old.paidAmount
                val updated = old.copy(
                    customerName = customerName,
                    phone = phone,
                    village = village,
                    date = date,
                    workType = workType,
                    totalMinutes = totalMinutes,
                    rate = rate,
                    totalAmount = totalAmount.toDouble(),
                    bakaya = Math.max(0.0, totalAmount - paid),
                    notes = notes
                )
                currentList[idx] = updated
            }
        } else {
            val actualPaid = Math.min(totalAmount.toDouble(), Math.max(0.0, paidAmount))
            val online = if (paymentMode == "online") actualPaid else 0.0
            val offline = if (paymentMode == "offline") actualPaid else 0.0
            val newEntry = TractorEntry(
                id = "tb_" + System.currentTimeMillis() + "_" + (1000..9999).random(),
                customerName = customerName,
                phone = phone,
                village = village,
                date = date.ifBlank { getTodayStr() },
                workType = workType,
                totalMinutes = totalMinutes,
                rate = rate,
                totalAmount = totalAmount.toDouble(),
                paidAmount = actualPaid,
                onlinePaid = online,
                offlinePaid = offline,
                bakaya = Math.max(0.0, totalAmount - actualPaid),
                notes = notes,
                createdAt = System.currentTimeMillis()
            )
            currentList.add(0, newEntry)
        }
        updateEntries(currentList)
    }

    fun addJamaPayment(entryId: String, amount: Double, mode: String) {
        val currentList = _entries.value.toMutableList()
        val idx = currentList.indexOfFirst { it.id == entryId }
        if (idx != -1) {
            val e = currentList[idx]
            val newPaid = e.paidAmount + amount
            val newOnline = if (mode == "online") e.onlinePaid + amount else e.onlinePaid
            val newOffline = if (mode == "offline") e.offlinePaid + amount else e.offlinePaid
            val newBakaya = Math.max(0.0, e.totalAmount - newPaid)

            currentList[idx] = e.copy(
                paidAmount = newPaid,
                onlinePaid = newOnline,
                offlinePaid = newOffline,
                bakaya = newBakaya
            )
            updateEntries(currentList)
        }
    }

    fun deleteEntry(id: String) {
        val currentList = _entries.value.filter { it.id != id }
        updateEntries(currentList)
    }

    fun resetAllData() {
        updateEntries(emptyList())
    }

    fun loadDemoData() {
        val demo = listOf(
            TractorEntry(
                id = "demo_1",
                customerName = "Ramesh Yadav",
                phone = "9876543210",
                village = "Rampur",
                date = getTodayStr(),
                workType = "Rotavator",
                totalMinutes = 90,
                rate = 900.0,
                totalAmount = 1350.0,
                paidAmount = 500.0,
                onlinePaid = 500.0,
                offlinePaid = 0.0,
                bakaya = 850.0,
                notes = "Purab wala khet",
                createdAt = System.currentTimeMillis() - 86400000
            ),
            TractorEntry(
                id = "demo_2",
                customerName = "Ramesh Yadav",
                phone = "9876543210",
                village = "Rampur",
                date = getTodayStr(),
                workType = "Cultivator",
                totalMinutes = 60,
                rate = 800.0,
                totalAmount = 800.0,
                paidAmount = 300.0,
                onlinePaid = 0.0,
                offlinePaid = 300.0,
                bakaya = 500.0,
                notes = "Gehu ki buwai se pehle",
                createdAt = System.currentTimeMillis() - 43200000
            ),
            TractorEntry(
                id = "demo_3",
                customerName = "Suresh Verma",
                phone = "9123456780",
                village = "Kishanpur",
                date = getTodayStr(),
                workType = "Harrow",
                totalMinutes = 75,
                rate = 800.0,
                totalAmount = 1000.0,
                paidAmount = 1000.0,
                onlinePaid = 1000.0,
                offlinePaid = 0.0,
                bakaya = 0.0,
                notes = "Poora jama",
                createdAt = System.currentTimeMillis() - 20000000
            )
        )
        updateEntries(demo)
    }

    private fun updateEntries(list: List<TractorEntry>) {
        _entries.value = list
        try {
            prefs.edit().putString("entries", entriesAdapter.toJson(list)).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadEntries(): List<TractorEntry> {
        return try {
            val json = prefs.getString("entries", null)
            if (json != null) {
                entriesAdapter.fromJson(json) ?: getDemoEntries()
            } else {
                getDemoEntries()
            }
        } catch (e: Exception) {
            getDemoEntries()
        }
    }

    private fun loadSettings(): OwnerSettings {
        return try {
            val json = prefs.getString("settings", null)
            if (json != null) settingsAdapter.fromJson(json) ?: OwnerSettings() else OwnerSettings()
        } catch (e: Exception) {
            OwnerSettings()
        }
    }

    private fun loadTimer(): TimerState {
        return try {
            val json = prefs.getString("timer", null)
            if (json != null) timerAdapter.fromJson(json) ?: TimerState() else TimerState()
        } catch (e: Exception) {
            TimerState()
        }
    }

    private fun getDemoEntries(): List<TractorEntry> {
        return listOf(
            TractorEntry(
                id = "demo_1",
                customerName = "Ramesh Yadav",
                phone = "9876543210",
                village = "Rampur",
                date = getTodayStr(),
                workType = "Rotavator",
                totalMinutes = 90,
                rate = 900.0,
                totalAmount = 1350.0,
                paidAmount = 500.0,
                onlinePaid = 500.0,
                offlinePaid = 0.0,
                bakaya = 850.0,
                notes = "Purab wala khet",
                createdAt = System.currentTimeMillis() - 86400000
            ),
            TractorEntry(
                id = "demo_2",
                customerName = "Suresh Verma",
                phone = "9123456780",
                village = "Kishanpur",
                date = getTodayStr(),
                workType = "Cultivator",
                totalMinutes = 60,
                rate = 800.0,
                totalAmount = 800.0,
                paidAmount = 300.0,
                onlinePaid = 0.0,
                offlinePaid = 300.0,
                bakaya = 500.0,
                notes = "Gehu ki buwai",
                createdAt = System.currentTimeMillis() - 43200000
            )
        )
    }

    private fun getTodayStr(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }
}
