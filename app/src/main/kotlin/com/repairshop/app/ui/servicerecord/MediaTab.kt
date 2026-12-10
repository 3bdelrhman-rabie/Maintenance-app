package com.repairshop.app.ui.servicerecord

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.repairshop.core.domain.model.MediaAttachment
import com.repairshop.core.domain.model.MediaType
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun MediaTab(
    recordId: Long,
    modifier: Modifier = Modifier,
    viewModel: MediaViewModel = hiltViewModel()
) {
    val mediaList by viewModel.getMedia(recordId).collectAsStateWithLifecycle(initialValue = emptyList())

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { /* TODO: Camera/Gallery intent */ }) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "إضافة وسائط"
                )
            }
        }
    ) { paddingValues ->
        if (mediaList.isEmpty()) {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "لا توجد وسائط بعد",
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
                items(mediaList) { media ->
                    MediaCard(media = media)
                }
            }
        }
    }
}

@Composable
private fun MediaCard(
    media: MediaAttachment,
    modifier: Modifier = Modifier
) {
    val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
    val dateTime = Instant.ofEpochMilli(media.uploadedAt)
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
            if (media.type == MediaType.IMAGE) {
                AsyncImage(
                    model = media.uri,
                    contentDescription = "صورة",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
                HorizontalDivider()
            }

            MediaDetailRow("النوع", getMediaTypeLabel(media.type))
            MediaDetailRow("التاريخ", dateTime.format(dateFormatter))
            MediaDetailRow("المسار", media.uri)
        }
    }
}

@Composable
private fun MediaDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1
        )
    }
}

private fun getMediaTypeLabel(type: MediaType): String {
    return when (type) {
        MediaType.IMAGE -> "صورة"
        MediaType.VIDEO -> "فيديو"
        MediaType.AUDIO -> "صوت"
        MediaType.DOCUMENT -> "مستند"
    }
}
