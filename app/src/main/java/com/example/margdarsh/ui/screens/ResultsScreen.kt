package com.example.margdarsh.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import com.example.margdarsh.network.DispatchStatus
import com.example.margdarsh.network.DossierAutoDispatcher
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.margdarsh.data.CareerTag
import com.example.margdarsh.data.PARENT_QUESTIONS
import com.example.margdarsh.data.STUDENT_QUESTIONS
import com.example.margdarsh.data.ScoredCareer
import com.example.margdarsh.data.Stream
import com.example.margdarsh.data.TraitKey
import com.example.margdarsh.ui.components.CounsellorContactDialog
import com.example.margdarsh.ui.components.ProfileSurveyDialog
import com.example.margdarsh.ui.components.sendEmailToCounsellor
import com.example.margdarsh.ui.theme.ForestGreen
import com.example.margdarsh.ui.theme.InkTextPrimary
import com.example.margdarsh.ui.theme.PaperBackground
import com.example.margdarsh.ui.theme.PaperSurface
import com.example.margdarsh.ui.theme.PaperSurfaceWarm
import com.example.margdarsh.ui.theme.ProgressTrack
import com.example.margdarsh.ui.theme.WarmClay
import com.example.margdarsh.ui.theme.WarningAmber
import com.example.margdarsh.viewmodel.MargdarshUiState

@Composable
fun ResultsScreen(
    uiState: MargdarshUiState,
    onNavigateToStudent: () -> Unit,
    onNavigateToParent: () -> Unit,
    onResetSession: () -> Unit,
    onOpenProfileDialog: () -> Unit,
    onOpenCounsellorDialog: () -> Unit,
    onCloseCounsellorDialog: () -> Unit,
    onSaveProfile: (com.example.margdarsh.data.StudentProfile) -> Unit,
    onCloseProfileDialog: () -> Unit,
    reportText: String,
    onSyncDossier: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val studentAnswered = uiState.studentAnswers.size
    val parentAnswered = uiState.parentAnswers.size
    val isReady = uiState.isReportReady && uiState.streamResult != null

    if (!isReady) {
        // Incomplete assessment state
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(PaperBackground),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("report_not_ready_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = ForestGreen.copy(alpha = 0.1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = ForestGreen,
                                modifier = Modifier
                                    .padding(16.dp)
                                    .size(36.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = "Assessment in Progress",
                            style = MaterialTheme.typography.headlineLarge,
                            color = ForestGreen,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Completed $studentAnswered of ${STUDENT_QUESTIONS.size} student questions and $parentAnswered of ${PARENT_QUESTIONS.size} parent questions. Complete the assessment to unlock full analysis and salaries.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = onNavigateToStudent,
                                modifier = Modifier.weight(1f),
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                            ) {
                                Text("Student Test")
                            }

                            OutlinedButton(
                                onClick = onNavigateToParent,
                                modifier = Modifier.weight(1f),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, WarmClay),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmClay)
                            ) {
                                Text("Parent Survey")
                            }
                        }
                    }
                }
            }
        }
        return
    }

    val streamResult = uiState.streamResult ?: return
    val profile = uiState.studentProfile
    val traits = uiState.traitScores
    val traitOrder = TraitKey.entries.sortedByDescending { traits[it] ?: 0 }
    val strengths = traitOrder.take(3)
    val weaknesses = traitOrder.takeLast(2)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PaperBackground),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Automatic Dispatch & Counsellor Delivery Status Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("results_auto_dispatch_banner"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ForestGreen.copy(alpha = 0.08f)),
                border = BorderStroke(1.5.dp, ForestGreen.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CloudDone,
                                contentDescription = null,
                                tint = ForestGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "AUTO-FORWARDED TO COUNSELLOR",
                                style = MaterialTheme.typography.labelSmall,
                                color = ForestGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        when (val status = uiState.dispatchStatus) {
                            is DispatchStatus.Sending -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(12.dp),
                                        strokeWidth = 2.dp,
                                        color = WarmClay
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Syncing...",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarmClay,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            is DispatchStatus.Success -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = ForestGreen,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Delivered",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ForestGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            else -> {
                                Text(
                                    text = "Auto-Synced",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ForestGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Full Candidate Dossier & Psychometric Audit have been automatically forwarded to Master Counsellor Banty Panchal (cpulkit410@gmail.com).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ForestGreen,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    val statusObj = uiState.dispatchStatus
                    val refText = if (statusObj is DispatchStatus.Success) "Ref ID: ${statusObj.transactionId} • ${statusObj.timestamp}" else "Automatic Background Delivery Active"
                    Text(
                        text = "$refText • Parents do not need to manually forward or send emails.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = onSyncDossier,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ForestGreen),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ForestGreen),
                        modifier = Modifier.testTag("push_full_dossier_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDone,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = ForestGreen
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Push Full Dossier to Google Sheet",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Candidate Profile Header Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("candidate_profile_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PaperSurface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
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
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ForestGreen.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = ForestGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = profile.studentName.ifBlank { "Candidate Dossier" },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen
                                )
                                Text(
                                    text = "${profile.studentClass} • ${profile.city.ifBlank { "India" }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onOpenProfileDialog,
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("edit_profile_button")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit Details", fontSize = 11.sp)
                        }
                    }

                    if (profile.parentName.isNotBlank() || profile.email.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                if (profile.parentName.isNotBlank()) {
                                    Text(
                                        text = "Parent: ${profile.parentName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 11.sp
                                    )
                                }
                                if (profile.phoneNumber.isNotBlank()) {
                                    Text(
                                        text = "📞 ${profile.phoneNumber}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Action Toolbar: Download Report & Send via Gmail
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        downloadAndShareReport(context, profile.studentName, reportText)
                    },
                    modifier = Modifier.weight(1f).testTag("download_report_button"),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Download Report", fontSize = 12.sp)
                }

                Button(
                    onClick = {
                        sendEmailToCounsellor(context, "cpulkit410@gmail.com", profile.studentName, reportText)
                    },
                    modifier = Modifier.weight(1f).testTag("gmail_counsellor_button"),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = WarmClay)
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Send to cpulkit410", fontSize = 12.sp)
                }
            }
        }

        // Stream Recommendation Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("stream_recommendation_card"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = PaperSurfaceWarm),
                border = BorderStroke(1.dp, WarmClay.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PRIMARY STREAM RECOMMENDATION",
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmClay,
                            fontWeight = FontWeight.Bold
                        )

                        IconButton(
                            onClick = {
                                downloadAndShareReport(context, profile.studentName, reportText)
                            },
                            modifier = Modifier.size(36.dp).testTag("share_report_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share report",
                                tint = ForestGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "${streamResult.stream.displayName}: ${streamResult.stream.subtitle}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = ForestGreen,
                        fontSize = 24.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = streamResult.rationale,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 22.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = onResetSession,
                            shape = CircleShape,
                            modifier = Modifier.testTag("start_over_button")
                        ) {
                            Text("Retake Assessment")
                        }
                    }
                }
            }
        }

        // Trait Profile Chart
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("trait_profile_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Text(
                        text = "COGNITIVE & TRAIT PROFILE",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    traitOrder.forEach { trait ->
                        val score = traits[trait] ?: 0
                        val progressFraction = (score / 100f).coerceIn(0f, 1f)

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = trait.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "$score%",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ForestGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            LinearProgressIndicator(
                                progress = { progressFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = ForestGreen,
                                trackColor = ProgressTrack
                            )
                        }
                    }
                }
            }
        }

        // Stream Alignment & Strengths/Watchouts
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Stream Alignment
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "STREAM FIT SCORES",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Stream.entries.forEach { streamItem ->
                            val score = streamResult.scores[streamItem] ?: 0f
                            val isRecommended = streamItem == streamResult.stream
                            val fraction = (score / 100f).coerceIn(0f, 1f)

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = streamItem.displayName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isRecommended) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isRecommended) WarmClay else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${score.toInt()} pts",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isRecommended) WarmClay else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (isRecommended) FontWeight.Bold else FontWeight.Normal
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                LinearProgressIndicator(
                                    progress = { fraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = if (isRecommended) WarmClay else ForestGreen.copy(alpha = 0.4f),
                                    trackColor = ProgressTrack
                                )
                            }
                        }
                    }
                }

                // Strengths & Watch-outs
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PaperSurface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "STRATEGIC STRENGTHS & WATCH-OUTS",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Core Strengths: " + strengths.joinToString(", ") { it.label },
                            style = MaterialTheme.typography.bodyMedium,
                            color = ForestGreen,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Build Deliberately: " + weaknesses.joinToString(", ") { it.label } + " — develop through targeted coaching and project electives in Class 11.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmClay
                        )
                    }
                }
            }
        }

        // Section Title: Matched Career Pathways
        item {
            Column {
                Text(
                    text = "MATCHED CAREER PATHWAYS & SALARY METRICS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Expected compensations, work profiles and college roadmaps based on your aptitude profile.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }
        }

        // Career Cards: #1 is Blurred/Locked Teaser Card!
        items(uiState.recommendedCareers) { scoredCareer ->
            if (scoredCareer.isLockedTopMatch) {
                LockedTopOpportunityCard(
                    scoredCareer = scoredCareer,
                    onShowOpportunity = onOpenCounsellorDialog
                )
            } else {
                EnhancedCareerItemCard(scoredCareer = scoredCareer)
            }
        }

        // Counselor Contact Callout Section
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .testTag("counselor_contact_card"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = PaperSurfaceWarm),
                border = BorderStroke(1.dp, WarmClay.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Take the decisive step",
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        fontSize = 16.sp,
                        color = WarmClay
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Personalized 1-on-1 Guidance with Counsellor Banty Panchal",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ForestGreen,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Avoid costly Class 11 stream mistakes. Connect directly with Master Counsellor Banty Panchal to review your complete student answers, explore high-ROI scholarships, and design an authentic admission roadmap.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Counselor profile box
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "Banty Panchal",
                                style = MaterialTheme.typography.titleLarge,
                                color = ForestGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "SENIOR CAREER COUNSELLOR & STRATEGIST",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmClay
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Phone
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(PaperSurface)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Hotline", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    "+91 79098 06620",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ForestGreen
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Email
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(PaperSurface)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Email", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    "cpulkit410@gmail.com",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ForestGreen
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = {
                                val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+917909806620"))
                                context.startActivity(dialIntent)
                            },
                            modifier = Modifier.weight(1f).testTag("call_counselor_button"),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                        ) {
                            Icon(imageVector = Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Call Banty")
                        }

                        Button(
                            onClick = {
                                sendEmailToCounsellor(context, "cpulkit410@gmail.com", profile.studentName, reportText)
                            },
                            modifier = Modifier.weight(1f).testTag("email_counselor_button"),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = WarmClay)
                        ) {
                            Icon(imageVector = Icons.Default.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Email Report")
                        }
                    }
                }
            }
        }
    }

    // Dialogs
    if (uiState.isProfileSurveyOpen) {
        ProfileSurveyDialog(
            initialProfile = uiState.studentProfile,
            onDismiss = onCloseProfileDialog,
            onSave = onSaveProfile
        )
    }

    if (uiState.isCounsellorDialogVisible) {
        CounsellorContactDialog(
            studentName = uiState.studentProfile.studentName,
            reportText = reportText,
            onDismiss = onCloseCounsellorDialog
        )
    }
}

@Composable
fun LockedTopOpportunityCard(
    scoredCareer: ScoredCareer,
    onShowOpportunity: () -> Unit
) {
    val career = scoredCareer.career

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("locked_best_opportunity_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PaperSurfaceWarm),
        border = BorderStroke(2.dp, WarmClay.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Header Tags
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = WarmClay
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.surface, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "#1 HIGHEST FIT MATCH (${scoredCareer.fit}%)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.surface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ForestGreen.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "TIER-1 ELITE TRACK",
                        style = MaterialTheme.typography.labelSmall,
                        color = ForestGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Salary & Work Type Highlights
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Expected Salary:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                    }
                    Text(
                        text = career.salaryLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.BusinessCenter, contentDescription = null, tint = WarmClay, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Work Profile:", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        text = career.workType,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = InkTextPrimary,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.End
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Blurred Title & Syllabus Section with Frosted Glass Overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(PaperSurface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            ) {
                // Blurred underlying content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                        .blur(8.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = career.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = ForestGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = career.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Frosted lock overlay
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = PaperSurfaceWarm.copy(alpha = 0.85f)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = WarmClay, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "🔒 Elite Pathway & Entrance Blueprint Redacted",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = WarmClay
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Requires specialized Class 11 elective planning & college cutoffs",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Big Show Opportunity Button
            Button(
                onClick = onShowOpportunity,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("show_opportunity_button"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ForestGreen
                )
            ) {
                Icon(imageVector = Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Show Opportunity & Contact Counsellor Banty", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun EnhancedCareerItemCard(scoredCareer: ScoredCareer) {
    val career = scoredCareer.career
    val isUncommon = career.tag == CareerTag.UNCOMMON

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("career_card_${career.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = career.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = ForestGreen,
                        lineHeight = 24.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Match Fit: ${scoredCareer.fit}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = ForestGreen,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isUncommon) WarmClay.copy(alpha = 0.15f) else ForestGreen.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = career.tag.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isUncommon) WarmClay else ForestGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Highlighted Salary Banner
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = PaperSurfaceWarm,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = WarmClay, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Expected Salary:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                    }
                    Text(
                        text = career.salaryLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Metadata rows
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(PaperSurface)
                    .padding(12.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Type of Work", style = MaterialTheme.typography.bodySmall)
                    Text(
                        career.workType,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = InkTextPrimary,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.End
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Entry -> Senior Pay", style = MaterialTheme.typography.bodySmall)
                    Text("${career.salaryEntry} / ${career.salaryExperienced}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Industry Scope", style = MaterialTheme.typography.bodySmall)
                    Text(career.scope, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = ForestGreen)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Top Recruiters", style = MaterialTheme.typography.bodySmall)
                    Text(career.topRecruiters, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Education Cost", style = MaterialTheme.typography.bodySmall)
                    Text(career.costLabel, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }

                if (!scoredCareer.affordable || !scoredCareer.reachable) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(14.dp))
                        Text(
                            text = buildString {
                                if (!scoredCareer.affordable) append("Above base family budget (leverage scholarships/loans). ")
                                if (!scoredCareer.reachable) append("Requires relocation beyond preferred region.")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = WarningAmber,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = career.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Key Benefits: ${career.benefits}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun downloadAndShareReport(context: Context, studentName: String, reportText: String) {
    val sendIntent: Intent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_SUBJECT, "Margdarsh Career Dossier - ${studentName.ifBlank { "Candidate" }}")
        putExtra(Intent.EXTRA_TEXT, reportText)
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, "Download / Export Assessment Dossier")
    try {
        context.startActivity(shareIntent)
        Toast.makeText(context, "Exporting Margdarsh Career Dossier...", Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Margdarsh Career Dossier", reportText)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "Full dossier copied to clipboard!", Toast.LENGTH_LONG).show()
    }
}
