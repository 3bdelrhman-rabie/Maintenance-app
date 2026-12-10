package com.repairshop.app.ui.servicerecord

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.repairshop.core.domain.model.Payment
import com.repairshop.core.domain.repository.PaymentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaymentsViewModel @Inject constructor(
    private val paymentRepository: PaymentRepository
) : ViewModel() {

    fun getPayments(recordId: Long): Flow<List<Payment>> {
        return paymentRepository.observeByServiceRecord(recordId)
    }

    fun addPayment(payment: Payment) {
        viewModelScope.launch {
            paymentRepository.create(payment)
        }
    }
}
