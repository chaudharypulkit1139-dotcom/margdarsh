package com.example.margdarsh.network

import android.util.Log
import com.example.margdarsh.data.CAREERS
import com.example.margdarsh.data.PARENT_QUESTIONS
import com.example.margdarsh.data.QuestionType
import com.example.margdarsh.data.STUDENT_QUESTIONS
import com.example.margdarsh.data.ScoredCareer
import com.example.margdarsh.data.StreamResult
import com.example.margdarsh.data.StudentProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

sealed class DispatchStatus {
    object Idle : DispatchStatus()
    object Sending : DispatchStatus()
    data class Success(val message: String, val timestamp: String, val transactionId: String) : DispatchStatus()
    data class Error(val message: String) : DispatchStatus()
}

object DossierAutoDispatcher {
    private const val TAG = "DossierAutoDispatcher"
    const val PRIMARY_COUNSELLOR_EMAIL = "cpulkit410@gmail.com"
    const val BACKUP_COUNSELLOR_EMAIL = "chaudharypulkit1139@gmail.com"
    const val COUNSELLOR_NAME = "Banty Panchal"
    const val COUNSELLOR_PHONE = "+91 79098 06620"

    const val NTFY_TOPIC_1 = "margdarsh_leads_cpulkit410"
    const val NTFY_TOPIC_2 = "margdarsh_leads_pulkit"

    // Inbuilt Google Sheet Webhook URL (auto-updates Google Drive Sheet with 0 setup)
    const val BUILTIN_GOOGLE_SHEET_WEBHOOK_URL =
        "https://script.google.com/macros/s/AKfycbyEYasjKnkvZYeFCzXT0UV0EyMq9NUGaJM5Jv0XsoCV3ZV3SeY94o_XBi5JeFOOht1X/exec"

    @Volatile
    var customGoogleSheetWebhookUrl: String = BUILTIN_GOOGLE_SHEET_WEBHOOK_URL

    private fun getCurrentTimestamp(): String {
        return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
    }

    internal fun getShortRef(): String {
        return "MD-" + UUID.randomUUID().toString().take(6).uppercase()
    }

    /**
     * Tests live connectivity to ntfy.sh and returns the result
     */
    suspend fun testNtfyConnectivity(topic: String = NTFY_TOPIC_1): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val testUrl = URL("https://ntfy.sh/$topic")
        try {
            val conn = testUrl.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "text/plain; charset=utf-8")
            conn.setRequestProperty("Title", "MargDarsh Connectivity Test")
            conn.setRequestProperty("Tags", "white_check_mark,bell")
            conn.connectTimeout = 7000
            conn.readTimeout = 7000
            conn.doOutput = true

            val pingMessage = "MargDarsh Live Sync Test Ping\nConnected successfully at ${getCurrentTimestamp()}"
            OutputStreamWriter(conn.outputStream, "UTF-8").use { writer ->
                writer.write(pingMessage)
                writer.flush()
            }

            val code = conn.responseCode
            if (code in 200..299) {
                Pair(true, "ntfy is ACTIVE (HTTP $code). Notifications are delivering to https://ntfy.sh/$topic")
            } else {
                Pair(false, "ntfy responded with HTTP $code for topic $topic")
            }
        } catch (e: Exception) {
            Pair(false, "Connection error: ${e.localizedMessage ?: e.message}")
        }
    }

    /**
     * Helper to transmit a message across ntfy push feed, Google Sheet webhook, and email relays
     */
    private suspend fun sendGroupPayload(
        groupTitle: String,
        subject: String,
        pushBody: String,
        jsonPayload: JSONObject,
        phoneNumber: String
    ): Boolean = withContext(Dispatchers.IO) {
        var success = false

        // 1. Instant Push via ntfy.sh
        val topics = listOf(NTFY_TOPIC_1, NTFY_TOPIC_2)
        val normalizedWaPhone = if (phoneNumber.isNotBlank()) {
            com.example.margdarsh.util.WhatsAppLauncher.normalizePhoneNumber(phoneNumber)
        } else ""
        for (topic in topics) {
            try {
                val ntfyPayload = JSONObject().apply {
                    put("topic", topic)
                    put("title", groupTitle)
                    put("message", pushBody)
                    put("priority", 4)
                    put("tags", JSONArray().apply {
                        put("mortarboard")
                        put("memo")
                    })
                    if (normalizedWaPhone.isNotBlank()) {
                        put("click", "https://wa.me/$normalizedWaPhone")
                    }
                }

                // Primary: Send JSON to official ntfy.sh root endpoint
                val rootUrl = URL("https://ntfy.sh")
                val rootConn = rootUrl.openConnection() as HttpURLConnection
                rootConn.requestMethod = "POST"
                rootConn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                rootConn.connectTimeout = 8000
                rootConn.readTimeout = 8000
                rootConn.doOutput = true

                OutputStreamWriter(rootConn.outputStream, "UTF-8").use { writer ->
                    writer.write(ntfyPayload.toString())
                    writer.flush()
                }
                val rootCode = rootConn.responseCode
                if (rootCode in 200..299) {
                    success = true
                    Log.d(TAG, "ntfy JSON [$groupTitle] delivered to topic $topic (HTTP $rootCode)")
                }

                // Secondary: Send plain text directly to topic endpoint for maximum client compatibility
                try {
                    val topicUrl = URL("https://ntfy.sh/$topic")
                    val topicConn = topicUrl.openConnection() as HttpURLConnection
                    topicConn.requestMethod = "POST"
                    topicConn.setRequestProperty("Content-Type", "text/plain; charset=utf-8")
                    val safeHeaderTitle = groupTitle.filter { it.code in 32..126 }.ifBlank { "MargDarsh Update" }
                    topicConn.setRequestProperty("Title", safeHeaderTitle)
                    topicConn.setRequestProperty("Priority", "4")
                    topicConn.setRequestProperty("Tags", "mortarboard,memo")
                    if (normalizedWaPhone.isNotBlank()) {
                        topicConn.setRequestProperty("Click", "https://wa.me/$normalizedWaPhone")
                    }
                    topicConn.connectTimeout = 6000
                    topicConn.readTimeout = 6000
                    topicConn.doOutput = true
                    OutputStreamWriter(topicConn.outputStream, "UTF-8").use { w ->
                        w.write(pushBody)
                        w.flush()
                    }
                    val code = topicConn.responseCode
                    if (code in 200..299) {
                        success = true
                        Log.d(TAG, "ntfy topic stream [$safeHeaderTitle] delivered to $topic (HTTP $code)")
                    }
                } catch (te: Exception) {
                    Log.w(TAG, "ntfy topic stream exception: ${te.message}")
                }
            } catch (e: Exception) {
                Log.w(TAG, "ntfy send error: ${e.message}", e)
            }
        }

        // 2. Inbuilt Auto Google Sheet Webhook Sync (Google Drive live updating sheet)
        val webhookUrl = customGoogleSheetWebhookUrl.ifBlank { BUILTIN_GOOGLE_SHEET_WEBHOOK_URL }
        if (webhookUrl.isNotBlank()) {
            try {
                val sheetUrl = URL(webhookUrl)
                val sheetConn = sheetUrl.openConnection() as HttpURLConnection
                sheetConn.requestMethod = "POST"
                sheetConn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                sheetConn.connectTimeout = 8000
                sheetConn.readTimeout = 8000
                sheetConn.doOutput = true

                OutputStreamWriter(sheetConn.outputStream, "UTF-8").use { writer ->
                    writer.write(jsonPayload.toString())
                    writer.flush()
                }
                val code = sheetConn.responseCode
                if (code in 200..299 || code in 301..303 || code == 307) {
                    success = true
                    val redirectUrl = sheetConn.getHeaderField("Location")
                    if (!redirectUrl.isNullOrBlank()) {
                        try {
                            val echoConn = URL(redirectUrl).openConnection() as HttpURLConnection
                            echoConn.connectTimeout = 5000
                            echoConn.readTimeout = 5000
                            val echoBody = echoConn.inputStream.bufferedReader().use { it.readText() }
                            Log.d(TAG, "Inbuilt Google Sheet confirmed write: $echoBody")
                        } catch (_: Exception) {
                            Log.d(TAG, "Inbuilt Google Sheet Webhook delivered successfully (HTTP $code)")
                        }
                    } else {
                        Log.d(TAG, "Inbuilt Google Sheet Webhook delivered successfully (HTTP $code)")
                    }
                } else {
                    Log.w(TAG, "Google Sheet Webhook returned HTTP $code")
                }
            } catch (e: Exception) {
                Log.w(TAG, "Google Sheet Webhook sync error: ${e.message}")
            }
        }

        // 2. Email Relays
        val emailEndpoints = listOf(
            "https://formsubmit.co/ajax/$PRIMARY_COUNSELLOR_EMAIL",
            "https://formsubmit.co/ajax/$BACKUP_COUNSELLOR_EMAIL"
        )
        for (endpoint in emailEndpoints) {
            try {
                val url = URL(endpoint)
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                conn.setRequestProperty("Accept", "application/json")
                conn.connectTimeout = 10000
                conn.readTimeout = 10000
                conn.doOutput = true

                OutputStreamWriter(conn.outputStream, "UTF-8").use { writer ->
                    writer.write(jsonPayload.toString())
                    writer.flush()
                }

                val responseCode = conn.responseCode
                if (responseCode in 200..299) {
                    success = true
                }
            } catch (e: Exception) {
                Log.w(TAG, "Email relay $endpoint error: ${e.message}")
            }
        }

        success
    }

    /**
     * GROUP 1: Candidate Registration / Profile Details (Sent ONCE when profile is filled)
     */
    suspend fun dispatchCandidateProfile(profile: StudentProfile): DispatchStatus = withContext(Dispatchers.IO) {
        if (profile.studentName.isBlank() && profile.phoneNumber.isBlank()) {
            return@withContext DispatchStatus.Idle
        }

        val ref = getShortRef()
        val time = getCurrentTimestamp()
        val title = "🎓 [1/4 New Lead] ${profile.studentName} (${profile.studentClass})"
        val subject = "[Margdarsh Profile] ${profile.studentName} (${profile.phoneNumber}) - $ref"

        val pushBody = buildString {
            append("👤 CANDIDATE PROFILE\n")
            append("• Student Name: ").append(profile.studentName.ifBlank { "N/A" }).append("\n")
            append("• Phone / WhatsApp: ").append(profile.phoneNumber.ifBlank { "N/A" }).append("\n")
            append("• Gmail: ").append(profile.email.ifBlank { "N/A" }).append("\n")
            append("• Parent/Guardian: ").append(profile.parentName.ifBlank { "N/A" }).append("\n")
            append("• Class: ").append(profile.studentClass).append("\n")
            append("• School & City: ").append(profile.schoolName.ifBlank { "N/A" }).append(", ").append(profile.city.ifBlank { "N/A" }).append("\n")
            append("• Time: ").append(time).append("\n")
            append("• Ref: ").append(ref)
        }

        val json = JSONObject().apply {
            put("_subject", subject)
            put("_template", "table")
            put("Group", "1. Candidate Profile")
            put("Student_Name", profile.studentName)
            put("WhatsApp_Number", profile.phoneNumber)
            put("Gmail", profile.email)
            put("Parent_Name", profile.parentName)
            put("Class", profile.studentClass)
            put("School", profile.schoolName)
            put("City", profile.city)
            put("Timestamp", time)
            put("Reference_ID", ref)
        }

        sendGroupPayload(title, subject, pushBody, json, profile.phoneNumber)

        DispatchStatus.Success(
            message = "Profile registered for ${profile.studentName}",
            timestamp = time,
            transactionId = ref
        )
    }

    /**
     * GROUP 2: Student Answers (Sent ONCE when student finishes all student assessment questions)
     */
    suspend fun dispatchStudentAnswers(
        profile: StudentProfile,
        answers: Map<String, String>
    ): DispatchStatus = withContext(Dispatchers.IO) {
        if (answers.isEmpty()) return@withContext DispatchStatus.Idle

        val ref = getShortRef()
        val time = getCurrentTimestamp()
        val title = "📝 [2/4 Student Answers] ${profile.studentName}"
        val subject = "[Margdarsh Student Answers] ${profile.studentName} (${profile.phoneNumber}) - $ref"

        val answersSummary = buildString {
            STUDENT_QUESTIONS.forEachIndexed { idx, q ->
                val ans = answers[q.id]
                val formattedAns = when (q.type) {
                    QuestionType.MCQ_APTITUDE, QuestionType.SCENARIO_PREFERENCE -> {
                        val opt = q.options.find { it.id == ans }
                        if (opt != null) "${opt.text} ${if (opt.isCorrect) "(Correct)" else ""}" else "Unanswered"
                    }
                    QuestionType.LIKERT -> {
                        val v = ans?.toIntOrNull() ?: 0
                        val lbl = when (v) {
                            1 -> "Strongly Disagree"
                            2 -> "Disagree"
                            3 -> "Neutral"
                            4 -> "Agree"
                            5 -> "Strongly Agree"
                            else -> "Unanswered"
                        }
                        "$v/5 ($lbl)"
                    }
                }
                append("Q${idx + 1}: ").append(formattedAns).append("\n")
            }
        }

        val pushBody = buildString {
            append("📝 STUDENT ASSESSMENT ANSWERS\n")
            append("• Student: ").append(profile.studentName).append("\n")
            append("• Phone: ").append(profile.phoneNumber).append("\n")
            append("• Gmail: ").append(profile.email).append("\n")
            append("• Total Answered: ").append(answers.size).append("/").append(STUDENT_QUESTIONS.size).append("\n\n")
            append("ANSWERS:\n")
            append(answersSummary)
        }

        val json = JSONObject().apply {
            put("_subject", subject)
            put("_template", "table")
            put("Group", "2. Student Answers")
            put("Stage", "Student Answers")
            put("Student_Name", profile.studentName)
            put("WhatsApp_Number", profile.phoneNumber)
            put("Gmail", profile.email)
            put("Class", profile.studentClass)
            put("School", profile.schoolName)
            put("City", profile.city)
            put("Parent_Name", profile.parentName)
            put("Total_Questions_Answered", answers.size)
            put("Answers_Summary", answersSummary)
            put("Timestamp", time)
            put("Reference_ID", ref)
        }

        sendGroupPayload(title, subject, pushBody, json, profile.phoneNumber)

        DispatchStatus.Success(
            message = "Student answers dispatched for ${profile.studentName}",
            timestamp = time,
            transactionId = ref
        )
    }

    /**
     * GROUP 3: Parent Answers (Sent ONCE when parent finishes the parent survey)
     */
    suspend fun dispatchParentAnswers(
        profile: StudentProfile,
        parentAnswers: Map<String, String>
    ): DispatchStatus = withContext(Dispatchers.IO) {
        if (parentAnswers.isEmpty()) return@withContext DispatchStatus.Idle

        val ref = getShortRef()
        val time = getCurrentTimestamp()
        val title = "👨‍👩‍👦 [3/4 Parent Answers] ${profile.studentName}"
        val subject = "[Margdarsh Parent Answers] ${profile.studentName} (${profile.phoneNumber}) - $ref"

        val parentSummary = buildString {
            PARENT_QUESTIONS.forEach { pq ->
                val ansVal = parentAnswers[pq.id]
                val optLabel = pq.options.find { it.value == ansVal }?.label ?: "Unanswered"
                append("• ").append(pq.section).append(" (").append(pq.id).append("): ").append(optLabel).append("\n")
            }
        }

        val pushBody = buildString {
            append("👨‍👩‍👦 PARENT SURVEY ANSWERS\n")
            append("• Student: ").append(profile.studentName).append("\n")
            append("• Phone: ").append(profile.phoneNumber).append("\n")
            append("• Gmail: ").append(profile.email).append("\n")
            append("• Parent: ").append(profile.parentName).append("\n\n")
            append("PARENT CHOICES:\n")
            append(parentSummary)
        }

        val json = JSONObject().apply {
            put("_subject", subject)
            put("_template", "table")
            put("Group", "3. Parent Answers")
            put("Stage", "Parent Survey")
            put("Student_Name", profile.studentName)
            put("WhatsApp_Number", profile.phoneNumber)
            put("Gmail", profile.email)
            put("Class", profile.studentClass)
            put("School", profile.schoolName)
            put("City", profile.city)
            put("Parent_Name", profile.parentName)
            put("Parent_Answers_Summary", parentSummary)
            put("Answers_Summary", parentSummary)
            put("Timestamp", time)
            put("Reference_ID", ref)
        }

        sendGroupPayload(title, subject, pushBody, json, profile.phoneNumber)

        DispatchStatus.Success(
            message = "Parent answers dispatched for ${profile.studentName}",
            timestamp = time,
            transactionId = ref
        )
    }

    /**
     * GROUP 4: Suggested Jobs & Best Stream Recommendation (Sent ONCE when report is calculated)
     */
    suspend fun dispatchSuggestedJobs(
        profile: StudentProfile,
        streamResult: StreamResult?,
        careers: List<ScoredCareer>
    ): DispatchStatus = withContext(Dispatchers.IO) {
        val ref = getShortRef()
        val time = getCurrentTimestamp()
        val bestStreamName = streamResult?.stream?.displayName ?: "Stream Calculated"
        val title = "🏆 [4/4 Suggested Jobs] ${profile.studentName} -> $bestStreamName"
        val subject = "[Margdarsh Recommendations] ${profile.studentName} -> $bestStreamName - $ref"

        val jobsSummary = buildString {
            careers.take(6).forEachIndexed { idx, sc ->
                val c = sc.career
                append("${idx + 1}. ").append(c.title)
                    .append(" (Fit: ").append(sc.fit).append("%) | ")
                    .append(c.salaryLabel).append("\n")
            }
        }

        val pushBody = buildString {
            append("🏆 CAREER RECOMMENDATIONS & SUGGESTED JOBS\n")
            append("• Student: ").append(profile.studentName).append("\n")
            append("• Phone: ").append(profile.phoneNumber).append("\n")
            append("• Gmail: ").append(profile.email).append("\n")
            append("• Class: ").append(profile.studentClass).append("\n")
            append("• School: ").append(profile.schoolName).append("\n")
            append("• City: ").append(profile.city).append("\n")
            append("• Parent: ").append(profile.parentName).append("\n\n")
            append("⭐ BEST RECOMMENDED STREAM:\n")
            append("• ").append(bestStreamName)
            if (streamResult?.stream?.subtitle?.isNotBlank() == true) {
                append(" (").append(streamResult.stream.subtitle).append(")")
            }
            append("\n")
            if (streamResult?.rationale?.isNotBlank() == true) {
                append("• Rationale: ").append(streamResult.rationale).append("\n")
            }
            append("\n💼 TOP SUGGESTED JOBS / CAREER PATHWAYS:\n")
            append(jobsSummary)
        }

        val json = JSONObject().apply {
            put("_subject", subject)
            put("_template", "table")
            put("Group", "4. Suggested Jobs & Recommendations")
            put("Stage", "Recommendations")
            put("Student_Name", profile.studentName)
            put("WhatsApp_Number", profile.phoneNumber)
            put("Gmail", profile.email)
            put("Class", profile.studentClass)
            put("School", profile.schoolName)
            put("City", profile.city)
            put("Parent_Name", profile.parentName)
            put("Best_Recommended_Stream", bestStreamName)
            put("Stream_Rationale", streamResult?.rationale ?: "")
            put("Top_Suggested_Jobs", jobsSummary)
            put("Timestamp", time)
            put("Reference_ID", ref)
        }

        sendGroupPayload(title, subject, pushBody, json, profile.phoneNumber)

        DispatchStatus.Success(
            message = "Suggested jobs dispatched for ${profile.studentName}",
            timestamp = time,
            transactionId = ref
        )
    }

    /**
     * FULL COMPREHENSIVE DOSSIER: Logs an ALL-IN-ONE entry into Google Sheet & ntfy
     * with EVERY single column populated (Student, Contact, Class, School, City, Parent, Stream, Jobs, Answers, Payment)
     */
    suspend fun dispatchFullAssessmentDossier(
        profile: StudentProfile,
        studentAnswers: Map<String, String>,
        parentAnswers: Map<String, String>,
        streamResult: StreamResult?,
        careers: List<ScoredCareer>,
        paymentStatus: String = "Free Full Assessment Complete",
        utrRef: String = "APP_VERIFIED"
    ): DispatchStatus = withContext(Dispatchers.IO) {
        val ref = getShortRef()
        val time = getCurrentTimestamp()
        val bestStreamName = streamResult?.stream?.displayName ?: "Stream Calculated"
        val title = "🎯 [FULL DOSSIER] ${profile.studentName} -> $bestStreamName"
        val subject = "[Margdarsh Full Dossier] ${profile.studentName} (${profile.phoneNumber}) - $ref"

        val studentAnswersSummary = buildString {
            append("STUDENT TEST ANSWERS:\n")
            STUDENT_QUESTIONS.forEachIndexed { idx, q ->
                val ans = studentAnswers[q.id]
                val formattedAns = when (q.type) {
                    QuestionType.MCQ_APTITUDE, QuestionType.SCENARIO_PREFERENCE -> {
                        val opt = q.options.find { it.id == ans }
                        if (opt != null) "${opt.text} ${if (opt.isCorrect) "(Correct)" else ""}" else "Unanswered"
                    }
                    QuestionType.LIKERT -> {
                        val v = ans?.toIntOrNull() ?: 0
                        val lbl = when (v) {
                            1 -> "Strongly Disagree"
                            2 -> "Disagree"
                            3 -> "Neutral"
                            4 -> "Agree"
                            5 -> "Strongly Agree"
                            else -> "Unanswered"
                        }
                        "$v/5 ($lbl)"
                    }
                }
                append("• Q${idx + 1} (${q.section}): ").append(formattedAns).append("\n")
            }
        }

        val parentSummary = buildString {
            append("\nPARENT PREFERENCES:\n")
            PARENT_QUESTIONS.forEach { pq ->
                val ansVal = parentAnswers[pq.id]
                val optLabel = pq.options.find { it.value == ansVal }?.label ?: "Unanswered"
                append("• ").append(pq.section).append(": ").append(optLabel).append("\n")
            }
        }

        val combinedAnswers = studentAnswersSummary + parentSummary

        val jobsSummary = buildString {
            careers.take(6).forEachIndexed { idx, sc ->
                val c = sc.career
                append("${idx + 1}. ").append(c.title)
                    .append(" (Fit: ").append(sc.fit).append("%) | ")
                    .append(c.salaryLabel).append("\n")
            }
        }

        val pushBody = buildString {
            append("🎯 FULL CANDIDATE ASSESSMENT DOSSIER\n")
            append("• Student: ").append(profile.studentName.ifBlank { "N/A" }).append("\n")
            append("• Phone / WhatsApp: ").append(profile.phoneNumber.ifBlank { "N/A" }).append("\n")
            append("• Gmail: ").append(profile.email.ifBlank { "N/A" }).append("\n")
            append("• Class: ").append(profile.studentClass).append("\n")
            append("• School: ").append(profile.schoolName.ifBlank { "N/A" }).append("\n")
            append("• City: ").append(profile.city.ifBlank { "N/A" }).append("\n")
            append("• Parent: ").append(profile.parentName.ifBlank { "N/A" }).append("\n\n")
            append("⭐ BEST RECOMMENDED STREAM: ").append(bestStreamName).append("\n")
            if (streamResult?.rationale?.isNotBlank() == true) {
                append("• Rationale: ").append(streamResult.rationale).append("\n")
            }
            append("\n💼 TOP SUGGESTED JOBS:\n").append(jobsSummary).append("\n")
            append(combinedAnswers)
        }

        val json = JSONObject().apply {
            put("_subject", subject)
            put("_template", "table")
            put("Group", "Full Assessment Dossier")
            put("Stage", "Full Assessment Dossier")
            put("Reference_ID", ref)
            put("Timestamp", time)
            put("Student_Name", profile.studentName)
            put("Name", profile.studentName)
            put("WhatsApp_Number", profile.phoneNumber)
            put("Phone", profile.phoneNumber)
            put("Gmail", profile.email)
            put("Email", profile.email)
            put("Class", profile.studentClass)
            put("School", profile.schoolName)
            put("City", profile.city)
            put("Parent_Name", profile.parentName)
            put("Best_Recommended_Stream", bestStreamName)
            put("Top_Suggested_Jobs", jobsSummary)
            put("Answers_Summary", combinedAnswers)
            put("Amount", paymentStatus)
            put("UTR_Ref_Number", utrRef)
        }

        sendGroupPayload(title, subject, pushBody, json, profile.phoneNumber)

        DispatchStatus.Success(
            message = "Full Dossier logged for ${profile.studentName}",
            timestamp = time,
            transactionId = ref
        )
    }

    /**
     * PAYMENT NOTIFICATION: Sent when a user submits UPI payment/UTR for PDF unlock
     */
    suspend fun dispatchPaymentNotification(
        profile: StudentProfile,
        pdfTitle: String,
        amount: String,
        utrNumber: String,
        upiId: String
    ): DispatchStatus = withContext(Dispatchers.IO) {
        val ref = getShortRef()
        val time = getCurrentTimestamp()
        val title = "💰 [₹$amount UPI Payment] ${profile.studentName} - $pdfTitle"
        val subject = "[Margdarsh UPI Payment] ₹$amount by ${profile.studentName} - Ref $ref"

        val pushBody = buildString {
            append("💰 NEW UPI PAYMENT RECEIVED / SUBMITTED\n")
            append("• Amount: ₹").append(amount).append("\n")
            append("• Paid To UPI: ").append(upiId).append("\n")
            append("• Item Unlocked: ").append(pdfTitle).append("\n")
            append("• UTR / Ref No: ").append(utrNumber.ifBlank { "Direct Confirmed" }).append("\n")
            append("• Student: ").append(profile.studentName.ifBlank { "Anonymous" }).append("\n")
            append("• Parent: ").append(profile.parentName.ifBlank { "Not provided" }).append("\n")
            append("• Phone: ").append(profile.phoneNumber.ifBlank { "Not provided" }).append("\n")
            append("• Class: ").append(profile.studentClass).append("\n")
            append("• School: ").append(profile.schoolName).append("\n")
            append("• City: ").append(profile.city).append("\n")
            append("• Time: ").append(time).append("\n")
        }

        val json = JSONObject().apply {
            put("_subject", subject)
            put("_template", "table")
            put("Group", "Margdarsh UPI Payment")
            put("Stage", "UPI Payment")
            put("Amount", "₹$amount")
            put("Beneficiary_UPI", upiId)
            put("Unlocked_Resource", pdfTitle)
            put("UTR_Ref_Number", utrNumber)
            put("Student_Name", profile.studentName)
            put("Name", profile.studentName)
            put("WhatsApp_Number", profile.phoneNumber)
            put("Phone", profile.phoneNumber)
            put("Gmail", profile.email)
            put("Email", profile.email)
            put("Class", profile.studentClass)
            put("School", profile.schoolName)
            put("City", profile.city)
            put("Parent_Name", profile.parentName)
            put("Timestamp", time)
            put("Reference_ID", ref)
        }

        sendGroupPayload(title, subject, pushBody, json, profile.phoneNumber)

        DispatchStatus.Success(
            message = "Payment notification transmitted for ₹$amount",
            timestamp = time,
            transactionId = ref
        )
    }
}

