package com.repairshop.app.ui.servicerecord

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.repairshop.core.domain.model.MediaAttachment
import com.repairshop.core.domain.repository.MediaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MediaViewModel @Inject constructor(
    private val mediaRepository: MediaRepository
) : ViewModel() {

    fun getMedia(recordId: Long): Flow<List<MediaAttachment>> {
        return mediaRepository.observeByServiceRecord(recordId)
    }

    fun addMedia(media: MediaAttachment) {
        viewModelScope.launch {
            mediaRepository.create(media)
        }
    }

    fun deleteMedia(id: Long) {
        viewModelScope.launch {
            mediaRepository.delete(id)
        }
    }
}
