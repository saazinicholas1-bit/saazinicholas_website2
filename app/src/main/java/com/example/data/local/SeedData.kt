package com.example.data.local

import com.example.data.model.AoIRecord
import com.example.data.model.Assessment
import com.example.data.model.ExamRecord
import com.example.data.model.GenericSkill
import com.example.data.model.Student
import com.example.data.model.Subject
import com.example.data.model.Teacher
import com.example.data.model.UserAccount

object SeedData {

  fun getInitialSubjects(): List<Subject> {
    return listOf(
      // Primary Subjects (P.1 - P.7)
      Subject(id = 1, code = "MTC-P", name = "Mathematics", schoolLevel = "PRIMARY", isCore = true),
      Subject(id = 2, code = "ENG-P", name = "English Language", schoolLevel = "PRIMARY", isCore = true),
      Subject(id = 3, code = "SCI-P", name = "Integrated Science", schoolLevel = "PRIMARY", isCore = true),
      Subject(id = 4, code = "SST-P", name = "Social Studies & R.E", schoolLevel = "PRIMARY", isCore = true),

      // Lower Secondary Subjects (S.1 - S.4 New Curriculum)
      Subject(id = 10, code = "MTC-S", name = "Mathematics", schoolLevel = "SECONDARY", isCore = true),
      Subject(id = 11, code = "ENG-S", name = "English Language", schoolLevel = "SECONDARY", isCore = true),
      Subject(id = 12, code = "PHY-S", name = "Physics", schoolLevel = "SECONDARY", isCore = true),
      Subject(id = 13, code = "CHE-S", name = "Chemistry", schoolLevel = "SECONDARY", isCore = true),
      Subject(id = 14, code = "BIO-S", name = "Biology", schoolLevel = "SECONDARY", isCore = true),
      Subject(id = 15, code = "GEO-S", name = "Geography", schoolLevel = "SECONDARY", isCore = true),
      Subject(id = 16, code = "HPE-S", name = "History & Political Educ.", schoolLevel = "SECONDARY", isCore = true),
      Subject(id = 17, code = "ENT-S", name = "Entrepreneurship", schoolLevel = "SECONDARY", isCore = false),
      Subject(id = 18, code = "ICT-S", name = "ICT & Computer Studies", schoolLevel = "SECONDARY", isCore = false),
      Subject(id = 19, code = "AGR-S", name = "Agriculture", schoolLevel = "SECONDARY", isCore = false),

      // Upper Secondary (A'Level / UACE - S.5 & S.6)
      // Subsidiary Subjects (General Paper is compulsory for every learner)
      Subject(id = 50, code = "GP-A", name = "General Paper (Compulsory)", schoolLevel = "UPPER_SECONDARY", isCore = true, isPrincipal = false, isSubsidiary = true),
      Subject(id = 51, code = "SUB-ICT-A", name = "Subsidiary ICT", schoolLevel = "UPPER_SECONDARY", isCore = false, isPrincipal = false, isSubsidiary = true),
      Subject(id = 52, code = "SUB-MTC-A", name = "Subsidiary Mathematics", schoolLevel = "UPPER_SECONDARY", isCore = false, isPrincipal = false, isSubsidiary = true),

      // Principle Subjects (Every learner chooses 3)
      Subject(id = 53, code = "PHY-A", name = "Physics", schoolLevel = "UPPER_SECONDARY", isCore = false, isPrincipal = true, isSubsidiary = false),
      Subject(id = 54, code = "CHE-A", name = "Chemistry", schoolLevel = "UPPER_SECONDARY", isCore = false, isPrincipal = true, isSubsidiary = false),
      Subject(id = 55, code = "BIO-A", name = "Biology", schoolLevel = "UPPER_SECONDARY", isCore = false, isPrincipal = true, isSubsidiary = false),
      Subject(id = 56, code = "MTC-A", name = "Mathematics", schoolLevel = "UPPER_SECONDARY", isCore = false, isPrincipal = true, isSubsidiary = false),
      Subject(id = 57, code = "ECO-A", name = "Economics", schoolLevel = "UPPER_SECONDARY", isCore = false, isPrincipal = true, isSubsidiary = false),
      Subject(id = 58, code = "GEO-A", name = "Geography", schoolLevel = "UPPER_SECONDARY", isCore = false, isPrincipal = true, isSubsidiary = false),
      Subject(id = 59, code = "HIS-A", name = "History", schoolLevel = "UPPER_SECONDARY", isCore = false, isPrincipal = true, isSubsidiary = false),
      Subject(id = 60, code = "LIT-A", name = "Literature in English", schoolLevel = "UPPER_SECONDARY", isCore = false, isPrincipal = true, isSubsidiary = false),
      Subject(id = 61, code = "DIV-A", name = "Divinity (CRE)", schoolLevel = "UPPER_SECONDARY", isCore = false, isPrincipal = true, isSubsidiary = false),
      Subject(id = 62, code = "AGR-A", name = "Agriculture", schoolLevel = "UPPER_SECONDARY", isCore = false, isPrincipal = true, isSubsidiary = false)
    )
  }

  fun getInitialStudents(): List<Student> {
    return listOf(
      // Lower Secondary Learners (S.2 - Stream North)
      Student(
        id = 1,
        lin = "UG-2024-8841-KATO",
        fullName = "Kato Ivan Mukasa",
        gender = "Male",
        classLevel = "S.2",
        stream = "North",
        schoolLevel = "SECONDARY",
        guardianName = "Mukasa Peter",
        guardianContact = "+256 772 123456",
        photoUri = "drawable/img_learner_avatar_boy"
      ),
      Student(
        id = 2,
        lin = "UG-2024-8842-NAMU",
        fullName = "Namubiru Sarah Christine",
        gender = "Female",
        classLevel = "S.2",
        stream = "North",
        schoolLevel = "SECONDARY",
        guardianName = "Christine Nakitto",
        guardianContact = "+256 701 987654",
        photoUri = "drawable/img_learner_avatar_girl"
      ),
      Student(
        id = 3,
        lin = "UG-2024-8843-OCHE",
        fullName = "Ochen Emmanuel Baker",
        gender = "Male",
        classLevel = "S.2",
        stream = "North",
        schoolLevel = "SECONDARY",
        guardianName = "Okello George",
        guardianContact = "+256 782 554433",
        photoUri = "drawable/img_learner_avatar_boy"
      ),
      Student(
        id = 4,
        lin = "UG-2024-8844-AKEL",
        fullName = "Akello Grace Miriam",
        gender = "Female",
        classLevel = "S.2",
        stream = "South",
        schoolLevel = "SECONDARY",
        guardianName = "Mary Akello",
        guardianContact = "+256 754 112233",
        photoUri = "drawable/img_learner_avatar_girl"
      ),
      Student(
        id = 5,
        lin = "UG-2024-8845-MUGI",
        fullName = "Mugisha David Derrick",
        gender = "Male",
        classLevel = "S.1",
        stream = "East",
        schoolLevel = "SECONDARY",
        guardianName = "Dr. Robert Mugisha",
        guardianContact = "+256 700 889900",
        photoUri = "drawable/img_learner_avatar_boy"
      ),
      Student(
        id = 6,
        lin = "UG-2024-8846-NALU",
        fullName = "Nalubega Ritah Fiona",
        gender = "Female",
        classLevel = "S.1",
        stream = "East",
        schoolLevel = "SECONDARY",
        guardianName = "Fiona Babirye",
        guardianContact = "+256 776 334455",
        photoUri = "drawable/img_learner_avatar_girl"
      ),
      Student(
        id = 7,
        lin = "UG-2024-8847-SSEN",
        fullName = "Ssentongo Paul Jonathan",
        gender = "Male",
        classLevel = "S.3",
        stream = "North",
        schoolLevel = "SECONDARY",
        guardianName = "Jonathan Ssentongo",
        guardianContact = "+256 772 601122",
        photoUri = "drawable/img_learner_avatar_boy"
      ),
      Student(
        id = 8,
        lin = "UG-2024-8848-NANS",
        fullName = "Nansubuga Winnie Claire",
        gender = "Female",
        classLevel = "S.3",
        stream = "South",
        schoolLevel = "SECONDARY",
        guardianName = "Claire Nansubuga",
        guardianContact = "+256 701 778899",
        photoUri = "drawable/img_learner_avatar_girl"
      ),
      Student(
        id = 9,
        lin = "UG-2024-8849-KIWU",
        fullName = "Kiwumulo Brian Arnold",
        gender = "Male",
        classLevel = "S.4",
        stream = "Candidate",
        schoolLevel = "SECONDARY",
        guardianName = "Arnold Kiwumulo",
        guardianContact = "+256 782 901122",
        photoUri = "drawable/img_learner_avatar_boy"
      ),
      Student(
        id = 10,
        lin = "UG-2024-8850-ATUH",
        fullName = "Atuhaire Bridget Peace",
        gender = "Female",
        classLevel = "S.4",
        stream = "Candidate",
        schoolLevel = "SECONDARY",
        guardianName = "Peace Atuhaire",
        guardianContact = "+256 752 441100",
        photoUri = "drawable/img_learner_avatar_girl"
      ),

      // Primary Learners (P.7 & P.6 Candidates)
      Student(
        id = 101,
        lin = "UG-2024-1011-KIZZ",
        fullName = "Kizza Brian Ronald",
        gender = "Male",
        classLevel = "P.7",
        stream = "Blue",
        schoolLevel = "PRIMARY",
        guardianName = "Ronald Kizza",
        guardianContact = "+256 781 445566",
        photoUri = "drawable/img_learner_avatar_boy"
      ),
      Student(
        id = 102,
        lin = "UG-2024-1012-NABA",
        fullName = "Nabatanzi Joan Patricia",
        gender = "Female",
        classLevel = "P.7",
        stream = "Blue",
        schoolLevel = "PRIMARY",
        guardianName = "Patricia Ssebaggala",
        guardianContact = "+256 702 332211",
        photoUri = "drawable/img_learner_avatar_girl"
      ),
      Student(
        id = 103,
        lin = "UG-2024-1013-ALUP",
        fullName = "Alupo Rebecca Joy",
        gender = "Female",
        classLevel = "P.6",
        stream = "Gold",
        schoolLevel = "PRIMARY",
        guardianName = "James Alupo",
        guardianContact = "+256 752 998877",
        photoUri = "drawable/img_learner_avatar_girl"
      ),
      Student(
        id = 104,
        lin = "UG-2024-1014-WAIS",
        fullName = "Waiswa Timothy Samuel",
        gender = "Male",
        classLevel = "P.6",
        stream = "Gold",
        schoolLevel = "PRIMARY",
        guardianName = "Samuel Waiswa",
        guardianContact = "+256 774 223344",
        photoUri = "drawable/img_learner_avatar_boy"
      ),
      Student(
        id = 105,
        lin = "UG-2024-1001-KATO",
        fullName = "Wasswa Elijah Mark",
        gender = "Male",
        classLevel = "P.1",
        stream = "Red",
        schoolLevel = "PRIMARY",
        guardianName = "Mark Wasswa",
        guardianContact = "+256 772 100201",
        photoUri = "drawable/img_learner_avatar_boy"
      ),
      Student(
        id = 106,
        lin = "UG-2024-1002-NAMA",
        fullName = "Namazzi Abigail Faith",
        gender = "Female",
        classLevel = "P.1",
        stream = "Red",
        schoolLevel = "PRIMARY",
        guardianName = "Faith Namazzi",
        guardianContact = "+256 701 100202",
        photoUri = "drawable/img_learner_avatar_girl"
      ),
      Student(
        id = 107,
        lin = "UG-2024-1003-ODON",
        fullName = "Odongo Isaac Newton",
        gender = "Male",
        classLevel = "P.2",
        stream = "Blue",
        schoolLevel = "PRIMARY",
        guardianName = "Newton Odongo",
        guardianContact = "+256 782 100203",
        photoUri = "drawable/img_learner_avatar_boy"
      ),
      Student(
        id = 108,
        lin = "UG-2024-1004-AYIK",
        fullName = "Ayikoru Sharon Mercy",
        gender = "Female",
        classLevel = "P.2",
        stream = "Blue",
        schoolLevel = "PRIMARY",
        guardianName = "Mercy Ayikoru",
        guardianContact = "+256 752 100204",
        photoUri = "drawable/img_learner_avatar_girl"
      ),
      Student(
        id = 109,
        lin = "UG-2024-1005-MUKW",
        fullName = "Mukwaya Trevor Noah",
        gender = "Male",
        classLevel = "P.3",
        stream = "Green",
        schoolLevel = "PRIMARY",
        guardianName = "Noah Mukwaya",
        guardianContact = "+256 774 100205",
        photoUri = "drawable/img_learner_avatar_boy"
      ),
      Student(
        id = 110,
        lin = "UG-2024-1006-NAKI",
        fullName = "Nakimuli Deborah Joy",
        gender = "Female",
        classLevel = "P.3",
        stream = "Green",
        schoolLevel = "PRIMARY",
        guardianName = "Deborah Nakimuli",
        guardianContact = "+256 704 100206",
        photoUri = "drawable/img_learner_avatar_girl"
      ),
      Student(
        id = 111,
        lin = "UG-2024-1007-BASI",
        fullName = "Basirika Gloria Hope",
        gender = "Female",
        classLevel = "P.4",
        stream = "Yellow",
        schoolLevel = "PRIMARY",
        guardianName = "Hope Basirika",
        guardianContact = "+256 779 100207",
        photoUri = "drawable/img_learner_avatar_girl"
      ),
      Student(
        id = 112,
        lin = "UG-2024-1008-KAGG",
        fullName = "Kaggwa Daniel Victor",
        gender = "Male",
        classLevel = "P.4",
        stream = "Yellow",
        schoolLevel = "PRIMARY",
        guardianName = "Victor Kaggwa",
        guardianContact = "+256 709 100208",
        photoUri = "drawable/img_learner_avatar_boy"
      ),
      Student(
        id = 113,
        lin = "UG-2024-1009-TWIN",
        fullName = "Twinomujuni Caleb Amos",
        gender = "Male",
        classLevel = "P.5",
        stream = "Gold",
        schoolLevel = "PRIMARY",
        guardianName = "Amos Twinomujuni",
        guardianContact = "+256 781 100209",
        photoUri = "drawable/img_learner_avatar_boy"
      ),
      Student(
        id = 114,
        lin = "UG-2024-1010-NAMW",
        fullName = "Namwanje Priscilla Ruth",
        gender = "Female",
        classLevel = "P.5",
        stream = "Gold",
        schoolLevel = "PRIMARY",
        guardianName = "Ruth Namwanje",
        guardianContact = "+256 751 100210",
        photoUri = "drawable/img_learner_avatar_girl"
      ),

      // Upper Secondary Learners (S.5 & S.6 A'Level with 3 Principles + 2 Subsidiaries)
      Student(
        id = 201,
        lin = "UG-2024-5001-NAKA",
        fullName = "Nakato Brenda Martha",
        gender = "Female",
        classLevel = "S.6",
        stream = "Sciences",
        schoolLevel = "UPPER_SECONDARY",
        guardianName = "Dr. Charles Nakato",
        guardianContact = "+256 772 881122",
        combinationCode = "PCM/ICT",
        principalSubjects = "Physics, Chemistry, Mathematics",
        subsidiarySubjects = "General Paper, Subsidiary ICT",
        photoUri = "drawable/img_learner_avatar_girl"
      ),
      Student(
        id = 202,
        lin = "UG-2024-5002-OKOT",
        fullName = "Okot Denis Patrick",
        gender = "Male",
        classLevel = "S.6",
        stream = "Arts",
        schoolLevel = "UPPER_SECONDARY",
        guardianName = "Patrick Okot",
        guardianContact = "+256 701 556677",
        combinationCode = "HEG/Sub-Math",
        principalSubjects = "History, Economics, Geography",
        subsidiarySubjects = "General Paper, Subsidiary Mathematics",
        photoUri = "drawable/img_learner_avatar_boy"
      ),
      Student(
        id = 203,
        lin = "UG-2024-5003-BABI",
        fullName = "Babirye Esther Joy",
        gender = "Female",
        classLevel = "S.5",
        stream = "Sciences",
        schoolLevel = "UPPER_SECONDARY",
        guardianName = "Joy Babirye",
        guardianContact = "+256 782 334455",
        combinationCode = "PCB/Sub-Math",
        principalSubjects = "Physics, Chemistry, Biology",
        subsidiarySubjects = "General Paper, Subsidiary Mathematics",
        photoUri = "drawable/img_learner_avatar_girl"
      ),
      Student(
        id = 204,
        lin = "UG-2024-5004-MUSI",
        fullName = "Musiime Allan Joshua",
        gender = "Male",
        classLevel = "S.5",
        stream = "Economics",
        schoolLevel = "UPPER_SECONDARY",
        guardianName = "Joshua Musiime",
        guardianContact = "+256 754 990011",
        combinationCode = "MEG/ICT",
        principalSubjects = "Mathematics, Economics, Geography",
        subsidiarySubjects = "General Paper, Subsidiary ICT",
        photoUri = "drawable/img_learner_avatar_boy"
      )
    )
  }

  fun getInitialAoIRecords(): List<AoIRecord> {
    return listOf(
      // Kato Ivan (S.2) - Strong learner
      AoIRecord(
        id = 1,
        studentId = 1,
        subjectId = 10, // MTC
        term = "TERM_1",
        year = 2026,
        topicTitle = "Linear Programming: Optimizing Farming Plot Allocation",
        genericSkill = GenericSkill.PROBLEM_SOLVING.label,
        scoreOutOf3 = 2.8f,
        teacherRemarks = "Excellent formulation of mathematical constraints and clear graphical solution."
      ),
      AoIRecord(
        id = 2,
        studentId = 1,
        subjectId = 11, // ENG
        term = "TERM_1",
        year = 2026,
        topicTitle = "Public Debate: Regulating Plastic Bags (Kaveera) in Uganda",
        genericSkill = GenericSkill.COMMUNICATION.label,
        scoreOutOf3 = 2.6f,
        teacherRemarks = "Articulate speaker with persuasive rhetoric and strong vocabulary."
      ),
      AoIRecord(
        id = 3,
        studentId = 1,
        subjectId = 12, // PHY
        term = "TERM_1",
        year = 2026,
        topicTitle = "Designing a Simple Hydraulic Lift using Syringes",
        genericSkill = GenericSkill.CRITICAL_THINKING.label,
        scoreOutOf3 = 2.9f,
        teacherRemarks = "Demonstrates profound grasp of Pascal's principle and structural assembly."
      ),
      AoIRecord(
        id = 4,
        studentId = 1,
        subjectId = 13, // CHE
        term = "TERM_1",
        year = 2026,
        topicTitle = "Investigating Hardness of Water from River Kafu",
        genericSkill = GenericSkill.COLLABORATION.label,
        scoreOutOf3 = 2.5f,
        teacherRemarks = "Good lab technique and systematic recording of titration observations."
      ),
      AoIRecord(
        id = 5,
        studentId = 1,
        subjectId = 14, // BIO
        term = "TERM_1",
        year = 2026,
        topicTitle = "Constructing a Model of the Human Alimentary Canal",
        genericSkill = GenericSkill.CREATIVITY.label,
        scoreOutOf3 = 2.7f,
        teacherRemarks = "Accurate anatomical layout with recycled materials."
      ),

      // Namubiru Sarah (S.2) - Moderate / Diligent learner
      AoIRecord(
        id = 6,
        studentId = 2,
        subjectId = 10, // MTC
        term = "TERM_1",
        year = 2026,
        topicTitle = "Linear Programming: Optimizing Farming Plot Allocation",
        genericSkill = GenericSkill.PROBLEM_SOLVING.label,
        scoreOutOf3 = 2.2f,
        teacherRemarks = "Good comprehension of equations; minor errors in shaded inequality regions."
      ),
      AoIRecord(
        id = 7,
        studentId = 2,
        subjectId = 11, // ENG
        term = "TERM_1",
        year = 2026,
        topicTitle = "Public Debate: Regulating Plastic Bags (Kaveera) in Uganda",
        genericSkill = GenericSkill.COMMUNICATION.label,
        scoreOutOf3 = 2.9f,
        teacherRemarks = "Outstanding poise, fluent speech, and well-researched environmental data."
      ),
      AoIRecord(
        id = 8,
        studentId = 2,
        subjectId = 12, // PHY
        term = "TERM_1",
        year = 2026,
        topicTitle = "Designing a Simple Hydraulic Lift using Syringes",
        genericSkill = GenericSkill.CRITICAL_THINKING.label,
        scoreOutOf3 = 2.1f,
        teacherRemarks = "Understands pressure relationships; needs reinforcement on mechanical advantage."
      ),
      AoIRecord(
        id = 9,
        studentId = 2,
        subjectId = 14, // BIO
        term = "TERM_1",
        year = 2026,
        topicTitle = "Constructing a Model of the Human Alimentary Canal",
        genericSkill = GenericSkill.CREATIVITY.label,
        scoreOutOf3 = 2.6f,
        teacherRemarks = "Very detailed model with creative labeling of enzyme digestion zones."
      ),

      // Ochen Emmanuel (S.2) - Basic learner needing support
      AoIRecord(
        id = 10,
        studentId = 3,
        subjectId = 10, // MTC
        term = "TERM_1",
        year = 2026,
        topicTitle = "Linear Programming: Optimizing Farming Plot Allocation",
        genericSkill = GenericSkill.PROBLEM_SOLVING.label,
        scoreOutOf3 = 1.3f,
        teacherRemarks = "Struggles with algebraic inequality signs; remedial practice arranged."
      ),
      AoIRecord(
        id = 11,
        studentId = 3,
        subjectId = 12, // PHY
        term = "TERM_1",
        year = 2026,
        topicTitle = "Designing a Simple Hydraulic Lift using Syringes",
        genericSkill = GenericSkill.CRITICAL_THINKING.label,
        scoreOutOf3 = 1.4f,
        teacherRemarks = "Assembled basic model with assistance; needs to explain fluid pressure concepts."
      ),

      // S.1 Learners AoI
      AoIRecord(id = 12, studentId = 5, subjectId = 10, term = "TERM_1", year = 2026, topicTitle = "Number Bases & Financial Arithmetic", genericSkill = GenericSkill.PROBLEM_SOLVING.label, scoreOutOf3 = 2.6f, teacherRemarks = "Accurate conversions across base systems."),
      AoIRecord(id = 13, studentId = 5, subjectId = 11, term = "TERM_1", year = 2026, topicTitle = "Oral Narratives & Comprehension", genericSkill = GenericSkill.COMMUNICATION.label, scoreOutOf3 = 2.4f, teacherRemarks = "Good expression and fluency."),
      AoIRecord(id = 14, studentId = 6, subjectId = 10, term = "TERM_1", year = 2026, topicTitle = "Number Bases & Financial Arithmetic", genericSkill = GenericSkill.PROBLEM_SOLVING.label, scoreOutOf3 = 2.8f, teacherRemarks = "Outstanding problem solving speed."),
      AoIRecord(id = 15, studentId = 6, subjectId = 11, term = "TERM_1", year = 2026, topicTitle = "Oral Narratives & Comprehension", genericSkill = GenericSkill.COMMUNICATION.label, scoreOutOf3 = 2.7f, teacherRemarks = "Clear written structure."),

      // S.3 Learners AoI
      AoIRecord(id = 16, studentId = 7, subjectId = 10, term = "TERM_1", year = 2026, topicTitle = "Trigonometry & Survey Bearings", genericSkill = GenericSkill.CRITICAL_THINKING.label, scoreOutOf3 = 2.7f, teacherRemarks = "Strong field triangulation diagrams."),
      AoIRecord(id = 17, studentId = 7, subjectId = 12, term = "TERM_1", year = 2026, topicTitle = "Optics & Ray Refraction Lab", genericSkill = GenericSkill.PROBLEM_SOLVING.label, scoreOutOf3 = 2.5f, teacherRemarks = "Precise angle measurements."),
      AoIRecord(id = 18, studentId = 8, subjectId = 10, term = "TERM_1", year = 2026, topicTitle = "Trigonometry & Survey Bearings", genericSkill = GenericSkill.CRITICAL_THINKING.label, scoreOutOf3 = 2.3f, teacherRemarks = "Consistent calculations."),
      AoIRecord(id = 19, studentId = 8, subjectId = 11, term = "TERM_1", year = 2026, topicTitle = "Formal Letter & Report Writing", genericSkill = GenericSkill.COMMUNICATION.label, scoreOutOf3 = 2.9f, teacherRemarks = "Exemplary editorial clarity."),

      // S.4 Candidate Learners AoI
      AoIRecord(id = 20, studentId = 9, subjectId = 10, term = "TERM_1", year = 2026, topicTitle = "Calculus & Vectors Application", genericSkill = GenericSkill.PROBLEM_SOLVING.label, scoreOutOf3 = 2.9f, teacherRemarks = "UNEB Distinction standard."),
      AoIRecord(id = 21, studentId = 9, subjectId = 13, term = "TERM_1", year = 2026, topicTitle = "Electrolysis & Mole Titration", genericSkill = GenericSkill.CRITICAL_THINKING.label, scoreOutOf3 = 2.8f, teacherRemarks = "Methodical lab execution."),
      AoIRecord(id = 22, studentId = 10, subjectId = 10, term = "TERM_1", year = 2026, topicTitle = "Calculus & Vectors Application", genericSkill = GenericSkill.PROBLEM_SOLVING.label, scoreOutOf3 = 2.4f, teacherRemarks = "Solid algebraic foundation."),
      AoIRecord(id = 23, studentId = 10, subjectId = 14, term = "TERM_1", year = 2026, topicTitle = "Genetics & Ecosystem Sampling", genericSkill = GenericSkill.COLLABORATION.label, scoreOutOf3 = 2.8f, teacherRemarks = "Detailed quadrat analysis.")
    )
  }

  fun getInitialExamRecords(): List<ExamRecord> {
    return listOf(
      // S.2 Kato Ivan Exams (Term 1)
      ExamRecord(id = 1, studentId = 1, subjectId = 10, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 84f),
      ExamRecord(id = 2, studentId = 1, subjectId = 11, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 78f),
      ExamRecord(id = 3, studentId = 1, subjectId = 12, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 88f),
      ExamRecord(id = 4, studentId = 1, subjectId = 13, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 75f),
      ExamRecord(id = 5, studentId = 1, subjectId = 14, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 82f),
      ExamRecord(id = 6, studentId = 1, subjectId = 15, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 80f),
      ExamRecord(id = 7, studentId = 1, subjectId = 16, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 79f),

      // S.2 Namubiru Sarah Exams (Term 1)
      ExamRecord(id = 8, studentId = 2, subjectId = 10, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 68f),
      ExamRecord(id = 9, studentId = 2, subjectId = 11, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 92f),
      ExamRecord(id = 10, studentId = 2, subjectId = 12, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 64f),
      ExamRecord(id = 11, studentId = 2, subjectId = 13, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 70f),
      ExamRecord(id = 12, studentId = 2, subjectId = 14, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 85f),
      ExamRecord(id = 13, studentId = 2, subjectId = 15, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 74f),
      ExamRecord(id = 14, studentId = 2, subjectId = 16, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 81f),

      // S.2 Ochen Emmanuel Exams (Term 1)
      ExamRecord(id = 15, studentId = 3, subjectId = 10, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 38f),
      ExamRecord(id = 16, studentId = 3, subjectId = 11, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 54f),
      ExamRecord(id = 17, studentId = 3, subjectId = 12, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 42f),
      ExamRecord(id = 18, studentId = 3, subjectId = 14, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 49f),

      // P.7 Primary Candidates Exams (Kizza Brian - Division 1 Candidate)
      ExamRecord(id = 20, studentId = 101, subjectId = 1, term = "TERM_1", year = 2026, examType = "BOT", marksObtained = 85f),
      ExamRecord(id = 21, studentId = 101, subjectId = 1, term = "TERM_1", year = 2026, examType = "MOT", marksObtained = 88f),
      ExamRecord(id = 22, studentId = 101, subjectId = 1, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 92f), // MTC: D1

      ExamRecord(id = 23, studentId = 101, subjectId = 2, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 86f), // ENG: D2
      ExamRecord(id = 24, studentId = 101, subjectId = 3, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 90f), // SCI: D1
      ExamRecord(id = 25, studentId = 101, subjectId = 4, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 84f), // SST: D2
      // Brian Aggregates: 1 + 2 + 1 + 2 = Aggregate 6 (Division 1)

      // P.7 Nabatanzi Joan (Division 1 Candidate)
      ExamRecord(id = 26, studentId = 102, subjectId = 1, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 78f), // MTC: C3
      ExamRecord(id = 27, studentId = 102, subjectId = 2, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 94f), // ENG: D1
      ExamRecord(id = 28, studentId = 102, subjectId = 3, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 82f), // SCI: D2
      ExamRecord(id = 29, studentId = 102, subjectId = 4, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 89f), // SST: D2
      // Joan Aggregates: 3 + 1 + 2 + 2 = Aggregate 8 (Division 1)

      // P.6 Alupo Rebecca (Division 2)
      ExamRecord(id = 30, studentId = 103, subjectId = 1, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 65f), // C4
      ExamRecord(id = 31, studentId = 103, subjectId = 2, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 74f), // C3
      ExamRecord(id = 32, studentId = 103, subjectId = 3, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 68f), // C4
      ExamRecord(id = 33, studentId = 103, subjectId = 4, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 71f),  // C3

      // S.6 Nakato Brenda (PCM/ICT: Physics 53, Chemistry 54, Mathematics 56, GP 50, Sub-ICT 51)
      ExamRecord(id = 50, studentId = 201, subjectId = 53, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 84f), // Physics: A (6 pts)
      ExamRecord(id = 51, studentId = 201, subjectId = 54, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 76f), // Chemistry: B (5 pts)
      ExamRecord(id = 52, studentId = 201, subjectId = 56, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 88f), // Mathematics: A (6 pts)
      ExamRecord(id = 53, studentId = 201, subjectId = 50, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 74f), // General Paper: Pass (1 pt)
      ExamRecord(id = 54, studentId = 201, subjectId = 51, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 82f), // Subsidiary ICT: Pass (1 pt)
      // Brenda Total: 6 + 5 + 6 + 1 + 1 = 19 Points (3 Principal Passes)

      // S.6 Okot Denis (HEG/Sub-Math: History 59, Economics 57, Geography 58, GP 50, Sub-Maths 52)
      ExamRecord(id = 55, studentId = 202, subjectId = 59, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 73f), // History: B (5 pts)
      ExamRecord(id = 56, studentId = 202, subjectId = 57, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 81f), // Economics: A (6 pts)
      ExamRecord(id = 57, studentId = 202, subjectId = 58, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 64f), // Geography: C (4 pts)
      ExamRecord(id = 58, studentId = 202, subjectId = 50, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 68f), // General Paper: Pass (1 pt)
      ExamRecord(id = 59, studentId = 202, subjectId = 52, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 70f), // Subsidiary Mathematics (Sub-Maths): Pass (1 pt)
      // Denis Total: 5 + 6 + 4 + 1 + 1 = 17 Points (3 Principal Passes)

      // S.5 Babirye Esther (PCB/Sub-Math: Physics 53, Chemistry 54, Biology 55, GP 50, Sub-Maths 52)
      ExamRecord(id = 60, studentId = 203, subjectId = 53, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 62f), // Physics: C (4 pts)
      ExamRecord(id = 61, studentId = 203, subjectId = 54, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 68f), // Chemistry: C (4 pts)
      ExamRecord(id = 62, studentId = 203, subjectId = 55, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 74f), // Biology: B (5 pts)
      ExamRecord(id = 63, studentId = 203, subjectId = 50, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 61f), // General Paper: Pass (1 pt)
      ExamRecord(id = 64, studentId = 203, subjectId = 52, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 65f), // Sub-Maths: Pass (1 pt)
      // Esther Total: 4 + 4 + 5 + 1 + 1 = 15 Points (3 Principal Passes)

      // S.5 Musiime Allan (MEG/ICT: Mathematics 56, Economics 57, Geography 58, GP 50, Sub-ICT 51)
      ExamRecord(id = 65, studentId = 204, subjectId = 56, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 54f), // Mathematics: D (3 pts)
      ExamRecord(id = 66, studentId = 204, subjectId = 57, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 58f), // Economics: D (3 pts)
      ExamRecord(id = 67, studentId = 204, subjectId = 58, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 52f), // Geography: D (3 pts)
      ExamRecord(id = 68, studentId = 204, subjectId = 50, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 56f), // General Paper: Pass (1 pt)
      ExamRecord(id = 69, studentId = 204, subjectId = 51, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 60f), // Subsidiary ICT: Pass (1 pt)

      // Additional Secondary Classes (S.1, S.2 South, S.3, S.4) Exams (Term 1 2026)
      ExamRecord(id = 70, studentId = 4, subjectId = 10, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 74f),
      ExamRecord(id = 71, studentId = 4, subjectId = 11, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 81f),
      ExamRecord(id = 72, studentId = 4, subjectId = 14, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 77f),

      ExamRecord(id = 73, studentId = 5, subjectId = 10, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 80f),
      ExamRecord(id = 74, studentId = 5, subjectId = 11, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 73f),
      ExamRecord(id = 75, studentId = 5, subjectId = 12, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 79f),
      ExamRecord(id = 76, studentId = 6, subjectId = 10, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 88f),
      ExamRecord(id = 77, studentId = 6, subjectId = 11, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 85f),
      ExamRecord(id = 78, studentId = 6, subjectId = 14, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 82f),

      ExamRecord(id = 79, studentId = 7, subjectId = 10, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 83f),
      ExamRecord(id = 80, studentId = 7, subjectId = 11, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 76f),
      ExamRecord(id = 81, studentId = 7, subjectId = 12, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 81f),
      ExamRecord(id = 82, studentId = 8, subjectId = 10, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 71f),
      ExamRecord(id = 83, studentId = 8, subjectId = 11, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 90f),
      ExamRecord(id = 84, studentId = 8, subjectId = 14, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 78f),

      ExamRecord(id = 85, studentId = 9, subjectId = 10, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 91f),
      ExamRecord(id = 86, studentId = 9, subjectId = 11, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 84f),
      ExamRecord(id = 87, studentId = 9, subjectId = 13, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 89f),
      ExamRecord(id = 88, studentId = 10, subjectId = 10, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 75f),
      ExamRecord(id = 89, studentId = 10, subjectId = 11, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 86f),
      ExamRecord(id = 90, studentId = 10, subjectId = 14, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 87f),

      // Primary P.1 - P.6 Complete Class Marks (Term 1 2026)
      ExamRecord(id = 91, studentId = 104, subjectId = 1, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 78f),
      ExamRecord(id = 92, studentId = 104, subjectId = 2, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 72f),
      ExamRecord(id = 93, studentId = 104, subjectId = 3, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 81f),
      ExamRecord(id = 94, studentId = 104, subjectId = 4, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 76f),

      ExamRecord(id = 95, studentId = 105, subjectId = 1, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 88f),
      ExamRecord(id = 96, studentId = 105, subjectId = 2, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 82f),
      ExamRecord(id = 97, studentId = 105, subjectId = 3, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 85f),
      ExamRecord(id = 98, studentId = 105, subjectId = 4, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 91f),
      ExamRecord(id = 99, studentId = 106, subjectId = 1, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 94f),
      ExamRecord(id = 100, studentId = 106, subjectId = 2, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 90f),
      ExamRecord(id = 101, studentId = 106, subjectId = 3, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 87f),
      ExamRecord(id = 102, studentId = 106, subjectId = 4, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 89f),

      ExamRecord(id = 103, studentId = 107, subjectId = 1, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 79f),
      ExamRecord(id = 104, studentId = 107, subjectId = 2, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 75f),
      ExamRecord(id = 105, studentId = 107, subjectId = 3, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 84f),
      ExamRecord(id = 106, studentId = 107, subjectId = 4, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 77f),
      ExamRecord(id = 107, studentId = 108, subjectId = 1, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 68f),
      ExamRecord(id = 108, studentId = 108, subjectId = 2, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 86f),
      ExamRecord(id = 109, studentId = 108, subjectId = 3, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 72f),
      ExamRecord(id = 110, studentId = 108, subjectId = 4, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 80f),

      ExamRecord(id = 111, studentId = 109, subjectId = 1, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 83f),
      ExamRecord(id = 112, studentId = 109, subjectId = 2, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 79f),
      ExamRecord(id = 113, studentId = 109, subjectId = 3, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 81f),
      ExamRecord(id = 114, studentId = 109, subjectId = 4, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 78f),
      ExamRecord(id = 115, studentId = 110, subjectId = 1, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 91f),
      ExamRecord(id = 116, studentId = 110, subjectId = 2, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 93f),
      ExamRecord(id = 117, studentId = 110, subjectId = 3, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 89f),
      ExamRecord(id = 118, studentId = 110, subjectId = 4, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 88f),

      ExamRecord(id = 119, studentId = 111, subjectId = 1, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 74f),
      ExamRecord(id = 120, studentId = 111, subjectId = 2, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 85f),
      ExamRecord(id = 121, studentId = 111, subjectId = 3, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 79f),
      ExamRecord(id = 122, studentId = 111, subjectId = 4, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 82f),
      ExamRecord(id = 123, studentId = 112, subjectId = 1, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 61f),
      ExamRecord(id = 124, studentId = 112, subjectId = 2, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 58f),
      ExamRecord(id = 125, studentId = 112, subjectId = 3, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 64f),
      ExamRecord(id = 126, studentId = 112, subjectId = 4, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 66f),

      ExamRecord(id = 127, studentId = 113, subjectId = 1, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 87f),
      ExamRecord(id = 128, studentId = 113, subjectId = 2, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 80f),
      ExamRecord(id = 129, studentId = 113, subjectId = 3, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 86f),
      ExamRecord(id = 130, studentId = 113, subjectId = 4, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 83f),
      ExamRecord(id = 131, studentId = 114, subjectId = 1, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 77f),
      ExamRecord(id = 132, studentId = 114, subjectId = 2, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 89f),
      ExamRecord(id = 133, studentId = 114, subjectId = 3, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 82f),
      ExamRecord(id = 134, studentId = 114, subjectId = 4, term = "TERM_1", year = 2026, examType = "EOT", marksObtained = 85f)
    )
  }

  fun getInitialTeachers(): List<Teacher> {
    return listOf(
      Teacher(
        id = 1,
        staffId = "STF-UG-0101",
        fullName = "Tr. Herbert Musoke",
        email = "herbert.musoke@kampalaacademy.ug",
        phone = "+256 772 334411",
        department = "Sciences",
        assignedSubjects = "Mathematics, Physics",
        assignedClasses = "S.1, S.2",
        qualifications = "B.Sc Education (Makerere University)",
        dateJoined = "Feb 2021",
        isActive = true
      ),
      Teacher(
        id = 2,
        staffId = "STF-UG-0102",
        fullName = "Tr. Sarah Christine Nanyonga",
        email = "sarah.nanyonga@kampalaacademy.ug",
        phone = "+256 701 445522",
        department = "Languages",
        assignedSubjects = "English Language, Literature",
        assignedClasses = "S.1, S.2, P.7",
        qualifications = "B.A Education (Kyambogo University)",
        dateJoined = "May 2020",
        isActive = true
      ),
      Teacher(
        id = 3,
        staffId = "STF-UG-0103",
        fullName = "Tr. Emmanuel Opolot",
        email = "emmanuel.opolot@kampalaacademy.ug",
        phone = "+256 782 998811",
        department = "Sciences",
        assignedSubjects = "Biology, Chemistry, Integrated Science",
        assignedClasses = "S.2, P.6",
        qualifications = "M.Sc Science Education (Makerere)",
        dateJoined = "Jan 2019",
        isActive = true
      ),
      Teacher(
        id = 4,
        staffId = "STF-UG-0104",
        fullName = "Tr. Grace Akol",
        email = "grace.akol@kampalaacademy.ug",
        phone = "+256 754 667788",
        department = "Humanities",
        assignedSubjects = "History & Political Educ., SST",
        assignedClasses = "S.1, S.2, P.7",
        qualifications = "B.Ed Humanities (Kyambogo)",
        dateJoined = "Aug 2022",
        isActive = true
      ),
      Teacher(
        id = 5,
        staffId = "STF-UG-0105",
        fullName = "Tr. David Mugerwa",
        email = "david.mugerwa@kampalaacademy.ug",
        phone = "+256 776 112299",
        department = "Vocational",
        assignedSubjects = "ICT, Agriculture, Entrepreneurship",
        assignedClasses = "S.1, S.2",
        qualifications = "B.Sc Agricultural Education",
        dateJoined = "Jan 2023",
        isActive = true
      )
    )
  }

  fun getInitialUserAccounts(): List<UserAccount> {
    return listOf(
      // Administrator
      UserAccount(
        id = 1,
        username = "admin",
        email = "admin@kampalaacademy.ug",
        password = "password123",
        role = "ADMIN",
        displayName = "Br. Anthony Ssebunya (Headteacher)",
        securityQuestion = "What is the School Master PIN?",
        securityAnswer = "2026"
      ),
      // Teacher
      UserAccount(
        id = 2,
        username = "hmusoke",
        email = "herbert.musoke@kampalaacademy.ug",
        password = "password123",
        role = "TEACHER",
        displayName = "Tr. Herbert Musoke",
        linkedId = 1,
        securityQuestion = "What is your official Staff ID?",
        securityAnswer = "STF-UG-0101"
      ),
      // Student / Learner
      UserAccount(
        id = 3,
        username = "kato.ivan",
        email = "kato.ivan@student.ug",
        password = "password123",
        role = "LEARNER",
        displayName = "Kato Ivan Mukasa",
        linkedId = 1,
        securityQuestion = "What is your Learner Identification Number (LIN)?",
        securityAnswer = "UG-2024-8841-KATO"
      )
    )
  }

  /**
   * Multi-term unified Assessment seed data storing both Activity of Integration (AoI)
   * and End-of-Term Examination scores for Primary and Lower Secondary curricula.
   */
  fun getInitialAssessments(): List<Assessment> {
    return listOf(
      // Lower Secondary (S.2) — Kato Ivan (studentId = 1) across Term 1, Term 2, Term 3
      Assessment(studentId = 1, subjectId = 10, curriculumLevel = "LOWER_SECONDARY", term = "TERM_1", year = 2026, aoiScore = 2.8f, aoiMaxScore = 3.0f, endOfTermExamScore = 84f, topicTitle = "Linear Programming", genericSkill = "Problem Solving"),
      Assessment(studentId = 1, subjectId = 11, curriculumLevel = "LOWER_SECONDARY", term = "TERM_1", year = 2026, aoiScore = 2.6f, aoiMaxScore = 3.0f, endOfTermExamScore = 78f, topicTitle = "Public Debate", genericSkill = "Communication"),
      Assessment(studentId = 1, subjectId = 12, curriculumLevel = "LOWER_SECONDARY", term = "TERM_1", year = 2026, aoiScore = 2.9f, aoiMaxScore = 3.0f, endOfTermExamScore = 88f, topicTitle = "Hydraulic Lift", genericSkill = "Critical Thinking"),
      Assessment(studentId = 1, subjectId = 13, curriculumLevel = "LOWER_SECONDARY", term = "TERM_1", year = 2026, aoiScore = 2.5f, aoiMaxScore = 3.0f, endOfTermExamScore = 75f, topicTitle = "Water Hardness", genericSkill = "Collaboration"),
      Assessment(studentId = 1, subjectId = 14, curriculumLevel = "LOWER_SECONDARY", term = "TERM_1", year = 2026, aoiScore = 2.7f, aoiMaxScore = 3.0f, endOfTermExamScore = 82f, topicTitle = "Alimentary Canal", genericSkill = "Creativity"),

      Assessment(studentId = 1, subjectId = 10, curriculumLevel = "LOWER_SECONDARY", term = "TERM_2", year = 2026, aoiScore = 2.9f, aoiMaxScore = 3.0f, endOfTermExamScore = 88f, topicTitle = "Vectors & Geometry", genericSkill = "Problem Solving"),
      Assessment(studentId = 1, subjectId = 11, curriculumLevel = "LOWER_SECONDARY", term = "TERM_2", year = 2026, aoiScore = 2.7f, aoiMaxScore = 3.0f, endOfTermExamScore = 82f, topicTitle = "Essay Composition", genericSkill = "Communication"),
      Assessment(studentId = 1, subjectId = 12, curriculumLevel = "LOWER_SECONDARY", term = "TERM_2", year = 2026, aoiScore = 2.8f, aoiMaxScore = 3.0f, endOfTermExamScore = 90f, topicTitle = "Optics & Refraction", genericSkill = "Critical Thinking"),

      Assessment(studentId = 1, subjectId = 10, curriculumLevel = "LOWER_SECONDARY", term = "TERM_3", year = 2026, aoiScore = 3.0f, aoiMaxScore = 3.0f, endOfTermExamScore = 92f, topicTitle = "Statistics & Probability", genericSkill = "Problem Solving"),
      Assessment(studentId = 1, subjectId = 11, curriculumLevel = "LOWER_SECONDARY", term = "TERM_3", year = 2026, aoiScore = 2.8f, aoiMaxScore = 3.0f, endOfTermExamScore = 85f, topicTitle = "Literature Analysis", genericSkill = "Communication"),
      Assessment(studentId = 1, subjectId = 12, curriculumLevel = "LOWER_SECONDARY", term = "TERM_3", year = 2026, aoiScore = 2.9f, aoiMaxScore = 3.0f, endOfTermExamScore = 91f, topicTitle = "Electricity & Circuits", genericSkill = "Critical Thinking"),

      // Lower Secondary (S.2) — Namubiru Sarah (studentId = 2) across Term 1, Term 2, Term 3
      Assessment(studentId = 2, subjectId = 10, curriculumLevel = "LOWER_SECONDARY", term = "TERM_1", year = 2026, aoiScore = 2.2f, aoiMaxScore = 3.0f, endOfTermExamScore = 68f, topicTitle = "Linear Programming", genericSkill = "Problem Solving"),
      Assessment(studentId = 2, subjectId = 11, curriculumLevel = "LOWER_SECONDARY", term = "TERM_1", year = 2026, aoiScore = 2.9f, aoiMaxScore = 3.0f, endOfTermExamScore = 92f, topicTitle = "Public Debate", genericSkill = "Communication"),
      Assessment(studentId = 2, subjectId = 10, curriculumLevel = "LOWER_SECONDARY", term = "TERM_2", year = 2026, aoiScore = 2.5f, aoiMaxScore = 3.0f, endOfTermExamScore = 74f, topicTitle = "Vectors & Geometry", genericSkill = "Problem Solving"),
      Assessment(studentId = 2, subjectId = 11, curriculumLevel = "LOWER_SECONDARY", term = "TERM_2", year = 2026, aoiScore = 2.9f, aoiMaxScore = 3.0f, endOfTermExamScore = 94f, topicTitle = "Essay Composition", genericSkill = "Communication"),
      Assessment(studentId = 2, subjectId = 10, curriculumLevel = "LOWER_SECONDARY", term = "TERM_3", year = 2026, aoiScore = 2.7f, aoiMaxScore = 3.0f, endOfTermExamScore = 79f, topicTitle = "Statistics & Probability", genericSkill = "Problem Solving"),
      Assessment(studentId = 2, subjectId = 11, curriculumLevel = "LOWER_SECONDARY", term = "TERM_3", year = 2026, aoiScore = 3.0f, aoiMaxScore = 3.0f, endOfTermExamScore = 95f, topicTitle = "Literature Analysis", genericSkill = "Communication"),

      // Primary (P.7) — Kizza Brian (studentId = 101) across Term 1, Term 2, Term 3 (20% AoI / continuous + 80% Exam)
      Assessment(studentId = 101, subjectId = 1, curriculumLevel = "PRIMARY", term = "TERM_1", year = 2026, aoiScore = 2.7f, aoiMaxScore = 3.0f, endOfTermExamScore = 92f, topicTitle = "Fractions & Ratios"),
      Assessment(studentId = 101, subjectId = 2, curriculumLevel = "PRIMARY", term = "TERM_1", year = 2026, aoiScore = 2.6f, aoiMaxScore = 3.0f, endOfTermExamScore = 86f, topicTitle = "Comprehension & Grammar"),
      Assessment(studentId = 101, subjectId = 3, curriculumLevel = "PRIMARY", term = "TERM_1", year = 2026, aoiScore = 2.8f, aoiMaxScore = 3.0f, endOfTermExamScore = 90f, topicTitle = "Simple Machines"),
      Assessment(studentId = 101, subjectId = 4, curriculumLevel = "PRIMARY", term = "TERM_1", year = 2026, aoiScore = 2.5f, aoiMaxScore = 3.0f, endOfTermExamScore = 84f, topicTitle = "East African Geography"),

      Assessment(studentId = 101, subjectId = 1, curriculumLevel = "PRIMARY", term = "TERM_2", year = 2026, aoiScore = 2.8f, aoiMaxScore = 3.0f, endOfTermExamScore = 94f, topicTitle = "Geometry & Measures"),
      Assessment(studentId = 101, subjectId = 2, curriculumLevel = "PRIMARY", term = "TERM_2", year = 2026, aoiScore = 2.7f, aoiMaxScore = 3.0f, endOfTermExamScore = 88f, topicTitle = "Creative Writing"),

      Assessment(studentId = 101, subjectId = 1, curriculumLevel = "PRIMARY", term = "TERM_3", year = 2026, aoiScore = 2.9f, aoiMaxScore = 3.0f, endOfTermExamScore = 96f, topicTitle = "PLE Mock Integration"),
      Assessment(studentId = 101, subjectId = 2, curriculumLevel = "PRIMARY", term = "TERM_3", year = 2026, aoiScore = 2.8f, aoiMaxScore = 3.0f, endOfTermExamScore = 91f, topicTitle = "PLE Mock English"),

      // Primary (P.7) — Nabatanzi Joan (studentId = 102) across Term 1, Term 2, Term 3
      Assessment(studentId = 102, subjectId = 1, curriculumLevel = "PRIMARY", term = "TERM_1", year = 2026, aoiScore = 2.3f, aoiMaxScore = 3.0f, endOfTermExamScore = 78f, topicTitle = "Fractions & Ratios"),
      Assessment(studentId = 102, subjectId = 2, curriculumLevel = "PRIMARY", term = "TERM_1", year = 2026, aoiScore = 2.8f, aoiMaxScore = 3.0f, endOfTermExamScore = 94f, topicTitle = "Comprehension & Grammar"),
      Assessment(studentId = 102, subjectId = 1, curriculumLevel = "PRIMARY", term = "TERM_2", year = 2026, aoiScore = 2.5f, aoiMaxScore = 3.0f, endOfTermExamScore = 82f, topicTitle = "Geometry & Measures"),
      Assessment(studentId = 102, subjectId = 2, curriculumLevel = "PRIMARY", term = "TERM_2", year = 2026, aoiScore = 2.9f, aoiMaxScore = 3.0f, endOfTermExamScore = 95f, topicTitle = "Creative Writing"),
      Assessment(studentId = 102, subjectId = 1, curriculumLevel = "PRIMARY", term = "TERM_3", year = 2026, aoiScore = 2.6f, aoiMaxScore = 3.0f, endOfTermExamScore = 85f, topicTitle = "PLE Mock Integration"),
      Assessment(studentId = 102, subjectId = 2, curriculumLevel = "PRIMARY", term = "TERM_3", year = 2026, aoiScore = 2.9f, aoiMaxScore = 3.0f, endOfTermExamScore = 96f, topicTitle = "PLE Mock English")
    )
  }
}
