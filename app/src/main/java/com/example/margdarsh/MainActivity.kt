package com.example.margdarsh

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.margdarsh.ui.components.CounsellorReminderDialog
import com.example.margdarsh.ui.components.MargdarshBottomBar
import com.example.margdarsh.ui.components.MargdarshTab
import com.example.margdarsh.ui.components.MargdarshTopBar
import com.example.margdarsh.ui.components.ProfileSurveyDialog
import com.example.margdarsh.ui.components.PsychometricIntroGateDialog
import com.example.margdarsh.ui.screens.HomeScreen
import com.example.margdarsh.ui.screens.ParentSurveyScreen
import com.example.margdarsh.ui.screens.ResourcesScreen
import com.example.margdarsh.ui.screens.ResultsScreen
import com.example.margdarsh.ui.screens.SkillDevelopmentScreen
import com.example.margdarsh.ui.screens.StudentTestScreen
import com.example.margdarsh.ui.theme.MargdarshTheme
import com.example.margdarsh.viewmodel.MargdarshViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MargdarshViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MargdarshTheme {
                MargdarshApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MargdarshApp(viewModel: MargdarshViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    var currentTab by remember { mutableStateOf(MargdarshTab.HOME) }

    Scaffold(
        topBar = {
            MargdarshTopBar(
                onHomeClick = { currentTab = MargdarshTab.HOME },
                onResetClick = { viewModel.resetAll() },
                onSampleClick = {
                    viewModel.loadSampleData()
                    currentTab = MargdarshTab.RESULTS
                }
            )
        },
        bottomBar = {
            MargdarshBottomBar(
                currentTab = currentTab,
                onTabSelected = { currentTab = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                MargdarshTab.HOME -> {
                    HomeScreen(
                        uiState = uiState,
                        onNavigateToStudent = { currentTab = MargdarshTab.STUDENT },
                        onNavigateToParent = { currentTab = MargdarshTab.PARENT },
                        onNavigateToResults = { currentTab = MargdarshTab.RESULTS },
                        onNavigateToResources = { currentTab = MargdarshTab.RESOURCES },
                        onNavigateToSkills = { currentTab = MargdarshTab.SKILLS },
                        onOpenProfileDialog = { viewModel.setProfileSurveyOpen(true) }
                    )
                }
                MargdarshTab.STUDENT -> {
                    StudentTestScreen(
                        uiState = uiState,
                        onAnswer = { qId, value ->
                            viewModel.answerStudent(qId, value, autoAdvance = true)
                        },
                        onNavigateIndex = { idx ->
                            viewModel.setStudentIndex(idx)
                        },
                        onFinishToParent = {
                            currentTab = MargdarshTab.PARENT
                        }
                    )
                }
                MargdarshTab.PARENT -> {
                    ParentSurveyScreen(
                        uiState = uiState,
                        onAnswer = { qId, value ->
                            viewModel.answerParent(qId, value)
                        },
                        onNavigateToResults = {
                            currentTab = MargdarshTab.RESULTS
                        }
                    )
                }
                MargdarshTab.RESOURCES -> {
                    ResourcesScreen(
                        uiState = uiState,
                        onUnlockResources = { utr, amount, title ->
                            viewModel.unlockResources(utr = utr, amount = amount, itemName = title)
                        },
                        onUnlockSingleResource = { resourceId, resourceTitle, utr ->
                            viewModel.unlockSingleResource(resourceId = resourceId, resourceTitle = resourceTitle, utr = utr)
                        }
                    )
                }
                MargdarshTab.SKILLS -> {
                    SkillDevelopmentScreen()
                }
                MargdarshTab.RESULTS -> {
                    ResultsScreen(
                        uiState = uiState,
                        onNavigateToStudent = { currentTab = MargdarshTab.STUDENT },
                        onNavigateToParent = { currentTab = MargdarshTab.PARENT },
                        onResetSession = {
                            viewModel.resetAll()
                            currentTab = MargdarshTab.HOME
                        },
                        onOpenProfileDialog = { viewModel.setProfileSurveyOpen(true) },
                        onCloseProfileDialog = { viewModel.setProfileSurveyOpen(false) },
                        onSaveProfile = { profile -> viewModel.updateProfile(profile) },
                        onOpenCounsellorDialog = { viewModel.setCounsellorDialogVisible(true) },
                        onCloseCounsellorDialog = { viewModel.setCounsellorDialogVisible(false) },
                        onSyncDossier = { viewModel.dispatchFullDossierNow() },
                        reportText = viewModel.generateComprehensiveReportText()
                    )
                }
            }

            // 1. Mandatory Unskippable Initial Registration Gate
            if (uiState.isProfileSurveyOpen) {
                ProfileSurveyDialog(
                    initialProfile = uiState.studentProfile,
                    onDismiss = {
                        // Cannot dismiss if required details missing
                        if (uiState.studentProfile.studentName.isNotBlank() && uiState.studentProfile.phoneNumber.isNotBlank()) {
                            viewModel.setProfileSurveyOpen(false)
                        }
                    },
                    onSave = { profile ->
                        viewModel.updateProfile(profile)
                    }
                )
            }

            // 2. Compelling "Why Take Psychometric Test" Gate Dialog (Shows right after registration)
            if (uiState.showPsychometricIntroGate && !uiState.isStudentDone) {
                PsychometricIntroGateDialog(
                    profile = uiState.studentProfile,
                    onStartTest = {
                        viewModel.setPsychometricIntroGateVisible(false)
                        currentTab = MargdarshTab.STUDENT
                    }
                )
            }

            // 3. High-priority Counsellor Advisory Notice for logged-in students
            if (uiState.showCounsellorReminderDialog && !uiState.isProfileSurveyOpen && !uiState.showPsychometricIntroGate) {
                CounsellorReminderDialog(
                    profile = uiState.studentProfile,
                    onDismiss = { viewModel.dismissCounsellorReminderDialog() }
                )
            }
        }
    }
}
