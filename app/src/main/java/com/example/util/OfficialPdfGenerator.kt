package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.local.MemberFormEntity
import com.example.data.model.ApprovalStatus
import com.example.data.model.SamajConstants
import kotlin.math.max

/**
 * Generates an official A4 (595 x 842 pt) multi-page bilingual (Odia + English) PDF
 * containing all 8 official membership sections, passport photo, joint family photo,
 * drawn digital signature, verification QR code, and saves it to Downloads.
 */
object OfficialPdfGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 32f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN_X * 2)
    private const val BOTTOM_LIMIT = PAGE_HEIGHT - 44f

    private val COLOR_MAROON = Color.parseColor("#7F1D1D")
    private val COLOR_GOLD = Color.parseColor("#D97706")
    private val COLOR_GOLD_LIGHT = Color.parseColor("#FEF3C7")
    private val COLOR_IVORY = Color.parseColor("#FDFBF7")
    private val COLOR_INK = Color.parseColor("#231815")
    private val COLOR_MUTED = Color.parseColor("#5C4B45")
    private val COLOR_BORDER = Color.parseColor("#D6C5B0")
    private val COLOR_STRIPE = Color.parseColor("#F8F3EB")

    fun generateAndSaveMemberPdf(context: Context, form: MemberFormEntity): ExportResult {
        val safeSerial = form.serialNumber.replace("/", "_").ifBlank { "BKBS2026_FORM" }
        val fileName = "${safeSerial}_Official_Form.pdf"

        return MediaStorageHelper.saveToDownloads(
            context = context,
            fileName = fileName,
            mimeType = "application/pdf"
        ) { outputStream ->
            val pdf = buildPdfDocument(context, form)
            try {
                pdf.writeTo(outputStream)
            } finally {
                pdf.close()
            }
        }
    }

    private fun buildPdfDocument(context: Context, form: MemberFormEntity): PdfDocument {
        val pdf = PdfDocument()
        val odiaTypeface = runCatching {
            ResourcesCompat.getFont(context, R.font.noto_sans_oriya)
        }.getOrNull() ?: Typeface.SANS_SERIF
        val boldTypeface = Typeface.create(odiaTypeface, Typeface.BOLD)

        val painter = PdfPageWriter(pdf, context, odiaTypeface, boldTypeface, form.serialNumber)
        painter.startFirstPage(form)

        // PART 1: Head of Family Details
        painter.drawSectionBanner("ଭାଗ-୧: ପରିବାର ମୁଖ୍ୟଙ୍କ ବିବରଣୀ  |  PART 1: HEAD OF FAMILY DETAILS")
        painter.drawFieldGrid(
            listOf(
                "ସମ୍ପୂର୍ଣ୍ଣ ନାମ / Full Name" to form.fullName,
                "ଲିଙ୍ଗ / Gender" to form.gender,
                "ପିତାଙ୍କ ନାମ / Father's Name" to form.fatherName,
                "ମାତାଙ୍କ ନାମ / Mother's Name" to form.motherName,
                "ଜନ୍ମ ତାରିଖ ଓ ବୟସ / DOB & Age" to listOf(form.dob, form.age.takeIf { it.isNotBlank() }?.let { "$it yrs" }).filterNotNull().joinToString(" | "),
                "ବୈବାହିକ ସ୍ଥିତି / Marital Status" to form.maritalStatus,
                "ଗୋତ୍ର / Gotra" to form.gotra,
                "ପ୍ରବର / Pravara" to form.pravara,
                "ଶାଖା ଓ ବେଦ / Shakha & Veda" to form.shakhaVeda,
                "ରକ୍ତ ବର୍ଗ / Blood Group" to form.bloodGroup,
                "ପୈତୃକ ଶାସନ / Ancestral Sasana" to form.ancestralSasana,
                "ସର୍ବୋଚ୍ଚ ଶିକ୍ଷା / Highest Education" to form.highestEducation,
                "ବୃତ୍ତି / Occupation" to form.getOccupationsList().joinToString(", "),
                "ପଦବୀ ଓ କାର୍ଯ୍ୟାଳୟ / Designation" to form.designationOffice,
                "ପରିଚୟ ପତ୍ର / ID Proof" to "${form.idProofType}: ${form.idProofNumber}".trimEnd(':', ' '),
                "ଆଧାର ନଂ / Aadhaar No." to form.aadhaarNumber,
                "ମୋବାଇଲ୍ / Mobile" to form.mobileNumber,
                "ହ୍ୱାଟ୍ସଆପ୍ / WhatsApp" to if (form.whatsappSameAsMobile) form.mobileNumber else form.whatsappNumber,
                "ଇମେଲ୍ / Email Address" to form.emailAddress,
                "ଆବେଦନ ତାରିଖ / Date" to form.applicationDate
            )
        )

        // PART 2: Address & Kula Parampara
        painter.drawSectionBanner("ଭାଗ-୨: ଠିକଣା ଓ କୁଳ ପରମ୍ପରା  |  PART 2: ADDRESS & KULA PARAMPARA")
        painter.drawFullWidthField("ସ୍ଥାୟୀ ଠିକଣା / Permanent Address", form.permanentAddress)
        painter.drawFieldGrid(
            listOf(
                "ଘର / କ୍ୱାର୍ଟର ନଂ (House/Qtr)" to form.localHouseQuarter,
                "ଅଞ୍ଚଳ ଓ ସେକ୍ଟର (Area / Sector)" to listOf(form.localArea, form.localSector).filter { it.isNotBlank() }.joinToString(", "),
                "ବାସସ୍ଥାନ ପ୍ରକାର / Residence Type" to form.localResidenceType,
                "ପିନ୍ ଓ ଥାନା / PIN & PS" to listOf(form.localPin, form.localPoliceStation).filter { it.isNotBlank() }.joinToString(" | PS: "),
                "ଚିହ୍ନଟ ସ୍ଥାନ / Landmark" to form.localLandmark,
                "ରାଉରକେଲାରେ ବର୍ଷ / Years in RKL" to form.yearsInRourkela,
                "କୁଳ ଦେବତା / ଦେବୀ (Kula Devata)" to form.kulaDevataDevi,
                "କୁଳ ପୁରୋହିତ (Kula Purohita)" to form.kulaPurohita,
                "ଜରୁରୀ ଯୋଗାଯୋଗ / Emergency Name" to "${form.emergencyName} (${form.emergencyRelation})".trim().removeSuffix("()"),
                "ଜରୁରୀ ଫୋନ୍ / Emergency Phone" to form.emergencyPhone
            )
        )
        if (form.emergencyAddress.isNotBlank()) {
            painter.drawFullWidthField("ଜରୁରୀ ଠିକଣା / Emergency Address", form.emergencyAddress)
        }

        // PART 3: Family Members Table + Joint Family Photo
        val members = form.getFamilyMembers()
        painter.drawSectionBanner("ଭାଗ-୩: ପରିବାର ସଦସ୍ୟ ତାଲିକା (ମୋଟ ସଦସ୍ୟ: ${form.totalMembersCount})  |  PART 3: FAMILY MEMBERS")
        painter.drawFamilyMembersTable(members)
        if (form.jointFamilyPhotoPath.isNotBlank()) {
            painter.drawPhotoBlock("ଯୌଥ ପରିବାର ଫଟୋ / Joint Family Photograph", form.jointFamilyPhotoPath, 220f, 130f)
        }

        // PART 4: Special Information
        painter.drawSectionBanner("ଭାଗ-୪: ବିଶେଷ ତଥ୍ୟ  |  PART 4: SPECIAL COMMUNITY INFORMATION")
        painter.drawFieldGrid(
            listOf(
                "ଉଚ୍ଚଶିକ୍ଷା / ବୃତ୍ତି / ପ୍ରତିଭା (Edu/Talent)" to form.higherEduTalentDetails,
                "ଚାକିରି ଆଶାୟୀ / Job Seeker" to form.jobSeekerDetails,
                "ରକ୍ତଦାତା-୧ / Blood Donor 1" to listOf(form.bloodDonor1Name, form.bloodDonor1Group, form.bloodDonor1Mobile).filter { it.isNotBlank() }.joinToString(" | "),
                "ରକ୍ତଦାତା-୨ / Blood Donor 2" to listOf(form.bloodDonor2Name, form.bloodDonor2Group, form.bloodDonor2Mobile).filter { it.isNotBlank() }.joinToString(" | "),
                "ବିବାହ ପଞ୍ଜୀକରଣ / Matrimonial" to if (form.matrimonialOptIn) {
                    listOf(form.matrimonialCandidateGender, form.matrimonialCandidateName, form.matrimonialCandidateDobAge, form.matrimonialCandidateQualification)
                        .filter { it.isNotBlank() }.joinToString(" • ")
                } else "Not Opted",
                "ବରିଷ୍ଠ / ଭିନ୍ନକ୍ଷମ ସହାୟତା (Senior Care)" to form.seniorDifferentlyAbledHelp
            )
        )

        // PART 5: Assistance & Volunteer
        painter.drawSectionBanner("ଭାଗ-୫: ସହାୟତା ଓ ସ୍ୱେଚ୍ଛାସେବା  |  PART 5: ASSISTANCE & VOLUNTEER")
        painter.drawChecklistBlock(
            title = "ଆବଶ୍ୟକ ସହାୟତା / Assistance Needed",
            allOptions = SamajConstants.ASSISTANCE_OPTIONS,
            selected = form.getAssistanceList().toSet()
        )
        painter.drawChecklistBlock(
            title = "ସ୍ୱେଚ୍ଛାସେବା ସହଯୋଗ / Volunteer Contribution",
            allOptions = SamajConstants.VOLUNTEER_OPTIONS,
            selected = form.getVolunteerList().toSet()
        )

        // PART 6: Attached Documents Checklist
        painter.drawSectionBanner("ଭାଗ-୬: ସଂଲଗ୍ନ କାଗଜପତ୍ର  |  PART 6: ATTACHED DOCUMENTS")
        painter.drawChecklistBlock(
            title = "ସଂଲଗ୍ନ ପ୍ରମାଣପତ୍ର / Documents Attached",
            allOptions = SamajConstants.DOCUMENT_CHECKLIST,
            selected = form.getAttachedDocsList().toSet()
        )

        // PART 7: Membership Fee
        painter.drawSectionBanner("ଭାଗ-୭: ସଦସ୍ୟତା ଶୁଳ୍କ  |  PART 7: MEMBERSHIP FEE DETAILS")
        painter.drawFieldGrid(
            listOf(
                "ଶୁଳ୍କ ପ୍ରକାର / Fee Category" to form.feeType,
                "ପରିମାଣ / Amount (₹)" to if (form.feeAmount.isNotBlank()) "₹ ${form.feeAmount}" else "-",
                "ପୈଠ ମାଧ୍ୟମ / Payment Mode" to form.paymentMode,
                "ରସିଦ୍ / UTR ନଂ (Receipt/UTR)" to form.receiptUtrNo
            )
        )

        // PART 8: Declaration & Signature + Office Verification Footer
        painter.drawSectionBanner("ଭାଗ-୮: ଘୋଷଣାପତ୍ର ଓ ସ୍ୱାକ୍ଷର  |  PART 8: DECLARATION & SIGNATURE")
        painter.drawDeclarationAndSignature(form)

        painter.finish()
        return pdf
    }

    private class PdfPageWriter(
        private val pdf: PdfDocument,
        private val context: Context,
        private val regularTypeface: Typeface,
        private val boldTypeface: Typeface,
        private val serialNumber: String
    ) {
        private var pageNumber = 0
        private var currentPage: PdfDocument.Page? = null
        private var canvas: Canvas = Canvas()
        private var cursorY = 32f

        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

        private val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldTypeface
            textSize = 7.5f
            color = COLOR_MUTED
        }
        private val valuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = regularTypeface
            textSize = 9.0f
            color = COLOR_INK
        }
        private val sectionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldTypeface
            textSize = 9.2f
            color = Color.WHITE
        }

        fun startFirstPage(form: MemberFormEntity) {
            newPage(isFirstPage = true)

            // Header Banner Box
            val headerTop = 24f
            val headerHeight = 114f
            fillPaint.color = COLOR_MAROON
            canvas.drawRoundRect(
                RectF(MARGIN_X, headerTop, PAGE_WIDTH - MARGIN_X, headerTop + headerHeight),
                6f, 6f, fillPaint
            )
            // Saffron Gold Top & Bottom Accent Lines
            fillPaint.color = COLOR_GOLD
            canvas.drawRect(MARGIN_X, headerTop, PAGE_WIDTH - MARGIN_X, headerTop + 4f, fillPaint)
            canvas.drawRect(MARGIN_X, headerTop + headerHeight - 3f, PAGE_WIDTH - MARGIN_X, headerTop + headerHeight, fillPaint)

            // Seal on Left (Official Logo inside crisp white circular medallion)
            val sealBmp = runCatching { BitmapFactory.decodeResource(context.resources, R.drawable.img_samaj_seal) }.getOrNull()
            if (sealBmp != null) {
                val cx = MARGIN_X + 42f
                val cy = headerTop + 52f
                val radius = 33f
                fillPaint.color = Color.WHITE
                canvas.drawCircle(cx, cy, radius, fillPaint)
                val dest = RectF(cx - 29f, cy - 29f, cx + 29f, cy + 29f)
                canvas.drawBitmap(sealBmp, null, dest, null)
                strokePaint.color = COLOR_GOLD
                strokePaint.strokeWidth = 1.6f
                canvas.drawCircle(cx, cy, radius, strokePaint)
                sealBmp.recycle()
            }

            // Center Official Masthead Text
            val centerX = PAGE_WIDTH / 2f - 8f
            val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textAlign = Paint.Align.CENTER
                typeface = boldTypeface
            }
            centerPaint.color = COLOR_GOLD_LIGHT
            centerPaint.textSize = 8.5f
            canvas.drawText(SamajConstants.INVOCATION, centerX, headerTop + 19f, centerPaint)

            centerPaint.color = Color.WHITE
            centerPaint.textSize = 13.5f
            canvas.drawText(SamajConstants.SAMAJ_NAME_EN, centerX, headerTop + 38f, centerPaint)

            centerPaint.color = COLOR_GOLD_LIGHT
            centerPaint.textSize = 12.5f
            canvas.drawText(SamajConstants.SAMAJ_NAME_OR, centerX, headerTop + 55f, centerPaint)

            centerPaint.typeface = regularTypeface
            centerPaint.color = Color.WHITE
            centerPaint.textSize = 8f
            canvas.drawText(SamajConstants.OFFICE_ADDRESS_EN, centerX, headerTop + 71f, centerPaint)
            canvas.drawText("Email: ${SamajConstants.OFFICE_EMAIL}   |   ${SamajConstants.MOTTO_OR}", centerX, headerTop + 85f, centerPaint)

            // Subtitle pill
            fillPaint.color = COLOR_GOLD
            canvas.drawRoundRect(RectF(centerX - 135f, headerTop + 91f, centerX + 135f, headerTop + 107f), 8f, 8f, fillPaint)
            centerPaint.typeface = boldTypeface
            centerPaint.color = COLOR_INK
            centerPaint.textSize = 8.2f
            canvas.drawText("OFFICIAL MEMBERSHIP FORM / ସଦସ୍ୟତା ପଞ୍ଜୀକରଣ ଫର୍ମ", centerX, headerTop + 102f, centerPaint)

            // Passport Photo Box on Right
            val photoRect = RectF(PAGE_WIDTH - MARGIN_X - 78f, headerTop + 12f, PAGE_WIDTH - MARGIN_X - 10f, headerTop + 98f)
            fillPaint.color = COLOR_IVORY
            canvas.drawRoundRect(photoRect, 4f, 4f, fillPaint)
            strokePaint.color = COLOR_GOLD
            strokePaint.strokeWidth = 1.5f
            canvas.drawRoundRect(photoRect, 4f, 4f, strokePaint)

            val passportBmp = MediaStorageHelper.loadBitmapFromPath(form.passportPhotoPath, 400)
            if (passportBmp != null) {
                drawCenterCroppedBitmap(canvas, passportBmp, photoRect)
                passportBmp.recycle()
            } else {
                val phPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    textAlign = Paint.Align.CENTER
                    color = COLOR_MUTED
                    textSize = 7.5f
                    typeface = regularTypeface
                }
                canvas.drawText("PASSPORT", photoRect.centerX(), photoRect.centerY() - 3f, phPaint)
                canvas.drawText("PHOTO", photoRect.centerX(), photoRect.centerY() + 8f, phPaint)
            }

            cursorY = headerTop + headerHeight + 8f

            // Form Meta Strip (Serial No., Date, Category, Status)
            val metaHeight = 28f
            fillPaint.color = COLOR_GOLD_LIGHT
            canvas.drawRoundRect(RectF(MARGIN_X, cursorY, PAGE_WIDTH - MARGIN_X, cursorY + metaHeight), 4f, 4f, fillPaint)
            strokePaint.color = COLOR_GOLD
            strokePaint.strokeWidth = 0.8f
            canvas.drawRoundRect(RectF(MARGIN_X, cursorY, PAGE_WIDTH - MARGIN_X, cursorY + metaHeight), 4f, 4f, strokePaint)

            val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = boldTypeface
                textSize = 8.8f
                color = COLOR_MAROON
            }
            val colW = CONTENT_WIDTH / 4f
            drawMetaCell("Form Serial No.", form.serialNumber, MARGIN_X + 6f, cursorY, metaPaint)
            drawMetaCell("Application Date", form.applicationDate.ifBlank { "-" }, MARGIN_X + colW + 4f, cursorY, metaPaint)
            drawMetaCell("Category / ବର୍ଗ", form.membershipCategory, MARGIN_X + colW * 2 + 4f, cursorY, metaPaint)
            val status = ApprovalStatus.fromString(form.approvalStatus).bilingual()
            drawMetaCell("Office Status", status, MARGIN_X + colW * 3 + 4f, cursorY, metaPaint)

            cursorY += metaHeight + 10f
        }

        private fun drawMetaCell(title: String, value: String, x: Float, y: Float, valueP: Paint) {
            canvas.drawText(title, x, y + 10f, labelPaint)
            canvas.drawText(value.take(26), x, y + 22f, valueP)
        }

        fun drawSectionBanner(title: String) {
            ensureSpace(26f)
            fillPaint.color = COLOR_MAROON
            canvas.drawRoundRect(RectF(MARGIN_X, cursorY, PAGE_WIDTH - MARGIN_X, cursorY + 19f), 3f, 3f, fillPaint)
            // Gold left ribbon
            fillPaint.color = COLOR_GOLD
            canvas.drawRect(MARGIN_X, cursorY, MARGIN_X + 4f, cursorY + 19f, fillPaint)
            canvas.drawText(title, MARGIN_X + 10f, cursorY + 13f, sectionPaint)
            cursorY += 23f
        }

        fun drawFieldGrid(pairs: List<Pair<String, String>>) {
            val colWidth = CONTENT_WIDTH / 2f
            var i = 0
            while (i < pairs.size) {
                val left = pairs[i]
                val right = pairs.getOrNull(i + 1)
                val leftLayout = buildStaticLayout(left.second.ifBlank { "-" }, valuePaint, (colWidth - 14f).toInt())
                val rightLayout = right?.let { buildStaticLayout(it.second.ifBlank { "-" }, valuePaint, (colWidth - 14f).toInt()) }
                val rowHeight = max(leftLayout.height, rightLayout?.height ?: 0) + 17f
                ensureSpace(rowHeight + 2f)

                val rowRect = RectF(MARGIN_X, cursorY, PAGE_WIDTH - MARGIN_X, cursorY + rowHeight)
                fillPaint.color = if ((i / 2) % 2 == 0) Color.WHITE else COLOR_STRIPE
                canvas.drawRect(rowRect, fillPaint)
                strokePaint.color = COLOR_BORDER
                strokePaint.strokeWidth = 0.6f
                canvas.drawRect(rowRect, strokePaint)
                canvas.drawLine(MARGIN_X + colWidth, cursorY, MARGIN_X + colWidth, cursorY + rowHeight, strokePaint)

                // Left cell
                canvas.drawText(left.first, MARGIN_X + 6f, cursorY + 10f, labelPaint)
                canvas.save()
                canvas.translate(MARGIN_X + 6f, cursorY + 13f)
                leftLayout.draw(canvas)
                canvas.restore()

                // Right cell
                if (right != null && rightLayout != null) {
                    canvas.drawText(right.first, MARGIN_X + colWidth + 6f, cursorY + 10f, labelPaint)
                    canvas.save()
                    canvas.translate(MARGIN_X + colWidth + 6f, cursorY + 13f)
                    rightLayout.draw(canvas)
                    canvas.restore()
                }
                cursorY += rowHeight
                i += 2
            }
            cursorY += 7f
        }

        fun drawFullWidthField(label: String, value: String) {
            val layout = buildStaticLayout(value.ifBlank { "-" }, valuePaint, (CONTENT_WIDTH - 14f).toInt())
            val rowHeight = layout.height + 17f
            ensureSpace(rowHeight + 2f)
            val rect = RectF(MARGIN_X, cursorY, PAGE_WIDTH - MARGIN_X, cursorY + rowHeight)
            fillPaint.color = Color.WHITE
            canvas.drawRect(rect, fillPaint)
            strokePaint.color = COLOR_BORDER
            strokePaint.strokeWidth = 0.6f
            canvas.drawRect(rect, strokePaint)
            canvas.drawText(label, MARGIN_X + 6f, cursorY + 10f, labelPaint)
            canvas.save()
            canvas.translate(MARGIN_X + 6f, cursorY + 13f)
            layout.draw(canvas)
            canvas.restore()
            cursorY += rowHeight + 2f
        }

        fun drawFamilyMembersTable(members: List<com.example.data.model.FamilyMemberItem>) {
            if (members.isEmpty()) {
                drawFullWidthField("ପରିବାର ସଦସ୍ୟ / Additional Family Members", "No additional members listed (Head of Family: 1)")
                cursorY += 4f
                return
            }
            val headers = listOf("#", "Name / ନାମ", "Relation", "Sex/Age", "Edu / Occup", "Blood", "Mobile / ID")
            val widths = floatArrayOf(20f, 108f, 62f, 60f, 118f, 38f, CONTENT_WIDTH - 406f)

            ensureSpace(36f)
            // Table header
            fillPaint.color = COLOR_GOLD_LIGHT
            canvas.drawRect(MARGIN_X, cursorY, PAGE_WIDTH - MARGIN_X, cursorY + 18f, fillPaint)
            strokePaint.color = COLOR_BORDER
            strokePaint.strokeWidth = 0.7f
            canvas.drawRect(MARGIN_X, cursorY, PAGE_WIDTH - MARGIN_X, cursorY + 18f, strokePaint)

            var x = MARGIN_X
            headers.forEachIndexed { idx, h ->
                canvas.drawText(h, x + 3f, cursorY + 12f, labelPaint)
                x += widths[idx]
                if (idx < headers.lastIndex) {
                    canvas.drawLine(x, cursorY, x, cursorY + 18f, strokePaint)
                }
            }
            cursorY += 18f

            val cellPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = regularTypeface
                textSize = 7.8f
                color = COLOR_INK
            }

            members.forEachIndexed { index, m ->
                val cols = listOf(
                    "${index + 1}",
                    m.name.ifBlank { "-" },
                    m.relation.ifBlank { "-" },
                    "${m.gender.substringAfter("/").trim().take(1)} / ${m.age.ifBlank { "-" }}",
                    listOf(m.education, m.occupation, m.maritalStatus.substringAfter("/").trim())
                        .filter { it.isNotBlank() }.joinToString(", ").ifBlank { "-" },
                    m.bloodGroup.ifBlank { "-" },
                    listOf(m.mobile, m.idNumber).filter { it.isNotBlank() }.joinToString(" / ").ifBlank { "-" }
                )
                val layouts = cols.mapIndexed { idx, txt ->
                    buildStaticLayout(txt, cellPaint, (widths[idx] - 6f).toInt().coerceAtLeast(12))
                }
                val rowH = (layouts.maxOf { it.height } + 8f).coerceAtLeast(18f)
                ensureSpace(rowH + 2f)

                fillPaint.color = if (index % 2 == 0) Color.WHITE else COLOR_STRIPE
                canvas.drawRect(MARGIN_X, cursorY, PAGE_WIDTH - MARGIN_X, cursorY + rowH, fillPaint)
                canvas.drawRect(MARGIN_X, cursorY, PAGE_WIDTH - MARGIN_X, cursorY + rowH, strokePaint)

                var cx = MARGIN_X
                layouts.forEachIndexed { idx, layout ->
                    canvas.save()
                    canvas.translate(cx + 3f, cursorY + 4f)
                    layout.draw(canvas)
                    canvas.restore()
                    cx += widths[idx]
                    if (idx < layouts.lastIndex) {
                        canvas.drawLine(cx, cursorY, cx, cursorY + rowH, strokePaint)
                    }
                }
                cursorY += rowH
            }
            cursorY += 7f
        }

        fun drawPhotoBlock(caption: String, filePath: String, maxW: Float, maxH: Float) {
            val bmp = MediaStorageHelper.loadBitmapFromPath(filePath, 600) ?: return
            ensureSpace(maxH + 24f)
            canvas.drawText(caption, MARGIN_X, cursorY + 10f, labelPaint)
            val rect = RectF(MARGIN_X, cursorY + 14f, MARGIN_X + maxW, cursorY + 14f + maxH)
            drawCenterCroppedBitmap(canvas, bmp, rect)
            strokePaint.color = COLOR_GOLD
            strokePaint.strokeWidth = 1f
            canvas.drawRect(rect, strokePaint)
            bmp.recycle()
            cursorY += maxH + 22f
        }

        fun drawChecklistBlock(title: String, allOptions: List<String>, selected: Set<String>) {
            ensureSpace(24f)
            canvas.drawText(title, MARGIN_X + 2f, cursorY + 10f, labelPaint)
            cursorY += 14f

            val colW = CONTENT_WIDTH / 2f
            val itemPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = regularTypeface
                textSize = 8.2f
                color = COLOR_INK
            }
            var i = 0
            while (i < allOptions.size) {
                val leftText = "${if (allOptions[i] in selected) "[✓]" else "[  ]"}  ${allOptions[i]}"
                val rightOpt = allOptions.getOrNull(i + 1)
                val rightText = rightOpt?.let { "${if (it in selected) "[✓]" else "[  ]"}  $it" }

                val lLayout = buildStaticLayout(leftText, itemPaint, (colW - 10f).toInt())
                val rLayout = rightText?.let { buildStaticLayout(it, itemPaint, (colW - 10f).toInt()) }
                val rowH = max(lLayout.height, rLayout?.height ?: 0) + 6f
                ensureSpace(rowH)

                canvas.save()
                canvas.translate(MARGIN_X + 4f, cursorY + 2f)
                lLayout.draw(canvas)
                canvas.restore()

                if (rLayout != null) {
                    canvas.save()
                    canvas.translate(MARGIN_X + colW + 4f, cursorY + 2f)
                    rLayout.draw(canvas)
                    canvas.restore()
                }
                cursorY += rowH
                i += 2
            }
            cursorY += 6f
        }

        fun drawDeclarationAndSignature(form: MemberFormEntity) {
            val declText = "${if (form.declarationAccepted) "[✓] " else "[  ] "}${SamajConstants.DECLARATION_OR}\n${SamajConstants.DECLARATION_EN}"
            val declLayout = buildStaticLayout(declText, valuePaint, (CONTENT_WIDTH - 16f).toInt())
            val blockHeight = declLayout.height + 125f
            ensureSpace(blockHeight)

            // Declaration box
            val declBox = RectF(MARGIN_X, cursorY, PAGE_WIDTH - MARGIN_X, cursorY + declLayout.height + 14f)
            fillPaint.color = COLOR_STRIPE
            canvas.drawRoundRect(declBox, 4f, 4f, fillPaint)
            strokePaint.color = COLOR_BORDER
            strokePaint.strokeWidth = 0.7f
            canvas.drawRoundRect(declBox, 4f, 4f, strokePaint)

            canvas.save()
            canvas.translate(MARGIN_X + 8f, cursorY + 7f)
            declLayout.draw(canvas)
            canvas.restore()
            cursorY += declLayout.height + 22f

            // Signature + Place/Date + Verification QR Row
            val rowTop = cursorY
            val rowHeight = 86f
            val leftW = 190f
            val midW = 225f

            // Place & Date box
            canvas.drawText("ସ୍ଥାନ / Place: ${form.declarationPlace.ifBlank { "Rourkela" }}", MARGIN_X + 4f, rowTop + 14f, valuePaint)
            canvas.drawText("ତାରିଖ / Date: ${form.declarationDate.ifBlank { form.applicationDate }}", MARGIN_X + 4f, rowTop + 32f, valuePaint)
            canvas.drawText("ଟାଇପ୍ ସ୍ୱାକ୍ଷର / Typed Signature:", MARGIN_X + 4f, rowTop + 52f, labelPaint)
            val typedSigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
                textSize = 12f
                color = COLOR_MAROON
            }
            canvas.drawText(form.typedSignature.ifBlank { form.fullName }, MARGIN_X + 4f, rowTop + 69f, typedSigPaint)

            // Drawn Digital Signature box
            val sigBox = RectF(MARGIN_X + leftW, rowTop, MARGIN_X + leftW + midW, rowTop + 68f)
            fillPaint.color = Color.WHITE
            canvas.drawRect(sigBox, fillPaint)
            strokePaint.color = COLOR_BORDER
            canvas.drawRect(sigBox, strokePaint)
            val sigBmp = MediaStorageHelper.loadBitmapFromPath(form.drawnSignaturePath, 500)
            if (sigBmp != null) {
                val inset = RectF(sigBox.left + 4f, sigBox.top + 4f, sigBox.right - 4f, sigBox.bottom - 4f)
                canvas.drawBitmap(sigBmp, null, inset, null)
                sigBmp.recycle()
            } else {
                val hintP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    textAlign = Paint.Align.CENTER
                    color = COLOR_MUTED
                    textSize = 8f
                }
                canvas.drawText("Applicant Signature / ଆବେଦନକାରୀଙ୍କ ସ୍ୱାକ୍ଷର", sigBox.centerX(), sigBox.centerY(), hintP)
            }
            canvas.drawText("ଆବେଦନକାରୀଙ୍କ ଡିଜିଟାଲ୍ ସ୍ୱାକ୍ଷର / Digital Signature", sigBox.left + 8f, rowTop + 80f, labelPaint)

            // Verification QR on Far Right
            val qrPayload = "BKBS|ID:${form.serialNumber}|NAME:${form.fullName}|GOTRA:${form.gotra}|BG:${form.bloodGroup}|MOB:${form.mobileNumber}|STATUS:${form.approvalStatus}"
            val qrBmp = QrCodeGenerator.generateBitmap(qrPayload, 220, COLOR_MAROON, Color.WHITE)
            val qrRect = RectF(PAGE_WIDTH - MARGIN_X - 74f, rowTop, PAGE_WIDTH - MARGIN_X, rowTop + 74f)
            canvas.drawBitmap(qrBmp, null, qrRect, null)
            qrBmp.recycle()
            val qrCap = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textAlign = Paint.Align.CENTER
                typeface = boldTypeface
                textSize = 6.8f
                color = COLOR_MUTED
            }
            canvas.drawText("Verify QR", qrRect.centerX(), rowTop + 83f, qrCap)

            cursorY += rowHeight + 12f

            // Office Use Only Strip
            ensureSpace(36f)
            val officeRect = RectF(MARGIN_X, cursorY, PAGE_WIDTH - MARGIN_X, cursorY + 32f)
            fillPaint.color = COLOR_GOLD_LIGHT
            canvas.drawRoundRect(officeRect, 4f, 4f, fillPaint)
            strokePaint.color = COLOR_GOLD
            canvas.drawRoundRect(officeRect, 4f, 4f, strokePaint)
            canvas.drawText(
                "FOR OFFICE USE ONLY (କାର୍ଯ୍ୟାଳୟ ବ୍ୟବହାର ପାଇଁ):  Approval Status: ${ApprovalStatus.fromString(form.approvalStatus).bilingual()}   |   Secretary / President Seal & Sign",
                MARGIN_X + 8f,
                cursorY + 20f,
                labelPaint
            )
            cursorY += 38f
        }

        private fun ensureSpace(neededHeight: Float) {
            if (cursorY + neededHeight > BOTTOM_LIMIT) {
                finishCurrentPage()
                newPage(isFirstPage = false)
            }
        }

        private fun newPage(isFirstPage: Boolean) {
            pageNumber++
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            val page = pdf.startPage(info)
            currentPage = page
            canvas = page.canvas

            // Page Ivory background & subtle heritage border
            fillPaint.color = COLOR_IVORY
            canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), fillPaint)
            strokePaint.color = COLOR_MAROON
            strokePaint.strokeWidth = 1.2f
            canvas.drawRect(18f, 18f, PAGE_WIDTH - 18f, PAGE_HEIGHT - 18f, strokePaint)

            if (!isFirstPage) {
                val miniPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = boldTypeface
                    textSize = 8.2f
                    color = COLOR_MAROON
                }
                canvas.drawText(
                    "${SamajConstants.SAMAJ_NAME_EN}  •  Form Serial: $serialNumber",
                    MARGIN_X,
                    35f,
                    miniPaint
                )
                strokePaint.color = COLOR_GOLD
                strokePaint.strokeWidth = 1f
                canvas.drawLine(MARGIN_X, 40f, PAGE_WIDTH - MARGIN_X, 40f, strokePaint)
                cursorY = 50f
            } else {
                cursorY = 24f
            }
        }

        private fun finishCurrentPage() {
            currentPage?.let { page ->
                // Footer
                val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = regularTypeface
                    textSize = 7.2f
                    color = COLOR_MUTED
                }
                canvas.drawText(
                    "${SamajConstants.SAMAJ_NAME_OR} • Jhirpani, Rourkela - 769042 • ${SamajConstants.OFFICE_EMAIL}",
                    MARGIN_X,
                    PAGE_HEIGHT - 25f,
                    footerPaint
                )
                footerPaint.textAlign = Paint.Align.RIGHT
                canvas.drawText("Page $pageNumber  |  $serialNumber", PAGE_WIDTH - MARGIN_X, PAGE_HEIGHT - 25f, footerPaint)
                pdf.finishPage(page)
            }
            currentPage = null
        }

        fun finish() {
            finishCurrentPage()
        }

        private fun buildStaticLayout(text: String, paint: TextPaint, width: Int): StaticLayout {
            return StaticLayout.Builder.obtain(text, 0, text.length, paint, width.coerceAtLeast(20))
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(1.5f, 1.0f)
                .setIncludePad(false)
                .build()
        }

        private fun drawCenterCroppedBitmap(canvas: Canvas, bmp: Bitmap, dest: RectF) {
            val srcRatio = bmp.width.toFloat() / bmp.height.toFloat()
            val dstRatio = dest.width() / dest.height()
            val srcRect = if (srcRatio > dstRatio) {
                val newW = (bmp.height * dstRatio).toInt()
                val offsetX = (bmp.width - newW) / 2
                Rect(offsetX, 0, offsetX + newW, bmp.height)
            } else {
                val newH = (bmp.width / dstRatio).toInt()
                val offsetY = (bmp.height - newH) / 2
                Rect(0, offsetY, bmp.width, offsetY + newH)
            }
            canvas.drawBitmap(bmp, srcRect, dest, null)
        }
    }
}
