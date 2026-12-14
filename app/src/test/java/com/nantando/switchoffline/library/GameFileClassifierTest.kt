package com.nantando.switchoffline.library

import org.junit.Assert.assertEquals
import org.junit.Test

class GameFileClassifierTest {
    @Test
    fun recognizesCandidateExtensionsWithoutClaimingValidation() {
        listOf("game.nsp", "GAME.XCI", "game.nsz", "game.xcz").forEach { name ->
            assertEquals(
                GameFileAssessment.CANDIDATE_EXTENSION_UNVERIFIED,
                GameFileClassifier.assess(name),
            )
        }
    }

    @Test
    fun rejectsUnknownAndMissingExtensions() {
        listOf("game.zip", "game", ".").forEach { name ->
            assertEquals(
                GameFileAssessment.UNSUPPORTED_EXTENSION,
                GameFileClassifier.assess(name),
            )
        }
    }
}
