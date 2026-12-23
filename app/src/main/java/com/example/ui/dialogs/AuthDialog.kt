package com.example.ui.dialogs

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun AuthDialog(
    currentUserLabel: String?,
    onDismiss: () -> Unit,
    onPhonePinLogin: (phone: String, pin: String, onComplete: (Boolean, String) -> Unit) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    var phone by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("☁️ Cloud Login & Sync", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (currentUserLabel != null) {
                    Card(colors = CardDefaults.cardColors(containerColor = EmeraldPaidBg)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("✅ Cloud Sync Active Hai", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldPaid)
                            Text("Logged in: $currentUserLabel", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = SlateCharcoal)
                        }
                    }
                    Button(
                        onClick = {
                            onLogout()
                            Toast.makeText(context, "Logout ho gaya", Toast.LENGTH_SHORT).show()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEE2E2), contentColor = Color(0xFFB91C1C)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🚪 Logout", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Text("Dusre phone me data lane ke liye Mobile + PIN se login karein.", fontSize = 12.sp, color = Color.Gray)

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { if (it.length <= 10) phone = it },
                        label = { Text("10-Digit Mobile Number", fontSize = 11.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = pin,
                        onValueChange = { if (it.length <= 4) pin = it },
                        label = { Text("4-Digit Secret PIN", fontSize = 11.sp) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            if (currentUserLabel == null) {
                Button(
                    onClick = {
                        if (phone.length == 10 && pin.length == 4) {
                            isLoading = true
                            onPhonePinLogin(phone, pin) { success, msg ->
                                isLoading = false
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                if (success) onDismiss()
                            }
                        } else {
                            Toast.makeText(context, "Sahi 10-digit mobile aur 4-digit PIN dalein", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = ForestPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text("🔐 Login / Register", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Bahar", fontWeight = FontWeight.Bold) }
        }
    )
}
