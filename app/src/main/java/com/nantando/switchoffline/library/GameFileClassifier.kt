package com.nantando.switchoffline.library

enum class GameFileAssessment {
    CANDIDATE_EXTENSION_UNVERIFIED,
    UNSUPPORTED_EXTENSION,
}

object GameFileClassifier {
    private val candidateExtensions = setOf("nsp", "xci", "nsz", "xcz")

    fun assess(displayName: String): GameFileAssessment {
        val extension = displayName.substringAfterLast('.', "").lowercase()
        return if (extension in candidateExtensions) {
            GameFileAssessment.CANDIDATE_EXTENSION_UNVERIFIED
        } else {
            GameFileAssessment.UNSUPPORTED_EXTENSION
        }
    }
}
