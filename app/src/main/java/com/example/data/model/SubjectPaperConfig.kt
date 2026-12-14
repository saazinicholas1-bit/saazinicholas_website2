package com.example.data.model

/**
 * Model representing an individual examination or continuous paper under a subject.
 * Example for Lower Secondary Physics:
 * - Paper 1: Theory & Concepts (Max 100, Weight 60%)
 * - Paper 2: Practical Experimentation (Max 100, Weight 40%)
 * Combined Exam Total: 60% + 40% = 100%
 */
data class SubjectPaperConfig(
    val paperNumber: Int,
    val name: String,
    val maxMarks: Double = 100.0,
    val weightPercent: Double = 50.0, // Weight towards the subject's overall examination mark
    val isCompulsory: Boolean = true,
    val passMark: Double = 50.0
) {
    /**
     * Compact serializable string format:
     * "P1:Theory & Concepts:100:60.0"
     */
    fun toSerializedString(): String {
        return "P$paperNumber:$name:${maxMarks.toInt()}:${weightPercent}"
    }

    companion object {
        /**
         * Parses format: "P1:Theory:100:60|P2:Practical:100:40"
         */
        fun parseListFromString(raw: String): List<SubjectPaperConfig> {
            if (raw.isBlank()) return emptyList()
            val list = mutableListOf<SubjectPaperConfig>()
            val tokens = raw.split("|")
            for (token in tokens) {
                val parts = token.trim().split(":")
                if (parts.size >= 2) {
                    val pNumStr = parts[0].replace("P", "", ignoreCase = true).trim()
                    val pNum = pNumStr.toIntOrNull() ?: (list.size + 1)
                    val pName = parts[1].trim()
                    val maxMarks = if (parts.size >= 3) parts[2].toDoubleOrNull() ?: 100.0 else 100.0
                    val weight = if (parts.size >= 4) parts[3].replace("%", "").toDoubleOrNull() ?: 50.0 else 50.0
                    list.add(
                        SubjectPaperConfig(
                            paperNumber = pNum,
                            name = pName,
                            maxMarks = maxMarks,
                            weightPercent = weight
                        )
                    )
                }
            }
            return list
        }

        fun serializeListToString(papers: List<SubjectPaperConfig>): String {
            return papers.joinToString("|") { it.toSerializedString() }
        }

        /**
         * Returns default papers based on subject code and educational level
         */
        fun getDefaultPapersForSubject(code: String, level: String): List<SubjectPaperConfig> {
            return when {
                code.startsWith("PHY") || code.startsWith("CHE") || code.startsWith("BIO") -> listOf(
                    SubjectPaperConfig(1, "Paper 1 (Theory)", 100.0, 60.0),
                    SubjectPaperConfig(2, "Paper 2 (Practical)", 100.0, 40.0)
                )
                code.startsWith("MTC") -> listOf(
                    SubjectPaperConfig(1, "Paper 1 (Core Concepts)", 100.0, 60.0),
                    SubjectPaperConfig(2, "Paper 2 (Applied Mathematics)", 100.0, 40.0)
                )
                code.startsWith("ENG") -> listOf(
                    SubjectPaperConfig(1, "Paper 1 (Grammar & Composition)", 100.0, 50.0),
                    SubjectPaperConfig(2, "Paper 2 (Literature in English)", 100.0, 50.0)
                )
                code.startsWith("GEO") -> listOf(
                    SubjectPaperConfig(1, "Paper 1 (Mapwork & Physical)", 100.0, 50.0),
                    SubjectPaperConfig(2, "Paper 2 (Regional Geography)", 100.0, 50.0)
                )
                code.startsWith("ICT") -> listOf(
                    SubjectPaperConfig(1, "Paper 1 (Theory & Concepts)", 100.0, 40.0),
                    SubjectPaperConfig(2, "Paper 2 (Hands-on Practical)", 100.0, 60.0)
                )
                level == "PRIMARY" -> listOf(
                    SubjectPaperConfig(1, "Section A & B Examination", 100.0, 100.0)
                )
                else -> listOf(
                    SubjectPaperConfig(1, "Paper 1", 100.0, 100.0)
                )
            }
        }
    }
}
