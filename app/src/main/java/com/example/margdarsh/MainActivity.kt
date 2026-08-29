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
import com.example.margdarsh.ui.screens.HomeScreen
import com.example.margdarsh.ui.screens.ParentSurveyScreen
import com.example.margdarsh.ui.screens.ResultsScreen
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
                        reportText = viewModel.generateComprehensiveReportText()
                    )
                }
            }

            // Global Profile Survey Dialog when opened from Home / Top
            if (uiState.isProfileSurveyOpen && currentTab != MargdarshTab.RESULTS) {
                ProfileSurveyDialog(
                    initialProfile = uiState.studentProfile,
                    onDismiss = { viewModel.setProfileSurveyOpen(false) },
                    onSave = { profile -> viewModel.updateProfile(profile) }
                )
            }

            // High-priority Counsellor Advisory Notice shown every time app opens for logged-in students
            if (uiState.showCounsellorReminderDialog) {
                CounsellorReminderDialog(
                    profile = uiState.studentProfile,
                    onDismiss = { viewModel.dismissCounsellorReminderDialog() }
                )
            }
        }
    }
}
