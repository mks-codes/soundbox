package com.example.service

import com.example.data.model.PaymentRecord
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object PaymentEventBus {
    private val _paymentEvents = MutableSharedFlow<PaymentRecord>(extraBufferCapacity = 10)
    val paymentEvents: SharedFlow<PaymentRecord> = _paymentEvents.asSharedFlow()

    fun emitPayment(record: PaymentRecord) {
        _paymentEvents.tryEmit(record)
    }
}
