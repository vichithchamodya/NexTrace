package com.example.nextrace.presentation.assets

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.nextrace.domain.model.Assignment
import com.example.nextrace.domain.model.Audit
import com.example.nextrace.presentation.common.ErrorStateBox
import com.example.nextrace.presentation.common.LoadingStateBox
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssetDetailScreen(
    assetId: String,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onAssign: () -> Unit,
    onAudit: () -> Unit,
    viewModel: AssetDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val assignments by viewModel.assignments.collectAsState()
    val audits by viewModel.audits.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Asset") },
            text = { Text("This will permanently delete the asset and all its history.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deleteAsset(onDeleted = onBack)
                }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Asset Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is AssetDetailUiState.Loading -> LoadingStateBox()
            is AssetDetailUiState.Error -> ErrorStateBox(state.message)
            is AssetDetailUiState.Success -> {
                val asset = state.asset
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Photo
                    if (asset.photoPath != null) {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            AsyncImage(
                                model = asset.photoPath,
                                contentDescription = "Asset Photo",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    // Asset Info Card
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(asset.name, style = MaterialTheme.typography.titleLarge)
                            DetailRow("Category", asset.category)
                            DetailRow("Serial Number", asset.serialNumber)
                            DetailRow("Site / Location", asset.siteLocation)
                            if (asset.qrBarcode != null) DetailRow("QR / Barcode", asset.qrBarcode)
                            DetailRow("Created", formatTimestamp(asset.createdAt))
                            DetailRow("Sync Status", if (asset.isSynced) "✓ Synced" else "⚠ Pending sync")
                        }
                    }

                    // Action Buttons
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onAssign, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.PersonPin, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Assign")
                    }
                    OutlinedButton(onClick = onAudit, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Task, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Audit")
                    }
                    }

                    // Assignment History
                    Text("Assignment History", style = MaterialTheme.typography.titleMedium)
                    if (assignments.isEmpty()) {
                        Text(
                            "No assignments yet",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        assignments.forEach { assignment ->
                            AssignmentHistoryItem(assignment)
                        }
                    }

                    // Audit History
                    Text("Audit / Verification History", style = MaterialTheme.typography.titleMedium)
                    if (audits.isEmpty()) {
                        Text(
                            "No audits yet",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        audits.forEach { audit ->
                            AuditHistoryItem(audit)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(130.dp)
        )
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun AssignmentHistoryItem(assignment: Assignment) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Assigned to: ${assignment.assignedTo}", style = MaterialTheme.typography.bodyMedium)
            if (assignment.projectName.isNotBlank()) Text("Project: ${assignment.projectName}", style = MaterialTheme.typography.bodySmall)
            Text("At: ${formatTimestamp(assignment.assignedAt)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
        }
    }
}

@Composable
fun AuditHistoryItem(audit: Audit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("✓ Verified at: ${audit.verifiedSite}", style = MaterialTheme.typography.bodyMedium)
            Text("On: ${formatTimestamp(audit.verifiedAt)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onTertiaryContainer)
        }
    }
}

fun formatTimestamp(ts: Long): String =
    SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(ts))


