package com.example.margdarsh

import com.example.margdarsh.data.AssessmentEngine
import com.example.margdarsh.data.LOCKED_PARENT_RESOURCES
import com.example.margdarsh.data.PARENT_QUESTIONS
import com.example.margdarsh.data.STUDENT_QUESTIONS
import com.example.margdarsh.data.StudentProfile
import com.example.margdarsh.data.TraitKey
import com.example.margdarsh.network.DossierAutoDispatcher
import com.example.margdarsh.util.WhatsAppLauncher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MargdarshCoreTest {

    @Test
    fun testBuiltinGoogleSheetWebhookUrlConfigured() {
        val expectedUrl = "https://script.google.com/macros/s/AKfycbyEYasjKnkvZYeFCzXT0UV0EyMq9NUGaJM5Jv0XsoCV3ZV3SeY94o_XBi5JeFOOht1X/exec"
        assertEquals(expectedUrl, DossierAutoDispatcher.BUILTIN_GOOGLE_SHEET_WEBHOOK_URL)
        assertEquals(expectedUrl, DossierAutoDispatcher.customGoogleSheetWebhookUrl)
    }

    @Test
    fun testStudentQuestionsAndParentQuestionsExist() {
        assertTrue("Student questions list should not be empty", STUDENT_QUESTIONS.isNotEmpty())
        assertTrue("Parent questions list should not be empty", PARENT_QUESTIONS.isNotEmpty())
    }

    @Test
    fun testTraitScoringWithEmptyAnswers() {
        val emptyScores = AssessmentEngine.scoreTraits(emptyMap())
        assertEquals(TraitKey.entries.size, emptyScores.size)
        emptyScores.values.forEach { score ->
            assertTrue("Score $score should be within [15, 99]", score in 15..99)
        }
    }

    @Test
    fun testTraitScoringWithAnswers() {
        val sampleAnswers = mutableMapOf<String, String>()
        STUDENT_QUESTIONS.forEach { q ->
            if (q.options.isNotEmpty()) {
                sampleAnswers[q.id] = q.options.first().id
            } else {
                sampleAnswers[q.id] = "4"
            }
        }
        val scores = AssessmentEngine.scoreTraits(sampleAnswers)
        assertEquals(TraitKey.entries.size, scores.size)
        scores.values.forEach { score ->
            assertTrue("Score $score should be within [15, 99]", score in 15..99)
        }
    }

    @Test
    fun testStreamCalculation() {
        val sampleAnswers = mutableMapOf<String, String>()
        STUDENT_QUESTIONS.forEach { q ->
            if (q.options.isNotEmpty()) {
                sampleAnswers[q.id] = q.options.first().id
            } else {
                sampleAnswers[q.id] = "4"
            }
        }
        val traits = AssessmentEngine.scoreTraits(sampleAnswers)
        val parentChoices = mapOf("budget" to "mid", "calibre" to "top", "relocation" to "india")
        val result = AssessmentEngine.recommendStream(traits, parentChoices)

        assertNotNull("Stream result must not be null", result)
        assertNotNull("Recommended stream must not be null", result.stream)
        assertTrue("Stream display name must not be blank", result.stream.displayName.isNotBlank())
        assertTrue("Rationale must not be blank", result.rationale.isNotBlank())
    }

    @Test
    fun testLockedParentResourcesValid() {
        assertTrue(LOCKED_PARENT_RESOURCES.isNotEmpty())
        LOCKED_PARENT_RESOURCES.forEach { res ->
            assertTrue("Resource ID must not be blank", res.id.isNotBlank())
            assertTrue("Resource title must not be blank", res.title.isNotBlank())
            assertTrue("Pages count must be > 0", res.pagesCount > 0)
            assertTrue("Key takeaways must not be empty", res.keyTakeaways.isNotEmpty())
            assertTrue("Detailed summary must not be blank", res.detailedSummary.isNotBlank())
        }
    }

    @Test
    fun testStudentProfileModel() {
        val profile = StudentProfile(
            studentName = "Rahul Sharma",
            parentName = "Vijay Sharma",
            phoneNumber = "9876543210",
            email = "rahul@example.com",
            studentClass = "Class 10",
            schoolName = "DPS RK Puram",
            city = "New Delhi"
        )
        assertEquals("Rahul Sharma", profile.studentName)
        assertEquals("Vijay Sharma", profile.parentName)
        assertEquals("9876543210", profile.phoneNumber)
        assertEquals("rahul@example.com", profile.email)
        assertEquals("Class 10", profile.studentClass)
        assertEquals("DPS RK Puram", profile.schoolName)
        assertEquals("New Delhi", profile.city)
    }

    @Test
    fun testWhatsAppNumberNormalization() {
        // Standard 10 digit Indian mobile
        assertEquals("919876543210", WhatsAppLauncher.normalizePhoneNumber("9876543210"))

        // Formatted with spaces & +91
        assertEquals("919876543210", WhatsAppLauncher.normalizePhoneNumber("+91 98765 43210"))

        // Formatted with leading 0 (trunk code)
        assertEquals("919876543210", WhatsAppLauncher.normalizePhoneNumber("09876543210"))

        // Already has 91 prefix
        assertEquals("919876543210", WhatsAppLauncher.normalizePhoneNumber("919876543210"))

        // International 0091 prefix
        assertEquals("919876543210", WhatsAppLauncher.normalizePhoneNumber("00919876543210"))

        // Counsellor Dr. Panchal default number
        assertEquals("917909806620", WhatsAppLauncher.normalizePhoneNumber("+91 79098 06620"))
        assertEquals("917909806620", WhatsAppLauncher.normalizePhoneNumber("7909806620"))

        // Blank or empty input should fallback to default counsellor number
        assertEquals(WhatsAppLauncher.DEFAULT_COUNSELLOR_CLEAN, WhatsAppLauncher.normalizePhoneNumber(""))
        assertEquals(WhatsAppLauncher.DEFAULT_COUNSELLOR_CLEAN, WhatsAppLauncher.normalizePhoneNumber("   "))
    }

    @Test
    fun testShortRefFormat() {
        val ref = DossierAutoDispatcher.getShortRef()
        assertTrue("Reference ID must start with MD-", ref.startsWith("MD-"))
        val numberPart = ref.substring(3)
        assertEquals(6, numberPart.length)
    }

    @Test
    fun testCareerScoringReturnsRankedCareers() {
        val traits = AssessmentEngine.scoreTraits(emptyMap())
        val parentChoices = mapOf("budget" to "mid", "relocation" to "india")
        val careers = AssessmentEngine.recommendCareers(traits, parentChoices, com.example.margdarsh.data.Stream.SCIENCE)
        assertTrue("Careers list should not be empty", careers.isNotEmpty())
        for (i in 0 until careers.size - 1) {
            assertTrue("Careers must be sorted in descending fit order", careers[i].fit >= careers[i + 1].fit)
        }
        // First career should be marked as locked top match
        assertTrue(careers.first().isLockedTopMatch)
    }
}
