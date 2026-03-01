package com.example.nextrace.presentation.audit

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.nextrace.presentation.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuditScreen(
    onBack: () -> Unit,
    navController: NavController,
    viewModel: AuditViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val scannedBarcode by viewModel.scannedBarcode.collectAsState()
    val verifiedSite by viewModel.verifiedSite.collectAsState()

    var hasCameraPermission by remember { mutableStateOf(false) }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    // Receive barcode from camera screen
    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle
    LaunchedEffect(Unit) {
        savedStateHandle?.getStateFlow("barcode_result", "")?.collect { barcode: String ->
            if (barcode.isNotEmpty()) {
                savedStateHandle.set("barcode_result", "")
                viewModel.onBarcodeScanned(barcode)
            }
        }
    }

    LaunchedEffect(uiState) {
        if (uiState is AuditUiState.Saved) {
            viewModel.reset()
            onBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Verify Asset") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Scan button
            OutlinedButton(
                onClick = {
                    if (hasCameraPermission) {
                        navController.navigate(Screen.Camera.createRoute(Screen.Camera.MODE_BARCODE))
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.QrCodeScanner, null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Scan Asset QR / Barcode")
            }

            if (scannedBarcode.isNotBlank()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Scanned: $scannedBarcode",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            when (val state = uiState) {
                is AuditUiState.AssetNotFound -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Text(
                            "Asset not found for this code. Please try again.",
                            modifier = Modifier.padding(12.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }

                is AuditUiState.AssetFound -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("✓ Asset Found", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("Name: ${state.asset.name}", style = MaterialTheme.typography.bodyMedium)
                            Text("Category: ${state.asset.category}", style = MaterialTheme.typography.bodySmall)
                            Text("S/N: ${state.asset.serialNumber}", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    OutlinedTextField(
                        value = verifiedSite,
                        onValueChange = { viewModel.verifiedSite.value = it },
                        label = { Text("Verified Site / Location *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Button(
                        onClick = { viewModel.verifyAsset(state.asset.assetId) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Mark as Verified")
                    }
                }

                is AuditUiState.Error -> {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                }

                is AuditUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                else -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Scan a QR code or barcode to begin verification",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}



