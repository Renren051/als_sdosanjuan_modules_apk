package com.jannlawm.alssdosanjuan.ui.teacherprogress

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.jannlawm.alssdosanjuan.data.model.TeacherStudentItem
import com.jannlawm.alssdosanjuan.ui.components.StudentAvatar
import com.jannlawm.alssdosanjuan.ui.theme.DepEdBlue
import com.jannlawm.alssdosanjuan.ui.theme.brandAccentGreen
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherStudentDetailSheet(
    student: TeacherStudentItem,
    isSavingRemark: Boolean,
    isUploadingPhoto: Boolean,
    onDismiss: () -> Unit,
    onUploadPhoto: (learnerId: Int, uri: Uri) -> Unit,
    onSaveRemark: (learnerId: Int, remarks: String) -> Unit,
    onViewTelemetry: () -> Unit
) {
    val context = LocalContext.current
    val accentBlue = MaterialTheme.colorScheme.primary
    val accentGreen = MaterialTheme.colorScheme.brandAccentGreen
    var remarkText by remember(student.id, student.remarks) {
        mutableStateOf(student.remarks.orEmpty())
    }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        pendingCameraUri = null
        if (success && uri != null) {
            onUploadPhoto(student.id, uri)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            onUploadPhoto(student.id, uri)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header with Large Student Avatar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    StudentAvatar(
                        fullName = student.full_name,
                        photoPath = student.profile_photo_path,
                        photoUrl = student.profile_photo_url,
                        size = 64.dp,
                        accentColor = accentBlue
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = student.full_name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "LRN: ${student.lrn ?: "Not Assigned"} · ${student.tracking_number ?: student.username ?: student.email ?: "Learner"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = { shareStudentSummary(context, student) }) {
                    Icon(Icons.Default.Share, contentDescription = "Share progress summary", tint = accentBlue)
                }
            }

            // Camera / Photo Sync Controls
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Student Profile Picture", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Synced to website & student profile",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isUploadingPhoto) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = accentBlue)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val photoFile = File(context.cacheDir, "cam_student_${student.id}_${System.currentTimeMillis()}.jpg")
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    photoFile
                                )
                                pendingCameraUri = uri
                                takePictureLauncher.launch(uri)
                            },
                            enabled = !isUploadingPhoto,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DepEdBlue, contentColor = Color.White)
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Take Photo", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { galleryLauncher.launch("image/*") },
                            enabled = !isUploadingPhoto,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, accentBlue)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp), tint = accentBlue)
                            Spacer(Modifier.width(6.dp))
                            Text("Gallery", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = accentBlue)
                        }
                    }
                }
            }

            // Track + Demographic Badges
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DetailBadge(student.track_label ?: student.program_track ?: "ALS", accentBlue)
                DetailBadge(
                    student.enrollment_status?.replaceFirstChar { it.uppercase() } ?: "Enrolled",
                    accentGreen
                )
                if (student.is_4ps_beneficiary) DetailBadge("4Ps", Color(0xFFA78BFA))
                if (student.is_pwd) DetailBadge("PWD", Color(0xFFFBBF24))
                if (student.is_ip) DetailBadge("IP", Color(0xFF38BDF8))
            }

            // Student Profile Details + Contact Actions (Call / SMS)
            val primaryPhone = student.contact_number ?: student.emergency_contact_number
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = accentBlue.copy(alpha = 0.08f)),
                border = BorderStroke(1.dp, accentBlue.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Student Profile & Contact", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = accentBlue)

                    val profileSummary = listOfNotNull(
                        student.gender?.replaceFirstChar { it.uppercase() },
                        student.civil_status?.replaceFirstChar { it.uppercase() },
                        student.birthdate?.let { "Born $it" }
                    ).joinToString(" · ")
                    if (profileSummary.isNotBlank() || !student.highest_education_attained.isNullOrBlank()) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Outlined.Person, contentDescription = null, modifier = Modifier.size(16.dp), tint = accentBlue)
                            Spacer(Modifier.width(6.dp))
                            Column {
                                if (profileSummary.isNotBlank()) {
                                    Text(profileSummary, style = MaterialTheme.typography.bodySmall)
                                }
                                student.highest_education_attained?.takeIf { it.isNotBlank() }?.let { edu ->
                                    Text("Last schooling: $edu", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Outlined.Home, contentDescription = null, modifier = Modifier.size(16.dp), tint = accentBlue)
                        Spacer(Modifier.width(6.dp))
                        val addressParts = listOfNotNull(
                            student.street_address?.takeIf { it.isNotBlank() },
                            student.barangay?.takeIf { it.isNotBlank() }?.let { "Brgy. $it" },
                            student.city?.takeIf { it.isNotBlank() } ?: "San Juan City"
                        )
                        Text(
                            text = addressParts.joinToString(", "),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    if (!student.guardian_name.isNullOrBlank()) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Outlined.People, contentDescription = null, modifier = Modifier.size(16.dp), tint = accentBlue)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Guardian: ${student.guardian_name}" +
                                    (student.guardian_relationship?.let { " ($it)" } ?: ""),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    if (!primaryPhone.isNullOrBlank()) {
                        Text(
                            text = "Phone: $primaryPhone",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    try {
                                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$primaryPhone")))
                                    } catch (_: Exception) {}
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981), contentColor = Color.White)
                            ) {
                                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Call", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    try {
                                        context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$primaryPhone")))
                                    } catch (_: Exception) {}
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, accentBlue)
                            ) {
                                Icon(Icons.Default.Sms, contentDescription = null, modifier = Modifier.size(16.dp), tint = accentBlue)
                                Spacer(Modifier.width(6.dp))
                                Text("Text (SMS)", fontWeight = FontWeight.Bold, color = accentBlue)
                            }
                        }
                    } else {
                        Text(
                            text = "No phone number on file.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Quick Field Evaluation / Remarks
            Text("Field Evaluation & Remarks", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = remarkText,
                onValueChange = { remarkText = it },
                placeholder = { Text("Enter reading evaluation, portfolio notes, or home visit remark...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onSaveRemark(student.id, remarkText) },
                    enabled = !isSavingRemark && remarkText.isNotBlank(),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DepEdBlue, contentColor = Color.White)
                ) {
                    if (isSavingRemark) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                    } else {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save Remark", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(
                    onClick = onViewTelemetry,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, accentBlue)
                ) {
                    Icon(Icons.Outlined.Analytics, contentDescription = null, modifier = Modifier.size(16.dp), tint = accentBlue)
                    Spacer(Modifier.width(4.dp))
                    Text("Telemetry", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = accentBlue)
                }
            }
        }
    }
}

@Composable
private fun DetailBadge(label: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(0.5.dp, color.copy(alpha = 0.3f))
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

fun shareStudentSummary(context: Context, student: TeacherStudentItem) {
    val summary = buildString {
        appendLine("DepEd ALS SDO San Juan City - Learner Progress Report")
        appendLine("------------------------------------------------")
        appendLine("Learner: ${student.full_name}")
        appendLine("LRN: ${student.lrn ?: "N/A"}")
        appendLine("Track: ${student.track_label ?: student.program_track ?: "ALS"}")
        appendLine("CLC: ${student.clc_name ?: "N/A"}")
        appendLine("Status: ${student.enrollment_status?.replaceFirstChar { it.uppercase() } ?: "Enrolled"}")
        appendLine("Overall Progress: ${student.overall_progress_percent}%")
        appendLine("Modules Completed: ${student.completed_count} | Reading: ${student.in_progress_count} | Saved: ${student.downloaded_count}")
        student.remarks?.takeIf { it.isNotBlank() }?.let {
            appendLine("Field Remarks: $it")
        }
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "ALS Progress Summary - ${student.full_name}")
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    try {
        context.startActivity(Intent.createChooser(intent, "Share Learner Progress"))
    } catch (_: Exception) {}
}
