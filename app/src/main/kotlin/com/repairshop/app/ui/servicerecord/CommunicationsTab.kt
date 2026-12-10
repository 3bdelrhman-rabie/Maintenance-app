package com.repairshop.app.ui.servicerecord

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.repairshop.core.domain.model.CommunicationDirection
import com.repairshop.core.domain.model.CommunicationNote
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun CommunicationsTab(
    recordId: Long,
    modifier: Modifier = Modifier,
    viewModel: CommunicationsViewModel = hiltViewModel()
) {
    val notes by viewModel.getNotes(recordId).collectAsStateWithLifecycle(initialValue = emptyList())
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "إضافة ملاحظة"
                )
            }
        }
    ) { paddingValues ->
        if (notes.isEmpty()) {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "لا توجد ملاحظات بعد",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(notes) { note ->
                    CommunicationNoteCard(note = note)
                }
            }
        }
    }

    if (showAddDialog) {
        AddNoteDialog(
            recordId = recordId,
            onDismiss = { showAddDialog = false },
            onConfirm = { note ->
                viewModel.addNote(note)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun CommunicationNoteCard(
    note: CommunicationNote,
    modifier: Modifier = Modifier
) {
    val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
    val dateTime = Instant.ofEpochMilli(note.timestamp)
        .atZone(ZoneId.systemDefault())
        .toLocalDateTime()

    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = dateTime.format(dateFormatter),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = getDirectionLabel(note.direction),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (note.direction == CommunicationDirection.INBOUND) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.secondary
                    }
                )
            }

            HorizontalDivider()

            Text(
                text = note.note,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun AddNoteDialog(
    recordId: Long,
    onDismiss: () -> Unit,
    onConfirm: (CommunicationNote) -> Unit
) {
    var noteText by remember { mutableStateOf("") }
    var direction by remember { mutableStateOf(CommunicationDirection.INBOUND) }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة ملاحظة") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("الملاحظة") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 5,
                    minLines = 3
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = { direction = CommunicationDirection.INBOUND },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "واردة",
                            color = if (direction == CommunicationDirection.INBOUND) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                    TextButton(
                        onClick = { direction = CommunicationDirection.OUTBOUND },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "صادرة",
                            color = if (direction == CommunicationDirection.OUTBOUND) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (noteText.isNotBlank()) {
                        onConfirm(
                            CommunicationNote(
                                recordId = recordId,
                                note = noteText.trim(),
                                direction = direction,
                                timestamp = System.currentTimeMillis()
                            )
                        )
                    }
                }
            ) {
                Text("إضافة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

private fun getDirectionLabel(direction: CommunicationDirection): String {
    return when (direction) {
        CommunicationDirection.INBOUND -> "واردة"
        CommunicationDirection.OUTBOUND -> "صادرة"
    }
}
