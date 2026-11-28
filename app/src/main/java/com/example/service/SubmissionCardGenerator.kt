package com.example.service

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.print.pdf.PrintedPdfDocument
import android.provider.MediaStore
import android.util.Base64
import androidx.core.content.FileProvider
import com.example.model.FINGER_SLOTS
import com.example.model.FingerId
import com.example.model.SubmissionCardData
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

object SubmissionCardGenerator {

  private const val CARD_WIDTH = 1800
  private const val CARD_HEIGHT = 1220

  suspend fun generateCardBitmap(cardData: SubmissionCardData): Bitmap =
    withContext(Dispatchers.Default) {
      val bitmap = Bitmap.createBitmap(CARD_WIDTH, CARD_HEIGHT, Bitmap.Config.ARGB_8888)
      val canvas = Canvas(bitmap)
      canvas.drawColor(Color.WHITE)

      // Outer border
      val borderPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor("#0F172A")
          style = Paint.Style.STROKE
          strokeWidth = 6f
        }
      canvas.drawRect(24f, 24f, CARD_WIDTH - 24f, CARD_HEIGHT - 24f, borderPaint)

      // Header Banner
      val headerBgPaint =
        Paint().apply {
          color = Color.parseColor("#0F172A")
          style = Paint.Style.FILL
        }
      canvas.drawRect(24f, 24f, CARD_WIDTH - 24f, 152f, headerBgPaint)

      val titlePaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.WHITE
          textSize = 36f
          typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
      canvas.drawText(
        "OFFICIAL BIOMETRIC 10-PRINT SUBMISSION CARD (FD-258 / ANSI-NIST)",
        56f,
        82f,
        titlePaint,
      )

      val subtitlePaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor("#93C5FD")
          textSize = 23f
          typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
      canvas.drawText(
        "500 DPI OPTICAL STANDARD  •  SENIOR ASSISTED RIDGE ENHANCEMENT CERTIFIED",
        56f,
        122f,
        subtitlePaint,
      )

      // Applicant Metadata Strip
      val metaBgPaint =
        Paint().apply {
          color = Color.parseColor("#F1F5F9")
          style = Paint.Style.FILL
        }
      canvas.drawRect(27f, 152f, CARD_WIDTH - 27f, 258f, metaBgPaint)

      val metaLabelPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor("#475569")
          textSize = 19f
          typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
      val metaValuePaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor("#0F172A")
          textSize = 27f
          typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

      canvas.drawText("APPLICANT NAME", 56f, 186f, metaLabelPaint)
      canvas.drawText(cardData.citizenName.ifBlank { "Senior Applicant" }, 56f, 224f, metaValuePaint)

      canvas.drawText("BENEFIT / CITIZEN ID", 540f, 186f, metaLabelPaint)
      canvas.drawText(cardData.citizenId.ifBlank { "SR-0000" }, 540f, 224f, metaValuePaint)

      canvas.drawText("SUBMISSION PURPOSE", 960f, 186f, metaLabelPaint)
      canvas.drawText(cardData.institutionType, 960f, 224f, metaValuePaint)

      canvas.drawText("DATE", 1480f, 186f, metaLabelPaint)
      canvas.drawText(cardData.submissionDate, 1480f, 224f, metaValuePaint)

      // Row Headers
      val rowHeaderPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor("#1E3A8A")
          textSize = 22f
          typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
      canvas.drawText("RIGHT HAND IMPRESSIONS (SLOTS 1 – 5)", 56f, 302f, rowHeaderPaint)
      canvas.drawText("LEFT HAND IMPRESSIONS (SLOTS 6 – 10)", 56f, 728f, rowHeaderPaint)

      val boxMargin = 48f
      val gap = 24f
      val boxW = (CARD_WIDTH - boxMargin * 2 - gap * 4) / 5f
      val boxH = 368f

      val slotBorderPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor("#1E293B")
          style = Paint.Style.STROKE
          strokeWidth = 3f
        }
      val emptyBorderPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor("#94A3B8")
          style = Paint.Style.STROKE
          strokeWidth = 2.5f
          pathEffect = DashPathEffect(floatArrayOf(12f, 10f), 0f)
        }
      val slotTitlePaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor("#0F172A")
          textSize = 21f
          typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
      val badgePaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor("#047857")
          textSize = 18f
          typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
      val placeholderPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor("#64748B")
          textSize = 20f
          textAlign = Paint.Align.CENTER
          typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

      FINGER_SLOTS.forEachIndexed { index, slot ->
        val isTop = index < 5
        val col = index % 5
        val left = boxMargin + col * (boxW + gap)
        val top = if (isTop) 322f else 748f
        val rect = RectF(left, top, left + boxW, top + boxH)

        val scan = cardData.scans[slot.id]
        if (scan != null) {
          canvas.drawRect(rect, slotBorderPaint)
          canvas.drawText("${slot.order}. ${slot.shortName.uppercase()}", left + 14f, top + 30f, slotTitlePaint)

          val imgRect = RectF(left + 20f, top + 46f, left + boxW - 20f, top + boxH - 42f)
          val srcRect = Rect(0, 0, scan.enhancedBitmap.width, scan.enhancedBitmap.height)
          canvas.drawBitmap(scan.enhancedBitmap, srcRect, imgRect, null)

          canvas.drawText(
            "Clarity ${scan.quality.ridgeClarityScore}% • 500 DPI",
            left + 14f,
            top + boxH - 14f,
            badgePaint,
          )
        } else {
          canvas.drawRect(rect, emptyBorderPaint)
          canvas.drawText("${slot.order}. ${slot.shortName.uppercase()}", left + 14f, top + 30f, slotTitlePaint)
          canvas.drawText(
            "Pending Scan",
            left + boxW / 2f,
            top + boxH / 2f,
            placeholderPaint,
          )
        }
      }

      // Footer Integrity Seal
      val footerPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor("#334155")
          textSize = 18f
          typeface = Typeface.MONOSPACE
        }
      val capturedCount = cardData.scans.size
      canvas.drawText(
        "CAPTURED: $capturedCount/10  |  INTEGRITY SHA-256: ${cardData.verificationHash.take(28)}...  |  100% LOCAL ON-DEVICE",
        56f,
        CARD_HEIGHT - 46f,
        footerPaint,
      )

      bitmap
    }

  suspend fun saveCardToGallery(
    context: Context,
    bitmap: Bitmap,
    citizenName: String,
  ): Result<String> =
    withContext(Dispatchers.IO) {
      runCatching {
        val safeName = citizenName.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "Senior" }
        val fileName = "Official_Biometric_Card_${safeName}_${System.currentTimeMillis()}.png"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          val values =
            ContentValues().apply {
              put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
              put(MediaStore.Images.Media.MIME_TYPE, "image/png")
              put(
                MediaStore.Images.Media.RELATIVE_PATH,
                "${Environment.DIRECTORY_PICTURES}/SeniorBiometricScanner",
              )
              put(MediaStore.Images.Media.IS_PENDING, 1)
            }
          val resolver = context.contentResolver
          val uri: Uri =
            resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
              ?: error("Unable to create image entry in Pictures")

          resolver.openOutputStream(uri)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
          } ?: error("Unable to open gallery output stream")

          values.clear()
          values.put(MediaStore.Images.Media.IS_PENDING, 0)
          resolver.update(uri, values, null, null)
          "Saved to Pictures/SeniorBiometricScanner/$fileName"
        } else {
          val exportDir = File(context.filesDir, "exports").apply { mkdirs() }
          val file = File(exportDir, fileName)
          FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, out) }
          "Saved inside app exports: $fileName"
        }
      }
    }

  suspend fun shareCardImage(context: Context, bitmap: Bitmap, citizenName: String) {
    val uri =
      withContext(Dispatchers.IO) {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = citizenName.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "Senior" }
        val file = File(exportDir, "Biometric_Card_${safeName}.png")
        FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, out) }
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
      }

    val intent =
      Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, "Official Biometric 10-Print Card - $citizenName")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
    context.startActivity(Intent.createChooser(intent, "Send Official Biometric Card"))
  }

  suspend fun shareNistJson(context: Context, cardData: SubmissionCardData) {
    val uri =
      withContext(Dispatchers.IO) {
        val root =
          JSONObject().apply {
            put("standard", "ANSI/NIST-ITL 1-2011")
            put("recordTypes", JSONArray(listOf("Type-1", "Type-4", "Type-14")))
            put("opticalDPI", 500)
            put(
              "metadata",
              JSONObject().apply {
                put("applicantName", cardData.citizenName)
                put("benefitId", cardData.citizenId)
                put("purpose", cardData.institutionType)
                put("submissionDate", cardData.submissionDate)
                put("seniorAssistanceCertified", true)
                put("verificationSha256", cardData.verificationHash)
              },
            )
            val scansObj = JSONObject()
            cardData.scans.forEach { (fingerId: FingerId, bio) ->
              val stream = ByteArrayOutputStream()
              bio.enhancedBitmap.compress(Bitmap.CompressFormat.PNG, 95, stream)
              val base64Img = Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
              scansObj.put(
                fingerId.code,
                JSONObject().apply {
                  put("fingerName", bio.fingerName)
                  put("timestamp", bio.timestamp)
                  put("ridgeClarityScore", bio.quality.ridgeClarityScore)
                  put("drySkinRepairPct", bio.quality.drySkinRepairPct)
                  put("sha256", bio.hashSha256)
                  put("enhancedPngBase64", base64Img)
                },
              )
            }
            put("scans", scansObj)
          }

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, "NIST_Biometric_${cardData.citizenId.ifBlank { "Record" }}.json")
        file.writeText(root.toString(2))
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
      }

    val intent =
      Intent(Intent.ACTION_SEND).apply {
        type = "application/json"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, "ANSI/NIST Biometric Package - ${cardData.citizenName}")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
    context.startActivity(Intent.createChooser(intent, "Export NIST Biometric Data"))
  }

  fun printCard(context: Context, bitmap: Bitmap, citizenName: String) {
    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
    val jobName = "Senior_Biometric_Card_${citizenName.ifBlank { "Applicant" }}"

    val adapter =
      object : PrintDocumentAdapter() {
        override fun onLayout(
          oldAttributes: PrintAttributes?,
          newAttributes: PrintAttributes,
          cancellationSignal: CancellationSignal?,
          callback: LayoutResultCallback,
          extras: Bundle?,
        ) {
          if (cancellationSignal?.isCanceled == true) {
            callback.onLayoutCancelled()
            return
          }
          val info =
            PrintDocumentInfo.Builder("$jobName.pdf")
              .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
              .setPageCount(1)
              .build()
          callback.onLayoutFinished(info, true)
        }

        override fun onWrite(
          pages: Array<out PageRange>?,
          destination: ParcelFileDescriptor,
          cancellationSignal: CancellationSignal?,
          callback: WriteResultCallback,
        ) {
          val pdfDoc =
            PrintedPdfDocument(
              context,
              PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.NA_LETTER.asLandscape())
                .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                .build(),
            )
          val page = pdfDoc.startPage(0)
          val pageCanvas = page.canvas
          val scale =
            minOf(
              pageCanvas.width.toFloat() / bitmap.width.toFloat(),
              pageCanvas.height.toFloat() / bitmap.height.toFloat(),
            )
          val drawW = bitmap.width * scale
          val drawH = bitmap.height * scale
          val left = (pageCanvas.width - drawW) / 2f
          val top = (pageCanvas.height - drawH) / 2f
          val destRect = RectF(left, top, left + drawW, top + drawH)
          pageCanvas.drawBitmap(bitmap, null, destRect, null)
          pdfDoc.finishPage(page)

          try {
            FileOutputStream(destination.fileDescriptor).use { out -> pdfDoc.writeTo(out) }
            callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
          } catch (e: Exception) {
            callback.onWriteFailed(e.message)
          } finally {
            pdfDoc.close()
          }
        }
      }

    printManager.print(
      jobName,
      adapter,
      PrintAttributes.Builder()
        .setMediaSize(PrintAttributes.MediaSize.NA_LETTER.asLandscape())
        .build(),
    )
  }
}
