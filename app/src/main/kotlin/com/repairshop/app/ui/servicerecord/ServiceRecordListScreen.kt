package com.repairshop.app.ui.servicerecord

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.repairshop.app.ui.components.FilterChips
import com.repairshop.app.ui.components.FilterOption
import com.repairshop.app.ui.components.SearchBar
import com.repairshop.app.ui.components.ServiceRecordCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceRecordListScreen(
    onRecordClick: (Long) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ServiceRecordViewModel = hiltViewModel()
) {
    val uiState by viewModel.listUiState.collectAsStateWithLifecycle()

    val filterOptions = listOf(
        FilterOption("الكل", "ALL"),
        FilterOption("قيد الانتظار", "PENDING"),
        FilterOption("جاري العمل", "IN_PROGRESS"),
        FilterOption("مكتمل", "COMPLETED"),
        FilterOption("تم التسليم", "DELIVERED"),
        FilterOption("ملغي", "CANCELLED")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("سجلات الصيانة") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "إضافة سجل جديد"
                )
            }
        },
        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            SearchBar(
                query = uiState.searchQuery,
                onQueryChange = { viewModel.setSearchQuery(it) },
                placeholder = "بحث بالاسم، الهاتف، أو الجهاز...",
                modifier = Modifier.padding(16.dp)
            )

            FilterChips(
                options = filterOptions,
                selectedValue = uiState.selectedFilter,
                onSelectionChange = { viewModel.setFilter(it) },
                modifier = Modifier.padding(bottom = 8.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)
            ) {
                items(
                    items = uiState.filteredRecords,
                    key = { it.id }
                ) { record ->
                    ServiceRecordCard(
                        record = record,
                        onClick = { onRecordClick(record.id) }
                    )
                }
            }
        }
    }
}
