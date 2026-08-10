package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.PaymentAppConfig
import com.example.parser.DetectionStatus
import com.example.parser.NotificationPayload
import com.example.parser.NumberToWords
import com.example.parser.PaymentNotificationAnalyzer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Soundbox", appName)
  }

  @Test
  fun `test number to words conversion`() {
    assertEquals("Five Hundred rupees", NumberToWords.convertToIndianRupees(500.0))
    assertEquals("One Thousand rupees", NumberToWords.convertToIndianRupees(1000.0))
    assertEquals("One Lakh Fifty Thousand rupees", NumberToWords.convertToIndianRupees(150000.0))
  }

  @Test
  fun `test incoming payment notification detection`() {
    val enabledPkgs = setOf("com.phonepe.app", "com.google.android.apps.nbu.paisa.user")
    
    val payload1 = NotificationPayload("com.phonepe.app", "PhonePe", "₹500 received from Rahul")
    val res1 = PaymentNotificationAnalyzer.analyze(payload1, enabledPkgs)
    assertEquals(DetectionStatus.INCOMING_PAYMENT, res1.status)
    assertEquals(500.0, res1.amount!!, 0.01)

    // Outgoing should be ignored
    val payload2 = NotificationPayload("com.phonepe.app", "PhonePe", "₹500 sent to Rahul")
    val res2 = PaymentNotificationAnalyzer.analyze(payload2, enabledPkgs)
    assertEquals(DetectionStatus.NOT_INCOMING_PAYMENT, res2.status)
  }
}

