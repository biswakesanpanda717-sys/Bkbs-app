package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.local.MemberFormEntity
import com.example.data.model.ApprovalStatus
import com.example.data.model.SamajConstants
import java.io.FileOutputStream

/**
 * Renders high-resolution Front & Back Digital Membership ID Cards (CR80 aspect ratio),
 * exports them as a print-ready PDF or PNG to Downloads, and supports native Android PrintManager.
 */
object IdCardExporter {

    private const val CARD_W = 1012
    private const val CARD_H = 638

    private val COLOR_MAROON = Color.parseColor("#7F1D1D")
    private val COLOR_MAROON_DARK = Color.parseColor("#540F0F")
    private val COLOR_GOLD = Color.parseColor("#F59E0B")
    private val COLOR_GOLD_LIGHT = Color.parseColor("#FEF3C7")
    private val COLOR_IVORY = Color.parseColor("#FDFBF7")
    private val COLOR_INK = Color.parseColor("#231815")
    private val COLOR_MUTED = Color.parseColor("#5C4B45")
    private val COLOR_CRIMSON = Color.parseColor("#DC2626")

    fun buildVerificationQrPayload(form: MemberFormEntity): String {
        return buildString {
            append("BYASAKSHETRA BRAHMANA SAMAJ\n")
            append("ID: ${form.serialNumber}\n")
            append("Name: ${form.fullName}\n")
            append("Father: ${form.fatherName}\n")
            append("Gotra: ${form.gotra}\n")
            append("Blood: ${form.bloodGroup}\n")
            append("Mob: ${form.mobileNumber}\n")
            append("Status: ${ApprovalStatus.fromString(form.approvalStatus).english}")
        }
    }

    fun renderFrontCardBitmap(context: Context, form: MemberFormEntity): Bitmap {
        val bmp = Bitmap.createBitmap(CARD_W, CARD_H, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val odiaFont = runCatching { ResourcesCompat.getFont(context, R.font.noto_sans_oriya) }.getOrNull() ?: Typeface.SANS_SERIF
        val boldFont = Typeface.create(odiaFont, Typeface.BOLD)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Card Base Background
        paint.color = COLOR_IVORY
        canvas.drawRoundRect(RectF(0f, 0f, CARD_W.toFloat(), CARD_H.toFloat()), 32f, 32f, paint)

        // Maroon Gradient Header
        paint.shader = LinearGradient(0f, 0f, CARD_W.toFloat(), 175f, COLOR_MAROON_DARK, COLOR_MAROON, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(RectF(0f, 0f, CARD_W.toFloat(), 175f), 32f, 32f, paint)
        canvas.drawRect(0f, 130f, CARD_W.toFloat(), 175f, paint)
        paint.shader = null

        // Gold Accent Bar
        paint.color = COLOR_GOLD
        canvas.drawRect(0f, 175f, CARD_W.toFloat(), 187f, paint)

        // Seal Crest Left (Official Logo inside crisp white circular medallion)
        val seal = runCatching { BitmapFactory.decodeResource(context.resources, R.drawable.img_samaj_seal) }.getOrNull()
        if (seal != null) {
            val cx = 92f
            val cy = 88f
            val radius = 64f
            paint.color = Color.WHITE
            canvas.drawCircle(cx, cy, radius, paint)
            canvas.drawBitmap(seal, null, RectF(cx - 56f, cy - 56f, cx + 56f, cy + 56f), null)
            val sealRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                color = COLOR_GOLD
                strokeWidth = 4f
            }
            canvas.drawCircle(cx, cy, radius, sealRing)
            seal.recycle()
        }

        // Header Text
        val centerP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldFont
            textAlign = Paint.Align.CENTER
        }
        centerP.color = COLOR_GOLD_LIGHT
        centerP.textSize = 20f
        canvas.drawText(SamajConstants.MOTTO_OR, CARD_W / 2f + 46f, 44f, centerP)

        centerP.color = Color.WHITE
        centerP.textSize = 31f
        canvas.drawText(SamajConstants.SAMAJ_NAME_EN, CARD_W / 2f + 46f, 88f, centerP)

        centerP.color = COLOR_GOLD_LIGHT
        centerP.textSize = 27f
        canvas.drawText(SamajConstants.SAMAJ_NAME_OR, CARD_W / 2f + 46f, 128f, centerP)

        centerP.typeface = odiaFont
        centerP.color = Color.WHITE
        centerP.textSize = 18f
        canvas.drawText("Jhirpani, Rourkela - 769042  •  IDENTITY CARD / ପରିଚୟ ପତ୍ର", CARD_W / 2f + 46f, 159f, centerP)

        // Passport Photo Frame
        val photoRect = RectF(38f, 214f, 256f, 488f)
        paint.color = Color.WHITE
        canvas.drawRoundRect(photoRect, 18f, 18f, paint)
        val photoBmp = MediaStorageHelper.loadBitmapFromPath(form.passportPhotoPath, 500)
        if (photoBmp != null) {
            drawCenterCrop(canvas, photoBmp, RectF(photoRect.left + 6f, photoRect.top + 6f, photoRect.right - 6f, photoRect.bottom - 6f))
            photoBmp.recycle()
        } else {
            val ph = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textAlign = Paint.Align.CENTER
                color = COLOR_MUTED
                textSize = 24f
                typeface = boldFont
            }
            canvas.drawText("MEMBER", photoRect.centerX(), photoRect.centerY() - 10f, ph)
            canvas.drawText("PHOTO", photoRect.centerX(), photoRect.centerY() + 24f, ph)
        }
        val borderP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = COLOR_GOLD
            strokeWidth = 6f
        }
        canvas.drawRoundRect(photoRect, 18f, 18f, borderP)

        // Member ID Pill under photo
        val idPill = RectF(38f, 504f, 256f, 560f)
        paint.color = COLOR_MAROON
        canvas.drawRoundRect(idPill, 14f, 14f, paint)
        centerP.color = COLOR_GOLD_LIGHT
        centerP.textSize = 24f
        centerP.typeface = boldFont
        canvas.drawText(form.serialNumber.ifBlank { "BKBS2026/001" }, idPill.centerX(), idPill.centerY() + 9f, centerP)

        // Member Details Right Column
        val startX = 290f
        var y = 248f
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldFont
            textSize = 36f
            color = COLOR_MAROON_DARK
        }
        canvas.drawText(form.fullName.ifBlank { "Member Name" }.take(28), startX, y, namePaint)
        y += 42f

        // Category + Blood Group Chips
        paint.color = COLOR_GOLD_LIGHT
        canvas.drawRoundRect(RectF(startX, y - 28f, startX + 340f, y + 14f), 12f, 12f, paint)
        val chipP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldFont
            textSize = 21f
            color = COLOR_MAROON
        }
        canvas.drawText(form.membershipCategory, startX + 16f, y, chipP)

        if (form.bloodGroup.isNotBlank()) {
            paint.color = COLOR_CRIMSON
            canvas.drawRoundRect(RectF(startX + 360f, y - 28f, startX + 515f, y + 14f), 12f, 12f, paint)
            chipP.color = Color.WHITE
            canvas.drawText("Blood: ${form.bloodGroup}", startX + 378f, y, chipP)
        }
        y += 56f

        val lblP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldFont
            textSize = 21f
            color = COLOR_MUTED
        }
        val valP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldFont
            textSize = 24f
            color = COLOR_INK
        }

        fun drawRow(label: String, value: String) {
            canvas.drawText(label, startX, y, lblP)
            canvas.drawText(value.ifBlank { "-" }.take(30), startX + 210f, y, valP)
            y += 46f
        }

        drawRow("ପିତା / Father:", form.fatherName)
        drawRow("ଗୋତ୍ର / Gotra:", form.gotra)
        drawRow("ମୋବାଇଲ୍ / Mobile:", form.mobileNumber)
        drawRow("ସ୍ଥିତି / Status:", ApprovalStatus.fromString(form.approvalStatus).bilingual())

        // Bottom Maroon Strip
        paint.color = COLOR_MAROON
        canvas.drawRect(0f, CARD_H - 54f, CARD_W.toFloat(), CARD_H.toFloat(), paint)
        val footP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = odiaFont
            textSize = 18f
            color = COLOR_GOLD_LIGHT
        }
        canvas.drawText("Valid Official Identity Card  •  ${SamajConstants.OFFICE_EMAIL}", 38f, CARD_H - 20f, footP)
        footP.textAlign = Paint.Align.RIGHT
        footP.typeface = boldFont
        canvas.drawText("Authorized Signatory", CARD_W - 38f, CARD_H - 20f, footP)

        // Outer Card Border
        borderP.color = COLOR_MAROON
        borderP.strokeWidth = 5f
        canvas.drawRoundRect(RectF(2.5f, 2.5f, CARD_W - 2.5f, CARD_H - 2.5f), 30f, 30f, borderP)
        return bmp
    }

    fun renderBackCardBitmap(context: Context, form: MemberFormEntity): Bitmap {
        val bmp = Bitmap.createBitmap(CARD_W, CARD_H, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val odiaFont = runCatching { ResourcesCompat.getFont(context, R.font.noto_sans_oriya) }.getOrNull() ?: Typeface.SANS_SERIF
        val boldFont = Typeface.create(odiaFont, Typeface.BOLD)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Base Ivory Background
        paint.color = COLOR_IVORY
        canvas.drawRoundRect(RectF(0f, 0f, CARD_W.toFloat(), CARD_H.toFloat()), 32f, 32f, paint)

        // Top Maroon Strip
        paint.color = COLOR_MAROON
        canvas.drawRect(0f, 0f, CARD_W.toFloat(), 86f, paint)
        paint.color = COLOR_GOLD
        canvas.drawRect(0f, 86f, CARD_W.toFloat(), 96f, paint)

        val headP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldFont
            textSize = 24f
            color = COLOR_GOLD_LIGHT
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(SamajConstants.INVOCATION, CARD_W / 2f, 36f, headP)
        headP.color = Color.WHITE
        headP.textSize = 22f
        canvas.drawText("MEMBER VERIFICATION & EMERGENCY DETAILS  •  ${form.serialNumber}", CARD_W / 2f, 70f, headP)

        // Left Column: Address + Emergency Contact + Kula Info
        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = odiaFont
            textSize = 22f
            color = COLOR_INK
        }
        val headingP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldFont
            textSize = 21f
            color = COLOR_MAROON
        }

        var y = 136f
        val leftX = 40f
        val leftMaxW = 600

        canvas.drawText("ସ୍ଥାନୀୟ ଠିକଣା / LOCAL ADDRESS:", leftX, y, headingP)
        y += 10f
        val addrStr = form.getLocalFullAddress().ifBlank { form.permanentAddress.ifBlank { "Jhirpani, Rourkela - 769042" } }
        val addrLayout = StaticLayout.Builder.obtain(addrStr, 0, addrStr.length, textPaint, leftMaxW).build()
        canvas.save()
        canvas.translate(leftX, y)
        addrLayout.draw(canvas)
        canvas.restore()
        y += addrLayout.height + 28f

        if (form.permanentAddress.isNotBlank()) {
            canvas.drawText("ସ୍ଥାୟୀ ଠିକଣା / PERMANENT ADDRESS:", leftX, y, headingP)
            y += 10f
            val permLayout = StaticLayout.Builder.obtain(form.permanentAddress.take(120), 0, form.permanentAddress.take(120).length, textPaint, leftMaxW).build()
            canvas.save()
            canvas.translate(leftX, y)
            permLayout.draw(canvas)
            canvas.restore()
            y += permLayout.height + 26f
        }

        // Emergency Contact Card Box
        val emTop = maxOf(y, 355f)
        val emRect = RectF(leftX, emTop, leftX + 600f, emTop + 122f)
        paint.color = COLOR_GOLD_LIGHT
        canvas.drawRoundRect(emRect, 14f, 14f, paint)
        val emBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = COLOR_GOLD
            strokeWidth = 3f
        }
        canvas.drawRoundRect(emRect, 14f, 14f, emBorder)

        canvas.drawText("ଜରୁରୀକାଳୀନ ଯୋଗାଯୋଗ / EMERGENCY CONTACT", leftX + 18f, emTop + 34f, headingP)
        val emTextP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldFont
            textSize = 22f
            color = COLOR_INK
        }
        val emNameRel = listOf(form.emergencyName, form.emergencyRelation.takeIf { it.isNotBlank() }?.let { "($it)" })
            .filterNotNull().filter { it.isNotBlank() }.joinToString(" ").ifBlank { "Not Provided" }
        canvas.drawText(emNameRel, leftX + 18f, emTop + 70f, emTextP)
        canvas.drawText("Phone: ${form.emergencyPhone.ifBlank { form.mobileNumber.ifBlank { "-" } }}", leftX + 18f, emTop + 102f, emTextP)

        // Verification QR Code on Right
        val qrSize = 290
        val qrBmp = QrCodeGenerator.generateBitmap(buildVerificationQrPayload(form), qrSize, COLOR_MAROON_DARK, Color.WHITE)
        val qrBox = RectF(680f, 132f, 970f, 422f)
        paint.color = Color.WHITE
        canvas.drawRoundRect(qrBox, 16f, 16f, paint)
        canvas.drawBitmap(qrBmp, null, RectF(qrBox.left + 10f, qrBox.top + 10f, qrBox.right - 10f, qrBox.bottom - 10f), null)
        qrBmp.recycle()
        canvas.drawRoundRect(qrBox, 16f, 16f, emBorder)

        val qrLbl = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldFont
            textSize = 18f
            color = COLOR_MAROON
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("SCAN TO VERIFY MEMBER", qrBox.centerX(), 452f, qrLbl)
        qrLbl.typeface = odiaFont
        qrLbl.color = COLOR_MUTED
        qrLbl.textSize = 16f
        canvas.drawText("ସଦସ୍ୟତା ଯାଞ୍ଚ QR କୋଡ୍", qrBox.centerX(), 478f, qrLbl)

        // Bottom Office Return Instructions
        paint.color = COLOR_MAROON
        canvas.drawRect(0f, CARD_H - 96f, CARD_W.toFloat(), CARD_H.toFloat(), paint)
        val footP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldFont
            textSize = 19f
            color = COLOR_GOLD_LIGHT
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("If found, please return to: ${SamajConstants.SAMAJ_NAME_EN}", CARD_W / 2f, CARD_H - 58f, footP)
        footP.typeface = odiaFont
        footP.color = Color.WHITE
        footP.textSize = 18f
        canvas.drawText("${SamajConstants.OFFICE_ADDRESS_EN}  •  Email: ${SamajConstants.OFFICE_EMAIL}", CARD_W / 2f, CARD_H - 24f, footP)

        val outerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = COLOR_MAROON
            strokeWidth = 5f
        }
        canvas.drawRoundRect(RectF(2.5f, 2.5f, CARD_W - 2.5f, CARD_H - 2.5f), 30f, 30f, outerBorder)
        return bmp
    }

    fun exportIdCardPdfToDownloads(context: Context, form: MemberFormEntity): ExportResult {
        val safeSerial = form.serialNumber.replace("/", "_").ifBlank { "BKBS2026_ID" }
        val fileName = "${safeSerial}_ID_Card.pdf"
        return MediaStorageHelper.saveToDownloads(context, fileName, "application/pdf") { out ->
            val pdf = buildIdCardPdfDocument(context, form)
            try {
                pdf.writeTo(out)
            } finally {
                pdf.close()
            }
        }
    }

    fun exportIdCardImageToDownloads(context: Context, form: MemberFormEntity): ExportResult {
        val safeSerial = form.serialNumber.replace("/", "_").ifBlank { "BKBS2026_ID" }
        val fileName = "${safeSerial}_ID_Card.png"
        return MediaStorageHelper.saveToDownloads(context, fileName, "image/png") { out ->
            val front = renderFrontCardBitmap(context, form)
            val back = renderBackCardBitmap(context, form)
            val combined = Bitmap.createBitmap(CARD_W + 64, CARD_H * 2 + 112, Bitmap.Config.ARGB_8888)
            val c = Canvas(combined)
            c.drawColor(COLOR_IVORY)
            c.drawBitmap(front, 32f, 32f, null)
            c.drawBitmap(back, 32f, CARD_H + 80f, null)
            combined.compress(Bitmap.CompressFormat.PNG, 100, out)
            front.recycle()
            back.recycle()
            combined.recycle()
        }
    }

    fun printIdCard(context: Context, form: MemberFormEntity) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = "BKBS_ID_${form.serialNumber.replace("/", "_")}"
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                val pdf = buildIdCardPdfDocument(context, form)
                try {
                    FileOutputStream(destination.fileDescriptor).use { out ->
                        pdf.writeTo(out)
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                } finally {
                    pdf.close()
                }
            }
        }
        printManager.print(jobName, adapter, PrintAttributes.Builder().build())
    }

    private fun buildIdCardPdfDocument(context: Context, form: MemberFormEntity): PdfDocument {
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas
        canvas.drawColor(COLOR_IVORY)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.DEFAULT_BOLD
            textSize = 14f
            color = COLOR_MAROON
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("BYASAKSHETRA BRAHMANA SAMAJ — DIGITAL MEMBERSHIP ID CARD", 595f / 2f, 44f, titlePaint)
        titlePaint.textSize = 10f
        titlePaint.color = COLOR_MUTED
        canvas.drawText("Print-Ready Front & Back Card  •  Member ID: ${form.serialNumber}", 595f / 2f, 62f, titlePaint)

        val front = renderFrontCardBitmap(context, form)
        val back = renderBackCardBitmap(context, form)

        val drawW = 420f
        val drawH = drawW * (CARD_H.toFloat() / CARD_W.toFloat())
        val left = (595f - drawW) / 2f

        canvas.drawText("FRONT SIDE (ସମ୍ମୁଖ ଭାଗ)", 595f / 2f, 94f, titlePaint)
        canvas.drawBitmap(front, null, RectF(left, 102f, left + drawW, 102f + drawH), null)

        val backTop = 102f + drawH + 56f
        canvas.drawText("BACK SIDE (ପୃଷ୍ଠ ଭାଗ)", 595f / 2f, backTop - 8f, titlePaint)
        canvas.drawBitmap(back, null, RectF(left, backTop, left + drawW, backTop + drawH), null)

        front.recycle()
        back.recycle()
        pdf.finishPage(page)
        return pdf
    }

    private fun drawCenterCrop(canvas: Canvas, bmp: Bitmap, dest: RectF) {
        val srcRatio = bmp.width.toFloat() / bmp.height.toFloat()
        val dstRatio = dest.width() / dest.height()
        val src = if (srcRatio > dstRatio) {
            val w = (bmp.height * dstRatio).toInt()
            val x = (bmp.width - w) / 2
            Rect(x, 0, x + w, bmp.height)
        } else {
            val h = (bmp.width / dstRatio).toInt()
            val y = (bmp.height - h) / 2
            Rect(0, y, bmp.width, y + h)
        }
        canvas.drawBitmap(bmp, src, dest, null)
    }
}
