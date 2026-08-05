package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.db.ItineraryItemEntity
import com.example.data.db.TripEntity
import java.io.File
import java.io.FileOutputStream

object PdfExporter {

    fun exportItineraryToPdfAndShare(
        context: Context,
        trip: TripEntity,
        items: List<ItineraryItemEntity>
    ): File? {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Size at 72dpi
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint()
        paint.isAntiAlias = true

        // Header Dark Banner (#1F0E3D)
        paint.color = Color.parseColor("#1F0E3D")
        canvas.drawRect(0f, 0f, 595f, 130f, paint)

        // Header Title White
        paint.color = Color.WHITE
        paint.textSize = 24f
        paint.isFakeBoldText = true
        canvas.drawText("ITINERARY DROP", 30f, 45f, paint)

        paint.textSize = 14f
        paint.isFakeBoldText = false
        paint.color = Color.parseColor("#E0D4F7")
        canvas.drawText("Official Offline Travel Itinerary", 30f, 68f, paint)

        // Trip Title
        paint.textSize = 18f
        paint.isFakeBoldText = true
        paint.color = Color.WHITE
        canvas.drawText(trip.title, 30f, 105f, paint)

        // Subtitle / Meta Box
        paint.color = Color.parseColor("#F3EDFC")
        canvas.drawRect(30f, 145f, 565f, 205f, paint)

        paint.color = Color.parseColor("#3D1E6D")
        paint.textSize = 12f
        paint.isFakeBoldText = true
        canvas.drawText("DESTINATION: ${trip.destination.uppercase()}", 45f, 170f, paint)
        canvas.drawText("DATES: ${trip.startDate} - ${trip.endDate}", 45f, 190f, paint)

        canvas.drawText("SHARE CODE: ${trip.shareCode}", 320f, 170f, paint)
        canvas.drawText("EST. BUDGET: ${trip.budget} ${trip.currency}", 320f, 190f, paint)

        // Timeline List Header
        var yPos = 240f
        paint.color = Color.parseColor("#1F0E3D")
        paint.textSize = 14f
        paint.isFakeBoldText = true
        canvas.drawText("DAY-BY-DAY SCHEDULE & BOOKINGS", 30f, yPos, paint)

        paint.color = Color.parseColor("#7B2CBF")
        paint.strokeWidth = 2f
        canvas.drawLine(30f, yPos + 8f, 565f, yPos + 8f, paint)

        yPos += 30f

        val groupedItems = items.groupBy { it.dayNumber }

        if (groupedItems.isEmpty()) {
            paint.color = Color.GRAY
            paint.textSize = 12f
            paint.isFakeBoldText = false
            canvas.drawText("No items added to itinerary yet.", 30f, yPos, paint)
        } else {
            groupedItems.toSortedMap().forEach { (day, dayItems) ->
                // Day Heading
                paint.color = Color.parseColor("#3D1E6D")
                paint.textSize = 13f
                paint.isFakeBoldText = true
                canvas.drawText("DAY $day SCHEDULE", 30f, yPos, paint)
                yPos += 20f

                dayItems.forEach { item ->
                    if (yPos > 780) {
                        // End current page if overflow
                        return@forEach
                    }

                    // Card Background for item
                    paint.color = Color.parseColor("#FAFAFF")
                    canvas.drawRect(30f, yPos, 565f, yPos + 55f, paint)

                    paint.color = Color.parseColor("#1F0E3D")
                    paint.textSize = 12f
                    paint.isFakeBoldText = true
                    canvas.drawText("${item.time}  •  ${item.title}", 45f, yPos + 20f, paint)

                    paint.color = Color.DKGRAY
                    paint.textSize = 10f
                    paint.isFakeBoldText = false
                    val desc = if (item.description.length > 60) item.description.take(57) + "..." else item.description
                    canvas.drawText("📍 ${item.locationName} | $desc", 45f, yPos + 38f, paint)

                    // Booking tag
                    val statusText = if (item.isBooked) "✓ BOOKED" else "PENDING"
                    paint.color = if (item.isBooked) Color.parseColor("#00875A") else Color.parseColor("#FF8B00")
                    paint.textSize = 10f
                    paint.isFakeBoldText = true
                    canvas.drawText(statusText, 480f, yPos + 20f, paint)

                    if (item.cost > 0) {
                        paint.color = Color.parseColor("#3D1E6D")
                        canvas.drawText("${item.cost} ${trip.currency}", 480f, yPos + 38f, paint)
                    }

                    yPos += 65f
                }
                yPos += 10f
            }
        }

        // Footer
        paint.color = Color.GRAY
        paint.textSize = 9f
        paint.isFakeBoldText = false
        canvas.drawText("Generated via Itinerary Drop App • Exported for Offline Use", 30f, 820f, paint)

        pdfDocument.finishPage(page)

        // Save PDF file
        val pdfFile = File(context.cacheDir, "Itinerary_${trip.title.replace(" ", "_")}.pdf")
        try {
            val fos = FileOutputStream(pdfFile)
            pdfDocument.writeTo(fos)
            pdfDocument.close()
            fos.close()

            // Share via Intent
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Offline Itinerary: ${trip.title}")
                putExtra(Intent.EXTRA_TEXT, "Here is our offline trip itinerary for ${trip.destination}, generated with Itinerary Drop!")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share or Save PDF Itinerary"))
            return pdfFile
        } catch (e: Exception) {
            e.printStackTrace()
            pdfDocument.close()
            return null
        }
    }
}
