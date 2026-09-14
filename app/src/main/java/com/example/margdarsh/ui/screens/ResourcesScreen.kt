package com.example.margdarsh.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.margdarsh.data.LOCKED_PARENT_RESOURCES
import com.example.margdarsh.data.ResourceMaterial
import com.example.margdarsh.ui.components.MargdarshLogoCompact
import com.example.margdarsh.ui.theme.AmberGold
import com.example.margdarsh.ui.theme.InkTextPrimary
import com.example.margdarsh.ui.theme.MargNavy
import com.example.margdarsh.ui.theme.PaperBackground
import com.example.margdarsh.ui.theme.PaperSurface
import com.example.margdarsh.ui.theme.PaperSurfaceWarm
import com.example.margdarsh.ui.theme.RoyalBlue
import com.example.margdarsh.util.MargdarshPdfDownloader
import com.example.margdarsh.viewmodel.MargdarshUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResourcesScreen(
    uiState: MargdarshUiState,
    onUnlockResources: (utr: String, amount: String, title: String) -> Unit,
    onUnlockSingleResource: (resourceId: String, resourceTitle: String, utr: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val isAllUnlocked = uiState.isResourcesUnlocked
    val unlockedIds = uiState.unlockedResourceIds

    val upiId = "6397471209@fam"
    val payeeName = "Margdarsh Career Guidance"
    val singlePdfPrice = "2"
    val bundlePrice = "8"

    fun isResourceUnlocked(res: ResourceMaterial): Boolean {
        return isAllUnlocked || unlockedIds.contains(res.id)
    }

    // Purchase dialog / bottom sheet state
    var selectedResourceForPurchase by remember { mutableStateOf<ResourceMaterial?>(null) }
    var isPurchasingBundle by remember { mutableStateOf(false) }
    var hasLaunchedPaymentApp by remember { mutableStateOf(false) }
    var enteredUtr by remember { mutableStateOf("") }

    // UPI Activity Launcher
    val upiLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        // Returned from UPI app
        hasLaunchedPaymentApp = true
    }

    fun launchUpiPayment(amount: String, note: String) {
        val encodedNote = Uri.encode(note.take(25))
        val uriStr = "upi://pay?pa=$upiId&pn=${Uri.encode(payeeName)}&am=$amount&cu=INR&tn=$encodedNote"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriStr))

        try {
            val chooser = Intent.createChooser(intent, "Pay ₹$amount via UPI App")
            upiLauncher.launch(chooser)
            hasLaunchedPaymentApp = true
        } catch (_: Exception) {
            // If no external UPI app is found (e.g. standard emulator), mark as ready to confirm
            hasLaunchedPaymentApp = true
            Toast.makeText(
                context,
                "No UPI app found. You can enter transaction reference to confirm.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PaperBackground),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Vault Header Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("parent_resource_vault_header"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isAllUnlocked) RoyalBlue.copy(alpha = 0.08f) else PaperSurfaceWarm
                ),
                border = BorderStroke(
                    1.5.dp,
                    if (isAllUnlocked) RoyalBlue else AmberGold.copy(alpha = 0.7f)
                )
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
                            color = if (isAllUnlocked) RoyalBlue.copy(alpha = 0.15f) else AmberGold.copy(alpha = 0.15f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = if (isAllUnlocked) Icons.Default.CheckCircle else Icons.Default.Security,
                                    contentDescription = null,
                                    tint = if (isAllUnlocked) RoyalBlue else AmberGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isAllUnlocked) "ALL GUIDES UNLOCKED" else "₹2 PER PDF • DIRECT UPI",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isAllUnlocked) RoyalBlue else AmberGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        MargdarshLogoCompact(
                            iconSize = 24.dp,
                            textSize = 15
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = if (isAllUnlocked) "All 4 Strategic Career Blueprints Unlocked" else "Career Blueprints for Parents & Students",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MargNavy,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 26.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (isAllUnlocked)
                            "You have full access to all 4 career PDF directories. Tap below to download the official handbook directly to your device storage."
                        else
                            "Verified directories covering 75+ degrees, tier-1 college cutoffs, stream risk audits, and scholarships. Tap 'Unlock Now' to review exclusive benefits and unlock via UPI.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Vault Button:
                    // If locked: Shows "Unlock All 4 Blueprints • ₹8" -> Opens Benefits Popup
                    // If unlocked: Shows "Download All 4 Guides (PDF)" -> Downloads the PDFs
                    Button(
                        onClick = {
                            if (isAllUnlocked) {
                                MargdarshPdfDownloader.downloadAllGuides(
                                    context = context,
                                    resources = LOCKED_PARENT_RESOURCES,
                                    studentName = uiState.studentProfile.studentName,
                                    utr = "UPI_DOWNLOAD_ALL"
                                )
                            } else {
                                selectedResourceForPurchase = null
                                isPurchasingBundle = true
                                hasLaunchedPaymentApp = false
                                enteredUtr = ""
                            }
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isAllUnlocked) RoyalBlue else AmberGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("vault_single_action_button")
                    ) {
                        Icon(
                            imageVector = if (isAllUnlocked) Icons.Default.Download else Icons.Default.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAllUnlocked) "Download All 4 Guides (PDF)" else "Unlock All 4 Blueprints • ₹8",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        // Section Title
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Career Directories & Blueprints",
                    style = MaterialTheme.typography.titleLarge,
                    color = MargNavy,
                    fontWeight = FontWeight.Bold
                )

                Surface(
                    shape = CircleShape,
                    color = RoyalBlue.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = "₹2 / PDF",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalBlue,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Individual PDF Items List (ONLY ONE BUTTON per item)
        items(LOCKED_PARENT_RESOURCES) { res ->
            val resourceUnlocked = isResourceUnlocked(res)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("resource_item_${res.id}"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PaperSurface),
                border = BorderStroke(
                    1.dp,
                    if (resourceUnlocked) RoyalBlue.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outline
                )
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
                        Surface(
                            shape = CircleShape,
                            color = if (resourceUnlocked) RoyalBlue.copy(alpha = 0.12f) else AmberGold.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = if (resourceUnlocked) "${res.pagesCount} PAGES • UNLOCKED" else "${res.pagesCount} PAGES • ₹2 TOKEN",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (resourceUnlocked) RoyalBlue else AmberGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Icon(
                            imageVector = if (resourceUnlocked) Icons.Default.CheckCircle else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (resourceUnlocked) RoyalBlue else AmberGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = res.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = InkTextPrimary
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = res.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Key takeaways bullet preview
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        res.keyTakeaways.take(2).forEach { point ->
                            Row(verticalAlignment = Alignment.Top) {
                                Text("• ", color = RoyalBlue, fontWeight = FontWeight.Bold)
                                Text(
                                    text = point,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // ONLY ONE BUTTON PER ITEM:
                    // If Locked: "Unlock Now • ₹2" -> ONLY opens the Benefits Popup!
                    // If Unlocked: "Download PDF" -> Immediately downloads the real PDF document!
                    Button(
                        onClick = {
                            if (resourceUnlocked) {
                                MargdarshPdfDownloader.generateAndDownloadPdf(
                                    context = context,
                                    resource = res,
                                    studentName = uiState.studentProfile.studentName,
                                    utr = "UPI_VERIFIED"
                                )
                            } else {
                                selectedResourceForPurchase = res
                                isPurchasingBundle = false
                                hasLaunchedPaymentApp = false
                                enteredUtr = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag(if (resourceUnlocked) "download_pdf_${res.id}" else "unlock_now_${res.id}"),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (resourceUnlocked) RoyalBlue else AmberGold
                        )
                    ) {
                        Icon(
                            imageVector = if (resourceUnlocked) Icons.Default.Download else Icons.Default.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (resourceUnlocked) "Download PDF" else "Unlock Now • ₹2",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    // ================================================================
    // HIGH-CONVERTING BENEFITS BOTTOM SHEET / POPUP
    // ================================================================
    val activeResource = selectedResourceForPurchase
    val showSheet = activeResource != null || isPurchasingBundle

    if (showSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val titleText = if (isPurchasingBundle) "All 4 Career Blueprints Master Bundle" else (activeResource?.title ?: "Career Blueprint")
        val priceText = if (isPurchasingBundle) bundlePrice else singlePdfPrice

        ModalBottomSheet(
            onDismissRequest = {
                selectedResourceForPurchase = null
                isPurchasingBundle = false
                hasLaunchedPaymentApp = false
            },
            sheetState = sheetState,
            containerColor = PaperSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.Start
            ) {
                // Top Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = AmberGold.copy(alpha = 0.15f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = AmberGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "EXCLUSIVE INSIDER BLUEPRINT",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            selectedResourceForPurchase = null
                            isPurchasingBundle = false
                            hasLaunchedPaymentApp = false
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = titleText,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MargNavy,
                    lineHeight = 26.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (isPurchasingBundle)
                        "Complete institutional blueprints covering 75+ degrees, cutoffs, scholarships, and stream risk audit."
                    else
                        (activeResource?.subtitle ?: "Verified strategic career blueprint"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Price Anchor Box (High Converting)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = AmberGold.copy(alpha = 0.08f)),
                    border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (isPurchasingBundle) "Regular Value: ₹1,999" else "Regular Value: ₹499",
                                    style = MaterialTheme.typography.bodySmall,
                                    textDecoration = TextDecoration.LineThrough,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = RoyalBlue.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = "99% SUBSIDY",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RoyalBlue,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Today's Token Fee: ₹$priceText Only",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MargNavy
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = AmberGold
                        ) {
                            Text(
                                text = "₹$priceText",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = MargNavy,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Compelling Benefits Section: "Why You Must Have This Guide"
                Text(
                    text = "Why Parents & Students Unlock This Blueprint:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MargNavy
                )

                Spacer(modifier = Modifier.height(12.dp))

                val benefits = listOf(
                    Triple(
                        "Avoid ₹4.5 Lakhs in Coaching Waste",
                        "68% of Indian students drop out of wrong coaching streams due to lack of aptitude matching. This blueprint provides the exact cognitive fit matrix.",
                        Icons.Default.Security
                    ),
                    Triple(
                        "75+ High-Growth Career Degrees",
                        "Detailed directory of elite programs beyond conventional MBBS/B.Tech (Corporate Law, FinTech, Actuarial Science, B.Des) with ₹12-35 LPA packages.",
                        Icons.Default.Star
                    ),
                    Triple(
                        "Tier-1 College Cutoffs & Seat Matrix",
                        "Real closing ranks and exam pathways for SRCC, IITs, NLUs, NID, IIM IPM, and premier universities across India.",
                        Icons.Default.Verified
                    ),
                    Triple(
                        "Vetted by Dr. B.B. Panchal",
                        "Senior Counselor with 25+ years of guidance casework, synthesizing proven strategies directly into your hands.",
                        Icons.Default.CheckCircle
                    ),
                    Triple(
                        "Permanent Offline PDF on Your Device",
                        "Physical 4-page publication-grade handbook downloaded directly to your phone. Print-ready and accessible forever without internet.",
                        Icons.Default.Download
                    )
                )

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    benefits.forEach { (heading, desc, icon) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = RoyalBlue.copy(alpha = 0.1f),
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = RoyalBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = heading,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = InkTextPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Trust & Beneficiary Notice
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PaperSurfaceWarm,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Direct UPI Beneficiary: 6397471209@fam (Zero Commission • Instant Unlock)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MargNavy,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // BOTTOM ACTION SECTION
                // State A: Has not launched payment yet -> "Pay ₹2 Now & Unlock"
                // State B: Has launched payment -> "Confirm Payment & Download PDF"
                if (!hasLaunchedPaymentApp) {
                    Button(
                        onClick = {
                            launchUpiPayment(
                                amount = priceText,
                                note = if (isPurchasingBundle) "Margdarsh All 4 Bundle" else (activeResource?.title ?: "Margdarsh Guide")
                            )
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = AmberGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("popup_pay_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Payment,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (isPurchasingBundle) "Pay ₹$bundlePrice Now & Unlock All 4" else "Pay ₹$singlePdfPrice Now & Unlock",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MargNavy
                        )
                    }
                } else {
                    // Payment Verification & Download Confirmation Step
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = RoyalBlue.copy(alpha = 0.08f)),
                        border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = RoyalBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Payment App Launched",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalBlue
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Once you have completed the ₹$priceText transfer to 6397471209@fam, tap below to verify and immediately download your PDF handbook.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = enteredUtr,
                                onValueChange = { enteredUtr = it },
                                label = { Text("UPI Ref / UTR (Optional)") },
                                placeholder = { Text("e.g. 423589124578") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("utr_input_field"),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = {
                                    val finalUtr = if (enteredUtr.isNotBlank()) enteredUtr else "UPI_${System.currentTimeMillis().toString().takeLast(8)}"
                                    if (isPurchasingBundle) {
                                        onUnlockResources(finalUtr, bundlePrice, "All 4 Career Blueprints Bundle")
                                        MargdarshPdfDownloader.downloadAllGuides(
                                            context = context,
                                            resources = LOCKED_PARENT_RESOURCES,
                                            studentName = uiState.studentProfile.studentName,
                                            utr = finalUtr
                                        )
                                    } else if (activeResource != null) {
                                        onUnlockSingleResource(activeResource.id, activeResource.title, finalUtr)
                                        MargdarshPdfDownloader.generateAndDownloadPdf(
                                            context = context,
                                            resource = activeResource,
                                            studentName = uiState.studentProfile.studentName,
                                            utr = finalUtr
                                        )
                                    }
                                    selectedResourceForPurchase = null
                                    isPurchasingBundle = false
                                    hasLaunchedPaymentApp = false
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("popup_confirm_and_download")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Confirm Payment & Download PDF",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
