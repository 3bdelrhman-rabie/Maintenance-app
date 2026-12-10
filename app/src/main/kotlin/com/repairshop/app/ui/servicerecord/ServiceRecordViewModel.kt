package com.repairshop.app.ui.servicerecord

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.repairshop.core.domain.model.ServiceRecord
import com.repairshop.core.domain.model.ServiceStatus
import com.repairshop.core.domain.repository.ServiceRecordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ServiceRecordListUiState(
    val records: List<ServiceRecord> = emptyList(),
    val filteredRecords: List<ServiceRecord> = emptyList(),
    val selectedFilter: String = "ALL",
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

data class ServiceRecordDetailUiState(
    val record: ServiceRecord? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ServiceRecordViewModel @Inject constructor(
    private val serviceRecordRepository: ServiceRecordRepository
) : ViewModel() {

    private val _listUiState = MutableStateFlow(ServiceRecordListUiState())
    val listUiState: StateFlow<ServiceRecordListUiState> = _listUiState.asStateFlow()

    private val _detailUiState = MutableStateFlow(ServiceRecordDetailUiState())
    val detailUiState: StateFlow<ServiceRecordDetailUiState> = _detailUiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow("ALL")

    val records: StateFlow<List<ServiceRecord>> = _selectedFilter
        .flatMapLatest { filter ->
            when (filter) {
                "ALL" -> serviceRecordRepository.observeAll()
                "PENDING" -> serviceRecordRepository.observeByStatus(ServiceStatus.PENDING)
                "IN_PROGRESS" -> serviceRecordRepository.observeByStatus(ServiceStatus.IN_PROGRESS)
                "COMPLETED" -> serviceRecordRepository.observeByStatus(ServiceStatus.COMPLETED)
                "DELIVERED" -> serviceRecordRepository.observeByStatus(ServiceStatus.DELIVERED)
                "CANCELLED" -> serviceRecordRepository.observeByStatus(ServiceStatus.CANCELLED)
                else -> serviceRecordRepository.observeAll()
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            records.collect { allRecords ->
                val filtered = if (_searchQuery.value.isBlank()) {
                    allRecords
                } else {
                    allRecords.filter { record ->
                        record.customerName.contains(_searchQuery.value, ignoreCase = true) ||
                        record.customerPhone.contains(_searchQuery.value) ||
                        record.deviceBrand.contains(_searchQuery.value, ignoreCase = true) ||
                        record.model.contains(_searchQuery.value, ignoreCase = true) ||
                        record.deviceType.contains(_searchQuery.value, ignoreCase = true)
                    }
                }
                _listUiState.value = _listUiState.value.copy(
                    records = allRecords,
                    filteredRecords = filtered,
                    selectedFilter = _selectedFilter.value,
                    searchQuery = _searchQuery.value
                )
            }
        }
    }

    fun setFilter(filter: String) {
        _selectedFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        val filtered = if (query.isBlank()) {
            _listUiState.value.records
        } else {
            _listUiState.value.records.filter { record ->
                record.customerName.contains(query, ignoreCase = true) ||
                record.customerPhone.contains(query) ||
                record.deviceBrand.contains(query, ignoreCase = true) ||
                record.model.contains(query, ignoreCase = true) ||
                record.deviceType.contains(query, ignoreCase = true)
            }
        }
        _listUiState.value = _listUiState.value.copy(
            searchQuery = query,
            filteredRecords = filtered
        )
    }

    fun loadRecordDetail(recordId: Long) {
        viewModelScope.launch {
            _detailUiState.value = _detailUiState.value.copy(isLoading = true)
            serviceRecordRepository.observeById(recordId).collect { record ->
                _detailUiState.value = ServiceRecordDetailUiState(
                    record = record,
                    isLoading = false,
                    error = if (record == null) "السجل غير موجود" else null
                )
            }
        }
    }

    fun deleteRecord(recordId: Long, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                serviceRecordRepository.delete(recordId)
                onSuccess()
            } catch (e: Exception) {
                _detailUiState.value = _detailUiState.value.copy(
                    error = "فشل حذف السجل: ${e.message}"
                )
            }
        }
    }
}
