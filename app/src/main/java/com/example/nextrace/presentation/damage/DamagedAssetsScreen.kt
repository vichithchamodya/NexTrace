package com.example.nextrace.presentation.damage

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nextrace.domain.model.DamageReport
import com.example.nextrace.domain.model.DamageStatus
import com.example.nextrace.presentation.common.ErrorStateBox
import com.example.nextrace.presentation.common.LoadingStateBox
import com.example.nextrace.presentation.assets.formatTimestamp
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.nextrace.ui.theme.AmberAccent
import com.example.nextrace.ui.theme.ErrorRed
import com.example.nextrace.ui.theme.TealAccent
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DamagedAssetsScreen(
    viewModel: DamagedAssetsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Damaged Assets", fontWeight = FontWeight.Bold)
                        Text(
                            "Assets temporarily removed from service",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is DamagedAssetsUiState.Loading -> LoadingStateBox()
            is DamagedAssetsUiState.Error -> ErrorStateBox(state.message)
            is DamagedAssetsUiState.Empty -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(TealAccent.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.CheckCircle, null, tint = TealAccent, modifier = Modifier.size(44.dp))
                        }
                        Text("All Clear!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            "No damaged assets at the moment.\nAll assets are in service.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
            is DamagedAssetsUiState.Success -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.reports, key = { it.reportId }) { report ->
                        DamageReportCard(
                            report = report,
                            onMarkRepair = { viewModel.markUnderRepair(report.reportId) },
                            onMarkRemoved = { viewModel.markRemoved(report.reportId) },
                            onMarkRestored = { viewModel.markRestored(report.reportId, report.assetId) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
fun DamageReportCard(
    report: DamageReport,
    onMarkRepair: () -> Unit,
    onMarkRemoved: () -> Unit,
    onMarkRestored: () -> Unit
) {
    var showRemoveDialog by remember { mutableStateOf(false) }
    var showRestoreDialog by remember { mutableStateOf(false) }

    if (showRemoveDialog) {
        AlertDialog(
            onDismissRequest = { showRemoveDialog = false },
            icon = { Icon(Icons.Default.DeleteForever, null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Permanently Remove Asset?") },
            text = {
                Text("\"${report.assetName}\" will be marked as removed from inventory. This action should only be used if the asset cannot be repaired.")
            },
            confirmButton = {
                Button(
                    onClick = { showRemoveDialog = false; onMarkRemoved() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Remove Asset") }
            },
            dismissButton = {
                OutlinedButton(onClick = { showRemoveDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showRestoreDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            icon = { Icon(Icons.Default.CheckCircle, null, tint = TealAccent) },
            title = { Text("Restore Asset?") },
            text = {
                Text("\"${report.assetName}\" will be marked as repaired and returned to the active asset list. It will be available for assignment again.")
            },
            confirmButton = {
                Button(
                    onClick = { showRestoreDialog = false; onMarkRestored() },
                    colors = ButtonDefaults.buttonColors(containerColor = TealAccent)
                ) { Text("Get Back to Service") }
            },
            dismissButton = {
                OutlinedButton(onClick = { showRestoreDialog = false }) { Text("Cancel") }
            }
        )
    }

    val (statusColor, statusBg, statusLabel, statusIcon) = when (report.status) {
        DamageStatus.PENDING -> Quadruple(ErrorRed, ErrorRed.copy(alpha = 0.12f), "Awaiting Action", Icons.Default.HourglassTop)
        DamageStatus.UNDER_REPAIR -> Quadruple(AmberAccent, AmberAccent.copy(alpha = 0.12f), "Under Repair", Icons.Default.Build)
        DamageStatus.REMOVED -> Quadruple(Color.Gray, Color.Gray.copy(alpha = 0.12f), "Removed", Icons.Default.DeleteForever)
        DamageStatus.RESTORED -> Quadruple(TealAccent, TealAccent.copy(alpha = 0.12f), "Restored", Icons.Default.CheckCircle)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Header row
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Photo or status icon
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(statusBg),
                    contentAlignment = Alignment.Center
                ) {
                    if (!report.photoPath.isNullOrBlank() && File(report.photoPath).exists()) {
                        AsyncImage(
                            model = File(report.photoPath),
                            contentDescription = report.assetName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Semi-transparent status overlay
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(statusColor.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.BottomEnd
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(3.dp)
                                    .size(16.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(statusColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(statusIcon, null, tint = Color.White, modifier = Modifier.size(10.dp))
                            }
                        }
                    } else {
                        Icon(Icons.Default.BrokenImage, null, tint = statusColor, modifier = Modifier.size(26.dp))
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        report.assetName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "Reported ${formatTimestamp(report.reportedAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                // Status chip
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(statusBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(statusIcon, null, tint = statusColor, modifier = Modifier.size(12.dp))
                        Text(statusLabel, style = MaterialTheme.typography.labelSmall, color = statusColor, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Description
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(12.dp)
            ) {
                Text(
                    report.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // PENDING: show Repair + Remove buttons
            if (report.status == DamageStatus.PENDING) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onMarkRepair,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberAccent),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AmberAccent.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Default.Build, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Send for Repair", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = { showRemoveDialog = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Default.DeleteForever, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Remove Asset", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // UNDER_REPAIR: show status banner + Get Back button
            if (report.status == DamageStatus.UNDER_REPAIR) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(AmberAccent.copy(alpha = 0.1f))
                        .padding(10.dp)
                ) {
                    Icon(Icons.Default.Build, null, tint = AmberAccent, modifier = Modifier.size(16.dp))
                    Text(
                        "This asset is currently being repaired.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberAccent,
                        modifier = Modifier.weight(1f)
                    )
                }
                Button(
                    onClick = { showRestoreDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TealAccent)
                ) {
                    Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Get Back to Service", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }

            // RESTORED: show restored banner with timestamp
            if (report.status == DamageStatus.RESTORED) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(TealAccent.copy(alpha = 0.1f))
                        .padding(10.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, null, tint = TealAccent, modifier = Modifier.size(16.dp))
                    Column {
                        Text(
                            "Asset returned to service",
                            style = MaterialTheme.typography.bodySmall,
                            color = TealAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (report.resolvedAt != null) {
                            Text(
                                "Restored ${formatTimestamp(report.resolvedAt)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TealAccent.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }

            // REMOVED: show removed info
            if (report.status == DamageStatus.REMOVED) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Gray.copy(alpha = 0.08f))
                        .padding(10.dp)
                ) {
                    Icon(Icons.Default.DeleteForever, null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                    Text(
                        "Permanently removed from inventory.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

// Helper to destructure 4 values
data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

