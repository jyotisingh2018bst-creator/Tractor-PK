package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.OwnerSettings
import com.example.model.TractorEntry
import com.example.ui.theme.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.BufferedReader
import java.io.InputStreamReader

@Composable
fun SettingsScreen(
    ownerSettings: OwnerSettings,
    entries: List<TractorEntry>,
    onSaveSettings: (OwnerSettings) -> Unit,
    onLoadDemoData: () -> Unit,
    onResetData: () -> Unit,
    onRestoreBackup: (List<TractorEntry>, OwnerSettings) -> Unit,
    onOpenAuthModal: () -> Unit
) {
    val context = LocalContext.current
    var ownerName by remember(ownerSettings) { mutableStateOf(ownerSettings.ownerName) }
    var ownerPhone by remember(ownerSettings) { mutableStateOf(ownerSettings.ownerPhone) }
    var upiId by remember(ownerSettings) { mutableStateOf(ownerSettings.upiId) }
    var defaultRate by remember(ownerSettings) { mutableStateOf(ownerSettings.defaultRate.toString()) }

    val backupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val reader = BufferedReader(InputStreamReader(inputStream))
                val json = reader.readText()
                reader.close()
                inputStream?.close()

                val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
                // Let's parse JSON backup
                val mapAdapter = moshi.adapter(Map::class.java)
                val map = mapAdapter.fromJson(json)
                if (map != null) {
                    val entriesAdapter = moshi.adapter<List<TractorEntry>>(
                        Types.newParameterizedType(List::class.java, TractorEntry::class.java)
                    )
                    val settingsAdapter = moshi.adapter(OwnerSettings::class.java)
                    
                    val entriesJson = moshi.adapter(List::class.java).toJson(map["entries"] as? List<*>)
                    val settingsJson = moshi.adapter(Map::class.java).toJson(map["settings"] as? Map<*, *>)

                    val restoredEntries = entriesAdapter.fromJson(entriesJson) ?: emptyList()
                    val restoredSettings = settingsAdapter.fromJson(settingsJson) ?: OwnerSettings()

                    onRestoreBackup(restoredEntries, restoredSettings)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth().padding(4.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Cloud Account Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("☁️ Cloud Backup & Login", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = SlateCharcoal)
                    Text("Dusre phone me data lane ke liye login karein", fontSize = 11.sp, color = Color.Gray)
                }
                Button(
                    onClick = onOpenAuthModal,
                    colors = ButtonDefaults.buttonColors(containerColor = ForestPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Login / Sync", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }

        // Settings Form Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("🚜 Tractor & UPI Settings", fontSize = Data.SettingsTitleSize, fontWeight = FontWeight.ExtraBold, color = SlateCharcoal)

                OutlinedTextField(
                    value = ownerName,
                    onValueChange = { ownerName = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Owner / Tractor Service ka Naam", fontSize = 11.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = ownerPhone,
                    onValueChange = { ownerPhone = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Owner Mobile Number (PDF Bill ke liye)", fontSize = 11.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = upiId,
                    onValueChange = { upiId = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Aapka UPI ID (PhonePe / GPay)", fontSize = 11.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = defaultRate,
                    onValueChange = { defaultRate = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Default Rate (₹ / Ghanta)", fontSize = 11.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Button(
                    onClick = {
                        val rate = defaultRate.toDoubleOrNull() ?: 800.0
                        onSaveSettings(OwnerSettings(ownerName, ownerPhone, upiId, rate))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("✅ Settings Save Karein", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        // Manual Backup & Data Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("💾 Manual Backup & Data", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = SlateCharcoal)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            // Download JSON backup via sharing or saving
                            val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
                            val map = mapOf("entries" to entries, "settings" to ownerSettings, "exportedAt" to System.currentTimeMillis())
                            val json = moshi.adapter(Map::class.java).toJson(map)
                            
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, json)
                                type = "application/json"
                            }
                            try {
                                context.startActivity(Intent.createChooser(sendIntent, "Backup JSON Share karein"))
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = SlateCharcoal),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("⬇ Backup Share", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { backupLauncher.launch("application/json") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("⬆ Restore File", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateCharcoal)
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onLoadDemoData,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFECB3), contentColor = SlateCharcoal),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("🧪 Demo Data Dalein", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onResetData,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEE2E2), contentColor = Color(0xFFB91C1C)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("🗑️ Reset Data", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

object Data {
    val SettingsTitleSize = 14.sp
}
