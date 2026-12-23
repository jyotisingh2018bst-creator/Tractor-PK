package com.example.ui.dialogs

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.OwnerSettings
import com.example.ui.theme.*
import com.example.utils.QrGenerator
import java.util.Locale

@Composable
fun QrDialog(
    title: String,
    subtitle: String,
    amount: Double,
    ownerSettings: OwnerSettings,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val upiId = ownerSettings.upiId.trim()
    val uriStr = if (upiId.isNotBlank()) {
        "upi://pay?pa=$upiId&pn=${Uri.encode(ownerSettings.ownerName)}&cu=INR&tn=${Uri.encode(subtitle)}&am=%.2f".format(Locale.getDefault(), amount)
    } else ""

    val bitmap = remember(uriStr) {
        if (uriStr.isNotBlank()) QrGenerator.generateQrBitmap(uriStr, 400, 400) else null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text(title, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(subtitle, fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)

                if (upiId.isBlank()) {
                    Text("⚠️ Pehle Settings me apna UPI ID save karein", color = Color.Red, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                } else if (bitmap != null) {
                    Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "QR Code",
                            modifier = Modifier.size(180.dp)
                        )
                    }
                    Text("$upiId • ₹${Math.round(amount)}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = ForestPrimary)
                } else {
                    CircularProgressIndicator()
                }

                if (upiId.isNotBlank()) {
                    Button(
                        onClick = {
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uriStr)))
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ForestPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🚀 UPI App Me Kholein", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Band Karein", fontWeight = FontWeight.Bold) }
        }
    )
}
