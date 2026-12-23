package com.example.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.model.OwnerSettings
import com.example.model.TractorEntry
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfGenerator {
    fun generateKisanStatementPdf(
        context: Context,
        kisanName: String,
        village: String,
        phone: String,
        entries: List<TractorEntry>,
        settings: OwnerSettings
    ): File? {
        try {
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas

            val paint = Paint()
            val boldPaint = Paint().apply {
                isFakeBoldText = true
                typeface = Typeface.DEFAULT_BOLD
            }
            
            canvas.drawColor(Color.WHITE)

            // Header Banner (Green)
            paint.color = Color.rgb(27, 94, 32)
            canvas.drawRect(0f, 0f, 595f, 95f, paint)

            // Accent Bar (Yellow)
            paint.color = Color.rgb(251, 192, 45)
            canvas.drawRect(0f, 95f, 595f, 102f, paint)

            // Header Title
            boldPaint.textSize = 24f
            boldPaint.color = Color.rgb(251, 192, 45)
            canvas.drawText("TRACTOR BOOK", 35f, 40f, boldPaint)

            paint.color = Color.WHITE
            paint.textSize = 12f
            canvas.drawText(settings.ownerName.ifBlank { "Tractor Service" }, 35f, 60f, paint)
            
            val contactInfo = listOf(
                if (settings.ownerPhone.isNotBlank()) "Mob: ${settings.ownerPhone}" else "",
                if (settings.upiId.isNotBlank()) "UPI: ${settings.upiId}" else ""
            ).filter { it.isNotBlank() }.joinToString("  |  ")
            if (contactInfo.isNotBlank()) {
                paint.textSize = 10f
                canvas.drawText(contactInfo, 35f, 78f, paint)
            }

            paint.textSize = 10f
            val dateStr = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
            canvas.drawText("Date: $dateStr", 560f - paint.measureText("Date: $dateStr"), 45f, paint)
            canvas.drawText("Kisan Statement", 560f - paint.measureText("Kisan Statement"), 62f, paint)

            // Farmer Info Box
            paint.color = Color.rgb(248, 250, 252)
            canvas.drawRect(35f, 120f, 560f, 175f, paint)
            
            boldPaint.textSize = 13f
            boldPaint.color = Color.rgb(30, 41, 59)
            canvas.drawText("Kisan: $kisanName", 45f, 142f, boldPaint)
            
            paint.textSize = 11f
            paint.color = Color.rgb(30, 41, 59)
            canvas.drawText("Gaon: ${village.ifBlank { "-" }}   |   Mobile: ${phone.ifBlank { "-" }}", 45f, 162f, paint)

            // Summary Totals
            val totalMins = entries.sumOf { it.totalMinutes }
            val totalAmt = entries.sumOf { it.totalAmount }
            val totalPaid = entries.sumOf { it.paidAmount }
            val totalBakaya = entries.sumOf { it.bakaya }

            canvas.drawRect(35f, 190f, 560f, 245f, paint)
            paint.textSize = 11f
            paint.color = Color.rgb(100, 116, 139)
            canvas.drawText("Kul Time", 45f, 210f, paint)
            canvas.drawText("Kul Bill", 180f, 210f, paint)
            canvas.drawText("Paisa Mila", 310f, 210f, paint)
            canvas.drawText("Kul Bakaya", 440f, 210f, paint)

            boldPaint.textSize = 12f
            boldPaint.color = Color.rgb(30, 41, 59)
            canvas.drawText("$totalMins Min", 45f, 230f, boldPaint)
            canvas.drawText("Rs. ${Math.round(totalAmt)}", 180f, 230f, boldPaint)
            
            boldPaint.color = Color.rgb(4, 120, 87)
            canvas.drawText("Rs. ${Math.round(totalPaid)}", 310f, 230f, boldPaint)
            
            boldPaint.color = Color.rgb(185, 28, 28)
            canvas.drawText("Rs. ${Math.round(totalBakaya)}", 440f, 230f, boldPaint)

            // Table Header for Entries
            var startY = 270f
            paint.color = Color.rgb(27, 94, 32)
            canvas.drawRect(35f, startY, 560f, startY + 25f, paint)
            
            boldPaint.textSize = 10f
            boldPaint.color = Color.WHITE
            canvas.drawText("Date", 45f, startY + 17f, boldPaint)
            canvas.drawText("Kaam", 120f, startY + 17f, boldPaint)
            canvas.drawText("Time", 220f, startY + 17f, boldPaint)
            canvas.drawText("Rate", 300f, startY + 17f, boldPaint)
            canvas.drawText("Bill", 380f, startY + 17f, boldPaint)
            canvas.drawText("Bakaya", 470f, startY + 17f, boldPaint)

            startY += 30f
            paint.color = Color.rgb(30, 41, 59)
            paint.textSize = 10f

            for (e in entries) {
                if (startY > 780f) break
                canvas.drawText(e.date, 45f, startY, paint)
                canvas.drawText(e.workType, 120f, startY, paint)
                canvas.drawText("${e.totalMinutes}m", 220f, startY, paint)
                canvas.drawText("Rs.${Math.round(e.rate)}", 300f, startY, paint)
                canvas.drawText("Rs.${Math.round(e.totalAmount)}", 380f, startY, paint)
                
                paint.color = if (e.bakaya > 0) Color.rgb(185, 28, 28) else Color.rgb(4, 120, 87)
                canvas.drawText("Rs.${Math.round(e.bakaya)}", 470f, startY, paint)
                paint.color = Color.rgb(30, 41, 59)

                startY += 20f
            }

            paint.textSize = 9f
            paint.color = Color.rgb(100, 116, 139)
            canvas.drawText("Powered by Tractor Book - Digital Tractor Hisab-Kitab", 297.5f - (paint.measureText("Powered by Tractor Book - Digital Tractor Hisab-Kitab") / 2f), 825f, paint)

            doc.finishPage(page)

            val file = File(context.cacheDir, "TractorBook_${kisanName.replace(Regex("[^a-zA-Z0-9]"), "_")}_Hisab.pdf")
            val outputStream = FileOutputStream(file)
            doc.writeTo(outputStream)
            doc.close()
            outputStream.close()
            return file
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }
}
