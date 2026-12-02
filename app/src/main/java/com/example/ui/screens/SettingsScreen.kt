package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.SettingsViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isExporting by remember { mutableStateOf(false) }
    var isImporting by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
        onResult = { uri ->
            uri?.let {
                isExporting = true
                scope.launch {
                    try {
                        val jsonData = viewModel.createBackupJson()
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            val bytes = jsonData.toByteArray(Charsets.UTF_8)
                            context.contentResolver.openOutputStream(it)?.use { outputStream ->
                                outputStream.write(bytes)
                            }
                        }
                        Toast.makeText(context, "Backup exported successfully", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(context, "Export failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                    } finally {
                        isExporting = false
                    }
                }
            }
        }
    )

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            uri?.let {
                isImporting = true
                scope.launch {
                    try {
                        val jsonData = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            context.contentResolver.openInputStream(it)?.bufferedReader()?.use { reader ->
                                reader.readText()
                            } ?: ""
                        }
                        
                        if (jsonData.isNotEmpty()) {
                            viewModel.restoreFromBackupJson(jsonData)
                            Toast.makeText(context, "Backup restored successfully", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Failed to read backup file", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        val msg = if (e.message?.contains("malformed JSON") == true) {
                            "Invalid file selected. Please select a valid JSON backup."
                        } else {
                            "Restore failed: ${e.localizedMessage}"
                        }
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                    } finally {
                        isImporting = false
                    }
                }
            }
        }
    )
    
    var showRestoreWarning by remember { mutableStateOf(false) }

    if (showRestoreWarning) {
        AlertDialog(
            onDismissRequest = { showRestoreWarning = false },
            title = { Text("Restore Data") },
            text = { Text("This will overwrite all current App data. Are you sure you want to proceed?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRestoreWarning = false
                        try {
                            importLauncher.launch(arrayOf("application/json"))
                        } catch (e: Exception) {
                            try {
                                importLauncher.launch(arrayOf("*/*"))
                            } catch (err: Exception) {
                                Toast.makeText(context, "Cannot open file picker", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                ) {
                    Text("Proceed")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreWarning = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("App Settings", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Data Management", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    
                    Text(
                        "Export a backup file containing all app data (Doctors list and Opsonin DB records).",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    
                    Button(
                        onClick = { exportLauncher.launch("invoice_calculator_backup.json") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isExporting
                    ) {
                        Text(if (isExporting) "Exporting..." else "Export All App Data")
                    }

                    HorizontalDivider()
                    
                    Text(
                        "Restore your data from a previously exported backup file.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    
                    OutlinedButton(
                        onClick = {
                            showRestoreWarning = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isImporting,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text(if (isImporting) "Restoring..." else "Import App Data")
                    }
                }
            }
        }
    }
}
