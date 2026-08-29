package com.example.margdarsh.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AssignmentInd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import com.example.margdarsh.data.PARENT_QUESTIONS
import com.example.margdarsh.data.STUDENT_QUESTIONS
import com.example.margdarsh.ui.theme.ForestGreen
import com.example.margdarsh.ui.theme.PaperBackground
import com.example.margdarsh.ui.theme.PaperSurface
import com.example.margdarsh.ui.theme.PaperSurfaceWarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import com.example.margdarsh.network.DispatchStatus
import com.example.margdarsh.network.DossierAutoDispatcher
import com.example.margdarsh.ui.theme.WarmClay
import com.example.margdarsh.viewmodel.MargdarshUiState

@Composable
fun HomeScreen(
    uiState: MargdarshUiState,
    onNavigateToStudent: () -> Unit,
    onNavigateToParent: () -> Unit,
    onNavigateToResults: () -> Unit,
    onOpenProfileDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val studentAnswered = uiState.studentAnswers.size
    val parentAnswered = uiState.parentAnswers.size
    val profile = uiState.studentProfile
    val isProfileFilled = profile.studentName.isNotBlank() && profile.phoneNumber.isNotBlank()

    val counsellorPhone = "+917909806620"
    val counsellorDisplayPhone = "+91 79098 06620"
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PaperBackground),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Hero Header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Mapping the path from classroom to career.",
                    style = MaterialTheme.typography.displayMedium,
                    color = ForestGreen,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = "A scientific psychometric assessment, aptitude MCQ evaluation, and parental context engine designed for Indian students and families.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }

        // Persistent Urgent Alert Card when Student is Logged In / Details Fulfilled
        if (isProfileFilled) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("counsellor_urgent_banner"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PaperSurfaceWarm),
                    border = BorderStroke(1.5.dp, WarmClay.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = WarmClay.copy(alpha = 0.15f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = WarmClay,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "ACTION REQUIRED",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarmClay,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = ForestGreen.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = "Active Session",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ForestGreen,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "You are missing out on your best career & top job options!",
                            style = MaterialTheme.typography.titleLarge,
                            color = ForestGreen,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 24.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Standard scores alone can lead to choosing the wrong stream. Connect with Master Counsellor Banty Panchal to review your subject combinations and entrance roadmap.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    val cleanNumber = counsellorPhone.replace("+", "").trim()
                                    val msg = Uri.encode(
                                        "Hello Sir, I am ${profile.studentName} (${profile.studentClass}). I am exploring my career options on Margdarsh and would like your personalized career guidance."
                                    )
                                    val waUri = Uri.parse("https://wa.me/$cleanNumber?text=$msg")
                                    val intent = Intent(Intent.ACTION_VIEW, waUri)
                                    context.startActivity(intent)
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .testTag("home_whatsapp_counsellor_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Send,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("WhatsApp", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = {
                                    val callIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$counsellorPhone"))
                                    context.startActivity(callIntent)
                                },
                                shape = CircleShape,
                                border = BorderStroke(1.5.dp, ForestGreen),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .testTag("home_call_counsellor_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Phone,
                                    contentDescription = null,
                                    tint = ForestGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Call Now", fontSize = 13.sp, color = ForestGreen, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        // Student Profile & Survey Registration Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_profile_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = if (isProfileFilled) PaperSurfaceWarm else MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, if (isProfileFilled) WarmClay.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = ForestGreen.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "STUDENT PROFILE",
                                style = MaterialTheme.typography.labelSmall,
                                color = ForestGreen,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Text(
                            text = if (isProfileFilled) "Details Registered" else "Pending Registration",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isProfileFilled) ForestGreen else WarmClay,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (isProfileFilled) {
                        Text(
                            text = "${profile.studentName} (${profile.studentClass})",
                            style = MaterialTheme.typography.titleLarge,
                            color = ForestGreen
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Parent: ${profile.parentName.ifBlank { "Parent" }} • Phone: ${profile.phoneNumber} • Email: ${profile.email}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = "Candidate Registration Survey",
                            style = MaterialTheme.typography.titleLarge,
                            color = ForestGreen
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Fill student name, parents' name, WhatsApp number, Gmail, and class to receive the customized dossier.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onOpenProfileDialog,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isProfileFilled) ForestGreen.copy(alpha = 0.15f) else ForestGreen,
                            contentColor = if (isProfileFilled) ForestGreen else MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("fill_profile_home_button")
                    ) {
                        Icon(
                            imageVector = if (isProfileFilled) Icons.Default.Edit else Icons.Default.AssignmentInd,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isProfileFilled) "Edit Student Details" else "Fill Student Details")
                    }
                }
            }
        }

        // Live Auto-Forwarding & Counsellor Transmission Status Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auto_dispatch_status_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PaperSurface),
                border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = ForestGreen.copy(alpha = 0.12f),
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.CloudDone,
                                        contentDescription = null,
                                        tint = ForestGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "COUNSELLOR AUTO-SYNC",
                                style = MaterialTheme.typography.labelSmall,
                                color = ForestGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Live status indicator badge
                        when (val status = uiState.dispatchStatus) {
                            is DispatchStatus.Sending -> {
                                Surface(
                                    shape = CircleShape,
                                    color = WarmClay.copy(alpha = 0.15f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(10.dp),
                                            strokeWidth = 1.5.dp,
                                            color = WarmClay
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "Auto-sending...",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarmClay,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                            is DispatchStatus.Success -> {
                                Surface(
                                    shape = CircleShape,
                                    color = ForestGreen.copy(alpha = 0.12f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = ForestGreen,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Auto-Forwarded",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ForestGreen,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                            else -> {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = if (isProfileFilled) "Auto-Sync Active" else "Awaiting Profile",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Automatic Forwarding to Master Counsellor",
                        style = MaterialTheme.typography.titleMedium,
                        color = ForestGreen,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "All student profile data, question answers, and psychometric assessments are automatically transmitted to Master Counsellor Banty Panchal (cpulkit410@gmail.com) in the background — parents do not need to manually draft or email anything.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (uiState.dispatchStatus is DispatchStatus.Success) {
                        val succ = uiState.dispatchStatus
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "✓ Synced at ${succ.timestamp} • Ref: ${succ.transactionId}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ForestGreen,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Phase 1 Card: Student Assessment
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("phase1_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PaperSurface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = ForestGreen.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "PHASE 01 • APTITUDE & PSYCHOMETRIC",
                                style = MaterialTheme.typography.labelMedium,
                                color = ForestGreen,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Text(
                            text = if (uiState.isStudentDone) "Completed" else "$studentAnswered / ${STUDENT_QUESTIONS.size} questions",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (uiState.isStudentDone) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Student Assessment & Skill MCQs",
                        style = MaterialTheme.typography.headlineLarge,
                        color = ForestGreen
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Combines logical puzzle MCQs, pattern tests, and psychometric depth questions to evaluate analytical, spatial, verbal, enterprising, and creative traits.",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = onNavigateToStudent,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ForestGreen,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("student_start_button")
                    ) {
                        Text(
                            text = if (uiState.isStudentDone) "Retake Test" else if (studentAnswered > 0) "Continue Test" else "Begin Assessment"
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Phase 2 Card: Parent Perspectives
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("phase2_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PaperSurfaceWarm),
                border = BorderStroke(1.dp, WarmClay.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = WarmClay.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "PHASE 02",
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmClay,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Text(
                            text = if (uiState.isParentDone) "Completed" else "$parentAnswered / ${PARENT_QUESTIONS.size} questions",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (uiState.isParentDone) WarmClay else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Parent Perspectives",
                        style = MaterialTheme.typography.headlineLarge,
                        color = WarmClay
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Share family budget, loan appetite, geographic mobility across India/abroad, and long-term aspirations.",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    OutlinedButton(
                        onClick = onNavigateToParent,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, WarmClay),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmClay),
                        modifier = Modifier.testTag("parent_start_button")
                    ) {
                        Text(
                            text = if (uiState.isParentDone) "Edit Answers" else if (parentAnswered > 0) "Continue Survey" else "Start Survey"
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Report Synthesis Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("report_summary_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Comprehensive Career Dossier & Salaries",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ForestGreen,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Generates expected salary metrics, type of work, recruiter lists, full question audit trail, and instant report download/email.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onNavigateToResults,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.onBackground,
                            contentColor = MaterialTheme.colorScheme.background
                        ),
                        modifier = Modifier.testTag("view_dashboard_button")
                    ) {
                        Text(text = "View Recommendation Dashboard")
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
