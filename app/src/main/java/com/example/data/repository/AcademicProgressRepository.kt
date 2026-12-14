package com.example.data.repository

import com.example.data.local.dao.AssessmentRecordDao
import com.example.data.local.dao.LearnerDao
import com.example.data.local.dao.SubjectEntityDao
import com.example.data.local.entity.AssessmentRecordEntity
import com.example.data.local.entity.AssessmentRecordWithDetails
import com.example.data.local.entity.LearnerEntity
import com.example.data.local.entity.LearnerTermAcademicSummary
import com.example.data.local.entity.LearnerWithAssessments
import com.example.data.local.entity.SubjectEntity
import com.example.data.local.entity.SubjectProgressBreakdown
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * Repository coordinating local persistence of Learners, Subjects, and Assessment Records.
 * Encapsulates the 20% AoI (formative) and 80% Examination (summative) weighting logic
 * prescribed by the Uganda National Curriculum Development Centre (NCDC).
 */
class AcademicProgressRepository(
    private val learnerDao: LearnerDao,
    private val subjectEntityDao: SubjectEntityDao,
    private val assessmentRecordDao: AssessmentRecordDao
) {

    // --- Observable Flows ---
    val allLearners: Flow<List<LearnerEntity>> = learnerDao.getAllLearners()
    val activeLearners: Flow<List<LearnerEntity>> = learnerDao.getActiveLearners()
    val allSubjects: Flow<List<SubjectEntity>> = subjectEntityDao.getAllSubjects()
    val allAssessmentRecords: Flow<List<AssessmentRecordEntity>> = assessmentRecordDao.getAllAssessmentRecords()
    val totalLearnersCount: Flow<Int> = learnerDao.getTotalLearnerCount()
    val activeLearnersCount: Flow<Int> = learnerDao.getActiveLearnerCount()

    fun getLearnersByEducationLevel(level: String): Flow<List<LearnerEntity>> =
        learnerDao.getLearnersByEducationLevel(level)

    fun getLearnersByClass(classLevel: String): Flow<List<LearnerEntity>> =
        learnerDao.getLearnersByClass(classLevel)

    fun getLearnerById(id: Long): Flow<LearnerEntity?> =
        learnerDao.getLearnerById(id)

    fun searchLearners(query: String): Flow<List<LearnerEntity>> =
        learnerDao.searchLearners(query)

    fun getSubjectsByEducationLevel(educationLevel: String): Flow<List<SubjectEntity>> =
        subjectEntityDao.getSubjectsByEducationLevel(educationLevel)

    fun getAssessmentsForLearner(learnerId: Long): Flow<List<AssessmentRecordEntity>> =
        assessmentRecordDao.getAssessmentsForLearner(learnerId)

    fun getAssessmentsForLearnerAndTerm(learnerId: Long, year: Int, term: String): Flow<List<AssessmentRecordEntity>> =
        assessmentRecordDao.getAssessmentsForLearnerAndTerm(learnerId, year, term)

    fun getAssessmentsWithDetailsForLearner(learnerId: Long, year: Int, term: String): Flow<List<AssessmentRecordWithDetails>> =
        assessmentRecordDao.getAssessmentsWithDetailsForLearner(learnerId, year, term)

    fun getLearnerWithAssessments(learnerId: Long): Flow<LearnerWithAssessments?> =
        learnerDao.getLearnerWithAssessments(learnerId)

    // --- Suspend Mutations ---
    suspend fun saveLearner(learner: LearnerEntity): Long = withContext(Dispatchers.IO) {
        if (learner.id == 0L) {
            learnerDao.insertLearner(learner)
        } else {
            learnerDao.updateLearner(learner)
            learner.id
        }
    }

    suspend fun insertLearners(learners: List<LearnerEntity>) = withContext(Dispatchers.IO) {
        learnerDao.insertLearners(learners)
    }

    suspend fun deleteLearner(learner: LearnerEntity) = withContext(Dispatchers.IO) {
        learnerDao.deleteLearner(learner)
    }

    suspend fun updateLearnerStatus(learnerId: Long, status: String) = withContext(Dispatchers.IO) {
        learnerDao.updateEnrollmentStatus(learnerId, status)
    }

    suspend fun updateLearnerPhoto(learnerId: Long, photoUri: String?) = withContext(Dispatchers.IO) {
        learnerDao.updatePhoto(learnerId, photoUri)
    }

    suspend fun saveSubject(subject: SubjectEntity): Long = withContext(Dispatchers.IO) {
        if (subject.id == 0L) {
            subjectEntityDao.insertSubject(subject)
        } else {
            subjectEntityDao.updateSubject(subject)
            subject.id
        }
    }

    suspend fun insertSubjects(subjects: List<SubjectEntity>) = withContext(Dispatchers.IO) {
        subjectEntityDao.insertSubjects(subjects)
    }

    suspend fun deleteSubject(subject: SubjectEntity) = withContext(Dispatchers.IO) {
        subjectEntityDao.deleteSubject(subject)
    }

    suspend fun saveAssessmentRecord(record: AssessmentRecordEntity): Long = withContext(Dispatchers.IO) {
        if (record.id == 0L) {
            assessmentRecordDao.insertAssessmentRecord(record)
        } else {
            assessmentRecordDao.updateAssessmentRecord(record)
            record.id
        }
    }

    suspend fun insertAssessmentRecords(records: List<AssessmentRecordEntity>) = withContext(Dispatchers.IO) {
        assessmentRecordDao.insertAssessmentRecords(records)
    }

    suspend fun deleteAssessmentRecord(record: AssessmentRecordEntity) = withContext(Dispatchers.IO) {
        assessmentRecordDao.deleteAssessmentRecord(record)
    }

    suspend fun updateUnebStatus(recordId: Long, status: String) = withContext(Dispatchers.IO) {
        assessmentRecordDao.updateUnebStatus(recordId, status)
    }

    // --- Academic Computation Engine (20% AoI + 80% Examination) ---
    fun getLearnerTermSummary(learnerId: Long, year: Int, term: String): Flow<LearnerTermAcademicSummary?> {
        return combine(
            learnerDao.getLearnerById(learnerId),
            subjectEntityDao.getAllSubjects(),
            assessmentRecordDao.getAssessmentsForLearnerAndTerm(learnerId, year, term)
        ) { learner, allSubjects, records ->
            if (learner == null) return@combine null

            val relevantSubjects = allSubjects.filter { it.educationLevel == learner.educationLevel }
            val breakdowns = mutableListOf<SubjectProgressBreakdown>()

            var totalAoiScores = 0.0
            var aoiCount = 0
            var totalExamPercent = 0.0
            var examCount = 0

            for (subject in relevantSubjects) {
                val subjectRecords = records.filter { it.subjectId == subject.id }
                if (subjectRecords.isEmpty()) continue

                val aoiRecords = subjectRecords.filter { it.assessmentType == "FORMATIVE_AOI" }
                val examRecords = subjectRecords.filter { it.assessmentType != "FORMATIVE_AOI" }

                // Formative AoI (1.0 to 3.0 scale -> percentage)
                val aoiAvgRaw = if (aoiRecords.isNotEmpty()) {
                    aoiRecords.mapNotNull { it.competencyScore ?: (it.rawScore.takeIf { s -> s <= 3.0 }) }.average()
                } else 0.0

                val aoiPercent = if (aoiRecords.isNotEmpty()) (aoiAvgRaw / 3.0) * 100.0 else 0.0
                val aoiWeighted = aoiPercent * 0.20 // 20% weighting

                if (aoiRecords.isNotEmpty()) {
                    totalAoiScores += aoiAvgRaw
                    aoiCount++
                }

                // Summative Exam (out of 100%)
                val examAvgPercent = if (examRecords.isNotEmpty()) {
                    examRecords.map { it.percentageScore }.average()
                } else 0.0
                val examWeighted = examAvgPercent * 0.80 // 80% weighting

                if (examRecords.isNotEmpty()) {
                    totalExamPercent += examAvgPercent
                    examCount++
                }

                val totalComposite = aoiWeighted + examWeighted

                val descriptor = when {
                    totalComposite >= 75.0 -> "Outstanding (Grade A)"
                    totalComposite >= 60.0 -> "Moderate / Proficient (Grade B)"
                    totalComposite >= 45.0 -> "Basic / Developing (Grade C)"
                    else -> "Remedial (Grade D)"
                }

                val competencyLevel = when {
                    aoiAvgRaw >= 2.5 -> "Level 3: Outstanding"
                    aoiAvgRaw >= 1.5 -> "Level 2: Moderate"
                    aoiAvgRaw > 0.0 -> "Level 1: Basic"
                    else -> "Not Evaluated"
                }

                breakdowns.add(
                    SubjectProgressBreakdown(
                        subjectId = subject.id,
                        subjectCode = subject.code,
                        subjectName = subject.name,
                        educationLevel = subject.educationLevel,
                        aoiRawScoreOutOf3 = aoiAvgRaw,
                        aoiPercentage = aoiPercent,
                        aoiWeightedScore20 = aoiWeighted,
                        aoiCompetencyLevel = competencyLevel,
                        examRawPercentage = examAvgPercent,
                        examWeightedScore80 = examWeighted,
                        totalAggregateScore = totalComposite,
                        finalGradeDescriptor = descriptor,
                        teacherRemarks = aoiRecords.firstOrNull()?.teacherRemarks ?: examRecords.firstOrNull()?.teacherRemarks ?: ""
                    )
                )
            }

            val avgAoiOutOf3 = if (aoiCount > 0) totalAoiScores / aoiCount else 0.0
            val avgExamPct = if (examCount > 0) totalExamPercent / examCount else 0.0
            val overallComposite = (avgAoiOutOf3 / 3.0 * 20.0) + (avgExamPct * 0.80)

            val overallDescriptor = when {
                overallComposite >= 75.0 -> "Outstanding Competence"
                overallComposite >= 60.0 -> "Moderate Competence"
                overallComposite >= 45.0 -> "Basic Competence"
                else -> "Needs Remediation"
            }

            val isUnebReady = records.any { it.unebStatus == "VERIFIED" || it.unebStatus == "SUBMITTED" }

            LearnerTermAcademicSummary(
                learner = learner,
                academicYear = year,
                term = term,
                subjectBreakdowns = breakdowns,
                averageAoiScoreOutOf3 = avgAoiOutOf3,
                averageExamScorePercent = avgExamPct,
                overallCompositeScore = overallComposite,
                overallCompetencyDescriptor = overallDescriptor,
                assessmentsRecordedCount = records.size,
                isUnebReady = isUnebReady
            )
        }
    }

    /**
     * Seeds initial learners, subjects, and assessment records if the database tables are empty.
     */
    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        val existingLearners = learnerDao.getAllLearners().first()
        if (existingLearners.isNotEmpty()) return@withContext

        // 1. Initial Subjects
        val initialSubjects = listOf(
            SubjectEntity(id = 1, code = "MTC-P", name = "Mathematics", educationLevel = "PRIMARY", department = "Mathematics", isCompulsory = true),
            SubjectEntity(id = 2, code = "ENG-P", name = "English Language", educationLevel = "PRIMARY", department = "Languages", isCompulsory = true),
            SubjectEntity(id = 3, code = "SCI-P", name = "Integrated Science", educationLevel = "PRIMARY", department = "Sciences", isCompulsory = true),
            SubjectEntity(id = 4, code = "SST-P", name = "Social Studies & R.E", educationLevel = "PRIMARY", department = "Humanities", isCompulsory = true),

            SubjectEntity(id = 10, code = "MTC-S", name = "Mathematics", educationLevel = "LOWER_SECONDARY", department = "Mathematics", isCompulsory = true),
            SubjectEntity(id = 11, code = "ENG-S", name = "English Language", educationLevel = "LOWER_SECONDARY", department = "Languages", isCompulsory = true),
            SubjectEntity(id = 12, code = "PHY-S", name = "Physics", educationLevel = "LOWER_SECONDARY", department = "Sciences", isCompulsory = true),
            SubjectEntity(id = 13, code = "CHE-S", name = "Chemistry", educationLevel = "LOWER_SECONDARY", department = "Sciences", isCompulsory = true),
            SubjectEntity(id = 14, code = "BIO-S", name = "Biology", educationLevel = "LOWER_SECONDARY", department = "Sciences", isCompulsory = true),
            SubjectEntity(id = 15, code = "GEO-S", name = "Geography", educationLevel = "LOWER_SECONDARY", department = "Humanities", isCompulsory = true),
            SubjectEntity(id = 16, code = "HPE-S", name = "History & Political Educ.", educationLevel = "LOWER_SECONDARY", department = "Humanities", isCompulsory = true),
            SubjectEntity(id = 17, code = "ENT-S", name = "Entrepreneurship", educationLevel = "LOWER_SECONDARY", department = "Vocational", isCompulsory = false),
            SubjectEntity(id = 18, code = "ICT-S", name = "ICT & Computer Studies", educationLevel = "LOWER_SECONDARY", department = "Vocational", isCompulsory = false),
            SubjectEntity(id = 19, code = "AGR-S", name = "Agriculture", educationLevel = "LOWER_SECONDARY", department = "Vocational", isCompulsory = false),

            SubjectEntity(id = 50, code = "GP-A", name = "General Paper", educationLevel = "UPPER_SECONDARY", department = "General", isCompulsory = true, isPrincipal = false, isSubsidiary = true),
            SubjectEntity(id = 51, code = "SUB-ICT-A", name = "Subsidiary ICT", educationLevel = "UPPER_SECONDARY", department = "Vocational", isCompulsory = false, isPrincipal = false, isSubsidiary = true),
            SubjectEntity(id = 52, code = "SUB-MTC-A", name = "Subsidiary Mathematics", educationLevel = "UPPER_SECONDARY", department = "Mathematics", isCompulsory = false, isPrincipal = false, isSubsidiary = true),
            SubjectEntity(id = 53, code = "PHY-A", name = "Physics", educationLevel = "UPPER_SECONDARY", department = "Sciences", isCompulsory = false, isPrincipal = true, isSubsidiary = false),
            SubjectEntity(id = 54, code = "CHE-A", name = "Chemistry", educationLevel = "UPPER_SECONDARY", department = "Sciences", isCompulsory = false, isPrincipal = true, isSubsidiary = false),
            SubjectEntity(id = 55, code = "BIO-A", name = "Biology", educationLevel = "UPPER_SECONDARY", department = "Sciences", isCompulsory = false, isPrincipal = true, isSubsidiary = false),
            SubjectEntity(id = 56, code = "MTC-A", name = "Mathematics", educationLevel = "UPPER_SECONDARY", department = "Mathematics", isCompulsory = false, isPrincipal = true, isSubsidiary = false),
            SubjectEntity(id = 57, code = "ECO-A", name = "Economics", educationLevel = "UPPER_SECONDARY", department = "Humanities", isCompulsory = false, isPrincipal = true, isSubsidiary = false),
            SubjectEntity(id = 58, code = "GEO-A", name = "Geography", educationLevel = "UPPER_SECONDARY", department = "Humanities", isCompulsory = false, isPrincipal = true, isSubsidiary = false),
            SubjectEntity(id = 59, code = "HIS-A", name = "History", educationLevel = "UPPER_SECONDARY", department = "Humanities", isCompulsory = false, isPrincipal = true, isSubsidiary = false)
        )
        subjectEntityDao.insertSubjects(initialSubjects)

        // 2. Initial Learners
        val initialLearners = listOf(
            LearnerEntity(
                id = 1,
                lin = "UG-2024-8841-KATO",
                firstName = "Ivan",
                lastName = "Kato",
                otherNames = "Mukasa",
                fullName = "Kato Ivan Mukasa",
                gender = "Male",
                dateOfBirth = "2009-04-12",
                educationLevel = "LOWER_SECONDARY",
                classLevel = "S.2",
                stream = "North",
                guardianName = "Mukasa Peter",
                guardianPhone = "+256 772 123456",
                enrollmentStatus = "ACTIVE"
            ),
            LearnerEntity(
                id = 2,
                lin = "UG-2024-8842-NAMU",
                firstName = "Sarah",
                lastName = "Namubiru",
                otherNames = "Christine",
                fullName = "Namubiru Sarah Christine",
                gender = "Female",
                dateOfBirth = "2009-08-25",
                educationLevel = "LOWER_SECONDARY",
                classLevel = "S.2",
                stream = "North",
                guardianName = "Namubiru Grace",
                guardianPhone = "+256 782 654321",
                enrollmentStatus = "ACTIVE"
            ),
            LearnerEntity(
                id = 3,
                lin = "UG-2024-8843-OKEL",
                firstName = "Emmanuel",
                lastName = "Okello",
                otherNames = "David",
                fullName = "Okello Emmanuel David",
                gender = "Male",
                dateOfBirth = "2010-01-14",
                educationLevel = "LOWER_SECONDARY",
                classLevel = "S.2",
                stream = "Blue",
                guardianName = "Okello John",
                guardianPhone = "+256 701 987654",
                enrollmentStatus = "ACTIVE"
            ),
            LearnerEntity(
                id = 4,
                lin = "UG-2024-9101-NAKY",
                firstName = "Agnes",
                lastName = "Nakyeyune",
                otherNames = "Prossy",
                fullName = "Nakyeyune Agnes Prossy",
                gender = "Female",
                dateOfBirth = "2012-05-18",
                educationLevel = "PRIMARY",
                classLevel = "P.7",
                stream = "Red",
                guardianName = "Kigozi Dan",
                guardianPhone = "+256 774 112233",
                enrollmentStatus = "ACTIVE"
            ),
            LearnerEntity(
                id = 5,
                lin = "UG-2024-7701-WAMP",
                firstName = "Brian",
                lastName = "Wampamba",
                otherNames = "Trevor",
                fullName = "Wampamba Brian Trevor",
                gender = "Male",
                dateOfBirth = "2007-11-03",
                educationLevel = "UPPER_SECONDARY",
                classLevel = "S.6",
                stream = "Sci-A",
                guardianName = "Wampamba James",
                guardianPhone = "+256 752 445566",
                enrollmentStatus = "ACTIVE",
                combinationCode = "PCM/ICT",
                principalSubjects = "Physics, Chemistry, Mathematics",
                subsidiarySubjects = "General Paper, Subsidiary ICT"
            )
        )
        learnerDao.insertLearners(initialLearners)

        // 3. Initial Assessment Records for Kato Ivan (Lower Secondary S.2)
        val initialAssessments = listOf(
            // Mathematics Formative AoI (2.8 / 3.0)
            AssessmentRecordEntity(
                learnerId = 1,
                subjectId = 10, // MTC-S
                academicYear = 2026,
                term = "TERM_1",
                assessmentType = "FORMATIVE_AOI",
                topicTitle = "Linear Optimization in Local Agricultural Trade",
                rawScore = 2.8,
                maxScore = 3.0,
                percentageScore = 93.33,
                competencyScore = 2.8,
                descriptor = "Level 3: Outstanding",
                genericSkill = "Critical Thinking & Problem Solving",
                weightingPercent = 20.0,
                weightedContribution = 18.67,
                teacherRemarks = "Demonstrated excellent independent reasoning and modeled cost curves accurately.",
                teacherStaffId = "STF-MTC-01",
                unebStatus = "VERIFIED"
            ),
            // Mathematics Summative EoT (78.0 / 100)
            AssessmentRecordEntity(
                learnerId = 1,
                subjectId = 10, // MTC-S
                academicYear = 2026,
                term = "TERM_1",
                assessmentType = "SUMMATIVE_EOT",
                topicTitle = "End of Term Summative Examination",
                rawScore = 78.0,
                maxScore = 100.0,
                percentageScore = 78.0,
                competencyScore = null,
                descriptor = "Grade A",
                genericSkill = "Mathematical Problem Solving",
                weightingPercent = 80.0,
                weightedContribution = 62.4,
                teacherRemarks = "Strong grasp of coordinate geometry and algebraic transformations.",
                teacherStaffId = "STF-MTC-01",
                unebStatus = "VERIFIED"
            ),
            // Physics Formative AoI (2.6 / 3.0)
            AssessmentRecordEntity(
                learnerId = 1,
                subjectId = 12, // PHY-S
                academicYear = 2026,
                term = "TERM_1",
                assessmentType = "FORMATIVE_AOI",
                topicTitle = "Solar Thermal Box Design for Crop Drying",
                rawScore = 2.6,
                maxScore = 3.0,
                percentageScore = 86.67,
                competencyScore = 2.6,
                descriptor = "Level 3: Outstanding",
                genericSkill = "Creativity & Innovation",
                weightingPercent = 20.0,
                weightedContribution = 17.33,
                teacherRemarks = "Constructed working parabolic reflector with recycled materials.",
                teacherStaffId = "STF-PHY-01",
                unebStatus = "VERIFIED"
            ),
            // Physics Summative EoT (82.0 / 100)
            AssessmentRecordEntity(
                learnerId = 1,
                subjectId = 12, // PHY-S
                academicYear = 2026,
                term = "TERM_1",
                assessmentType = "SUMMATIVE_EOT",
                topicTitle = "End of Term Summative Examination",
                rawScore = 82.0,
                maxScore = 100.0,
                percentageScore = 82.0,
                competencyScore = null,
                descriptor = "Grade A",
                genericSkill = "Scientific Inquiry",
                weightingPercent = 80.0,
                weightedContribution = 65.6,
                teacherRemarks = "Very good understanding of optics and pressure dynamics.",
                teacherStaffId = "STF-PHY-01",
                unebStatus = "VERIFIED"
            )
        )
        assessmentRecordDao.insertAssessmentRecords(initialAssessments)
    }
}
