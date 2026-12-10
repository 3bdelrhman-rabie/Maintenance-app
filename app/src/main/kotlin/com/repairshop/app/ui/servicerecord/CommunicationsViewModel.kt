package com.repairshop.app.ui.servicerecord

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.repairshop.core.domain.model.CommunicationNote
import com.repairshop.core.domain.repository.CommunicationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CommunicationsViewModel @Inject constructor(
    private val communicationRepository: CommunicationRepository
) : ViewModel() {

    fun getNotes(recordId: Long): Flow<List<CommunicationNote>> {
        return communicationRepository.observeByServiceRecord(recordId)
    }

    fun addNote(note: CommunicationNote) {
        viewModelScope.launch {
            communicationRepository.create(note)
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch {
            communicationRepository.delete(id)
        }
    }
}
