package com.example

import com.example.data.model.StandardALevelCombinations
import com.example.data.model.UgandaCurriculumHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun testALevelPrincipalSubjectGrading() {
    val gradeA = UgandaCurriculumHelper.getALevelPrincipalGrade(85f)
    assertEquals("A", gradeA.gradeLabel)
    assertEquals(6, gradeA.points)
    assertTrue(gradeA.isPrincipalPass)

    val gradeC = UgandaCurriculumHelper.getALevelPrincipalGrade(64f)
    assertEquals("C", gradeC.gradeLabel)
    assertEquals(4, gradeC.points)
    assertTrue(gradeC.isPrincipalPass)

    val gradeE = UgandaCurriculumHelper.getALevelPrincipalGrade(42f)
    assertEquals("E", gradeE.gradeLabel)
    assertEquals(2, gradeE.points)
    assertTrue(gradeE.isPrincipalPass)

    val gradeO = UgandaCurriculumHelper.getALevelPrincipalGrade(37f)
    assertEquals("O", gradeO.gradeLabel)
    assertEquals(1, gradeO.points)
    assertFalse(gradeO.isPrincipalPass)
    assertTrue(gradeO.isSubsidiaryPass)

    val gradeF = UgandaCurriculumHelper.getALevelPrincipalGrade(25f)
    assertEquals("F", gradeF.gradeLabel)
    assertEquals(0, gradeF.points)
    assertFalse(gradeF.isPrincipalPass)
    assertFalse(gradeF.isSubsidiaryPass)
  }

  @Test
  fun testALevelSubsidiaryGrading() {
    // General Paper is compulsory
    val gpPass = UgandaCurriculumHelper.getALevelSubsidiaryGrade(65f, isGeneralPaper = true)
    assertEquals(1, gpPass.points)
    assertTrue(gpPass.isSubsidiaryPass)

    val gpFail = UgandaCurriculumHelper.getALevelSubsidiaryGrade(32f, isGeneralPaper = true)
    assertEquals(0, gpFail.points)
    assertFalse(gpFail.isSubsidiaryPass)

    // Subsidiary ICT or Mathematics
    val subIctPass = UgandaCurriculumHelper.getALevelSubsidiaryGrade(72f, isGeneralPaper = false)
    assertEquals(1, subIctPass.points)
    assertTrue(subIctPass.isSubsidiaryPass)
  }

  @Test
  fun testMaximum20PointsAndUniversityEligibility() {
    // Student with AAA (18 pts) + GP (1 pt) + Sub-ICT (1 pt) = 20 Points
    val principals = listOf(
      UgandaCurriculumHelper.ALevelSubjectResult("PHY-A", "Physics", 85f, UgandaCurriculumHelper.getALevelPrincipalGrade(85f), isPrincipal = true, teacherComment = ""),
      UgandaCurriculumHelper.ALevelSubjectResult("CHE-A", "Chemistry", 82f, UgandaCurriculumHelper.getALevelPrincipalGrade(82f), isPrincipal = true, teacherComment = ""),
      UgandaCurriculumHelper.ALevelSubjectResult("MTC-A", "Mathematics", 88f, UgandaCurriculumHelper.getALevelPrincipalGrade(88f), isPrincipal = true, teacherComment = "")
    )
    val subsidiaries = listOf(
      UgandaCurriculumHelper.ALevelSubjectResult("GP-A", "General Paper", 60f, UgandaCurriculumHelper.getALevelSubsidiaryGrade(60f, isGeneralPaper = true), isPrincipal = false, isGeneralPaper = true, teacherComment = ""),
      UgandaCurriculumHelper.ALevelSubjectResult("SUB-ICT-A", "Subsidiary ICT", 75f, UgandaCurriculumHelper.getALevelSubsidiaryGrade(75f, isGeneralPaper = false), isPrincipal = false, isGeneralPaper = false, teacherComment = "")
    )

    val overall = UgandaCurriculumHelper.calculateALevelOverall(principals, subsidiaries)
    assertEquals(20, overall.totalPoints)
    assertEquals(3, overall.principalPassesCount)
    assertEquals(2, overall.subsidiaryPassesCount)
    assertTrue(overall.universityEligible)
  }

  @Test
  fun testUniversityEligibilityRequiresAtLeastTwoPrincipalPasses() {
    // Student with only 1 Principal Pass (e.g. C, O, F)
    val principals = listOf(
      UgandaCurriculumHelper.ALevelSubjectResult("HIS-A", "History", 65f, UgandaCurriculumHelper.getALevelPrincipalGrade(65f), isPrincipal = true, teacherComment = ""), // C (4 pts)
      UgandaCurriculumHelper.ALevelSubjectResult("ECO-A", "Economics", 38f, UgandaCurriculumHelper.getALevelPrincipalGrade(38f), isPrincipal = true, teacherComment = ""), // O (1 pt)
      UgandaCurriculumHelper.ALevelSubjectResult("GEO-A", "Geography", 28f, UgandaCurriculumHelper.getALevelPrincipalGrade(28f), isPrincipal = true, teacherComment = "") // F (0 pts)
    )
    val subsidiaries = listOf(
      UgandaCurriculumHelper.ALevelSubjectResult("GP-A", "General Paper", 55f, UgandaCurriculumHelper.getALevelSubsidiaryGrade(55f, isGeneralPaper = true), isPrincipal = false, isGeneralPaper = true, teacherComment = ""),
      UgandaCurriculumHelper.ALevelSubjectResult("SUB-ICT-A", "Subsidiary ICT", 60f, UgandaCurriculumHelper.getALevelSubsidiaryGrade(60f, isGeneralPaper = false), isPrincipal = false, isGeneralPaper = false, teacherComment = "")
    )

    val overall = UgandaCurriculumHelper.calculateALevelOverall(principals, subsidiaries)
    assertEquals(1, overall.principalPassesCount)
    assertFalse(overall.universityEligible)
  }

  @Test
  fun testStandardCombinationsEnforce3PrincipalsAndCompulsoryGeneralPaper() {
    val pcm = StandardALevelCombinations.findByCode("PCM/ICT")
    assertNotNull(pcm)
    assertEquals("Physics", pcm!!.principal1)
    assertEquals("Chemistry", pcm.principal2)
    assertEquals("Mathematics", pcm.principal3)
    assertEquals("General Paper", pcm.subsidiary1)
    assertEquals("Subsidiary ICT", pcm.subsidiary2)

    val pcb = StandardALevelCombinations.findByCode("PCB/Sub-Math")
    assertNotNull(pcb)
    assertEquals("General Paper", pcb!!.subsidiary1)
    assertEquals("Subsidiary Mathematics", pcb.subsidiary2)
  }

  @Test
  fun testLowerSecondary20AoI80ExamSubjectCalculation() {
    // 1. High Outstanding Performance: AoI 3.0/3.0 (20%), Exam 90% (72%) => 92.0%, Level 3
    val mathResult = UgandaCurriculumHelper.calculateSecondarySubjectResult(
      subjectCode = "MTC-S",
      subjectName = "Mathematics",
      aoiScores = listOf(3.0f, 3.0f),
      examScore = 90.0f,
      skills = listOf("Problem Solving")
    )
    assertEquals(20.0f, mathResult.aoiContributionPercent, 0.01f)
    assertEquals(72.0f, mathResult.examContributionPercent, 0.01f)
    assertEquals(92.0f, mathResult.compositePercentage, 0.01f)
    assertEquals(2.76f, mathResult.compositeScoreOutOf3, 0.01f)
    assertEquals(com.example.data.model.CompetencyLevel.OUTSTANDING, mathResult.competencyLevel)

    // 2. Moderate Performance: AoI 2.1/3.0 (14%), Exam 60% (48%) => 62.0%, Level 2
    val engResult = UgandaCurriculumHelper.calculateSecondarySubjectResult(
      subjectCode = "ENG-S",
      subjectName = "English Language",
      aoiScores = listOf(2.1f),
      examScore = 60.0f,
      skills = listOf("Communication")
    )
    assertEquals(14.0f, engResult.aoiContributionPercent, 0.01f)
    assertEquals(48.0f, engResult.examContributionPercent, 0.01f)
    assertEquals(62.0f, engResult.compositePercentage, 0.01f)
    assertEquals(1.86f, engResult.compositeScoreOutOf3, 0.01f)
    assertEquals(com.example.data.model.CompetencyLevel.MODERATE, engResult.competencyLevel)

    // 3. Basic Performance: AoI 1.2/3.0 (8%), Exam 35% (28%) => 36.0%, Level 1
    val phyResult = UgandaCurriculumHelper.calculateSecondarySubjectResult(
      subjectCode = "PHY-S",
      subjectName = "Physics",
      aoiScores = listOf(1.2f),
      examScore = 35.0f,
      skills = listOf("Critical Thinking")
    )
    assertEquals(8.0f, phyResult.aoiContributionPercent, 0.01f)
    assertEquals(28.0f, phyResult.examContributionPercent, 0.01f)
    assertEquals(36.0f, phyResult.compositePercentage, 0.01f)
    assertEquals(1.08f, phyResult.compositeScoreOutOf3, 0.01f)
    assertEquals(com.example.data.model.CompetencyLevel.BASIC, phyResult.competencyLevel)
  }

  @Test
  fun testLowerSecondaryLearnerAggregateCalculation() {
    val student = com.example.data.model.Student(
      id = 1,
      lin = "UG-2026-001",
      fullName = "Kato Ivan",
      gender = "Male",
      classLevel = "S.2",
      stream = "North",
      schoolLevel = "SECONDARY",
      guardianName = "Mukasa Peter",
      guardianContact = "+256 772 123456"
    )

    val subjects = listOf(
      UgandaCurriculumHelper.calculateSecondarySubjectResult("MTC-S", "Math", listOf(2.7f), 80f, listOf("Problem Solving")), // AoI=18%, Exam=64%, Tot=82% (2.46/3, L2)
      UgandaCurriculumHelper.calculateSecondarySubjectResult("ENG-S", "English", listOf(2.4f), 70f, listOf("Communication")), // AoI=16%, Exam=56%, Tot=72% (2.16/3, L2)
      UgandaCurriculumHelper.calculateSecondarySubjectResult("PHY-S", "Physics", listOf(2.85f), 85f, listOf("Critical Thinking")), // AoI=19%, Exam=68%, Tot=87% (2.61/3, L3)
      UgandaCurriculumHelper.calculateSecondarySubjectResult("BIO-S", "Biology", listOf(2.55f), 75f, listOf("Creativity")) // AoI=17%, Exam=60%, Tot=77% (2.31/3, L2)
    )

    val agg = UgandaCurriculumHelper.calculateLowerSecondaryLearnerAggregate(student, subjects)
    assertEquals(4, agg.totalSubjects)
    assertTrue(agg.unebAssessmentReady)

    // Expected Mean AoI Contribution = (18 + 16 + 19 + 17) / 4 = 17.5%
    assertEquals(17.5f, agg.meanAoiContribution20, 0.05f)

    // Expected Mean Exam Contribution = (64 + 56 + 68 + 60) / 4 = 62.0%
    assertEquals(62.0f, agg.meanExamContribution80, 0.05f)

    // Expected Aggregate Composite = 17.5 + 62.0 = 79.5%
    assertEquals(79.5f, agg.overallCompositePercent, 0.05f)
    assertEquals((79.5f / 100f) * 3f, agg.overallCompositeOutOf3, 0.05f)
    // 2.385 is between 1.5 and 2.49 -> Moderate
    assertEquals(com.example.data.model.CompetencyLevel.MODERATE, agg.overallCompetencyLevel)
    assertEquals(1, agg.level3Count) // Physics (87% = 2.61/3)
    assertEquals(3, agg.level2Count) // Math, English, Biology
    assertEquals(0, agg.level1Count)
    assertTrue(agg.genericSkillsAcquired.contains("Problem Solving"))
    assertTrue(agg.genericSkillsAcquired.contains("Communication"))
  }

  @Test
  fun testLowerSecondaryClassReportRankingAndAverages() {
    val s1 = com.example.data.model.Student(id = 1, lin = "UG-001", fullName = "Learner One", gender = "Male", classLevel = "S.2", stream = "A", schoolLevel = "SECONDARY", guardianName = "G1", guardianContact = "C1")
    val s2 = com.example.data.model.Student(id = 2, lin = "UG-002", fullName = "Learner Two", gender = "Female", classLevel = "S.2", stream = "A", schoolLevel = "SECONDARY", guardianName = "G2", guardianContact = "C2")

    val sub1 = com.example.data.model.Subject(id = 10, code = "MTC-S", name = "Mathematics", schoolLevel = "SECONDARY", isCore = true)
    val sub2 = com.example.data.model.Subject(id = 11, code = "ENG-S", name = "English Language", schoolLevel = "SECONDARY", isCore = true)

    val aois = listOf(
      com.example.data.model.AoIRecord(id = 1, studentId = 1, subjectId = 10, term = "TERM_1", year = 2026, topicTitle = "T1", genericSkill = "Skill1", scoreOutOf3 = 2.85f), // 19%
      com.example.data.model.AoIRecord(id = 2, studentId = 1, subjectId = 11, term = "TERM_1", year = 2026, topicTitle = "T2", genericSkill = "Skill2", scoreOutOf3 = 2.85f), // 19%
      com.example.data.model.AoIRecord(id = 3, studentId = 2, subjectId = 10, term = "TERM_1", year = 2026, topicTitle = "T1", genericSkill = "Skill1", scoreOutOf3 = 1.5f),  // 10%
      com.example.data.model.AoIRecord(id = 4, studentId = 2, subjectId = 11, term = "TERM_1", year = 2026, topicTitle = "T2", genericSkill = "Skill2", scoreOutOf3 = 1.8f)   // 12%
    )

    val exams = listOf(
      com.example.data.model.ExamRecord(id = 1, studentId = 1, subjectId = 10, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 90f), // 72% -> Tot = 91% (2.73/3, L3)
      com.example.data.model.ExamRecord(id = 2, studentId = 1, subjectId = 11, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 85f), // 68% -> Tot = 87% (2.61/3, L3)
      com.example.data.model.ExamRecord(id = 3, studentId = 2, subjectId = 10, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 50f), // 40% -> Tot = 50% (1.50/3, L2)
      com.example.data.model.ExamRecord(id = 4, studentId = 2, subjectId = 11, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 55f)  // 44% -> Tot = 56% (1.68/3, L2)
    )

    val classReport = UgandaCurriculumHelper.calculateLowerSecondaryClassReport(
      classLevel = "S.2",
      stream = "A",
      term = com.example.data.model.AcademicTerm.TERM_1,
      year = 2026,
      students = listOf(s1, s2),
      subjects = listOf(sub1, sub2),
      aoiRecords = aois,
      examRecords = exams
    )

    assertEquals(2, classReport.totalLearners)
    // S1 Composite: MTC(19+72=91), ENG(19+68=87) => Avg = 89.0% (2.67/3, Level 3 Outstanding)
    // S2 Composite: MTC(10+40=50), ENG(12+44=56) => Avg = 53.0% (1.59/3, Level 2 Moderate)
    assertEquals(1L, classReport.rankedLearners[0].student.id)
    assertEquals(2L, classReport.rankedLearners[1].student.id)
    assertEquals(89.0f, classReport.rankedLearners[0].overallCompositePercent, 0.1f)
    assertEquals(53.0f, classReport.rankedLearners[1].overallCompositePercent, 0.1f)
    assertEquals(com.example.data.model.CompetencyLevel.OUTSTANDING, classReport.rankedLearners[0].overallCompetencyLevel)
    assertEquals(com.example.data.model.CompetencyLevel.MODERATE, classReport.rankedLearners[1].overallCompetencyLevel)

    // Class Mean Composite: (89.0 + 53.0) / 2 = 71.0%
    assertEquals(71.0f, classReport.classMeanCompositePercent, 0.1f)
    assertEquals(1, classReport.level3Count)
    assertEquals(1, classReport.level2Count)
    assertEquals(0, classReport.level1Count)
  }
}
