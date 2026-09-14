package com.example.margdarsh.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.margdarsh.R
import com.example.margdarsh.data.StudentProfile
import com.example.margdarsh.ui.theme.ForestGreen
import com.example.margdarsh.ui.theme.PaperBackground
import com.example.margdarsh.ui.theme.WarmClay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSurveyDialog(
    initialProfile: StudentProfile,
    onDismiss: () -> Unit,
    onSave: (StudentProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    var studentName by remember { mutableStateOf(initialProfile.studentName) }
    var parentName by remember { mutableStateOf(initialProfile.parentName) }
    var phoneNumber by remember { mutableStateOf(initialProfile.phoneNumber) }
    var email by remember { mutableStateOf(initialProfile.email) }
    var studentClass by remember { mutableStateOf(initialProfile.studentClass) }
    var schoolName by remember { mutableStateOf(initialProfile.schoolName) }
    var city by remember { mutableStateOf(initialProfile.city) }

    val classOptions = listOf("Class 8", "Class 9", "Class 10", "Class 11", "Class 12", "Dropper / Target Exam")
    var classDropdownExpanded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = {
            // Cannot dismiss if required details are empty (Unskippable initial registration gate)
        },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        ),
        modifier = modifier
            .padding(16.dp)
            .fillMaxWidth()
            .testTag("profile_survey_dialog"),
        content = {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = PaperBackground,
                border = BorderStroke(1.5.dp, ForestGreen.copy(alpha = 0.5f)),
                shadowElevation = 12.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // MargDarsh Official Brand Badge
                    MargdarshLogoCompact(
                        iconSize = 28.dp,
                        textSize = 18,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Header with Counselor Badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.dr_bb_panchal_counsellor_1789197215041),
                            contentDescription = "Dr. B.B. Panchal",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(ForestGreen)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Dr. B.B. Panchal",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Verified",
                                    tint = ForestGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "Senior Career Counsellor • Bodhami Registered",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        shape = CircleShape,
                        color = ForestGreen.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = "MANDATORY CANDIDATE REGISTRATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = ForestGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Student & Parent Dossier",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ForestGreen,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "To generate an accurate psychometric evaluation and career roadmap, please complete this one-time candidate registration. Your results will be saved securely.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 1. Student Name (Mandatory)
                    OutlinedTextField(
                        value = studentName,
                        onValueChange = { studentName = it; errorMessage = "" },
                        label = { Text("Student Full Name *") },
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(20.dp))
                        },
                        modifier = Modifier.fillMaxWidth().testTag("profile_input_student_name"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ForestGreen,
                            focusedLabelColor = ForestGreen
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // 2. Parent Name (Mandatory)
                    OutlinedTextField(
                        value = parentName,
                        onValueChange = { parentName = it; errorMessage = "" },
                        label = { Text("Parent / Guardian Name *") },
                        leadingIcon = {
                            Icon(Icons.Default.FamilyRestroom, contentDescription = null, tint = WarmClay, modifier = Modifier.size(20.dp))
                        },
                        modifier = Modifier.fillMaxWidth().testTag("profile_input_parent_name"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = WarmClay,
                            focusedLabelColor = WarmClay
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // 3. Phone Number (Mandatory)
                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { 
                            phoneNumber = it
                            errorMessage = "" 
                        },
                        label = { Text("WhatsApp / Contact Phone *") },
                        placeholder = { Text("e.g. 9876543210") },
                        leadingIcon = {
                            Icon(Icons.Default.Phone, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(20.dp))
                        },
                        supportingText = {
                            Text("10-digit mobile number to receive career report", style = MaterialTheme.typography.bodySmall)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth().testTag("profile_input_phone"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // 4. Gmail Address
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; errorMessage = "" },
                        label = { Text("Student / Parent Gmail Address *") },
                        placeholder = { Text("student@gmail.com") },
                        leadingIcon = {
                            Icon(Icons.Default.Email, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(20.dp))
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth().testTag("profile_input_email"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // 5. Class Selection Dropdown
                    ExposedDropdownMenuBox(
                        expanded = classDropdownExpanded,
                        onExpandedChange = { classDropdownExpanded = it },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = studentClass,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Current Class / Grade *") },
                            leadingIcon = {
                                Icon(Icons.Default.School, contentDescription = null, tint = WarmClay, modifier = Modifier.size(20.dp))
                            },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = classDropdownExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .testTag("profile_input_class"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        ExposedDropdownMenu(
                            expanded = classDropdownExpanded,
                            onDismissRequest = { classDropdownExpanded = false }
                        ) {
                            classOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        studentClass = option
                                        classDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 6. School & City in a row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = schoolName,
                            onValueChange = { schoolName = it },
                            label = { Text("School") },
                            placeholder = { Text("e.g. DPS") },
                            leadingIcon = {
                                Icon(Icons.Default.Badge, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                            },
                            modifier = Modifier.weight(1.1f).testTag("profile_input_school"),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = city,
                            onValueChange = { city = it },
                            label = { Text("City") },
                            placeholder = { Text("e.g. Indore") },
                            leadingIcon = {
                                Icon(Icons.Default.LocationCity, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                            },
                            modifier = Modifier.weight(1f).testTag("profile_input_city"),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                    }

                    if (errorMessage.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Submit Registration Button - Only action available (No skip button)
                    Button(
                        onClick = {
                            if (studentName.isBlank()) {
                                errorMessage = "Please enter student name."
                                return@Button
                            }
                            if (parentName.isBlank()) {
                                errorMessage = "Please enter parent/guardian name."
                                return@Button
                            }
                            val digitsOnly = phoneNumber.filter { it.isDigit() }
                            if (phoneNumber.isBlank() || digitsOnly.length < 10) {
                                errorMessage = "Please enter a valid 10-digit mobile or WhatsApp number."
                                return@Button
                            }
                            if (email.isBlank() || !email.contains("@")) {
                                errorMessage = "Please enter a valid Gmail / Email."
                                return@Button
                            }
                            val cleanFormattedPhone = if (phoneNumber.trim().startsWith("+")) {
                                phoneNumber.trim()
                            } else if (digitsOnly.length == 10) {
                                "+91 $digitsOnly"
                            } else {
                                phoneNumber.trim()
                            }
                            onSave(
                                StudentProfile(
                                    studentName = studentName.trim(),
                                    parentName = parentName.trim(),
                                    phoneNumber = cleanFormattedPhone,
                                    email = email.trim(),
                                    studentClass = studentClass.trim(),
                                    schoolName = schoolName.trim(),
                                    city = city.trim()
                                )
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_profile_button"),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Register & Unlock Assessment", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    )
}
