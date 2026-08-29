package com.example.margdarsh.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.margdarsh.data.AssessmentEngine
import com.example.margdarsh.data.PARENT_QUESTIONS
import com.example.margdarsh.data.STUDENT_QUESTIONS
import com.example.margdarsh.data.QuestionType
import com.example.margdarsh.data.ScoredCareer
import com.example.margdarsh.data.StreamResult
import com.example.margdarsh.data.StudentProfile
import com.example.margdarsh.data.TraitKey
import com.example.margdarsh.network.DispatchStatus
import com.example.margdarsh.network.DossierAutoDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject

data class MargdarshUiState(
    val studentProfile: StudentProfile = StudentProfile(
        studentName = "",
        parentName = "",
        phoneNumber = "",
        email = "",
        studentClass = "Class 10",
        schoolName = "",
        city = ""
    ),
    val isLoggedIn: Boolean = false,
    val showCounsellorReminderDialog: Boolean = false,
    val studentAnswers: Map<String, String> = emptyMap(),
    val currentStudentIndex: Int = 0,
    val parentAnswers: Map<String, String> = emptyMap(),
    val traitScores: Map<TraitKey, Int> = emptyMap(),
    val streamResult: StreamResult? = null,
    val recommendedCareers: List<ScoredCareer> = emptyList(),
    val isStudentDone: Boolean = false,
    val isParentDone: Boolean = false,
    val isReportReady: Boolean = false,
    val isCounsellorDialogVisible: Boolean = false,
    val isProfileSurveyOpen: Boolean = true,
    val hasDispatchedProfile: Boolean = false,
    val hasDispatchedStudentAnswers: Boolean = false,
    val hasDispatchedParentAnswers: Boolean = false,
    val hasDispatchedSuggestedJobs: Boolean = false,
    val dispatchStatus: DispatchStatus = DispatchStatus.Idle
)

class MargdarshViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("margdarsh_user_session", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(MargdarshUiState())
    val uiState: StateFlow<MargdarshUiState> = _uiState.asStateFlow()

    init {
        loadPersistedSession()
    }

    private fun loadPersistedSession() {
        val sName = prefs.getString("student_name", "") ?: ""
        val pName = prefs.getString("parent_name", "") ?: ""
        val phone = prefs.getString("phone_number", "") ?: ""
        val email = prefs.getString("email", "") ?: ""
        val sClass = prefs.getString("student_class", "Class 10") ?: "Class 10"
        val school = prefs.getString("school_name", "") ?: ""
        val city = prefs.getString("city", "") ?: ""

        val dispatchedProfile = prefs.getBoolean("has_dispatched_profile", false)
        val dispatchedStudent = prefs.getBoolean("has_dispatched_student", false)
        val dispatchedParent = prefs.getBoolean("has_dispatched_parent", false)
        val dispatchedJobs = prefs.getBoolean("has_dispatched_jobs", false)

        val studentAnswersJson = prefs.getString("student_answers_json", "{}") ?: "{}"
        val parentAnswersJson = prefs.getString("parent_answers_json", "{}") ?: "{}"

        val sAnswers = mutableMapOf<String, String>()
        try {
            val jsonObj = JSONObject(studentAnswersJson)
            jsonObj.keys().forEach { key ->
                sAnswers[key] = jsonObj.getString(key)
            }
        } catch (_: Exception) {}

        val pAnswers = mutableMapOf<String, String>()
        try {
            val jsonObj = JSONObject(parentAnswersJson)
            jsonObj.keys().forEach { key ->
                pAnswers[key] = jsonObj.getString(key)
            }
        } catch (_: Exception) {}

        val profile = StudentProfile(
            studentName = sName,
            parentName = pName,
            phoneNumber = phone,
            email = email,
            studentClass = sClass,
            schoolName = school,
            city = city
        )

        val isDetailsFulfilled = sName.isNotBlank() && phone.isNotBlank()
        val isStudentComplete = STUDENT_QUESTIONS.all { q -> sAnswers[q.id] != null }
        val isParentComplete = PARENT_QUESTIONS.all { q -> pAnswers[q.id] != null }

        val traits = AssessmentEngine.scoreTraits(sAnswers)
        val bothDone = isStudentComplete && isParentComplete
        val streamRes = if (bothDone) AssessmentEngine.recommendStream(traits, pAnswers) else null
        val careers = if (bothDone && streamRes != null) {
            AssessmentEngine.recommendCareers(traits, pAnswers, streamRes.stream)
        } else emptyList()

        _uiState.value = MargdarshUiState(
            studentProfile = profile,
            isLoggedIn = isDetailsFulfilled,
            // When already logged in, show reminder dialog every time app is opened and keep profile survey closed
            isProfileSurveyOpen = !isDetailsFulfilled,
            showCounsellorReminderDialog = isDetailsFulfilled,
            studentAnswers = sAnswers,
            currentStudentIndex = 0,
            parentAnswers = pAnswers,
            traitScores = traits,
            streamResult = streamRes,
            recommendedCareers = careers,
            isStudentDone = isStudentComplete,
            isParentDone = isParentComplete,
            isReportReady = bothDone,
            hasDispatchedProfile = dispatchedProfile || isDetailsFulfilled,
            hasDispatchedStudentAnswers = dispatchedStudent,
            hasDispatchedParentAnswers = dispatchedParent,
            hasDispatchedSuggestedJobs = dispatchedJobs
        )
    }

    private fun persistProfile(profile: StudentProfile) {
        prefs.edit()
            .putString("student_name", profile.studentName)
            .putString("parent_name", profile.parentName)
            .putString("phone_number", profile.phoneNumber)
            .putString("email", profile.email)
            .putString("student_class", profile.studentClass)
            .putString("school_name", profile.schoolName)
            .putString("city", profile.city)
            .putBoolean("is_logged_in", profile.studentName.isNotBlank() && profile.phoneNumber.isNotBlank())
            .apply()
    }

    private fun persistAnswers(studentAns: Map<String, String>, parentAns: Map<String, String>) {
        val sJson = JSONObject(studentAns).toString()
        val pJson = JSONObject(parentAns).toString()
        prefs.edit()
            .putString("student_answers_json", sJson)
            .putString("parent_answers_json", pJson)
            .apply()
    }

    private fun persistDispatchFlags(profile: Boolean, student: Boolean, parent: Boolean, jobs: Boolean) {
        prefs.edit()
            .putBoolean("has_dispatched_profile", profile)
            .putBoolean("has_dispatched_student", student)
            .putBoolean("has_dispatched_parent", parent)
            .putBoolean("has_dispatched_jobs", jobs)
            .apply()
    }

    fun dismissCounsellorReminderDialog() {
        _uiState.update { it.copy(showCounsellorReminderDialog = false) }
    }

    fun showCounsellorReminderDialog() {
        _uiState.update { it.copy(showCounsellorReminderDialog = true) }
    }

    fun updateProfile(profile: StudentProfile) {
        persistProfile(profile)

        var shouldSendProfile = false
        var shouldSendStudent = false
        var shouldSendParent = false
        var shouldSendJobs = false

        val isNowLoggedIn = profile.studentName.isNotBlank() && profile.phoneNumber.isNotBlank()

        _uiState.update { current ->
            val sendProfile = !current.hasDispatchedProfile && isNowLoggedIn
            if (sendProfile) shouldSendProfile = true

            val sendStudent = current.isStudentDone && !current.hasDispatchedStudentAnswers
            if (sendStudent) shouldSendStudent = true

            val sendParent = current.isParentDone && !current.hasDispatchedParentAnswers
            if (sendParent) shouldSendParent = true

            val sendJobs = current.isStudentDone && current.isParentDone && current.isReportReady && !current.hasDispatchedSuggestedJobs
            if (sendJobs) shouldSendJobs = true

            val newDispatchedProfile = current.hasDispatchedProfile || sendProfile
            val newDispatchedStudent = current.hasDispatchedStudentAnswers || sendStudent
            val newDispatchedParent = current.hasDispatchedParentAnswers || sendParent
            val newDispatchedJobs = current.hasDispatchedSuggestedJobs || sendJobs

            persistDispatchFlags(newDispatchedProfile, newDispatchedStudent, newDispatchedParent, newDispatchedJobs)

            current.copy(
                studentProfile = profile,
                isLoggedIn = isNowLoggedIn,
                isProfileSurveyOpen = false,
                hasDispatchedProfile = newDispatchedProfile,
                hasDispatchedStudentAnswers = newDispatchedStudent,
                hasDispatchedParentAnswers = newDispatchedParent,
                hasDispatchedSuggestedJobs = newDispatchedJobs
            )
        }

        if (shouldSendProfile) {
            viewModelScope.launch {
                _uiState.update { it.copy(dispatchStatus = DispatchStatus.Sending) }
                val res = DossierAutoDispatcher.dispatchCandidateProfile(profile)
                _uiState.update { it.copy(dispatchStatus = res) }
            }
        }
        if (shouldSendStudent) {
            viewModelScope.launch {
                DossierAutoDispatcher.dispatchStudentAnswers(profile, _uiState.value.studentAnswers)
            }
        }
        if (shouldSendParent) {
            viewModelScope.launch {
                DossierAutoDispatcher.dispatchParentAnswers(profile, _uiState.value.parentAnswers)
            }
        }
        if (shouldSendJobs) {
            viewModelScope.launch {
                val cur = _uiState.value
                DossierAutoDispatcher.dispatchSuggestedJobs(profile, cur.streamResult, cur.recommendedCareers)
            }
        }
    }

    fun setProfileSurveyOpen(open: Boolean) {
        _uiState.update { it.copy(isProfileSurveyOpen = open) }
    }

    fun setCounsellorDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(isCounsellorDialogVisible = visible) }
    }

    fun answerStudent(questionId: String, value: String, autoAdvance: Boolean = true) {
        var shouldSendStudent = false
        var shouldSendJobs = false

        _uiState.update { current ->
            val updatedAnswers = current.studentAnswers + (questionId to value)
            persistAnswers(updatedAnswers, current.parentAnswers)

            val isDone = STUDENT_QUESTIONS.all { q -> updatedAnswers[q.id] != null }
            val nextIndex = if (autoAdvance && current.currentStudentIndex < STUDENT_QUESTIONS.size - 1) {
                current.currentStudentIndex + 1
            } else {
                current.currentStudentIndex
            }

            val traits = AssessmentEngine.scoreTraits(updatedAnswers)
            
            val bothDone = isDone && current.isParentDone
            val streamRes = if (bothDone) {
                AssessmentEngine.recommendStream(traits, current.parentAnswers)
            } else null

            val careers = if (bothDone && streamRes != null) {
                AssessmentEngine.recommendCareers(traits, current.parentAnswers, streamRes.stream)
            } else emptyList()

            val sendStudent = isDone && !current.hasDispatchedStudentAnswers
            if (sendStudent) shouldSendStudent = true

            val sendJobs = bothDone && !current.hasDispatchedSuggestedJobs && streamRes != null
            if (sendJobs) shouldSendJobs = true

            val newDispatchedStudent = current.hasDispatchedStudentAnswers || sendStudent
            val newDispatchedJobs = current.hasDispatchedSuggestedJobs || sendJobs

            persistDispatchFlags(current.hasDispatchedProfile, newDispatchedStudent, current.hasDispatchedParentAnswers, newDispatchedJobs)

            current.copy(
                studentAnswers = updatedAnswers,
                currentStudentIndex = nextIndex,
                isStudentDone = isDone,
                traitScores = traits,
                streamResult = streamRes,
                recommendedCareers = careers,
                isReportReady = bothDone,
                hasDispatchedStudentAnswers = newDispatchedStudent,
                hasDispatchedSuggestedJobs = newDispatchedJobs
            )
        }

        val state = _uiState.value
        val profile = state.studentProfile

        if (shouldSendStudent && (profile.studentName.isNotBlank() || profile.phoneNumber.isNotBlank())) {
            viewModelScope.launch {
                val res = DossierAutoDispatcher.dispatchStudentAnswers(profile, state.studentAnswers)
                _uiState.update { it.copy(dispatchStatus = res) }
            }
        }

        if (shouldSendJobs && (profile.studentName.isNotBlank() || profile.phoneNumber.isNotBlank())) {
            viewModelScope.launch {
                val res = DossierAutoDispatcher.dispatchSuggestedJobs(profile, state.streamResult, state.recommendedCareers)
                _uiState.update { it.copy(dispatchStatus = res) }
            }
        }
    }

    fun setStudentIndex(index: Int) {
        if (index in STUDENT_QUESTIONS.indices) {
            _uiState.update { it.copy(currentStudentIndex = index) }
        }
    }

    fun answerParent(questionId: String, value: String) {
        var shouldSendParent = false
        var shouldSendJobs = false

        _uiState.update { current ->
            val updatedAnswers = current.parentAnswers + (questionId to value)
            persistAnswers(current.studentAnswers, updatedAnswers)

            val isDone = PARENT_QUESTIONS.all { q -> updatedAnswers[q.id] != null }

            val traits = AssessmentEngine.scoreTraits(current.studentAnswers)
            
            val bothDone = current.isStudentDone && isDone
            val streamRes = if (bothDone) {
                AssessmentEngine.recommendStream(traits, updatedAnswers)
            } else null

            val careers = if (bothDone && streamRes != null) {
                AssessmentEngine.recommendCareers(traits, updatedAnswers, streamRes.stream)
            } else emptyList()

            val sendParent = isDone && !current.hasDispatchedParentAnswers
            if (sendParent) shouldSendParent = true

            val sendJobs = bothDone && !current.hasDispatchedSuggestedJobs && streamRes != null
            if (sendJobs) shouldSendJobs = true

            val newDispatchedParent = current.hasDispatchedParentAnswers || sendParent
            val newDispatchedJobs = current.hasDispatchedSuggestedJobs || sendJobs

            persistDispatchFlags(current.hasDispatchedProfile, current.hasDispatchedStudentAnswers, newDispatchedParent, newDispatchedJobs)

            current.copy(
                parentAnswers = updatedAnswers,
                isParentDone = isDone,
                traitScores = traits,
                streamResult = streamRes,
                recommendedCareers = careers,
                isReportReady = bothDone,
                hasDispatchedParentAnswers = newDispatchedParent,
                hasDispatchedSuggestedJobs = newDispatchedJobs
            )
        }

        val state = _uiState.value
        val profile = state.studentProfile

        if (shouldSendParent && (profile.studentName.isNotBlank() || profile.phoneNumber.isNotBlank())) {
            viewModelScope.launch {
                val res = DossierAutoDispatcher.dispatchParentAnswers(profile, state.parentAnswers)
                _uiState.update { it.copy(dispatchStatus = res) }
            }
        }

        if (shouldSendJobs && (profile.studentName.isNotBlank() || profile.phoneNumber.isNotBlank())) {
            viewModelScope.launch {
                val res = DossierAutoDispatcher.dispatchSuggestedJobs(profile, state.streamResult, state.recommendedCareers)
                _uiState.update { it.copy(dispatchStatus = res) }
            }
        }
    }

    fun retryAutoDispatch() {
        val state = _uiState.value
        val profile = state.studentProfile
        if (profile.studentName.isBlank() && profile.phoneNumber.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(dispatchStatus = DispatchStatus.Sending) }
            if (!state.hasDispatchedProfile) {
                DossierAutoDispatcher.dispatchCandidateProfile(profile)
                _uiState.update { it.copy(hasDispatchedProfile = true) }
            }
            if (state.studentAnswers.isNotEmpty()) {
                DossierAutoDispatcher.dispatchStudentAnswers(profile, state.studentAnswers)
                _uiState.update { it.copy(hasDispatchedStudentAnswers = true) }
            }
            if (state.parentAnswers.isNotEmpty()) {
                DossierAutoDispatcher.dispatchParentAnswers(profile, state.parentAnswers)
                _uiState.update { it.copy(hasDispatchedParentAnswers = true) }
            }
            if (state.isStudentDone && state.isParentDone && state.streamResult != null) {
                val res = DossierAutoDispatcher.dispatchSuggestedJobs(profile, state.streamResult, state.recommendedCareers)
                _uiState.update { it.copy(hasDispatchedSuggestedJobs = true, dispatchStatus = res) }
            }
        }
    }

    fun resetAll() {
        prefs.edit().clear().apply()
        _uiState.value = MargdarshUiState(isProfileSurveyOpen = true)
    }

    fun loadSampleData() {
        val sampleProfile = StudentProfile(
            studentName = "Aarav Sharma",
            parentName = "Rajesh & Sunita Sharma",
            phoneNumber = "+91 98765 43210",
            email = "aarav.sharma.sample@gmail.com",
            studentClass = "Class 10 (CBSE)",
            schoolName = "Delhi Public School, R.K. Puram",
            city = "New Delhi"
        )

        val sampleStudent = mapOf(
            "mcq1" to "b",
            "mcq2" to "c",
            "mcq3" to "c",
            "mcq4" to "b",
            "mcq5" to "a",
            "mcq6" to "a",
            "mcq7" to "a",
            "mcq8" to "a",
            "s1" to "5", "s2" to "4", "s3" to "5", "s4" to "5", "s5" to "4",
            "s6" to "5", "s7" to "5", "s8" to "4", "s9" to "3", "s10" to "3",
            "s11" to "4", "s12" to "4", "s13" to "3", "s14" to "5", "s15" to "4",
            "s16" to "4", "s17" to "5", "s18" to "4", "s19" to "5", "s20" to "4"
        )

        val sampleParent = mapOf(
            "budget" to "high",
            "funding" to "some",
            "relocation" to "india",
            "region" to "north",
            "calibre" to "top",
            "aspiration" to "earning",
            "preferredStream" to "Science",
            "risk" to "high"
        )

        val traits = AssessmentEngine.scoreTraits(sampleStudent)
        val streamRes = AssessmentEngine.recommendStream(traits, sampleParent)
        val careers = AssessmentEngine.recommendCareers(traits, sampleParent, streamRes.stream)

        persistProfile(sampleProfile)
        persistAnswers(sampleStudent, sampleParent)
        persistDispatchFlags(true, true, true, true)

        _uiState.value = MargdarshUiState(
            studentProfile = sampleProfile,
            isLoggedIn = true,
            showCounsellorReminderDialog = false,
            studentAnswers = sampleStudent,
            currentStudentIndex = 0,
            parentAnswers = sampleParent,
            traitScores = traits,
            streamResult = streamRes,
            recommendedCareers = careers,
            isStudentDone = true,
            isParentDone = true,
            isReportReady = true,
            isProfileSurveyOpen = false,
            hasDispatchedProfile = true,
            hasDispatchedStudentAnswers = true,
            hasDispatchedParentAnswers = true,
            hasDispatchedSuggestedJobs = true
        )

        viewModelScope.launch {
            _uiState.update { it.copy(dispatchStatus = DispatchStatus.Sending) }
            DossierAutoDispatcher.dispatchCandidateProfile(sampleProfile)
            DossierAutoDispatcher.dispatchStudentAnswers(sampleProfile, sampleStudent)
            DossierAutoDispatcher.dispatchParentAnswers(sampleProfile, sampleParent)
            val res = DossierAutoDispatcher.dispatchSuggestedJobs(sampleProfile, streamRes, careers)
            _uiState.update { it.copy(dispatchStatus = res) }
        }
    }

    fun generateComprehensiveReportText(): String {
        val state = _uiState.value
        val profile = state.studentProfile
        val stream = state.streamResult
        val traits = state.traitScores
        val careers = state.recommendedCareers

        val sb = StringBuilder()
        sb.append("========================================================\n")
        sb.append("         MARGDARSH CAREER DOSSIER & PSYCHOMETRIC REPORT\n")
        sb.append("========================================================\n\n")

        sb.append("1. CANDIDATE PROFILE\n")
        sb.append("--------------------\n")
        sb.append("Student Name     : ${profile.studentName.ifBlank { "Not provided" }}\n")
        sb.append("Parent / Guardian: ${profile.parentName.ifBlank { "Not provided" }}\n")
        sb.append("Class / Grade    : ${profile.studentClass.ifBlank { "Class 10" }}\n")
        sb.append("Contact Mobile   : ${profile.phoneNumber.ifBlank { "Not provided" }}\n")
        sb.append("Email (Gmail)    : ${profile.email.ifBlank { "Not provided" }}\n")
        sb.append("School & City    : ${profile.schoolName.ifBlank { "School" }}, ${profile.city.ifBlank { "India" }}\n\n")

        sb.append("2. PRIMARY STREAM RECOMMENDATION\n")
        sb.append("---------------------------------\n")
        sb.append("Recommended Stream : ${stream?.stream?.displayName ?: "Under Assessment"}\n")
        sb.append("Stream Subtitle    : ${stream?.stream?.subtitle ?: ""}\n")
        sb.append("Strategic Rationale: ${stream?.rationale ?: "Awaiting complete data from both student and parents."}\n\n")

        sb.append("Stream Fit Breakdown:\n")
        stream?.scores?.forEach { (s, score) ->
            sb.append(" - ${s.displayName.padEnd(12)}: ${score.toInt()} pts\n")
        }
        sb.append("\n")

        sb.append("3. COGNITIVE & PSYCHOMETRIC TRAIT PROFILE\n")
        sb.append("-----------------------------------------\n")
        TraitKey.entries.forEach { trait ->
            val score = traits[trait] ?: 0
            val bar = "█".repeat(score / 5).padEnd(20, '░')
            sb.append("${trait.label.padEnd(28)}: $bar ($score%)\n")
        }
        sb.append("\n")

        sb.append("4. PARENTAL CONSTRAINTS & ASPIRATIONS\n")
        sb.append("-------------------------------------\n")
        PARENT_QUESTIONS.forEach { pq ->
            val answeredVal = state.parentAnswers[pq.id]
            val optionLabel = pq.options.find { it.value == answeredVal }?.label ?: "Not answered"
            sb.append("• ${pq.text}\n  -> Selected: $optionLabel\n")
        }
        sb.append("\n")

        sb.append("5. MATCHED HIGH-GROWTH CAREER PATHWAYS\n")
        sb.append("--------------------------------------\n")
        careers.forEachIndexed { idx, sc ->
            val c = sc.career
            sb.append("[#${idx + 1}] ${c.title} (${c.tag.displayName})\n")
            sb.append("    Match Fit Score   : ${sc.fit}%\n")
            sb.append("    Expected Salary   : Entry: ${c.salaryEntry} | Experienced: ${c.salaryExperienced}\n")
            sb.append("    Work Profile      : ${c.workType}\n")
            sb.append("    Growth Velocity   : ${c.growthRate}\n")
            sb.append("    Education Cost    : ${c.costLabel}\n")
            sb.append("    Key Recruiters    : ${c.topRecruiters}\n")
            sb.append("    Career Overview   : ${c.description}\n\n")
        }

        sb.append("6. DETAILED STUDENT RESPONSES (AUDIT TRAIL)\n")
        sb.append("-------------------------------------------\n")
        STUDENT_QUESTIONS.forEachIndexed { i, q ->
            val ans = state.studentAnswers[q.id]
            sb.append("Q${i + 1} [${q.section}] ${q.text}\n")
            when (q.type) {
                QuestionType.MCQ_APTITUDE, QuestionType.SCENARIO_PREFERENCE -> {
                    val opt = q.options.find { it.id == ans }
                    sb.append("  Chosen Answer: ${opt?.text ?: "Unanswered"} ${if (opt?.isCorrect == true) "(Correct)" else ""}\n")
                }
                QuestionType.LIKERT -> {
                    val valInt = ans?.toIntOrNull() ?: 0
                    val label = when (valInt) {
                        1 -> "Strongly Disagree"
                        2 -> "Disagree"
                        3 -> "Neutral"
                        4 -> "Agree"
                        5 -> "Strongly Agree"
                        else -> "Unanswered"
                    }
                    sb.append("  Response: $label (Score: $valInt/5)\n")
                }
            }
        }

        sb.append("\n========================================================\n")
        sb.append("Assigned Master Counsellor: Banty Panchal\n")
        sb.append("Hotline: +91 79098 06620 | Email: cpulkit410@gmail.com\n")
        sb.append("Margdarsh AI Career Advisory Platform\n")
        sb.append("========================================================\n")

        return sb.toString()
    }
}
