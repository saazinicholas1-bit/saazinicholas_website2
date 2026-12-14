package com.example.data.model

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.ui.viewmodel.FullLearnerReport
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class GeneratedPdfResult(
  val file: File,
  val fileName: String,
  val pageCount: Int,
  val studentCount: Int,
  val title: String,
  val summaryLine: String
)

object UgandaReportCardPdfGenerator {

  private const val A4_WIDTH = 595
  private const val A4_HEIGHT = 842
  private const val MARGIN_X = 28f
  private const val CONTENT_WIDTH = A4_WIDTH - (MARGIN_X * 2f) // 539f

  // Ugandan Institutional Palette
  private val COLOR_GREEN_DARK = Color.rgb(0, 77, 51)       // #004D33
  private val COLOR_GREEN_PRIMARY = Color.rgb(0, 104, 71)   // #006847
  private val COLOR_GOLD = Color.rgb(212, 175, 55)          // #D4AF37
  private val COLOR_GOLD_BRIGHT = Color.rgb(252, 209, 22)   // #FCD116
  private val COLOR_CRIMSON = Color.rgb(200, 16, 46)        // #C8102E
  private val COLOR_BLACK_INK = Color.rgb(15, 23, 42)       // #0F172A
  private val COLOR_SLATE = Color.rgb(71, 85, 105)          // #475569
  private val COLOR_BORDER = Color.rgb(203, 213, 225)       // #CBD5E1
  private val COLOR_TINT_GREEN = Color.rgb(240, 249, 244)   // #F0F9F4
  private val COLOR_ZEBRA = Color.rgb(248, 250, 252)        // #F8FAFC
  private val COLOR_AMBER_BG = Color.rgb(254, 243, 199)     // #FEF3C7
  private val COLOR_AMBER_TEXT = Color.rgb(120, 53, 15)     // #78350F
  private val COLOR_BLUE_ACCENT = Color.rgb(37, 99, 235)    // #2563EB

  /**
   * Generates a formatted A4 PDF report card for a single learner using their stored marks,
   * active grading scale/weightings, and class mark sheet ranking/statistics.
   */
  fun generateStudentReportPdf(
    context: Context,
    report: FullLearnerReport,
    markSheet: GeneratedMarkSheet? = null,
    config: CurriculumGradingConfig = CurriculumGradingConfig(),
    isPublishedLocked: Boolean = false
  ): GeneratedPdfResult {
    val sanitizedName = report.student.fullName
      .replace(Regex("[^A-Za-z0-9]+"), "_")
      .trim('_')
      .take(28)
    val fileName = "ReportCard_${report.student.classLevel.replace(".", "")}_${sanitizedName}_${report.term.shortName}_${report.year}.pdf"
    val rowInSheet = markSheet?.rows?.firstOrNull { it.student.id == report.student.id }

    var pdfDocument: PdfDocument? = null
    val outFile: File = try {
      pdfDocument = PdfDocument()
      val pageInfo = PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, 1).create()
      val page = pdfDocument.startPage(pageInfo)
      drawReportCardPage(
        canvas = page.canvas,
        report = report,
        markSheet = markSheet,
        markSheetRow = rowInSheet,
        config = config,
        isPublishedLocked = isPublishedLocked,
        pageNumber = 1,
        totalPages = 1
      )
      pdfDocument.finishPage(page)
      writePdfToCache(context, pdfDocument, fileName)
    } catch (_: Throwable) {
      val pagePayload = Triple(report, markSheet, rowInSheet)
      writePureKotlinUgandanPdf(
        context = context,
        fileName = fileName,
        pages = listOf(pagePayload),
        config = config,
        isPublishedLocked = isPublishedLocked
      )
    } finally {
      try {
        pdfDocument?.close()
      } catch (_: Throwable) {
      }
    }

    return GeneratedPdfResult(
      file = outFile,
      fileName = fileName,
      pageCount = 1,
      studentCount = 1,
      title = "${report.student.fullName} — Official PDF Report Card",
      summaryLine = "${report.student.classLevel} (${report.student.stream}) • ${report.term.displayName} ${report.year} • ${
        when (report.student.schoolLevel) {
          SchoolLevel.PRIMARY.name -> report.primaryOverallDivision?.division ?: "Primary"
          SchoolLevel.UPPER_SECONDARY.name -> "${report.aLevelOverallResult?.totalPoints ?: 0}/20 Pts"
          else -> "${UgandaCurriculumHelper.formatScore(report.overallCompositePercent)}% (${report.overallCompetencyLevel?.levelNumber ?: "-"})"
        }
      }"
    )
  }

  /**
   * Generates a multi-page Ugandan PDF Report Card booklet for every learner in a class
   * using stored marks + the generated class mark sheet (positions, class mean, pass benchmarks).
   */
  fun generateClassBatchReportPdfs(
    context: Context,
    studentsInClass: List<Student>,
    markSheet: GeneratedMarkSheet,
    allSubjects: List<Subject>,
    aoiRecords: List<AoIRecord>,
    examRecords: List<ExamRecord>,
    config: CurriculumGradingConfig = CurriculumGradingConfig(),
    term: AcademicTerm = markSheet.term,
    year: Int = markSheet.year,
    isPublishedLocked: Boolean = markSheet.isPublishedLocked
  ): GeneratedPdfResult {
    val orderedStudents = if (markSheet.rows.isNotEmpty()) {
      markSheet.rows.map { it.student }
    } else {
      studentsInClass.sortedBy { it.fullName }
    }

    val safeClass = markSheet.classLevel.replace(".", "")
    val safeStream = markSheet.stream.replace(Regex("[^A-Za-z0-9]+"), "_")
    val fileName = "${safeClass}_${safeStream}_All_ReportCards_${term.shortName}_${year}.pdf"
    val totalPages = orderedStudents.size.coerceAtLeast(1)

    val prebuiltPages = orderedStudents.map { student ->
      val learnerReport = buildFullLearnerReportForStudent(
        student = student,
        term = term,
        year = year,
        allSubjects = allSubjects,
        aoiRecords = aoiRecords,
        examRecords = examRecords,
        config = config
      )
      val rowInSheet = markSheet.rows.firstOrNull { it.student.id == student.id }
      Triple(learnerReport, markSheet, rowInSheet)
    }

    var pdfDocument: PdfDocument? = null
    val outFile: File = try {
      pdfDocument = PdfDocument()
      if (prebuiltPages.isEmpty()) {
        val pageInfo = PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        drawEmptyClassNotice(page.canvas, markSheet)
        pdfDocument.finishPage(page)
      } else {
        prebuiltPages.forEachIndexed { index, (learnerReport, sheet, rowInSheet) ->
          val pageNumber = index + 1
          val pageInfo = PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, pageNumber).create()
          val page = pdfDocument.startPage(pageInfo)
          drawReportCardPage(
            canvas = page.canvas,
            report = learnerReport,
            markSheet = sheet,
            markSheetRow = rowInSheet,
            config = config,
            isPublishedLocked = isPublishedLocked,
            pageNumber = pageNumber,
            totalPages = totalPages
          )
          pdfDocument.finishPage(page)
        }
      }
      writePdfToCache(context, pdfDocument, fileName)
    } catch (_: Throwable) {
      writePureKotlinUgandanPdf(
        context = context,
        fileName = fileName,
        pages = prebuiltPages,
        config = config,
        isPublishedLocked = isPublishedLocked
      )
    } finally {
      try {
        pdfDocument?.close()
      } catch (_: Throwable) {
      }
    }

    return GeneratedPdfResult(
      file = outFile,
      fileName = fileName,
      pageCount = totalPages,
      studentCount = orderedStudents.size,
      title = "${markSheet.classLevel} (${markSheet.stream}) — Student PDF Report Cards",
      summaryLine = "${orderedStudents.size} learner report cards • Class Mean ${UgandaCurriculumHelper.formatScore(markSheet.classMeanScore)}% • ${term.displayName} $year"
    )
  }

  /**
   * Builds a complete [FullLearnerReport] directly from stored AoI/Exam records and active grading rules,
   * ensuring parity between live screens, mark sheets, and batch PDF report generation.
   */
  fun buildFullLearnerReportForStudent(
    student: Student,
    term: AcademicTerm,
    year: Int,
    allSubjects: List<Subject>,
    aoiRecords: List<AoIRecord>,
    examRecords: List<ExamRecord>,
    config: CurriculumGradingConfig = CurriculumGradingConfig()
  ): FullLearnerReport {
    val isUpperSecondary = student.schoolLevel == SchoolLevel.UPPER_SECONDARY.name
    val isSecondary = student.schoolLevel == SchoolLevel.SECONDARY.name

    return when {
      isUpperSecondary -> {
        val relevantSubjects = allSubjects.filter { it.schoolLevel == SchoolLevel.UPPER_SECONDARY.name }
        val principalResults = mutableListOf<UgandaCurriculumHelper.ALevelSubjectResult>()
        val subsidiaryResults = mutableListOf<UgandaCurriculumHelper.ALevelSubjectResult>()

        relevantSubjects.forEach { subject ->
          val subjectExam = examRecords.firstOrNull {
            it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year
          } ?: return@forEach

          val isGP = subject.code == "GP-A" || subject.name.contains("General Paper", ignoreCase = true)
          if (subject.isPrincipal) {
            val grade = UgandaCurriculumHelper.getALevelPrincipalGrade(subjectExam.marksObtained)
            principalResults.add(
              UgandaCurriculumHelper.ALevelSubjectResult(
                subjectCode = subject.code,
                subjectName = subject.name,
                marksObtained = subjectExam.marksObtained,
                grade = grade,
                isPrincipal = true,
                isGeneralPaper = false,
                teacherComment = grade.remark
              )
            )
          } else if (subject.isSubsidiary) {
            val grade = UgandaCurriculumHelper.getALevelSubsidiaryGrade(subjectExam.marksObtained, isGP)
            subsidiaryResults.add(
              UgandaCurriculumHelper.ALevelSubjectResult(
                subjectCode = subject.code,
                subjectName = subject.name,
                marksObtained = subjectExam.marksObtained,
                grade = grade,
                isPrincipal = false,
                isGeneralPaper = isGP,
                teacherComment = grade.remark
              )
            )
          }
        }

        val overallALevel = UgandaCurriculumHelper.calculateALevelOverall(principalResults, subsidiaryResults)
        val teacherRemark = when {
          overallALevel.totalPoints >= 18 -> "Outstanding academic distinction! Exceptional candidate positioned for top university sponsorship."
          overallALevel.universityEligible -> "Good academic standing. Meets direct university admission benchmark (at least 2 Principal Passes)."
          overallALevel.principalPassesCount == 1 -> "Attained 1 Principal Pass. Targeted remedial revision required to secure the second principal pass."
          else -> "Has not yet achieved minimum university entrance benchmark. Holiday coaching advised in principal subjects."
        }
        val headRemark = when {
          overallALevel.totalPoints >= 18 -> "First Class performance! The school Board commends this exemplary achievement."
          overallALevel.universityEligible -> "Commendable progress. Cleared for national UNEB candidate registration."
          else -> "Parental consultation requested with Director of Studies regarding academic performance."
        }

        FullLearnerReport(
          student = student,
          term = term,
          year = year,
          secondaryResults = emptyList(),
          primaryResults = emptyList(),
          aLevelResults = principalResults + subsidiaryResults,
          overallCompositePercent = (overallALevel.totalPoints / 20f) * 100f,
          overallCompetencyLevel = null,
          primaryOverallDivision = null,
          aLevelOverallResult = overallALevel,
          classTeacherRemark = teacherRemark,
          headteacherRemark = headRemark
        )
      }

      isSecondary -> {
        val relevantSubjects = allSubjects.filter { it.schoolLevel == SchoolLevel.SECONDARY.name }
        val secondaryResults = relevantSubjects.mapNotNull { subject ->
          val subjectAois = aoiRecords.filter {
            it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year
          }
          val subjectExam = examRecords.firstOrNull {
            it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year && it.examType == "EOT"
          } ?: examRecords.firstOrNull {
            it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year
          }

          if (subjectAois.isEmpty() && subjectExam == null) return@mapNotNull null

          UgandaCurriculumHelper.calculateSecondarySubjectResult(
            subjectCode = subject.code,
            subjectName = subject.name,
            aoiScores = subjectAois.map { it.scoreOutOf3 },
            examScore = subjectExam?.marksObtained,
            skills = subjectAois.map { it.genericSkill }.distinct(),
            remarks = subjectAois.lastOrNull()?.teacherRemarks ?: "",
            config = config
          )
        }

        val secAggregate = if (secondaryResults.isNotEmpty()) {
          UgandaCurriculumHelper.calculateLowerSecondaryLearnerAggregate(student, secondaryResults, config)
        } else null
        val overallComposite = secAggregate?.overallCompositePercent ?: 0f
        val overallLevel = secAggregate?.overallCompetencyLevel

        FullLearnerReport(
          student = student,
          term = term,
          year = year,
          secondaryResults = secondaryResults,
          primaryResults = emptyList(),
          aLevelResults = emptyList(),
          overallCompositePercent = overallComposite,
          overallCompetencyLevel = overallLevel,
          primaryOverallDivision = null,
          aLevelOverallResult = null,
          lowerSecondaryAggregate = secAggregate,
          classTeacherRemark = secAggregate?.classTeacherComment ?: "Pending term assessment completion.",
          headteacherRemark = secAggregate?.headteacherRemark ?: "Awaiting full results."
        )
      }

      else -> {
        val relevantSubjects = allSubjects.filter { it.schoolLevel == SchoolLevel.PRIMARY.name }
        val primaryResults = relevantSubjects.mapNotNull { subject ->
          val subjectExams = examRecords.filter {
            it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year
          }
          val eotExam = subjectExams.firstOrNull { it.examType == "EOT" }
          val botExam = subjectExams.firstOrNull { it.examType == "BOT" }
          val motExam = subjectExams.firstOrNull { it.examType == "MOT" }

          val weightedScore = config.computePrimaryWeightedScore(
            botScore = botExam?.marksObtained,
            motScore = motExam?.marksObtained,
            eotScore = eotExam?.marksObtained ?: subjectExams.firstOrNull()?.marksObtained
          ) ?: return@mapNotNull null

          val grade = config.primaryGradeForScore(weightedScore)
          UgandaCurriculumHelper.PrimarySubjectResult(
            subjectCode = subject.code,
            subjectName = subject.name,
            botScore = botExam?.marksObtained,
            motScore = motExam?.marksObtained,
            eotScore = eotExam?.marksObtained ?: weightedScore,
            finalPercentage = weightedScore,
            grade = grade,
            teacherComment = grade.remark
          )
        }

        val division = UgandaCurriculumHelper.calculatePrimaryDivision(primaryResults.map { it.grade.aggregatePoint })
        val avgScore = if (primaryResults.isNotEmpty()) primaryResults.map { it.finalPercentage }.average().toFloat() else 0f

        FullLearnerReport(
          student = student,
          term = term,
          year = year,
          secondaryResults = emptyList(),
          primaryResults = primaryResults,
          aLevelResults = emptyList(),
          overallCompositePercent = avgScore,
          overallCompetencyLevel = null,
          primaryOverallDivision = division,
          aLevelOverallResult = null,
          classTeacherRemark = division.remark,
          headteacherRemark = "A determined learner. Recommended for promotion to the next stage upon settling outstanding dues."
        )
      }
    }
  }

  private fun writePdfToCache(context: Context, pdfDocument: PdfDocument, fileName: String): File {
    val dir = File(context.cacheDir, "reports")
    if (!dir.exists()) dir.mkdirs()
    val file = File(dir, fileName)
    FileOutputStream(file).use { fos ->
      pdfDocument.writeTo(fos)
    }
    return file
  }

  fun getShareableUri(context: Context, file: File): Uri {
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
  }

  fun copyPdfToUri(context: Context, sourceFile: File, destinationUri: Uri): Boolean {
    return try {
      context.contentResolver.openOutputStream(destinationUri)?.use { out ->
        FileInputStream(sourceFile).use { input ->
          input.copyTo(out)
        }
      }
      true
    } catch (_: Exception) {
      false
    }
  }

  fun printPdfDocument(context: Context, pdfFile: File, jobName: String) {
    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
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
        val info = PrintDocumentInfo.Builder(pdfFile.name)
          .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
          .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
          .build()
        callback.onLayoutFinished(info, true)
      }

      override fun onWrite(
        pages: Array<out PageRange>?,
        destination: ParcelFileDescriptor,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback
      ) {
        try {
          FileInputStream(pdfFile).use { input ->
            FileOutputStream(destination.fileDescriptor).use { output ->
              input.copyTo(output)
            }
          }
          callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        } catch (e: Exception) {
          callback.onWriteFailed(e.message)
        }
      }
    }

    val attributes = PrintAttributes.Builder()
      .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
      .build()
    printManager.print(jobName, adapter, attributes)
  }

  fun renderPdfPagesPreview(pdfFile: File, maxWidthPx: Int = 900): List<Bitmap> {
    if (!pdfFile.exists()) return emptyList()
    val bitmaps = mutableListOf<Bitmap>()
    var pfd: ParcelFileDescriptor? = null
    var renderer: PdfRenderer? = null
    try {
      pfd = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
      renderer = PdfRenderer(pfd)
      val maxPreviewPages = minOf(renderer.pageCount, 12)
      for (i in 0 until maxPreviewPages) {
        renderer.openPage(i).use { page ->
          val scale = maxWidthPx.toFloat() / page.width.coerceAtLeast(1)
          val bmpW = maxWidthPx
          val bmpH = (page.height * scale).roundToInt().coerceAtLeast(1)
          val bitmap = Bitmap.createBitmap(bmpW, bmpH, Bitmap.Config.ARGB_8888)
          bitmap.eraseColor(Color.WHITE)
          page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
          bitmaps.add(bitmap)
        }
      }
    } catch (_: Throwable) {
      // Fallback gracefully if headless / renderer unavailable
    } finally {
      try { renderer?.close() } catch (_: Throwable) {}
      try { pfd?.close() } catch (_: Throwable) {}
    }
    return bitmaps
  }

  // =========================================================================
  // INTERNAL A4 CANVAS DRAWING ROUTINES (UGANDAN CURRICULUM REPORT FORMAT)
  // =========================================================================

  private fun drawEmptyClassNotice(canvas: Canvas, markSheet: GeneratedMarkSheet) {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = COLOR_BLACK_INK
      textSize = 14f
      typeface = Typeface.DEFAULT_BOLD
    }
    canvas.drawText("KAMPALA MODEL ACADEMY & HIGH SCHOOL", MARGIN_X, 60f, paint)
    paint.textSize = 11f
    paint.typeface = Typeface.DEFAULT
    canvas.drawText("No learners enrolled in ${markSheet.classLevel} (${markSheet.stream}).", MARGIN_X, 90f, paint)
  }

  private fun drawReportCardPage(
    canvas: Canvas,
    report: FullLearnerReport,
    markSheet: GeneratedMarkSheet?,
    markSheetRow: MarkSheetEntryRow?,
    config: CurriculumGradingConfig,
    isPublishedLocked: Boolean,
    pageNumber: Int,
    totalPages: Int
  ) {
    // 1. Page Border Frame
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = COLOR_GREEN_DARK
      style = Paint.Style.STROKE
      strokeWidth = 1.4f
    }
    canvas.drawRect(14f, 14f, A4_WIDTH - 14f, A4_HEIGHT - 14f, borderPaint)

    // Top Uganda National Flag Accent Bars
    val flagPaint = Paint().apply { style = Paint.Style.FILL }
    flagPaint.color = COLOR_BLACK_INK
    canvas.drawRect(14f, 14f, A4_WIDTH - 14f, 18f, flagPaint)
    flagPaint.color = COLOR_GOLD_BRIGHT
    canvas.drawRect(14f, 18f, A4_WIDTH - 14f, 22f, flagPaint)
    flagPaint.color = COLOR_CRIMSON
    canvas.drawRect(14f, 22f, A4_WIDTH - 14f, 26f, flagPaint)

    var cursorY = 36f

    // 2. Official School Crest & MoES Header
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    // Crest Emblem Badge
    fillPaint.color = COLOR_GREEN_DARK
    canvas.drawCircle(MARGIN_X + 22f, cursorY + 22f, 22f, fillPaint)
    val crestStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = COLOR_GOLD
      style = Paint.Style.STROKE
      strokeWidth = 2f
    }
    canvas.drawCircle(MARGIN_X + 22f, cursorY + 22f, 20f, crestStroke)
    textPaint.apply {
      color = COLOR_GOLD_BRIGHT
      textSize = 11f
      typeface = Typeface.DEFAULT_BOLD
      textAlign = Paint.Align.CENTER
    }
    canvas.drawText("KMA", MARGIN_X + 22f, cursorY + 26f, textPaint)

    // School Details
    val headerX = MARGIN_X + 54f
    textPaint.apply {
      textAlign = Paint.Align.LEFT
      color = COLOR_GREEN_DARK
      textSize = 14f
      typeface = Typeface.DEFAULT_BOLD
    }
    canvas.drawText("KAMPALA MODEL ACADEMY & HIGH SCHOOL", headerX, cursorY + 14f, textPaint)

    textPaint.apply {
      color = COLOR_SLATE
      textSize = 8.2f
      typeface = Typeface.DEFAULT
    }
    canvas.drawText("P.O. Box 7062, Kampala, Uganda  •  Tel: +256 414 123456  •  Motto: Education for Holistic Transformation", headerX, cursorY + 26f, textPaint)

    textPaint.apply {
      color = COLOR_GOLD
      textSize = 8.4f
      typeface = Typeface.DEFAULT_BOLD
    }
    canvas.drawText("MINISTRY OF EDUCATION AND SPORTS (MoES)  •  UNEB CENTRE NO. U3284", headerX, cursorY + 38f, textPaint)

    // Publish Status Badge on Top Right
    val statusText = if (isPublishedLocked) "RATIFIED & LOCKED" else "TERM REPORT"
    val statusBg = if (isPublishedLocked) COLOR_TINT_GREEN else COLOR_AMBER_BG
    val statusFg = if (isPublishedLocked) COLOR_GREEN_DARK else COLOR_AMBER_TEXT
    val badgeRect = RectF(A4_WIDTH - MARGIN_X - 92f, cursorY + 2f, A4_WIDTH - MARGIN_X, cursorY + 18f)
    fillPaint.color = statusBg
    canvas.drawRoundRect(badgeRect, 4f, 4f, fillPaint)
    crestStroke.color = statusFg
    crestStroke.strokeWidth = 0.8f
    canvas.drawRoundRect(badgeRect, 4f, 4f, crestStroke)
    textPaint.apply {
      color = statusFg
      textSize = 7f
      typeface = Typeface.DEFAULT_BOLD
      textAlign = Paint.Align.CENTER
    }
    canvas.drawText(statusText, badgeRect.centerX(), badgeRect.centerY() + 2.5f, textPaint)

    cursorY += 50f

    // 3. Curriculum Banner
    val bannerRect = RectF(MARGIN_X, cursorY, MARGIN_X + CONTENT_WIDTH, cursorY + 22f)
    fillPaint.color = COLOR_GREEN_DARK
    canvas.drawRoundRect(bannerRect, 4f, 4f, fillPaint)
    val bannerTitle = when (report.student.schoolLevel) {
      SchoolLevel.UPPER_SECONDARY.name -> "UPPER SECONDARY (UACE) ADVANCED LEVEL TERMINAL REPORT CARD"
      SchoolLevel.SECONDARY.name -> "NEW LOWER SECONDARY CURRICULUM (NCDC) CONTINUOUS ASSESSMENT & TERMINAL REPORT"
      else -> "UGANDA PRIMARY CURRICULUM (PLE / CA) CONTINUOUS ASSESSMENT & REPORT CARD"
    }
    textPaint.apply {
      color = Color.WHITE
      textSize = 9.5f
      typeface = Typeface.DEFAULT_BOLD
      textAlign = Paint.Align.CENTER
    }
    canvas.drawText(bannerTitle, bannerRect.centerX(), cursorY + 14.5f, textPaint)
    cursorY += 29f

    // 4. Candidate Bio Particulars & Mark Sheet Class Position Card
    val bioRect = RectF(MARGIN_X, cursorY, MARGIN_X + CONTENT_WIDTH, cursorY + 66f)
    fillPaint.color = COLOR_TINT_GREEN
    canvas.drawRoundRect(bioRect, 5f, 5f, fillPaint)
    val boxStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = COLOR_BORDER
      style = Paint.Style.STROKE
      strokeWidth = 0.8f
    }
    canvas.drawRoundRect(bioRect, 5f, 5f, boxStroke)

    // Candidate initials box on left
    val avatarRect = RectF(MARGIN_X + 8f, cursorY + 8f, MARGIN_X + 54f, cursorY + 58f)
    fillPaint.color = COLOR_GREEN_PRIMARY
    canvas.drawRoundRect(avatarRect, 5f, 5f, fillPaint)
    val initials = report.student.fullName.trim().split(Regex("\\s+")).take(2)
      .mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("").ifEmpty { "ST" }
    textPaint.apply {
      color = Color.WHITE
      textSize = 15f
      typeface = Typeface.DEFAULT_BOLD
      textAlign = Paint.Align.CENTER
    }
    canvas.drawText(initials, avatarRect.centerX(), avatarRect.centerY() + 5f, textPaint)

    val col1X = MARGIN_X + 64f
    val col2X = MARGIN_X + 298f
    drawBioPair(canvas, "LEARNER NAME:", report.student.fullName.uppercase(), col1X, cursorY + 16f)
    drawBioPair(canvas, "LIN NUMBER:", report.student.lin, col1X, cursorY + 31f)
    drawBioPair(canvas, "GENDER:", report.student.gender, col1X, cursorY + 46f)
    val extraLeft = if (report.student.schoolLevel == SchoolLevel.UPPER_SECONDARY.name) {
      "COMBINATION: ${report.student.combinationCode.ifBlank { "A-LEVEL" }}"
    } else {
      "TERM & YEAR: ${report.term.displayName} ${report.year}"
    }
    drawBioPair(canvas, extraLeft.substringBefore(":") + ":", extraLeft.substringAfter(":").trim(), col1X, cursorY + 60f)

    drawBioPair(canvas, "CLASS & STREAM:", "${report.student.classLevel} (${report.student.stream})", col2X, cursorY + 16f)
    val totalInClass = markSheet?.rows?.size ?: 0
    val rankText = if (markSheet != null && markSheetRow != null && markSheetRow.hasAnyMarks && totalInClass > 0) {
      "#${markSheetRow.position} out of $totalInClass (Mean: ${UgandaCurriculumHelper.formatScore(markSheet.classMeanScore)}%)"
    } else {
      "${report.term.displayName} ${report.year}"
    }
    drawBioPair(canvas, "CLASS POSITION:", rankText, col2X, cursorY + 31f)
    drawBioPair(canvas, "GUARDIAN:", "${report.student.guardianName} (${report.student.guardianContact})", col2X, cursorY + 46f)
    val weightSummary = when (report.student.schoolLevel) {
      SchoolLevel.SECONDARY.name -> "ASSESSMENT RULE: ${config.secondaryWeightSummary}"
      SchoolLevel.PRIMARY.name -> "ASSESSMENT RULE: ${config.primaryWeightSummary}"
      else -> "SUBSIDIARIES: ${report.student.subsidiarySubjects.ifBlank { "GP + Elective" }}"
    }
    drawBioPair(canvas, weightSummary.substringBefore(":") + ":", weightSummary.substringAfter(":").trim(), col2X, cursorY + 60f)

    cursorY += 75f

    // 5. Curriculum-Specific Performance Table
    cursorY = when (report.student.schoolLevel) {
      SchoolLevel.UPPER_SECONDARY.name -> drawALevelTables(canvas, report, markSheet, cursorY)
      SchoolLevel.SECONDARY.name -> drawLowerSecondaryTable(canvas, report, markSheet, config, cursorY)
      else -> drawPrimaryTable(canvas, report, markSheet, config, cursorY)
    }

    // 6. Overall Terminal Standing Card
    cursorY = drawOverallStandingCard(canvas, report, markSheet, markSheetRow, config, cursorY)

    // 7. Curriculum Grading Key Legend
    cursorY = drawGradingKeyLegend(canvas, report.student.schoolLevel, config, cursorY)

    // 8. Official Signatories & Remarks Blocks (Teacher, DOS, Headteacher + Stamp)
    drawRemarksAndSignatures(canvas, report, cursorY)

    // 9. Bottom Footer Strip (Next Term + Pagination)
    val footerY = A4_HEIGHT - 24f
    fillPaint.color = COLOR_AMBER_BG
    canvas.drawRect(18f, footerY - 12f, A4_WIDTH - 18f, footerY + 6f, fillPaint)
    textPaint.apply {
      color = COLOR_AMBER_TEXT
      textSize = 7.5f
      typeface = Typeface.DEFAULT_BOLD
      textAlign = Paint.Align.LEFT
    }
    canvas.drawText(
      "Next Term Begins: 18th May 2026  •  Requirements: Clear 50% school fees & report with parent.",
      MARGIN_X,
      footerY,
      textPaint
    )
    textPaint.apply {
      textAlign = Paint.Align.RIGHT
      color = COLOR_SLATE
      typeface = Typeface.DEFAULT
    }
    val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
    canvas.drawText("Issued $dateStr • Page $pageNumber of $totalPages", A4_WIDTH - MARGIN_X, footerY, textPaint)
  }

  private fun drawBioPair(canvas: Canvas, label: String, value: String, x: Float, y: Float) {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    paint.color = COLOR_SLATE
    paint.textSize = 7.5f
    paint.typeface = Typeface.DEFAULT_BOLD
    canvas.drawText(label, x, y, paint)
    val labelW = paint.measureText("$label ")
    paint.color = COLOR_BLACK_INK
    paint.textSize = 8f
    paint.typeface = Typeface.DEFAULT_BOLD
    canvas.drawText(value.take(38), x + labelW, y, paint)
  }

  private fun drawLowerSecondaryTable(
    canvas: Canvas,
    report: FullLearnerReport,
    markSheet: GeneratedMarkSheet?,
    config: CurriculumGradingConfig,
    startY: Float
  ): Float {
    var y = startY
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = COLOR_BORDER
      style = Paint.Style.STROKE
      strokeWidth = 0.6f
    }

    // Section Title
    paint.apply {
      color = COLOR_GREEN_DARK
      textSize = 9f
      typeface = Typeface.DEFAULT_BOLD
      textAlign = Paint.Align.LEFT
    }
    canvas.drawText(
      "SUBJECT COMPETENCY & ASSESSMENT BREAKDOWN (${config.secondaryAoiWeightPercent.toInt()}% AoI + ${config.secondaryExamWeightPercent.toInt()}% EXAM)",
      MARGIN_X,
      y + 8f,
      paint
    )
    y += 14f

    // Column offsets across CONTENT_WIDTH = 539f
    // Sub(132), AoI/3(42), AoI W(44), Exam%(44), Ex W(44), Tot%(46), Sc/3(38), Level(64), Remark(85)
    val colWidths = floatArrayOf(132f, 42f, 44f, 44f, 44f, 46f, 38f, 64f, 85f)
    val headers = arrayOf(
      "Subject (Code)",
      "AoI /3",
      "AoI (${config.secondaryAoiWeightPercent.toInt()}%)",
      "Exam %",
      "Ex (${config.secondaryExamWeightPercent.toInt()}%)",
      "Total %",
      "Out /3",
      "Level",
      "Descriptor"
    )

    // Header Row
    fill.color = COLOR_GREEN_PRIMARY
    canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + 20f, fill)
    paint.apply {
      color = Color.WHITE
      textSize = 7.4f
      typeface = Typeface.DEFAULT_BOLD
    }
    var colX = MARGIN_X
    headers.forEachIndexed { i, title ->
      paint.textAlign = if (i == 0 || i == 8) Paint.Align.LEFT else Paint.Align.CENTER
      val textX = if (i == 0 || i == 8) colX + 4f else colX + (colWidths[i] / 2f)
      canvas.drawText(title, textX, y + 13f, paint)
      colX += colWidths[i]
    }
    y += 20f

    val rows = report.secondaryResults.take(10)
    if (rows.isEmpty()) {
      fill.color = COLOR_ZEBRA
      canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + 26f, fill)
      canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + 26f, stroke)
      paint.apply {
        color = COLOR_SLATE
        textSize = 8.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        textAlign = Paint.Align.CENTER
      }
      canvas.drawText("No Lower Secondary AoI or Examination marks recorded for this term.", MARGIN_X + CONTENT_WIDTH / 2f, y + 16f, paint)
      y += 26f
    } else {
      val rowH = if (rows.size > 8) 21f else 24f
      rows.forEachIndexed { idx, res ->
        fill.color = if (idx % 2 == 0) Color.WHITE else COLOR_ZEBRA
        canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + rowH, fill)
        canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + rowH, stroke)

        val levelLabel = res.competencyLevel.levelNumber
        val shortDesc = config.competencyDisplayLabel(res.competencyLevel).substringAfter(":").trim().take(15)
        val vals = arrayOf(
          "${res.subjectName.take(18)} (${res.subjectCode})",
          UgandaCurriculumHelper.formatScore(res.aoiAverageOutOf3),
          UgandaCurriculumHelper.formatScore(res.aoiContributionPercent),
          UgandaCurriculumHelper.formatScore(res.examScorePercent),
          UgandaCurriculumHelper.formatScore(res.examContributionPercent),
          "${UgandaCurriculumHelper.formatScore(res.compositePercentage)}%",
          UgandaCurriculumHelper.formatScore(res.compositeScoreOutOf3),
          levelLabel,
          shortDesc
        )

        colX = MARGIN_X
        vals.forEachIndexed { cIdx, v ->
          paint.textAlign = if (cIdx == 0 || cIdx == 8) Paint.Align.LEFT else Paint.Align.CENTER
          paint.typeface = if (cIdx == 0 || cIdx == 5 || cIdx == 7) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
          paint.textSize = if (cIdx == 0) 7.4f else 7.5f
          paint.color = when (cIdx) {
            5 -> COLOR_GREEN_DARK
            7 -> when (res.competencyLevel) {
              CompetencyLevel.OUTSTANDING -> COLOR_GREEN_PRIMARY
              CompetencyLevel.MODERATE -> Color.rgb(180, 83, 9)
              CompetencyLevel.BASIC -> COLOR_CRIMSON
            }
            else -> COLOR_BLACK_INK
          }
          val textX = if (cIdx == 0 || cIdx == 8) colX + 4f else colX + (colWidths[cIdx] / 2f)
          canvas.drawText(v, textX, y + (rowH / 2f) + 3f, paint)
          colX += colWidths[cIdx]
        }
        y += rowH
      }
    }

    // Class Mark Sheet Note
    if (markSheet != null && markSheet.assessedCount > 0) {
      paint.apply {
        color = COLOR_SLATE
        textSize = 7.2f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        textAlign = Paint.Align.LEFT
      }
      canvas.drawText(
        "Mark Sheet Benchmark: Class Mean ${UgandaCurriculumHelper.formatScore(markSheet.classMeanScore)}% | Top Score ${UgandaCurriculumHelper.formatScore(markSheet.highestScore)}% | Pass Rate ${UgandaCurriculumHelper.formatScore(markSheet.passRatePercent, 0)}%",
        MARGIN_X,
        y + 10f,
        paint
      )
      y += 14f
    } else {
      y += 6f
    }

    return y
  }

  private fun drawPrimaryTable(
    canvas: Canvas,
    report: FullLearnerReport,
    markSheet: GeneratedMarkSheet?,
    config: CurriculumGradingConfig,
    startY: Float
  ): Float {
    var y = startY
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = COLOR_BORDER
      style = Paint.Style.STROKE
      strokeWidth = 0.6f
    }

    paint.apply {
      color = COLOR_GREEN_DARK
      textSize = 9f
      typeface = Typeface.DEFAULT_BOLD
      textAlign = Paint.Align.LEFT
    }
    canvas.drawText(
      "PRIMARY SUBJECT ASSESSMENT & UNEB GRADING (${config.primaryWeightSummary})",
      MARGIN_X,
      y + 8f,
      paint
    )
    y += 14f

    // Sub(145), BOT(50), MOT(50), EOT(50), Weighted(60), Grade(48), Agg(36), Remark(100) = 539
    val colWidths = floatArrayOf(145f, 50f, 50f, 50f, 60f, 48f, 36f, 100f)
    val headers = arrayOf(
      "Subject",
      "BOT (${config.primaryBotWeightPercent.toInt()}%)",
      "MOT (${config.primaryMotWeightPercent.toInt()}%)",
      "EOT (${config.primaryEotWeightPercent.toInt()}%)",
      "Weighted %",
      "Grade",
      "Agg",
      "Teacher Remark"
    )

    fill.color = COLOR_GREEN_PRIMARY
    canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + 20f, fill)
    paint.apply {
      color = Color.WHITE
      textSize = 7.4f
      typeface = Typeface.DEFAULT_BOLD
    }
    var colX = MARGIN_X
    headers.forEachIndexed { i, title ->
      paint.textAlign = if (i == 0 || i == 7) Paint.Align.LEFT else Paint.Align.CENTER
      val textX = if (i == 0 || i == 7) colX + 4f else colX + (colWidths[i] / 2f)
      canvas.drawText(title, textX, y + 13f, paint)
      colX += colWidths[i]
    }
    y += 20f

    val rows = report.primaryResults.take(10)
    if (rows.isEmpty()) {
      fill.color = COLOR_ZEBRA
      canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + 26f, fill)
      canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + 26f, stroke)
      paint.apply {
        color = COLOR_SLATE
        textSize = 8.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        textAlign = Paint.Align.CENTER
      }
      canvas.drawText("No Primary BOT/MOT/EOT marks recorded for this term.", MARGIN_X + CONTENT_WIDTH / 2f, y + 16f, paint)
      y += 26f
    } else {
      val rowH = 24f
      rows.forEachIndexed { idx, res ->
        fill.color = if (idx % 2 == 0) Color.WHITE else COLOR_ZEBRA
        canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + rowH, fill)
        canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + rowH, stroke)

        val vals = arrayOf(
          "${res.subjectName.take(20)} (${res.subjectCode})",
          res.botScore?.let { UgandaCurriculumHelper.formatScore(it, 0) } ?: "-",
          res.motScore?.let { UgandaCurriculumHelper.formatScore(it, 0) } ?: "-",
          UgandaCurriculumHelper.formatScore(res.eotScore, 0),
          "${UgandaCurriculumHelper.formatScore(res.finalPercentage)}%",
          res.grade.gradeLabel,
          res.grade.aggregatePoint.toString(),
          res.teacherComment.take(19)
        )

        colX = MARGIN_X
        vals.forEachIndexed { cIdx, v ->
          paint.textAlign = if (cIdx == 0 || cIdx == 7) Paint.Align.LEFT else Paint.Align.CENTER
          paint.typeface = if (cIdx == 0 || cIdx == 4 || cIdx == 5) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
          paint.textSize = 7.6f
          paint.color = when (cIdx) {
            5 -> when {
              res.grade.aggregatePoint <= 2 -> COLOR_GREEN_PRIMARY
              res.grade.aggregatePoint <= 6 -> COLOR_BLUE_ACCENT
              res.grade.aggregatePoint <= 8 -> Color.rgb(180, 83, 9)
              else -> COLOR_CRIMSON
            }
            else -> COLOR_BLACK_INK
          }
          val textX = if (cIdx == 0 || cIdx == 7) colX + 4f else colX + (colWidths[cIdx] / 2f)
          canvas.drawText(v, textX, y + (rowH / 2f) + 3f, paint)
          colX += colWidths[cIdx]
        }
        y += rowH
      }
    }

    if (markSheet != null && markSheet.assessedCount > 0) {
      paint.apply {
        color = COLOR_SLATE
        textSize = 7.2f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        textAlign = Paint.Align.LEFT
      }
      canvas.drawText(
        "Mark Sheet Benchmark: Class Mean ${UgandaCurriculumHelper.formatScore(markSheet.classMeanScore)}% | Top Score ${UgandaCurriculumHelper.formatScore(markSheet.highestScore)}% | Pass Rate ${UgandaCurriculumHelper.formatScore(markSheet.passRatePercent, 0)}%",
        MARGIN_X,
        y + 10f,
        paint
      )
      y += 14f
    } else {
      y += 6f
    }

    return y
  }

  private fun drawALevelTables(
    canvas: Canvas,
    report: FullLearnerReport,
    markSheet: GeneratedMarkSheet?,
    startY: Float
  ): Float {
    var y = startY
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = COLOR_BORDER
      style = Paint.Style.STROKE
      strokeWidth = 0.6f
    }

    val principals = report.aLevelResults.filter { it.isPrincipal }
    val subsidiaries = report.aLevelResults.filter { !it.isPrincipal }

    // Principal Subjects
    paint.apply {
      color = COLOR_GREEN_DARK
      textSize = 9f
      typeface = Typeface.DEFAULT_BOLD
      textAlign = Paint.Align.LEFT
    }
    canvas.drawText("SECTION A: PRINCIPAL SUBJECTS (3 COMPULSORY • MAX 18 POINTS, A=6 TO E=2)", MARGIN_X, y + 8f, paint)
    y += 13f

    // Sub(180), Mark(65), Grade(65), Points(65), Class(164) = 539
    val colWidths = floatArrayOf(180f, 65f, 65f, 65f, 164f)
    val headers = arrayOf("Principal Subject", "Mark %", "UACE Grade", "Points", "UNEB Classification")
    fill.color = COLOR_GREEN_PRIMARY
    canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + 19f, fill)
    paint.apply { color = Color.WHITE; textSize = 7.5f; typeface = Typeface.DEFAULT_BOLD }
    var colX = MARGIN_X
    headers.forEachIndexed { i, title ->
      paint.textAlign = if (i == 0 || i == 4) Paint.Align.LEFT else Paint.Align.CENTER
      canvas.drawText(title, if (i == 0 || i == 4) colX + 5f else colX + colWidths[i] / 2f, y + 12.5f, paint)
      colX += colWidths[i]
    }
    y += 19f

    if (principals.isEmpty()) {
      fill.color = COLOR_ZEBRA
      canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + 22f, fill)
      canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + 22f, stroke)
      paint.apply { color = COLOR_SLATE; textSize = 8f; textAlign = Paint.Align.CENTER; typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC) }
      canvas.drawText("No Principal subject exam marks recorded yet.", MARGIN_X + CONTENT_WIDTH / 2f, y + 14f, paint)
      y += 22f
    } else {
      principals.forEachIndexed { idx, res ->
        val rowH = 22f
        fill.color = if (idx % 2 == 0) Color.WHITE else COLOR_ZEBRA
        canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + rowH, fill)
        canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + rowH, stroke)

        val clsText = when {
          res.grade.isPrincipalPass -> "Principal Pass"
          res.grade.isSubsidiaryPass -> "Subsidiary Pass (O)"
          else -> "Fail (F)"
        }
        val vals = arrayOf(
          "${res.subjectName} (${res.subjectCode})",
          "${res.marksObtained.roundToInt()}%",
          res.grade.gradeLabel,
          "${res.grade.points} pts",
          clsText
        )
        colX = MARGIN_X
        vals.forEachIndexed { cIdx, v ->
          paint.textAlign = if (cIdx == 0 || cIdx == 4) Paint.Align.LEFT else Paint.Align.CENTER
          paint.typeface = if (cIdx == 0 || cIdx == 2 || cIdx == 3) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
          paint.textSize = 7.8f
          paint.color = when (cIdx) {
            2, 4 -> if (res.grade.isPrincipalPass) COLOR_GREEN_PRIMARY else if (res.grade.isSubsidiaryPass) COLOR_AMBER_TEXT else COLOR_CRIMSON
            else -> COLOR_BLACK_INK
          }
          canvas.drawText(v, if (cIdx == 0 || cIdx == 4) colX + 5f else colX + colWidths[cIdx] / 2f, y + 14f, paint)
          colX += colWidths[cIdx]
        }
        y += rowH
      }
    }

    y += 8f

    // Subsidiary Subjects
    paint.apply {
      color = COLOR_GREEN_DARK
      textSize = 9f
      typeface = Typeface.DEFAULT_BOLD
      textAlign = Paint.Align.LEFT
    }
    canvas.drawText("SECTION B: SUBSIDIARY SUBJECTS (2 COMPULSORY • MAX 2 POINTS, PASS = 1 PT EACH)", MARGIN_X, y + 8f, paint)
    y += 13f

    val subHeaders = arrayOf("Subsidiary Subject", "Mark %", "Result", "Points", "Status")
    fill.color = COLOR_GOLD
    canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + 18f, fill)
    paint.apply { color = COLOR_BLACK_INK; textSize = 7.5f; typeface = Typeface.DEFAULT_BOLD }
    colX = MARGIN_X
    subHeaders.forEachIndexed { i, title ->
      paint.textAlign = if (i == 0 || i == 4) Paint.Align.LEFT else Paint.Align.CENTER
      canvas.drawText(title, if (i == 0 || i == 4) colX + 5f else colX + colWidths[i] / 2f, y + 12f, paint)
      colX += colWidths[i]
    }
    y += 18f

    if (subsidiaries.isEmpty()) {
      fill.color = COLOR_ZEBRA
      canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + 22f, fill)
      canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + 22f, stroke)
      paint.apply { color = COLOR_SLATE; textSize = 8f; textAlign = Paint.Align.CENTER; typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC) }
      canvas.drawText("No Subsidiary subject marks recorded yet.", MARGIN_X + CONTENT_WIDTH / 2f, y + 14f, paint)
      y += 22f
    } else {
      subsidiaries.forEachIndexed { idx, res ->
        val rowH = 21f
        fill.color = if (idx % 2 == 0) Color.WHITE else COLOR_ZEBRA
        canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + rowH, fill)
        canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + rowH, stroke)

        val vals = arrayOf(
          "${res.subjectName} (${res.subjectCode})",
          "${res.marksObtained.roundToInt()}%",
          res.grade.gradeLabel,
          "${res.grade.points} pt",
          res.grade.remark.take(26)
        )
        colX = MARGIN_X
        vals.forEachIndexed { cIdx, v ->
          paint.textAlign = if (cIdx == 0 || cIdx == 4) Paint.Align.LEFT else Paint.Align.CENTER
          paint.typeface = if (cIdx == 0 || cIdx == 2) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
          paint.textSize = 7.6f
          paint.color = if (cIdx == 2) {
            if (res.grade.points > 0) COLOR_GREEN_PRIMARY else COLOR_CRIMSON
          } else COLOR_BLACK_INK
          canvas.drawText(v, if (cIdx == 0 || cIdx == 4) colX + 5f else colX + colWidths[cIdx] / 2f, y + 13.5f, paint)
          colX += colWidths[cIdx]
        }
        y += rowH
      }
    }

    if (markSheet != null && markSheet.assessedCount > 0) {
      paint.apply {
        color = COLOR_SLATE
        textSize = 7.2f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        textAlign = Paint.Align.LEFT
      }
      canvas.drawText(
        "UACE Cohort Benchmark: Class Mean ${UgandaCurriculumHelper.formatScore(markSheet.classMeanScore)}% | Candidates Assessed: ${markSheet.assessedCount}",
        MARGIN_X,
        y + 10f,
        paint
      )
      y += 14f
    } else {
      y += 6f
    }

    return y
  }

  private fun drawOverallStandingCard(
    canvas: Canvas,
    report: FullLearnerReport,
    markSheet: GeneratedMarkSheet?,
    markSheetRow: MarkSheetEntryRow?,
    config: CurriculumGradingConfig,
    startY: Float
  ): Float {
    val boxH = 44f
    val rect = RectF(MARGIN_X, startY, MARGIN_X + CONTENT_WIDTH, startY + boxH)
    val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = COLOR_TINT_GREEN
    }
    val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      color = COLOR_GREEN_PRIMARY
      strokeWidth = 1f
    }
    canvas.drawRoundRect(rect, 5f, 5f, fill)
    canvas.drawRoundRect(rect, 5f, 5f, stroke)

    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val rankSuffix = if (markSheetRow != null && markSheet != null && markSheetRow.hasAnyMarks) {
      "  |  Class Rank: #${markSheetRow.position} of ${markSheet.rows.size}"
    } else ""

    when (report.student.schoolLevel) {
      SchoolLevel.UPPER_SECONDARY.name -> {
        val uace = report.aLevelOverallResult
        paint.apply {
          color = COLOR_GREEN_DARK
          textSize = 8f
          typeface = Typeface.DEFAULT_BOLD
          textAlign = Paint.Align.LEFT
        }
        canvas.drawText("OVERALL UACE AGGREGATE PERFORMANCE$rankSuffix", MARGIN_X + 10f, startY + 14f, paint)
        paint.apply {
          color = COLOR_BLACK_INK
          textSize = 11f
          typeface = Typeface.DEFAULT_BOLD
        }
        canvas.drawText(
          "Total Score: ${uace?.totalPoints ?: 0} / 20 Points   •   Principal Passes: ${uace?.principalPassesCount ?: 0}/3   •   Sub Passes: ${uace?.subsidiaryPassesCount ?: 0}/2",
          MARGIN_X + 10f,
          startY + 31f,
          paint
        )

        val eligible = uace?.universityEligible == true
        val pillRect = RectF(A4_WIDTH - MARGIN_X - 135f, startY + 9f, A4_WIDTH - MARGIN_X - 8f, startY + 35f)
        fill.color = if (eligible) COLOR_GREEN_PRIMARY else COLOR_CRIMSON
        canvas.drawRoundRect(pillRect, 4f, 4f, fill)
        paint.apply {
          color = Color.WHITE
          textSize = 7.5f
          typeface = Typeface.DEFAULT_BOLD
          textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
          if (eligible) "UNIVERSITY ELIGIBLE" else "REMEDIAL ADVISED",
          pillRect.centerX(),
          pillRect.centerY() + 3f,
          paint
        )
      }

      SchoolLevel.SECONDARY.name -> {
        val compLevel = report.overallCompetencyLevel ?: CompetencyLevel.MODERATE
        val outOf3 = report.lowerSecondaryAggregate?.overallCompositeOutOf3 ?: ((report.overallCompositePercent / 100f) * 3f)
        paint.apply {
          color = COLOR_GREEN_DARK
          textSize = 8f
          typeface = Typeface.DEFAULT_BOLD
          textAlign = Paint.Align.LEFT
        }
        canvas.drawText("OVERALL NCDC TERMINAL STANDING$rankSuffix", MARGIN_X + 10f, startY + 14f, paint)
        paint.apply {
          color = COLOR_BLACK_INK
          textSize = 11f
          typeface = Typeface.DEFAULT_BOLD
        }
        canvas.drawText(
          "Composite Mean: ${UgandaCurriculumHelper.formatScore(report.overallCompositePercent)}%   •   Scale: ${UgandaCurriculumHelper.formatScore(outOf3)} / 3.0",
          MARGIN_X + 10f,
          startY + 31f,
          paint
        )

        val pillRect = RectF(A4_WIDTH - MARGIN_X - 148f, startY + 9f, A4_WIDTH - MARGIN_X - 8f, startY + 35f)
        fill.color = when (compLevel) {
          CompetencyLevel.OUTSTANDING -> COLOR_GREEN_PRIMARY
          CompetencyLevel.MODERATE -> COLOR_GOLD
          CompetencyLevel.BASIC -> COLOR_CRIMSON
        }
        canvas.drawRoundRect(pillRect, 4f, 4f, fill)
        paint.apply {
          color = if (compLevel == CompetencyLevel.MODERATE) COLOR_BLACK_INK else Color.WHITE
          textSize = 8f
          typeface = Typeface.DEFAULT_BOLD
          textAlign = Paint.Align.CENTER
        }
        canvas.drawText(config.competencyDisplayLabel(compLevel), pillRect.centerX(), pillRect.centerY() + 3f, paint)
      }

      else -> {
        val div = report.primaryOverallDivision
        paint.apply {
          color = COLOR_GREEN_DARK
          textSize = 8f
          typeface = Typeface.DEFAULT_BOLD
          textAlign = Paint.Align.LEFT
        }
        canvas.drawText("OVERALL PRIMARY PLE PROGRESS STANDING$rankSuffix", MARGIN_X + 10f, startY + 14f, paint)
        paint.apply {
          color = COLOR_BLACK_INK
          textSize = 11f
          typeface = Typeface.DEFAULT_BOLD
        }
        canvas.drawText(
          "Weighted Mean: ${UgandaCurriculumHelper.formatScore(report.overallCompositePercent)}%   •   Total Aggregate: ${div?.totalAggregate ?: "-"}",
          MARGIN_X + 10f,
          startY + 31f,
          paint
        )

        val pillRect = RectF(A4_WIDTH - MARGIN_X - 135f, startY + 9f, A4_WIDTH - MARGIN_X - 8f, startY + 35f)
        fill.color = when (div?.division) {
          "Division 1" -> COLOR_GREEN_PRIMARY
          "Division 2" -> COLOR_BLUE_ACCENT
          "Division 3", "Division 4" -> COLOR_GOLD
          else -> COLOR_CRIMSON
        }
        canvas.drawRoundRect(pillRect, 4f, 4f, fill)
        paint.apply {
          color = if (div?.division in listOf("Division 3", "Division 4")) COLOR_BLACK_INK else Color.WHITE
          textSize = 8.5f
          typeface = Typeface.DEFAULT_BOLD
          textAlign = Paint.Align.CENTER
        }
        canvas.drawText(div?.division ?: "No Division", pillRect.centerX(), pillRect.centerY() + 3f, paint)
      }
    }

    return startY + boxH + 8f
  }

  private fun drawGradingKeyLegend(
    canvas: Canvas,
    schoolLevel: String,
    config: CurriculumGradingConfig,
    startY: Float
  ): Float {
    val boxH = 30f
    val rect = RectF(MARGIN_X, startY, MARGIN_X + CONTENT_WIDTH, startY + boxH)
    val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = COLOR_ZEBRA }
    val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = COLOR_BORDER; strokeWidth = 0.6f }
    canvas.drawRoundRect(rect, 4f, 4f, fill)
    canvas.drawRoundRect(rect, 4f, 4f, stroke)

    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = COLOR_SLATE
      textSize = 7f
      typeface = Typeface.DEFAULT_BOLD
      textAlign = Paint.Align.LEFT
    }
    val keyTitle = when (schoolLevel) {
      SchoolLevel.UPPER_SECONDARY.name -> "UNEB UACE GRADING KEY:"
      SchoolLevel.SECONDARY.name -> "NCDC COMPETENCY SCALE KEY (/3.0):"
      else -> "PRIMARY UNEB GRADING SCALE KEY:"
    }
    canvas.drawText(keyTitle, MARGIN_X + 8f, startY + 11f, paint)

    paint.typeface = Typeface.DEFAULT
    paint.color = COLOR_BLACK_INK
    val keyBody = when (schoolLevel) {
      SchoolLevel.UPPER_SECONDARY.name ->
        "Principal: A=6 pts (80-100%), B=5 (70-79%), C=4 (60-69%), D=3 (50-59%), E=2 (40-49%), O=1 Sub Pass (35-39%), F=0 | Subsidiary: O=1 pt (50-100%), F=0"
      SchoolLevel.SECONDARY.name ->
        "${config.secondaryLevel3Label} (>= ${UgandaCurriculumHelper.formatScore(config.secondaryLevel3MinScore)})  •  " +
          "${config.secondaryLevel2Label} (${UgandaCurriculumHelper.formatScore(config.secondaryLevel2MinScore)}–${UgandaCurriculumHelper.formatScore(config.secondaryLevel3MinScore - 0.01f)})  •  " +
          "${config.secondaryLevel1Label} (< ${UgandaCurriculumHelper.formatScore(config.secondaryLevel2MinScore)})  •  Pass >= ${config.secondaryPassThresholdPercent.toInt()}%"
      else ->
        "D1>=${config.primaryD1Min.toInt()}% | D2>=${config.primaryD2Min.toInt()}% | C3>=${config.primaryC3Min.toInt()}% | C4>=${config.primaryC4Min.toInt()}% | " +
          "C5>=${config.primaryC5Min.toInt()}% | C6>=${config.primaryC6Min.toInt()}% | P7>=${config.primaryP7Min.toInt()}% | P8>=${config.primaryP8Min.toInt()}% | F9<${config.primaryP8Min.toInt()}%"
    }
    canvas.drawText(keyBody, MARGIN_X + 8f, startY + 23f, paint)
    return startY + boxH + 10f
  }

  private fun drawRemarksAndSignatures(
    canvas: Canvas,
    report: FullLearnerReport,
    startY: Float
  ) {
    var y = startY
    val footerLimitY = A4_HEIGHT - 44f
    val showDos = report.student.schoolLevel != SchoolLevel.PRIMARY.name && report.lowerSecondaryAggregate != null
    val blockCount = if (showDos) 3 else 2
    val availableH = (footerLimitY - y).coerceAtLeast(110f)
    val blockH = ((availableH - ((blockCount - 1) * 7f)) / blockCount).coerceIn(44f, 62f)

    y = drawSingleRemarkCard(
      canvas = canvas,
      x = MARGIN_X,
      y = y,
      width = CONTENT_WIDTH,
      height = blockH,
      title = "CLASS TEACHER'S CONTINUOUS ASSESSMENT REMARKS:",
      remark = report.classTeacherRemark,
      signee = "Tr. Musoke Herbert (Class Teacher)",
      accent = COLOR_GREEN_PRIMARY
    )

    if (showDos) {
      y += 7f
      y = drawSingleRemarkCard(
        canvas = canvas,
        x = MARGIN_X,
        y = y,
        width = CONTENT_WIDTH,
        height = blockH,
        title = "DIRECTOR OF STUDIES (DOS) ACADEMIC CERTIFICATION:",
        remark = report.lowerSecondaryAggregate?.dosComment ?: "Verified against UNEB continuous assessment checklist.",
        signee = "Mr. Kigozi Robert (Director of Studies)",
        accent = COLOR_BLUE_ACCENT
      )
    }

    y += 7f
    val headBlockWidth = CONTENT_WIDTH - 96f
    drawSingleRemarkCard(
      canvas = canvas,
      x = MARGIN_X,
      y = y,
      width = headBlockWidth,
      height = blockH,
      title = "HEADTEACHER'S ENDORSEMENT & OFFICIAL REMARKS:",
      remark = report.headteacherRemark,
      signee = "Br. Anthony Ssebunya (Headteacher)",
      accent = COLOR_GOLD
    )

    // Circular Official School Stamp Outline on Right
    val stampCenterX = MARGIN_X + headBlockWidth + 48f
    val stampCenterY = y + (blockH / 2f)
    val radius = (blockH / 2f) - 2f
    val stampPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = COLOR_GREEN_DARK
      style = Paint.Style.STROKE
      strokeWidth = 1.2f
    }
    canvas.drawCircle(stampCenterX, stampCenterY, radius, stampPaint)
    stampPaint.strokeWidth = 0.6f
    canvas.drawCircle(stampCenterX, stampCenterY, radius - 4f, stampPaint)

    val stampText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = COLOR_GREEN_DARK
      textSize = 6.2f
      typeface = Typeface.DEFAULT_BOLD
      textAlign = Paint.Align.CENTER
    }
    canvas.drawText("KAMPALA MODEL", stampCenterX, stampCenterY - 4f, stampText)
    canvas.drawText("OFFICIAL STAMP", stampCenterX, stampCenterY + 3f, stampText)
    canvas.drawText("UNEB U3284", stampCenterX, stampCenterY + 10f, stampText)
  }

  private fun drawSingleRemarkCard(
    canvas: Canvas,
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    title: String,
    remark: String,
    signee: String,
    accent: Int
  ): Float {
    val rect = RectF(x, y, x + width, y + height)
    val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = Color.WHITE }
    val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = COLOR_BORDER; strokeWidth = 0.7f }
    canvas.drawRoundRect(rect, 4f, 4f, fill)
    canvas.drawRoundRect(rect, 4f, 4f, stroke)

    val accentBar = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = accent }
    canvas.drawRect(x, y + 3f, x + 3f, y + height - 3f, accentBar)

    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = accent
      textSize = 7.4f
      typeface = Typeface.DEFAULT_BOLD
      textAlign = Paint.Align.LEFT
    }
    canvas.drawText(title, x + 9f, y + 12f, paint)

    paint.apply {
      color = COLOR_BLACK_INK
      textSize = 8f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
    }
    val wrapped = wrapLine("“$remark”", paint, width - 18f)
    canvas.drawText(wrapped.firstOrNull() ?: "", x + 9f, y + 23f, paint)
    if (wrapped.size > 1) {
      canvas.drawText(wrapped[1], x + 9f, y + 33f, paint)
    }

    paint.apply {
      color = COLOR_SLATE
      textSize = 7.2f
      typeface = Typeface.DEFAULT_BOLD
    }
    canvas.drawText("$signee    |    Signature: ___________________", x + 9f, y + height - 6f, paint)
    return y + height
  }

  private fun wrapLine(text: String, paint: Paint, maxWidth: Float): List<String> {
    val words = text.split(Regex("\\s+"))
    val lines = mutableListOf<String>()
    var current = StringBuilder()
    for (word in words) {
      val candidate = if (current.isEmpty()) word else "${current} $word"
      if (paint.measureText(candidate) <= maxWidth) {
        current = StringBuilder(candidate)
      } else {
        if (current.isNotEmpty()) lines.add(current.toString())
        current = StringBuilder(word)
        if (lines.size >= 2) break
      }
    }
    if (current.isNotEmpty() && lines.size < 2) {
      lines.add(current.toString())
    }
    return lines
  }

  /**
   * Pure-Kotlin standard PDF 1.4 writer used as a fallback if native Skia PdfDocument
   * is unavailable (such as headless JVM unit test environments).
   */
  private fun writePureKotlinUgandanPdf(
    context: Context,
    fileName: String,
    pages: List<Triple<FullLearnerReport, GeneratedMarkSheet?, MarkSheetEntryRow?>>,
    config: CurriculumGradingConfig,
    isPublishedLocked: Boolean
  ): File {
    val dir = File(context.cacheDir, "reports")
    if (!dir.exists()) dir.mkdirs()
    val outFile = File(dir, fileName)

    val effectivePages = if (pages.isEmpty()) listOf(null) else pages
    val totalPages = effectivePages.size

    fun pdfEsc(s: String): String = s
      .replace("\\", "\\\\")
      .replace("(", "\\(")
      .replace(")", "\\)")

    fun buildPageStream(
      entry: Triple<FullLearnerReport, GeneratedMarkSheet?, MarkSheetEntryRow?>?,
      pageNum: Int
    ): String {
      val s = StringBuilder()
      // Page frame & Uganda flag bars (origin at bottom-left, A4 = 595 x 842)
      s.append("0.0 0.30 0.20 RG 1.2 w 16 16 563 810 re S\n")
      s.append("0.06 0.09 0.16 rg 16 820 563 4 re f\n")
      s.append("0.99 0.82 0.09 rg 16 816 563 4 re f\n")
      s.append("0.78 0.06 0.18 rg 16 812 563 4 re f\n")

      fun textLine(font: String, size: Int, x: Int, y: Int, text: String) {
        s.append("BT /$font $size Tf $x $y Td (${pdfEsc(text)}) Tj ET\n")
      }

      if (entry == null) {
        s.append("0.0 0.30 0.20 rg ")
        textLine("F2", 13, 32, 780, "KAMPALA MODEL ACADEMY & HIGH SCHOOL")
        textLine("F1", 10, 32, 756, "No learners found for the selected class filter.")
        return s.toString()
      }

      val (report, markSheet, rowInSheet) = entry
      s.append("0.0 0.30 0.20 rg ")
      textLine("F2", 14, 32, 786, "KAMPALA MODEL ACADEMY & HIGH SCHOOL")
      s.append("0.28 0.33 0.41 rg ")
      textLine("F1", 8, 32, 772, "P.O. Box 7062, Kampala, Uganda | MINISTRY OF EDUCATION & SPORTS | UNEB CENTRE NO. U3284")

      val statusBadge = if (isPublishedLocked) "[RATIFIED & PUBLISHED]" else "[TERM ASSESSMENT REPORT]"
      s.append("0.0 0.30 0.20 rg 32 742 531 20 re f\n")
      s.append("1 1 1 rg ")
      val banner = when (report.student.schoolLevel) {
        SchoolLevel.UPPER_SECONDARY.name -> "UPPER SECONDARY (UACE) TERMINAL REPORT CARD $statusBadge"
        SchoolLevel.SECONDARY.name -> "LOWER SECONDARY (NCDC) CONTINUOUS ASSESSMENT & TERMINAL REPORT $statusBadge"
        else -> "PRIMARY CURRICULUM (PLE / CA) CONTINUOUS ASSESSMENT REPORT CARD $statusBadge"
      }
      textLine("F2", 9, 40, 749, banner)

      s.append("0.06 0.09 0.16 rg ")
      val rankStr = if (markSheet != null && rowInSheet != null && rowInSheet.hasAnyMarks) {
        "#${rowInSheet.position} of ${markSheet.rows.size} (Class Mean: ${UgandaCurriculumHelper.formatScore(markSheet.classMeanScore)}%)"
      } else "Registered Learner"
      textLine("F2", 9, 32, 720, "LEARNER: ${report.student.fullName}   |   LIN: ${report.student.lin}   |   GENDER: ${report.student.gender}")
      textLine("F1", 9, 32, 706, "CLASS: ${report.student.classLevel} (${report.student.stream})   |   TERM: ${report.term.displayName} ${report.year}   |   CLASS RANK: $rankStr")
      textLine("F1", 9, 32, 692, "GUARDIAN: ${report.student.guardianName} (${report.student.guardianContact})")

      var y = 666
      when (report.student.schoolLevel) {
        SchoolLevel.SECONDARY.name -> {
          textLine("F2", 9, 32, y, "SUBJECT COMPETENCY RESULTS (${config.secondaryWeightSummary})")
          y -= 16
          textLine("F2", 8, 32, y, String.format(Locale.US, "%-26s %-8s %-10s %-8s %-10s %-9s %-8s %s", "Subject", "AoI/3", "AoI Wt", "Exam%", "Exam Wt", "Total%", "Out/3", "Level"))
          y -= 14
          report.secondaryResults.take(12).forEach { r ->
            val line = String.format(
              Locale.US,
              "%-26s %-8s %-10s %-8s %-10s %-9s %-8s %s",
              r.subjectName.take(24),
              UgandaCurriculumHelper.formatScore(r.aoiAverageOutOf3),
              UgandaCurriculumHelper.formatScore(r.aoiContributionPercent),
              UgandaCurriculumHelper.formatScore(r.examScorePercent),
              UgandaCurriculumHelper.formatScore(r.examContributionPercent),
              "${UgandaCurriculumHelper.formatScore(r.compositePercentage)}%",
              UgandaCurriculumHelper.formatScore(r.compositeScoreOutOf3),
              r.competencyLevel.levelNumber
            )
            textLine("F1", 8, 32, y, line)
            y -= 14
          }
          y -= 8
          textLine("F2", 10, 32, y, "OVERALL STANDING: ${UgandaCurriculumHelper.formatScore(report.overallCompositePercent)}% (${report.overallCompetencyLevel?.descriptor ?: "-"})")
        }

        SchoolLevel.PRIMARY.name -> {
          textLine("F2", 9, 32, y, "PRIMARY SUBJECT PERFORMANCE (${config.primaryWeightSummary})")
          y -= 16
          textLine("F2", 8, 32, y, String.format(Locale.US, "%-26s %-8s %-8s %-8s %-10s %-8s %-5s %s", "Subject", "BOT%", "MOT%", "EOT%", "Weighted%", "Grade", "Agg", "Remark"))
          y -= 14
          report.primaryResults.take(12).forEach { r ->
            val line = String.format(
              Locale.US,
              "%-26s %-8s %-8s %-8s %-10s %-8s %-5s %s",
              r.subjectName.take(24),
              r.botScore?.let { UgandaCurriculumHelper.formatScore(it, 0) } ?: "-",
              r.motScore?.let { UgandaCurriculumHelper.formatScore(it, 0) } ?: "-",
              UgandaCurriculumHelper.formatScore(r.eotScore, 0),
              "${UgandaCurriculumHelper.formatScore(r.finalPercentage)}%",
              r.grade.gradeLabel,
              r.grade.aggregatePoint.toString(),
              r.teacherComment.take(18)
            )
            textLine("F1", 8, 32, y, line)
            y -= 14
          }
          y -= 8
          val div = report.primaryOverallDivision
          textLine("F2", 10, 32, y, "OVERALL STANDING: ${div?.division ?: "-"} (Total Aggregate: ${div?.totalAggregate ?: "-"}, Mean: ${UgandaCurriculumHelper.formatScore(report.overallCompositePercent)}%)")
        }

        else -> {
          textLine("F2", 9, 32, y, "UPPER SECONDARY (UACE 20-POINT SYSTEM) • COMBINATION: ${report.student.combinationCode}")
          y -= 16
          textLine("F2", 8, 32, y, String.format(Locale.US, "%-30s %-10s %-10s %-8s %s", "Subject", "Type", "Mark%", "Grade", "Points"))
          y -= 14
          report.aLevelResults.take(10).forEach { r ->
            val line = String.format(
              Locale.US,
              "%-30s %-10s %-10s %-8s %s",
              r.subjectName.take(28),
              if (r.isPrincipal) "Principal" else "Subsidiary",
              "${r.marksObtained.roundToInt()}%",
              r.grade.gradeLabel,
              "${r.grade.points} pts"
            )
            textLine("F1", 8, 32, y, line)
            y -= 14
          }
          y -= 8
          val uace = report.aLevelOverallResult
          textLine("F2", 10, 32, y, "TOTAL UACE SCORE: ${uace?.totalPoints ?: 0} / 20 POINTS (${uace?.standingSummary ?: "-"})")
        }
      }

      y -= 26
      textLine("F2", 8, 32, y, "CLASS TEACHER REMARKS: ${report.classTeacherRemark.take(86)}")
      y -= 14
      if (report.lowerSecondaryAggregate != null) {
        textLine("F2", 8, 32, y, "DOS CERTIFICATION: ${report.lowerSecondaryAggregate.dosComment.take(86)}")
        y -= 14
      }
      textLine("F2", 8, 32, y, "HEADTEACHER REMARKS: ${report.headteacherRemark.take(86)}")

      s.append("0.28 0.33 0.41 rg ")
      textLine("F1", 8, 32, 32, "Next Term Begins: 18th May 2026 • Page $pageNum of $totalPages")
      return s.toString()
    }

    // Build standard cross-reference PDF structure
    // Obj 1: Catalog, Obj 2: Pages, Obj 3: Font Helvetica (F1), Obj 4: Font Helvetica-Bold (F2)
    // Per page i (0..totalPages-1): Page obj = 5 + i*2, Content stream obj = 6 + i*2
    val objects = mutableListOf<String>()
    val pageIds = (0 until totalPages).map { 5 + it * 2 }
    objects.add("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n")
    objects.add("2 0 obj\n<< /Type /Pages /Kids [${pageIds.joinToString(" ") { "$it 0 R" }}] /Count $totalPages >>\nendobj\n")
    objects.add("3 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n")
    objects.add("4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>\nendobj\n")

    effectivePages.forEachIndexed { idx, entry ->
      val pageObjId = 5 + idx * 2
      val contentObjId = 6 + idx * 2
      val streamBody = buildPageStream(entry, idx + 1)
      val streamBytesLen = streamBody.toByteArray(Charsets.US_ASCII).size
      objects.add(
        "$pageObjId 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 $A4_WIDTH $A4_HEIGHT] " +
          "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents $contentObjId 0 R >>\nendobj\n"
      )
      objects.add(
        "$contentObjId 0 obj\n<< /Length $streamBytesLen >>\nstream\n$streamBody\nendstream\nendobj\n"
      )
    }

    val pdf = StringBuilder("%PDF-1.4\n")
    val offsets = mutableListOf(0)
    objects.forEach { objStr ->
      offsets.add(pdf.toString().toByteArray(Charsets.US_ASCII).size)
      pdf.append(objStr)
    }
    val xrefStart = pdf.toString().toByteArray(Charsets.US_ASCII).size
    pdf.append("xref\n0 ${objects.size + 1}\n")
    pdf.append("0000000000 65535 f \n")
    offsets.drop(1).forEach { off ->
      pdf.append(String.format(Locale.US, "%010d 00000 n \n", off))
    }
    pdf.append("trailer\n<< /Size ${objects.size + 1} /Root 1 0 R >>\nstartxref\n$xrefStart\n%%EOF\n")

    outFile.writeText(pdf.toString(), Charsets.US_ASCII)
    return outFile
  }
}
