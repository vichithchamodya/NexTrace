package com.example.nextrace.presentation.assets

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.nextrace.presentation.navigation.Screen

val ASSET_CATEGORIES = listOf("Equipment", "Tools", "Vehicles", "Electronics", "Furniture", "Other")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditAssetScreen(
    assetId: String?,
    onBack: () -> Unit,
    navController: NavController,
    viewModel: AddEditAssetViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val name by viewModel.name.collectAsState()
    val category by viewModel.category.collectAsState()
    val serialNumber by viewModel.serialNumber.collectAsState()
    val siteLocation by viewModel.siteLocation.collectAsState()
    val photoPath by viewModel.photoPath.collectAsState()
    val qrBarcode by viewModel.qrBarcode.collectAsState()

    var categoryExpanded by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf(false) }

    var hasCameraPermission by remember { mutableStateOf(false) }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    // Barcode + photo results from camera screen via SavedStateHandle
    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle
    LaunchedEffect(Unit) {
        savedStateHandle?.getStateFlow("barcode_result", "")?.collect { value: String ->
            if (value.isNotEmpty()) {
                viewModel.onBarcodeScanned(value)
                savedStateHandle.set("barcode_result", "")
            }
        }
    }
    LaunchedEffect(Unit) {
        savedStateHandle?.getStateFlow("photo_result", "")?.collect { value: String ->
            if (value.isNotEmpty()) {
                viewModel.photoPath.value = value
                savedStateHandle.set("photo_result", "")
            }
        }
    }

    LaunchedEffect(uiState) {
        if (uiState is AddEditUiState.Saved) {
            viewModel.resetState()
            onBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (assetId == null) "Add Asset" else "Edit Asset") },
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Photo preview
            photoPath?.let {
                Card(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = it,
                        contentDescription = "Asset Photo",
                        modifier = Modifier.fillMaxWidth().height(180.dp),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            // Photo capture button (navigates to CameraScreen)
            OutlinedButton(
                onClick = {
                    if (hasCameraPermission) {
                        navController.navigate(Screen.Camera.createRoute(Screen.Camera.MODE_PHOTO))
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.PhotoCamera, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (photoPath == null) "Capture Photo" else "Retake Photo")
            }

            OutlinedTextField(
                value = name,
                onValueChange = { viewModel.name.value = it; nameError = false },
                label = { Text("Asset Name *") },
                modifier = Modifier.fillMaxWidth(),
                isError = nameError,
                supportingText = if (nameError) ({ Text("Name is required") }) else null,
                singleLine = true
            )

            // Category dropdown
            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = it },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = category,
                    onValueChange = { viewModel.category.value = it },
                    label = { Text("Category") },
                    modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) }
                )
                ExposedDropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    ASSET_CATEGORIES.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = { viewModel.category.value = cat; categoryExpanded = false }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = serialNumber,
                onValueChange = { viewModel.serialNumber.value = it },
                label = { Text("Serial Number") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = siteLocation,
                onValueChange = { viewModel.siteLocation.value = it },
                label = { Text("Site / Location") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Barcode field with scan button
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = qrBarcode ?: "",
                    onValueChange = { viewModel.qrBarcode.value = it.ifBlank { null } },
                    label = { Text("QR / Barcode") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                IconButton(
                    onClick = {
                        if (hasCameraPermission) {
                            navController.navigate(Screen.Camera.createRoute(Screen.Camera.MODE_BARCODE))
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier.align(Alignment.CenterVertically)
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan Barcode")
                }
            }

            if (uiState is AddEditUiState.Error) {
                Text(
                    text = (uiState as AddEditUiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = {
                    if (name.isBlank()) { nameError = true; return@Button }
                    viewModel.saveAsset()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState !is AddEditUiState.Loading
            ) {
                if (uiState is AddEditUiState.Loading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(if (assetId == null) "Add Asset" else "Save Changes")
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
