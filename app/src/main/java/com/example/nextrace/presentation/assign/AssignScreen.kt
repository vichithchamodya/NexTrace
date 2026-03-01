package com.example.nextrace.presentation.assign

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.nextrace.presentation.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignScreen(
    assetId: String,
    onBack: () -> Unit,
    navController: NavController,
    viewModel: AssignViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val asset by viewModel.asset.collectAsState()
    val assignedTo by viewModel.assignedTo.collectAsState()
    val projectName by viewModel.projectName.collectAsState()

    var hasCameraPermission by remember { mutableStateOf(false) }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle
    LaunchedEffect(Unit) {
        savedStateHandle?.getStateFlow("barcode_result", "")?.collect { value: String ->
            if (value.isNotEmpty()) {
                savedStateHandle.set("barcode_result", "")
            }
        }
    }

    LaunchedEffect(uiState) {
        if (uiState is AssignUiState.Saved) {
            viewModel.resetState()
            onBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Assign Asset") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            asset?.let {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Asset: ${it.name}", style = MaterialTheme.typography.titleMedium)
                        Text("S/N: ${it.serialNumber}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Site: ${it.siteLocation}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            OutlinedTextField(
                value = assignedTo,
                onValueChange = { viewModel.assignedTo.value = it },
                label = { Text("Employee Name *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = projectName,
                onValueChange = { viewModel.projectName.value = it },
                label = { Text("Project Name (optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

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
                Icon(Icons.Default.QrCodeScanner, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Scan Asset QR/Barcode to verify")
            }

            if (uiState is AssignUiState.Error) {
                Text(
                    text = (uiState as AssignUiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = { viewModel.assign() },
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState !is AssignUiState.Loading
            ) {
                if (uiState is AssignUiState.Loading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Confirm Assignment")
                }
            }
        }
    }
}
