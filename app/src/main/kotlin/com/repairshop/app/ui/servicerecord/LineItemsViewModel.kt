package com.repairshop.app.ui.servicerecord

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.repairshop.core.domain.model.LineItem
import com.repairshop.core.domain.repository.LineItemRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LineItemsViewModel @Inject constructor(
    private val lineItemRepository: LineItemRepository
) : ViewModel() {

    fun getLineItems(recordId: Long): Flow<List<LineItem>> {
        return lineItemRepository.observeByServiceRecord(recordId)
    }

    fun addLineItem(lineItem: LineItem) {
        viewModelScope.launch {
            lineItemRepository.create(lineItem)
        }
    }
}
