package com.example.data.model

import com.example.data.local.entity.SubjectEntity
import java.util.Locale

/**
 * Validated row ready to be imported into the school's local Room database.
 */
data class ValidatedSubjectRow(
    val rowNumber: Int,
    val schoolId: String,
    val subjectCode: String,
    val subjectName: String,
    val educationLevel: String,
    val department: String,
    val isCompulsory: Boolean,
    val periodsPerWeek: Int,
    val passMark: Double,
    val papers: List<SubjectPaperConfig>,
    val aoiWeightPercent: Double,
    val examWeightPercent: Double,
    val projectWeightPercent: Double,
    val rawCsvLine: String
) {
    fun toSubjectEntity(): SubjectEntity {
        return SubjectEntity(
            schoolId = schoolId,
            code = subjectCode,
            name = subjectName,
            educationLevel = educationLevel,
            department = department,
            isCompulsory = isCompulsory,
            isPrincipal = educationLevel == "UPPER_SECONDARY" && !isCompulsory && !subjectCode.startsWith("GP") && !subjectCode.startsWith("SUB"),
            isSubsidiary = educationLevel == "UPPER_SECONDARY" && (subjectCode.startsWith("GP") || subjectCode.startsWith("SUB")),
            periodsPerWeek = periodsPerWeek,
            passMark = passMark,
            papersDescription = if (papers.isNotEmpty()) papers.joinToString(", ") { "${it.name} (${it.weightPercent.toInt()}%)" } else "Paper 1 (100%)",
            paperCount = papers.size.coerceAtLeast(1),
            paperConfigurationsJson = SubjectPaperConfig.serializeListToString(papers),
            formativeAoIWeight = aoiWeightPercent,
            summativeExamWeight = examWeightPercent,
            projectWeight = projectWeightPercent,
            ncdcSyllabusCode = "NCDC-2026"
        )
    }
}

/**
 * Invalid row with detailed reasons for rejection.
 */
data class InvalidSubjectRow(
    val rowNumber: Int,
    val subjectCode: String,
    val subjectName: String,
    val errors: List<String>,
    val rawCsvLine: String
)

/**
 * Comprehensive result of parsing and validating an uploaded subject template file.
 */
data class BulkImportResult(
    val totalRowsParsed: Int,
    val validRows: List<ValidatedSubjectRow>,
    val invalidRows: List<InvalidSubjectRow>,
    val duplicateCodesInFile: List<String>,
    val existingDuplicatesInSchool: List<String>
) {
    val isValid: Boolean get() = invalidRows.isEmpty() && validRows.isNotEmpty()
    val hasErrors: Boolean get() = invalidRows.isNotEmpty()
    val validCount: Int get() = validRows.size
    val invalidCount: Int get() = invalidRows.size
    val duplicateCount: Int get() = duplicateCodesInFile.size + existingDuplicatesInSchool.size
}

/**
 * Engine for template generation, parsing, multi-school isolation validation,
 * and downloadable error report generation.
 */
object BulkSubjectImportEngine {

    val CSV_HEADERS = listOf(
        "School ID",
        "Subject Code",
        "Subject Name",
        "Education Level",
        "Department",
        "Is Core (YES/NO)",
        "Periods Per Week",
        "Pass Mark",
        "Papers Config (e.g. P1:Theory:100:60|P2:Practical:100:40)",
        "AoI Weight %",
        "Exam Weight %",
        "Project Weight %"
    )

    /**
     * Generates a downloadable standard Excel / CSV template with column headers and sample data.
     */
    fun generateTemplateCsv(targetSchoolId: String = "SCH-001"): String {
        val sb = StringBuilder()
        sb.appendLine(CSV_HEADERS.joinToString(","))
        sb.appendLine("$targetSchoolId,MTC-S,Mathematics,LOWER_SECONDARY,Mathematics,YES,5,50.0,P1:Core Theory:100:60|P2:Applied Problem Solving:100:40,20.0,80.0,0.0")
        sb.appendLine("$targetSchoolId,PHY-S,Physics,LOWER_SECONDARY,Sciences,YES,4,50.0,P1:Theory & Concepts:100:60|P2:Laboratory Practical:100:40,20.0,80.0,0.0")
        sb.appendLine("$targetSchoolId,CHE-S,Chemistry,LOWER_SECONDARY,Sciences,YES,4,50.0,P1:Theory:100:60|P2:Practical & Qualitative Analysis:100:40,20.0,80.0,0.0")
        sb.appendLine("$targetSchoolId,ENG-S,English Language,LOWER_SECONDARY,Languages,YES,4,50.0,P1:Grammar & Writing:100:50|P2:Comprehension & Literature:100:50,20.0,80.0,0.0")
        sb.appendLine("$targetSchoolId,GEO-S,Geography,LOWER_SECONDARY,Humanities,YES,3,50.0,P1:Physical & Mapwork:100:50|P2:Regional Geography:100:50,20.0,80.0,0.0")
        sb.appendLine("$targetSchoolId,ICT-S,Information & Comm. Technology,LOWER_SECONDARY,Vocational,NO,4,50.0,P1:Theory:100:40|P2:Computer Practical:100:60,20.0,80.0,0.0")
        sb.appendLine("$targetSchoolId,AGR-S,Agriculture,LOWER_SECONDARY,Vocational,NO,4,50.0,P1:Theory:100:60|P2:Farm Practical & Project:100:40,20.0,80.0,0.0")
        sb.appendLine("$targetSchoolId,MTC-P,Primary Mathematics,PRIMARY,Mathematics,YES,6,50.0,P1:Section A & B Examination:100:100,0.0,100.0,0.0")
        sb.appendLine("$targetSchoolId,SCI-P,Integrated Science,PRIMARY,Sciences,YES,5,50.0,P1:Section A & B Examination:100:100,0.0,100.0,0.0")
        sb.appendLine("$targetSchoolId,GP-A,General Paper,UPPER_SECONDARY,General,YES,2,50.0,P1:General Paper:100:100,0.0,100.0,0.0")
        sb.appendLine("$targetSchoolId,SUB-MTC-A,Subsidiary Mathematics,UPPER_SECONDARY,Mathematics,NO,3,50.0,P1:Pure & Statistics:100:100,0.0,100.0,0.0")
        sb.appendLine("$targetSchoolId,SUB-ICT-A,Subsidiary ICT,UPPER_SECONDARY,Vocational,NO,3,50.0,P1:Theory:100:50|P2:Practical:100:50,0.0,100.0,0.0")
        return sb.toString()
    }

    /**
     * Preset template with intentional errors and duplicate subjects for demonstration and testing.
     */
    fun generateTestSampleWithErrors(targetSchoolId: String = "SCH-001"): String {
        val sb = StringBuilder()
        sb.appendLine(CSV_HEADERS.joinToString(","))
        // Valid
        sb.appendLine("$targetSchoolId,LIT-S,Literature in English,LOWER_SECONDARY,Languages,NO,3,50.0,P1:Prose & Poetry:100:50|P2:Drama:100:50,20.0,80.0,0.0")
        // Invalid Education Level
        sb.appendLine("$targetSchoolId,ART-S,Fine Art,TERTIARY_COLLEGE,Vocational,NO,3,50.0,P1:Studio:100:100,20.0,80.0,0.0")
        // Paper weights don't sum to 100% (60 + 20 = 80%)
        sb.appendLine("$targetSchoolId,MUS-S,Music & Performing Arts,LOWER_SECONDARY,Vocational,NO,3,50.0,P1:Theory:100:60|P2:Aural:100:20,20.0,80.0,0.0")
        // Duplicate code in file (LIT-S repeated)
        sb.appendLine("$targetSchoolId,LIT-S,Literature Advanced,LOWER_SECONDARY,Languages,NO,3,50.0,P1:Theory:100:100,20.0,80.0,0.0")
        // Invalid Pass Mark (> 100)
        sb.appendLine("$targetSchoolId,FRE-S,French Language,LOWER_SECONDARY,Languages,NO,3,150.0,P1:Oral:100:50|P2:Written:100:50,20.0,80.0,0.0")
        // Valid Upper Secondary
        sb.appendLine("$targetSchoolId,ECO-A,Economics,UPPER_SECONDARY,Humanities,NO,4,50.0,P1:Micro & Macro:100:50|P2:Applied Economics:100:50,0.0,100.0,0.0")
        return sb.toString()
    }

    /**
     * Parses and validates raw CSV spreadsheet content against school database rules.
     */
    fun validateImportData(
        rawCsvContent: String,
        targetSchoolId: String,
        existingSchoolSubjects: List<SubjectEntity>
    ): BulkImportResult {
        val lines = rawCsvContent.lines().map { it.trim() }.filter { it.isNotBlank() }
        if (lines.isEmpty()) {
            return BulkImportResult(0, emptyList(), emptyList(), emptyList(), emptyList())
        }

        // Determine if first row is header
        val hasHeader = lines.first().contains("Subject Code", ignoreCase = true) ||
                lines.first().contains("Subject Name", ignoreCase = true) ||
                lines.first().contains("School ID", ignoreCase = true)

        val dataLines = if (hasHeader) lines.drop(1) else lines

        val validRows = mutableListOf<ValidatedSubjectRow>()
        val invalidRows = mutableListOf<InvalidSubjectRow>()
        val seenCodesInFile = mutableMapOf<String, Int>() // "CODE:LEVEL" -> firstRow
        val duplicateCodesInFile = mutableListOf<String>()
        val existingDuplicatesInSchool = mutableListOf<String>()

        val existingLookup = existingSchoolSubjects.associateBy { "${it.code.uppercase()}:${it.educationLevel.uppercase()}" }

        dataLines.forEachIndexed { index, line ->
            val rowNumber = if (hasHeader) index + 2 else index + 1
            val cols = parseCsvLine(line)

            if (cols.size < 4) {
                invalidRows.add(
                    InvalidSubjectRow(
                        rowNumber = rowNumber,
                        subjectCode = cols.getOrNull(1) ?: "UNKNOWN",
                        subjectName = cols.getOrNull(2) ?: "UNKNOWN",
                        errors = listOf("Row has too few columns (${cols.size}); expected at least 4 (School ID, Code, Name, Level)."),
                        rawCsvLine = line
                    )
                )
                return@forEachIndexed
            }

            val schoolId = cols.getOrNull(0)?.trim() ?: targetSchoolId
            val subjectCode = cols.getOrNull(1)?.trim()?.uppercase() ?: ""
            val subjectName = cols.getOrNull(2)?.trim() ?: ""
            val rawLevel = cols.getOrNull(3)?.trim()?.uppercase() ?: ""
            val department = cols.getOrNull(4)?.trim() ?: "General"
            val isCoreStr = cols.getOrNull(5)?.trim() ?: "YES"
            val periodsStr = cols.getOrNull(6)?.trim() ?: "4"
            val passMarkStr = cols.getOrNull(7)?.trim() ?: "50.0"
            val rawPapers = cols.getOrNull(8)?.trim() ?: ""
            val aoiWeightStr = cols.getOrNull(9)?.trim() ?: "20.0"
            val examWeightStr = cols.getOrNull(10)?.trim() ?: "80.0"
            val projectWeightStr = cols.getOrNull(11)?.trim() ?: "0.0"

            val errors = mutableListOf<String>()

            // 1. School ID Check
            if (schoolId.isNotBlank() && !schoolId.equals(targetSchoolId, ignoreCase = true)) {
                errors.add("School ID '$schoolId' does not match active school '$targetSchoolId'. Cross-school imports are prohibited for tenant isolation.")
            }

            // 2. Subject Code Validation
            if (subjectCode.isBlank()) {
                errors.add("Subject code is mandatory and cannot be empty.")
            } else if (subjectCode.length < 2 || subjectCode.length > 15) {
                errors.add("Subject code '$subjectCode' is invalid; must be between 2 and 15 alphanumeric characters.")
            }

            // 3. Subject Name Validation
            if (subjectName.isBlank()) {
                errors.add("Subject name is mandatory and cannot be empty.")
            } else if (subjectName.length < 2) {
                errors.add("Subject name '$subjectName' is too short.")
            }

            // 4. Education Level Validation
            val educationLevel = when (rawLevel) {
                "PRIMARY", "PRI", "P" -> "PRIMARY"
                "LOWER_SECONDARY", "SECONDARY", "SEC", "UCE", "O_LEVEL" -> "LOWER_SECONDARY"
                "UPPER_SECONDARY", "A_LEVEL", "UACE", "ADVANCED" -> "UPPER_SECONDARY"
                else -> {
                    errors.add("Invalid Education Level '$rawLevel'; must be 'PRIMARY', 'LOWER_SECONDARY', or 'UPPER_SECONDARY'.")
                    rawLevel
                }
            }

            // 5. Pass Mark Validation
            val passMark = passMarkStr.replace("%", "").toDoubleOrNull()
            if (passMark == null || passMark < 0.0 || passMark > 100.0) {
                errors.add("Pass mark '$passMarkStr' must be a valid percentage between 0.0 and 100.0.")
            }

            // 6. Periods Per Week Validation
            val periods = periodsStr.toIntOrNull()
            if (periods == null || periods < 1 || periods > 15) {
                errors.add("Periods per week '$periodsStr' must be an integer between 1 and 15.")
            }

            val isCompulsory = isCoreStr.equals("YES", ignoreCase = true) ||
                    isCoreStr.equals("TRUE", ignoreCase = true) ||
                    isCoreStr.equals("CORE", ignoreCase = true)

            // 7. Papers & Weighting Validation
            val parsedPapers = if (rawPapers.isNotBlank()) {
                SubjectPaperConfig.parseListFromString(rawPapers)
            } else {
                SubjectPaperConfig.getDefaultPapersForSubject(subjectCode, educationLevel)
            }

            if (parsedPapers.isEmpty()) {
                errors.add("At least one examination paper must be defined for this subject.")
            } else if (parsedPapers.size > 1) {
                val totalPaperWeight = parsedPapers.sumOf { it.weightPercent }
                if (Math.abs(totalPaperWeight - 100.0) > 0.5) {
                    errors.add("Configured paper weightings sum to ${String.format(Locale.US, "%.1f", totalPaperWeight)}%, but MUST sum to exactly 100.0%.")
                }
            }

            // 8. Assessment Component Weights Validation
            val aoiWeight = aoiWeightStr.replace("%", "").toDoubleOrNull() ?: 20.0
            val examWeight = examWeightStr.replace("%", "").toDoubleOrNull() ?: 80.0
            val projectWeight = projectWeightStr.replace("%", "").toDoubleOrNull() ?: 0.0
            val totalAssessmentWeight = aoiWeight + examWeight + projectWeight
            if (educationLevel == "LOWER_SECONDARY" && Math.abs(totalAssessmentWeight - 100.0) > 0.5) {
                errors.add("Overall assessment components (AoI $aoiWeight% + Exam $examWeight% + Project $projectWeight%) sum to $totalAssessmentWeight%, must equal 100%.")
            }

            // 9. Duplicate Validation
            val compositeKey = "$subjectCode:$educationLevel"
            if (seenCodesInFile.containsKey(compositeKey)) {
                val firstSeenRow = seenCodesInFile[compositeKey]
                errors.add("Duplicate subject code in import file: '$subjectCode' was already declared on row $firstSeenRow.")
                duplicateCodesInFile.add(subjectCode)
            } else {
                seenCodesInFile[compositeKey] = rowNumber
            }

            if (existingLookup.containsKey(compositeKey)) {
                errors.add("Duplicate subject in school: '$subjectCode' ($educationLevel) already exists in $targetSchoolId configuration.")
                existingDuplicatesInSchool.add(subjectCode)
            }

            // Classification
            if (errors.isEmpty()) {
                validRows.add(
                    ValidatedSubjectRow(
                        rowNumber = rowNumber,
                        schoolId = targetSchoolId,
                        subjectCode = subjectCode,
                        subjectName = subjectName,
                        educationLevel = educationLevel,
                        department = department,
                        isCompulsory = isCompulsory,
                        periodsPerWeek = periods ?: 4,
                        passMark = passMark ?: 50.0,
                        papers = parsedPapers,
                        aoiWeightPercent = aoiWeight,
                        examWeightPercent = examWeight,
                        projectWeightPercent = projectWeight,
                        rawCsvLine = line
                    )
                )
            } else {
                invalidRows.add(
                    InvalidSubjectRow(
                        rowNumber = rowNumber,
                        subjectCode = subjectCode,
                        subjectName = subjectName,
                        errors = errors,
                        rawCsvLine = line
                    )
                )
            }
        }

        return BulkImportResult(
            totalRowsParsed = dataLines.size,
            validRows = validRows,
            invalidRows = invalidRows,
            duplicateCodesInFile = duplicateCodesInFile.distinct(),
            existingDuplicatesInSchool = existingDuplicatesInSchool.distinct()
        )
    }

    /**
     * Generates a downloadable / exportable CSV error report showing all invalid rows and reasons for rejection.
     */
    fun generateErrorReportCsv(invalidRows: List<InvalidSubjectRow>, schoolId: String): String {
        val sb = StringBuilder()
        sb.appendLine("Row Number,Subject Code,Subject Name,Validation Errors,Original CSV Line")
        for (row in invalidRows) {
            val errorEscaped = row.errors.joinToString(" | ").replace("\"", "\"\"")
            val lineEscaped = row.rawCsvLine.replace("\"", "\"\"")
            sb.appendLine("${row.rowNumber},\"${row.subjectCode}\",\"${row.subjectName}\",\"$errorEscaped\",\"$lineEscaped\"")
        }
        return sb.toString()
    }

    private fun parseCsvLine(line: String): List<String> {
        val tokens = mutableListOf<String>()
        var inQuotes = false
        val sb = StringBuilder()
        for (c in line) {
            if (c == '\"') {
                inQuotes = !inQuotes
            } else if (c == ',' && !inQuotes) {
                tokens.add(sb.toString().trim())
                sb.clear()
            } else {
                sb.append(c)
            }
        }
        tokens.add(sb.toString().trim())
        return tokens
    }
}
