package com.example.data.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ClassListRoster(
  val schoolLevel: SchoolLevel,
  val classLevel: String,
  val stream: String,
  val learners: List<Student>,
  val maleCount: Int,
  val femaleCount: Int,
  val availableStreams: List<String>
) {
  fun toFormattedText(term: AcademicTerm, year: Int): String {
    val sb = StringBuilder()
    val dateStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())
    sb.appendLine("==========================================================")
    sb.appendLine("          KAMPALA MODEL ACADEMY & HIGH SCHOOL")
    sb.appendLine("        OFFICIAL CLASS LIST & ENROLLMENT REGISTER")
    sb.appendLine("==========================================================")
    sb.appendLine("Level: ${schoolLevel.displayName}")
    sb.appendLine("Class: $classLevel | Stream: $stream | Term: ${term.displayName} $year")
    sb.appendLine("Total Enrolled: ${learners.size}  (Male: $maleCount | Female: $femaleCount)")
    sb.appendLine("Generated On: $dateStr")
    sb.appendLine("----------------------------------------------------------")
    if (schoolLevel == SchoolLevel.UPPER_SECONDARY) {
      sb.appendLine(String.format(Locale.US, "%-4s %-24s %-20s %-6s %-10s %s", "No.", "Learner Name", "LIN", "Sex", "Stream", "Comb."))
    } else {
      sb.appendLine(String.format(Locale.US, "%-4s %-24s %-20s %-6s %-10s %s", "No.", "Learner Name", "LIN", "Sex", "Stream", "Guardian Phone"))
    }
    sb.appendLine("----------------------------------------------------------")
    learners.forEachIndexed { idx, s ->
      val sex = if (s.gender.equals("Female", ignoreCase = true)) "F" else "M"
      val tail = if (schoolLevel == SchoolLevel.UPPER_SECONDARY) s.combinationCode.ifBlank { "-" } else s.guardianContact
      sb.appendLine(
        String.format(
          Locale.US,
          "%-4s %-24s %-20s %-6s %-10s %s",
          "%02d".format(idx + 1),
          s.fullName.take(23),
          s.lin.take(19),
          sex,
          s.stream.take(9),
          tail
        )
      )
    }
    sb.appendLine("==========================================================")
    return sb.toString()
  }

  fun toCsv(): String {
    val sb = StringBuilder()
    sb.appendLine("Roll No,Full Name,LIN,Gender,Class,Stream,School Level,Combination,Guardian Name,Guardian Contact")
    learners.forEachIndexed { idx, s ->
      sb.appendLine(
        listOf(
          "${idx + 1}",
          "\"${s.fullName}\"",
          s.lin,
          s.gender,
          s.classLevel,
          s.stream,
          s.schoolLevel,
          "\"${s.combinationCode}\"",
          "\"${s.guardianName}\"",
          "\"${s.guardianContact}\""
        ).joinToString(",")
      )
    }
    return sb.toString()
  }
}

data class SubjectMarkCell(
  val subjectId: Long,
  val subjectCode: String,
  val subjectName: String,
  val aoiAverageOutOf3: Float?,
  val aoiContribution20: Float?,
  val botScore: Float?,
  val motScore: Float?,
  val eotScore: Float?,
  val examContribution80: Float?,
  val finalScorePercent: Float?,
  val gradeLabel: String,
  val aggregateOrPoints: Int?
)

data class MarkSheetEntryRow(
  val position: Int,
  val student: Student,
  val subjectCells: Map<Long, SubjectMarkCell>,
  val overallMeanPercent: Float,
  val overallGradeOrStanding: String,
  val totalAggregateOrPoints: Int?,
  val hasAnyMarks: Boolean
)

data class GeneratedMarkSheet(
  val schoolLevel: SchoolLevel,
  val classLevel: String,
  val stream: String,
  val term: AcademicTerm,
  val year: Int,
  val selectedSubject: Subject?, // null = All subjects matrix broadsheet
  val columnsSubjects: List<Subject>,
  val rows: List<MarkSheetEntryRow>,
  val classMeanScore: Float,
  val highestScore: Float,
  val lowestScore: Float,
  val passRatePercent: Float,
  val assessedCount: Int,
  val isPublishedLocked: Boolean
) {
  fun toPrintableMarkSheetText(): String {
    val sb = StringBuilder()
    val dateStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())
    val modeTitle = if (selectedSubject != null) {
      "SUBJECT MARK SHEET: ${selectedSubject.name.uppercase()} (${selectedSubject.code})"
    } else {
      "CLASS COMPOSITE MARK SHEET (ALL SUBJECTS BROADSHEET)"
    }

    sb.appendLine("======================================================================")
    sb.appendLine("                 KAMPALA MODEL ACADEMY & HIGH SCHOOL")
    sb.appendLine("        MINISTRY OF EDUCATION AND SPORTS • UNEB CENTRE U3284")
    sb.appendLine("  $modeTitle")
    sb.appendLine("======================================================================")
    sb.appendLine("Curriculum Level : ${schoolLevel.displayName}")
    sb.appendLine("Class & Stream   : $classLevel (${stream})")
    sb.appendLine("Academic Term    : ${term.displayName} $year")
    sb.appendLine("Score Lock Status: ${if (isPublishedLocked) "PUBLISHED & LOCKED BY ADMIN" else "OPEN FOR TEACHER ASSESSMENT"}")
    sb.appendLine("Generated On     : $dateStr")
    sb.appendLine("----------------------------------------------------------------------")
    sb.appendLine(
      "SUMMARY STATS: Candidates=${rows.size} | Assessed=$assessedCount | " +
        "Mean=${UgandaCurriculumHelper.formatScore(classMeanScore)}% | " +
        "High=${UgandaCurriculumHelper.formatScore(highestScore)}% | " +
        "Low=${UgandaCurriculumHelper.formatScore(lowestScore)}% | " +
        "Pass Rate=${UgandaCurriculumHelper.formatScore(passRatePercent)}%"
    )
    sb.appendLine("----------------------------------------------------------------------")

    if (selectedSubject != null) {
      when (schoolLevel) {
        SchoolLevel.SECONDARY -> {
          sb.appendLine(String.format(Locale.US, "%-4s %-22s %-8s %-8s %-8s %-8s %-8s %s", "Pos", "Learner Name", "AoI(/3)", "AoI(20)", "Exam%", "Ex(80)", "Total%", "Level"))
          sb.appendLine("----------------------------------------------------------------------")
          rows.forEach { row ->
            val cell = row.subjectCells[selectedSubject.id]
            sb.appendLine(
              String.format(
                Locale.US,
                "%-4s %-22s %-8s %-8s %-8s %-8s %-8s %s",
                if (row.hasAnyMarks) "#${row.position}" else "-",
                row.student.fullName.take(21),
                cell?.aoiAverageOutOf3?.let { UgandaCurriculumHelper.formatScore(it) } ?: "-",
                cell?.aoiContribution20?.let { UgandaCurriculumHelper.formatScore(it) } ?: "-",
                cell?.eotScore?.let { UgandaCurriculumHelper.formatScore(it) } ?: "-",
                cell?.examContribution80?.let { UgandaCurriculumHelper.formatScore(it) } ?: "-",
                cell?.finalScorePercent?.let { UgandaCurriculumHelper.formatScore(it) } ?: "-",
                cell?.gradeLabel ?: "-"
              )
            )
          }
        }
        SchoolLevel.PRIMARY -> {
          sb.appendLine(String.format(Locale.US, "%-4s %-24s %-8s %-8s %-8s %-8s %s", "Pos", "Learner Name", "BOT%", "MOT%", "EOT%", "Final%", "Grade"))
          sb.appendLine("----------------------------------------------------------------------")
          rows.forEach { row ->
            val cell = row.subjectCells[selectedSubject.id]
            sb.appendLine(
              String.format(
                Locale.US,
                "%-4s %-24s %-8s %-8s %-8s %-8s %s",
                if (row.hasAnyMarks) "#${row.position}" else "-",
                row.student.fullName.take(23),
                cell?.botScore?.let { UgandaCurriculumHelper.formatScore(it, 0) } ?: "-",
                cell?.motScore?.let { UgandaCurriculumHelper.formatScore(it, 0) } ?: "-",
                cell?.eotScore?.let { UgandaCurriculumHelper.formatScore(it, 0) } ?: "-",
                cell?.finalScorePercent?.let { UgandaCurriculumHelper.formatScore(it) } ?: "-",
                cell?.gradeLabel ?: "-"
              )
            )
          }
        }
        SchoolLevel.UPPER_SECONDARY -> {
          sb.appendLine(String.format(Locale.US, "%-4s %-24s %-12s %-10s %-8s %s", "Pos", "Learner Name", "Combination", "Mark%", "Grade", "Pts"))
          sb.appendLine("----------------------------------------------------------------------")
          rows.forEach { row ->
            val cell = row.subjectCells[selectedSubject.id]
            sb.appendLine(
              String.format(
                Locale.US,
                "%-4s %-24s %-12s %-10s %-8s %s",
                if (row.hasAnyMarks) "#${row.position}" else "-",
                row.student.fullName.take(23),
                row.student.combinationCode.ifBlank { "-" }.take(11),
                cell?.finalScorePercent?.let { UgandaCurriculumHelper.formatScore(it) } ?: "-",
                cell?.gradeLabel ?: "-",
                cell?.aggregateOrPoints?.toString() ?: "-"
              )
            )
          }
        }
      }
    } else {
      val shortSubs = columnsSubjects.take(6)
      val headerBuilder = StringBuilder(String.format(Locale.US, "%-4s %-20s ", "Pos", "Learner Name"))
      shortSubs.forEach { s ->
        headerBuilder.append(String.format(Locale.US, "%-7s ", s.code.take(6)))
      }
      headerBuilder.append(String.format(Locale.US, "%-7s %s", "Mean%", "Standing"))
      sb.appendLine(headerBuilder.toString())
      sb.appendLine("----------------------------------------------------------------------")

      rows.forEach { row ->
        val lineBuilder = StringBuilder(
          String.format(
            Locale.US,
            "%-4s %-20s ",
            if (row.hasAnyMarks) "#${row.position}" else "-",
            row.student.fullName.take(19)
          )
        )
        shortSubs.forEach { s ->
          val cell = row.subjectCells[s.id]
          val cellText = if (cell?.finalScorePercent != null) {
            "${UgandaCurriculumHelper.formatScore(cell.finalScorePercent, 0)}"
          } else "-"
          lineBuilder.append(String.format(Locale.US, "%-7s ", cellText))
        }
        lineBuilder.append(
          String.format(
            Locale.US,
            "%-7s %s",
            if (row.hasAnyMarks) "${UgandaCurriculumHelper.formatScore(row.overallMeanPercent)}%" else "-",
            row.overallGradeOrStanding
          )
        )
        sb.appendLine(lineBuilder.toString())
      }
    }

    sb.appendLine("----------------------------------------------------------------------")
    sb.appendLine("Class Teacher Signature: ____________________   Date: ____________")
    sb.appendLine("Director of Studies    : ____________________   Date: ____________")
    sb.appendLine("Headteacher Approval   : ____________________   Stamp: [OFFICIAL]")
    sb.appendLine("======================================================================")
    return sb.toString()
  }

  fun toCsv(): String {
    val sb = StringBuilder()
    if (selectedSubject != null) {
      when (schoolLevel) {
        SchoolLevel.SECONDARY -> {
          sb.appendLine("Position,Learner Name,LIN,Class,Stream,Subject,AoI Avg (/3),AoI (20%),Exam (/100),Exam (80%),Composite %,Competency Level")
          rows.forEach { row ->
            val cell = row.subjectCells[selectedSubject.id]
            sb.appendLine(
              listOf(
                if (row.hasAnyMarks) row.position.toString() else "-",
                "\"${row.student.fullName}\"",
                row.student.lin,
                row.student.classLevel,
                row.student.stream,
                "\"${selectedSubject.name}\"",
                cell?.aoiAverageOutOf3?.let { UgandaCurriculumHelper.formatScore(it) } ?: "",
                cell?.aoiContribution20?.let { UgandaCurriculumHelper.formatScore(it) } ?: "",
                cell?.eotScore?.let { UgandaCurriculumHelper.formatScore(it) } ?: "",
                cell?.examContribution80?.let { UgandaCurriculumHelper.formatScore(it) } ?: "",
                cell?.finalScorePercent?.let { UgandaCurriculumHelper.formatScore(it) } ?: "",
                cell?.gradeLabel ?: ""
              ).joinToString(",")
            )
          }
        }
        SchoolLevel.PRIMARY -> {
          sb.appendLine("Position,Learner Name,LIN,Class,Stream,Subject,BOT %,MOT %,EOT %,Final %,UNEB Grade,Aggregate")
          rows.forEach { row ->
            val cell = row.subjectCells[selectedSubject.id]
            sb.appendLine(
              listOf(
                if (row.hasAnyMarks) row.position.toString() else "-",
                "\"${row.student.fullName}\"",
                row.student.lin,
                row.student.classLevel,
                row.student.stream,
                "\"${selectedSubject.name}\"",
                cell?.botScore?.let { UgandaCurriculumHelper.formatScore(it) } ?: "",
                cell?.motScore?.let { UgandaCurriculumHelper.formatScore(it) } ?: "",
                cell?.eotScore?.let { UgandaCurriculumHelper.formatScore(it) } ?: "",
                cell?.finalScorePercent?.let { UgandaCurriculumHelper.formatScore(it) } ?: "",
                cell?.gradeLabel ?: "",
                cell?.aggregateOrPoints?.toString() ?: ""
              ).joinToString(",")
            )
          }
        }
        SchoolLevel.UPPER_SECONDARY -> {
          sb.appendLine("Position,Learner Name,LIN,Class,Combination,Subject,Mark %,Grade,UACE Points")
          rows.forEach { row ->
            val cell = row.subjectCells[selectedSubject.id]
            sb.appendLine(
              listOf(
                if (row.hasAnyMarks) row.position.toString() else "-",
                "\"${row.student.fullName}\"",
                row.student.lin,
                row.student.classLevel,
                "\"${row.student.combinationCode}\"",
                "\"${selectedSubject.name}\"",
                cell?.finalScorePercent?.let { UgandaCurriculumHelper.formatScore(it) } ?: "",
                cell?.gradeLabel ?: "",
                cell?.aggregateOrPoints?.toString() ?: ""
              ).joinToString(",")
            )
          }
        }
      }
    } else {
      val header = mutableListOf("Position", "Learner Name", "LIN", "Class", "Stream")
      columnsSubjects.forEach { header.add("\"${it.code} (%)\"") }
      header.add("Mean %")
      header.add("Overall Standing")
      sb.appendLine(header.joinToString(","))

      rows.forEach { row ->
        val cols = mutableListOf(
          if (row.hasAnyMarks) row.position.toString() else "-",
          "\"${row.student.fullName}\"",
          row.student.lin,
          row.student.classLevel,
          row.student.stream
        )
        columnsSubjects.forEach { sub ->
          val c = row.subjectCells[sub.id]
          cols.add(c?.finalScorePercent?.let { UgandaCurriculumHelper.formatScore(it) } ?: "")
        }
        cols.add(if (row.hasAnyMarks) UgandaCurriculumHelper.formatScore(row.overallMeanPercent) else "")
        cols.add("\"${row.overallGradeOrStanding}\"")
        sb.appendLine(cols.joinToString(","))
      }
    }
    return sb.toString()
  }
}

object ClassMarkSheetGenerator {

  fun buildClassList(
    schoolLevel: SchoolLevel,
    classLevel: String,
    streamFilter: String,
    allStudents: List<Student>,
    searchQuery: String = ""
  ): ClassListRoster {
    val inClass = allStudents
      .filter { it.schoolLevel == schoolLevel.name && it.classLevel == classLevel }
      .sortedBy { it.fullName }

    val availableStreams = listOf("All") + inClass.map { it.stream }.filter { it.isNotBlank() }.distinct().sorted()

    val filtered = inClass.filter { s ->
      val matchesStream = streamFilter == "All" || s.stream.equals(streamFilter, ignoreCase = true)
      val matchesQuery = searchQuery.isBlank() ||
        s.fullName.contains(searchQuery, ignoreCase = true) ||
        s.lin.contains(searchQuery, ignoreCase = true)
      matchesStream && matchesQuery
    }

    return ClassListRoster(
      schoolLevel = schoolLevel,
      classLevel = classLevel,
      stream = streamFilter,
      learners = filtered,
      maleCount = filtered.count { !it.gender.equals("Female", ignoreCase = true) },
      femaleCount = filtered.count { it.gender.equals("Female", ignoreCase = true) },
      availableStreams = availableStreams
    )
  }

  fun generateMarkSheet(
    schoolLevel: SchoolLevel,
    classLevel: String,
    streamFilter: String,
    term: AcademicTerm,
    year: Int,
    selectedSubject: Subject?, // null = full class matrix
    allStudents: List<Student>,
    allSubjects: List<Subject>,
    aoiRecords: List<AoIRecord>,
    examRecords: List<ExamRecord>,
    isPublishedLocked: Boolean,
    curriculumConfig: CurriculumGradingConfig = CurriculumGradingConfig()
  ): GeneratedMarkSheet {
    val classLearners = allStudents
      .filter {
        it.schoolLevel == schoolLevel.name &&
          it.classLevel == classLevel &&
          (streamFilter == "All" || it.stream.equals(streamFilter, ignoreCase = true))
      }
      .sortedBy { it.fullName }

    val levelSubjects = allSubjects.filter { it.schoolLevel == schoolLevel.name }
    val activeColumns = if (selectedSubject != null) listOf(selectedSubject) else levelSubjects

    val unsortedRows = classLearners.map { student ->
      val cellMap = mutableMapOf<Long, SubjectMarkCell>()

      levelSubjects.forEach { subject ->
        val studentAois = aoiRecords.filter {
          it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year
        }
        val studentExams = examRecords.filter {
          it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year
        }

        val bot = studentExams.firstOrNull { it.examType == "BOT" }?.marksObtained
        val mot = studentExams.firstOrNull { it.examType == "MOT" }?.marksObtained
        val eot = studentExams.firstOrNull { it.examType == "EOT" }?.marksObtained
          ?: studentExams.firstOrNull()?.marksObtained

        when (schoolLevel) {
          SchoolLevel.SECONDARY -> {
            if (studentAois.isNotEmpty() || eot != null) {
              val res = UgandaCurriculumHelper.calculateSecondarySubjectResult(
                subjectCode = subject.code,
                subjectName = subject.name,
                aoiScores = studentAois.map { it.scoreOutOf3 },
                examScore = eot,
                config = curriculumConfig
              )
              cellMap[subject.id] = SubjectMarkCell(
                subjectId = subject.id,
                subjectCode = subject.code,
                subjectName = subject.name,
                aoiAverageOutOf3 = if (studentAois.isNotEmpty()) res.aoiAverageOutOf3 else null,
                aoiContribution20 = res.aoiContributionPercent,
                botScore = null,
                motScore = null,
                eotScore = eot,
                examContribution80 = res.examContributionPercent,
                finalScorePercent = res.compositePercentage,
                gradeLabel = res.competencyLevel.levelNumber,
                aggregateOrPoints = null
              )
            }
          }
          SchoolLevel.PRIMARY -> {
            val primaryScore = curriculumConfig.computePrimaryWeightedScore(bot, mot, eot)
            if (primaryScore != null) {
              val grade = curriculumConfig.primaryGradeForScore(primaryScore)
              cellMap[subject.id] = SubjectMarkCell(
                subjectId = subject.id,
                subjectCode = subject.code,
                subjectName = subject.name,
                aoiAverageOutOf3 = null,
                aoiContribution20 = null,
                botScore = bot,
                motScore = mot,
                eotScore = eot ?: primaryScore,
                examContribution80 = null,
                finalScorePercent = primaryScore,
                gradeLabel = grade.gradeLabel,
                aggregateOrPoints = grade.aggregatePoint
              )
            }
          }
          SchoolLevel.UPPER_SECONDARY -> {
            if (eot != null) {
              val grade = if (subject.isPrincipal) {
                UgandaCurriculumHelper.getALevelPrincipalGrade(eot)
              } else {
                UgandaCurriculumHelper.getALevelSubsidiaryGrade(eot, subject.code == "GP-A")
              }
              cellMap[subject.id] = SubjectMarkCell(
                subjectId = subject.id,
                subjectCode = subject.code,
                subjectName = subject.name,
                aoiAverageOutOf3 = null,
                aoiContribution20 = null,
                botScore = null,
                motScore = null,
                eotScore = eot,
                examContribution80 = null,
                finalScorePercent = eot,
                gradeLabel = grade.gradeLabel,
                aggregateOrPoints = grade.points
              )
            }
          }
        }
      }

      // Compute overall row metric depending on Single Subject vs Full Class mode
      val relevantCells = if (selectedSubject != null) {
        listOfNotNull(cellMap[selectedSubject.id])
      } else {
        cellMap.values.toList()
      }

      val hasMarks = relevantCells.any { it.finalScorePercent != null }
      val meanPercent = if (relevantCells.isNotEmpty()) {
        relevantCells.mapNotNull { it.finalScorePercent }.average().toFloat()
      } else 0f

      val (overallStanding, totalAggOrPts) = when {
        !hasMarks -> "No Marks" to null
        selectedSubject != null -> {
          val cell = relevantCells.first()
          cell.gradeLabel to cell.aggregateOrPoints
        }
        schoolLevel == SchoolLevel.PRIMARY -> {
          val aggs = cellMap.values.mapNotNull { it.aggregateOrPoints }
          val div = UgandaCurriculumHelper.calculatePrimaryDivision(aggs)
          "${div.division} (Agg ${div.totalAggregate})" to div.totalAggregate
        }
        schoolLevel == SchoolLevel.UPPER_SECONDARY -> {
          val totalPts = cellMap.values.sumOf { it.aggregateOrPoints ?: 0 }.coerceIn(0, 20)
          "$totalPts / 20 Pts" to totalPts
        }
        else -> {
          val level3Comp = curriculumConfig.competencyLevelForOutOf3((meanPercent / 100f) * 3f)
          "${level3Comp.levelNumber} (${level3Comp.descriptor.substringBefore(" ")})" to null
        }
      }

      MarkSheetEntryRow(
        position = 0,
        student = student,
        subjectCells = cellMap,
        overallMeanPercent = meanPercent,
        overallGradeOrStanding = overallStanding,
        totalAggregateOrPoints = totalAggOrPts,
        hasAnyMarks = hasMarks
      )
    }

    val sortedRows = unsortedRows.sortedWith(
      compareByDescending<MarkSheetEntryRow> { it.hasAnyMarks }
        .thenByDescending { it.overallMeanPercent }
        .thenBy { it.student.fullName }
    ).mapIndexed { idx, row ->
      row.copy(position = idx + 1)
    }

    val scoredValues = sortedRows.filter { it.hasAnyMarks }.map { it.overallMeanPercent }
    val mean = if (scoredValues.isNotEmpty()) scoredValues.average().toFloat() else 0f
    val high = scoredValues.maxOrNull() ?: 0f
    val low = scoredValues.minOrNull() ?: 0f
    val passBenchmark = when (schoolLevel) {
      SchoolLevel.PRIMARY -> curriculumConfig.primaryPassThresholdPercent
      SchoolLevel.SECONDARY -> curriculumConfig.secondaryPassThresholdPercent
      SchoolLevel.UPPER_SECONDARY -> 50f
    }
    val passRate = if (scoredValues.isNotEmpty()) {
      (scoredValues.count { it >= passBenchmark }.toFloat() / scoredValues.size.toFloat()) * 100f
    } else 0f

    return GeneratedMarkSheet(
      schoolLevel = schoolLevel,
      classLevel = classLevel,
      stream = streamFilter,
      term = term,
      year = year,
      selectedSubject = selectedSubject,
      columnsSubjects = activeColumns,
      rows = sortedRows,
      classMeanScore = mean,
      highestScore = high,
      lowestScore = low,
      passRatePercent = passRate,
      assessedCount = scoredValues.size,
      isPublishedLocked = isPublishedLocked
    )
  }
}
