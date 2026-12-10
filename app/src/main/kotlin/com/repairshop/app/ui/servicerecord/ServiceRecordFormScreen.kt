package com.repairshop.app.ui.servicerecord

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.repairshop.core.domain.model.ServiceRecord
import com.repairshop.core.domain.model.ServiceStatus
import com.repairshop.core.domain.repository.ServiceRecordRepository
import com.repairshop.core.domain.util.MoneyUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class ServiceRecordFormViewModel @Inject constructor(
    private val serviceRecordRepository: ServiceRecordRepository
) : androidx.lifecycle.ViewModel() {

    suspend fun loadRecord(recordId: Long): ServiceRecord? {
        return serviceRecordRepository.getById(recordId)
    }

    suspend fun saveRecord(record: ServiceRecord): Result<Long> {
        return try {
            val id = if (record.id == 0L) {
                serviceRecordRepository.create(record)
            } else {
                serviceRecordRepository.update(record)
                record.id
            }
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceRecordFormScreen(
    recordId: Long?,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ServiceRecordFormViewModel = hiltViewModel()
) {
    var deviceType by remember { mutableStateOf("") }
    var deviceBrand by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var issueDescription by remember { mutableStateOf("") }
    var serviceType by remember { mutableStateOf("") }
    var status by remember { mutableStateOf(ServiceStatus.PENDING) }
    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var receivedDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var deliveryDate by remember { mutableStateOf("") }
    var serviceFee by remember { mutableStateOf("") }
    var sparesUsedCost by remember { mutableStateOf("") }
    var profitShare by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var statusExpanded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()
    val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    LaunchedEffect(recordId) {
        recordId?.let { id ->
            viewModel.loadRecord(id)?.let { record ->
                deviceType = record.deviceType
                deviceBrand = record.deviceBrand
                model = record.model
                issueDescription = record.issueDescription
                serviceType = record.serviceType
                status = record.status
                customerName = record.customerName
                customerPhone = record.customerPhone
                receivedDate = record.receivedDate.format(dateFormatter)
                deliveryDate = record.deliveryDate?.format(dateFormatter) ?: ""
                serviceFee = MoneyUtils.formatMinorUnits(record.serviceFeeMinorUnits)
                sparesUsedCost = MoneyUtils.formatMinorUnits(record.sparesUsedCostMinorUnits)
                profitShare = record.profitShareMinorUnits?.let { MoneyUtils.formatMinorUnits(it) } ?: ""
                notes = record.notes ?: ""
            }
        }
    }

    val isEditMode = recordId != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "تعديل السجل" else "سجل جديد") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع"
                        )
                    }
                }
            )
        },
        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = deviceType,
                onValueChange = { deviceType = it },
                label = { Text("نوع الجهاز") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = deviceBrand,
                onValueChange = { deviceBrand = it },
                label = { Text("الماركة") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = model,
                onValueChange = { model = it },
                label = { Text("الموديل") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = issueDescription,
                onValueChange = { issueDescription = it },
                label = { Text("وصف المشكلة") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = serviceType,
                onValueChange = { serviceType = it },
                label = { Text("نوع الخدمة") },
                modifier = Modifier.fillMaxWidth()
            )

            ExposedDropdownMenuBox(
                expanded = statusExpanded,
                onExpandedChange = { statusExpanded = it }
            ) {
                OutlinedTextField(
                    value = getStatusLabel(status),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("الحالة") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = statusExpanded,
                    onDismissRequest = { statusExpanded = false }
                ) {
                    ServiceStatus.entries.forEach { statusOption ->
                        DropdownMenuItem(
                            text = { Text(getStatusLabel(statusOption)) },
                            onClick = {
                                status = statusOption
                                statusExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = customerName,
                onValueChange = { customerName = it },
                label = { Text("اسم العميل") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = customerPhone,
                onValueChange = { customerPhone = it },
                label = { Text("رقم الهاتف") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = receivedDate,
                onValueChange = { receivedDate = it },
                label = { Text("تاريخ الاستلام (YYYY-MM-DD)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = deliveryDate,
                onValueChange = { deliveryDate = it },
                label = { Text("تاريخ التسليم (YYYY-MM-DD) - اختياري") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = serviceFee,
                onValueChange = { serviceFee = it },
                label = { Text("رسوم الخدمة") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = sparesUsedCost,
                onValueChange = { sparesUsedCost = it },
                label = { Text("تكلفة القطع") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = profitShare,
                onValueChange = { profitShare = it },
                label = { Text("حصة الربح - اختياري") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("ملاحظات - اختياري") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("إلغاء")
                }

                Button(
                    onClick = {
                        scope.launch {
                            errorMessage = ""
                            val validationError = validateForm(
                                deviceType, deviceBrand, model, issueDescription,
                                serviceType, customerName, customerPhone,
                                receivedDate, serviceFee, sparesUsedCost
                            )

                            if (validationError != null) {
                                errorMessage = validationError
                                return@launch
                            }

                            // Parse money fields to Long minor units
                            val serviceFeeMinorUnits = MoneyUtils.parseToMinorUnits(serviceFee)
                            val sparesUsedCostMinorUnits = MoneyUtils.parseToMinorUnits(sparesUsedCost)
                            val profitShareMinorUnits = if (profitShare.isNotBlank()) {
                                MoneyUtils.parseToMinorUnits(profitShare)
                            } else null

                            if (serviceFeeMinorUnits == null || sparesUsedCostMinorUnits == null) {
                                errorMessage = "قيم المال غير صحيحة"
                                return@launch
                            }

                            val totalChargeMinorUnits = serviceFeeMinorUnits + sparesUsedCostMinorUnits

                            val record = ServiceRecord(
                                id = recordId ?: 0L,
                                deviceType = deviceType,
                                deviceBrand = deviceBrand,
                                model = model,
                                issueDescription = issueDescription,
                                serviceType = serviceType,
                                status = status,
                                customerName = customerName,
                                customerPhone = customerPhone,
                                receivedDate = LocalDate.parse(receivedDate, dateFormatter),
                                deliveryDate = if (deliveryDate.isNotBlank()) {
                                    LocalDate.parse(deliveryDate, dateFormatter)
                                } else null,
                                serviceFeeMinorUnits = serviceFeeMinorUnits,
                                sparesUsedCostMinorUnits = sparesUsedCostMinorUnits,
                                totalChargeMinorUnits = totalChargeMinorUnits,
                                profitShareMinorUnits = profitShareMinorUnits,
                                notes = notes.ifBlank { null },
                                createdAt = System.currentTimeMillis(),
                                updatedAt = System.currentTimeMillis()
                            )

                            viewModel.saveRecord(record)
                                .onSuccess { onNavigateBack() }
                                .onFailure { e ->
                                    errorMessage = "فشل حفظ السجل: ${e.message}"
                                }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("حفظ")
                }
            }
        }
    }
}

@Composable
private fun getStatusLabel(status: ServiceStatus): String {
    return when (status) {
        ServiceStatus.PENDING -> "قيد الانتظار"
        ServiceStatus.IN_PROGRESS -> "جاري العمل"
        ServiceStatus.COMPLETED -> "مكتمل"
        ServiceStatus.DELIVERED -> "تم التسليم"
        ServiceStatus.CANCELLED -> "ملغي"
    }
}

private fun validateForm(
    deviceType: String,
    deviceBrand: String,
    model: String,
    issueDescription: String,
    serviceType: String,
    customerName: String,
    customerPhone: String,
    receivedDate: String,
    serviceFee: String,
    sparesUsedCost: String
): String? {
    return when {
        deviceType.isBlank() -> "نوع الجهاز مطلوب"
        deviceBrand.isBlank() -> "الماركة مطلوبة"
        model.isBlank() -> "الموديل مطلوب"
        issueDescription.isBlank() -> "وصف المشكلة مطلوب"
        serviceType.isBlank() -> "نوع الخدمة مطلوب"
        customerName.isBlank() -> "اسم العميل مطلوب"
        customerPhone.isBlank() -> "رقم الهاتف مطلوب"
        receivedDate.isBlank() -> "تاريخ الاستلام مطلوب"
        serviceFee.isBlank() -> "رسوم الخدمة مطلوبة"
        sparesUsedCost.isBlank() -> "تكلفة القطع مطلوبة"
        MoneyUtils.parseToMinorUnits(serviceFee) == null -> "رسوم الخدمة يجب أن تكون رقماً"
        MoneyUtils.parseToMinorUnits(sparesUsedCost) == null -> "تكلفة القطع يجب أن تكون رقماً"
        else -> null
    }
}
