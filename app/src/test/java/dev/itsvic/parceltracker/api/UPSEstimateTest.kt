// SPDX-License-Identifier: GPL-3.0-or-later
package dev.itsvic.parceltracker.api

import com.squareup.moshi.Moshi
import java.time.LocalDate
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UPSEstimateTest {
  private val today = LocalDate.of(2026, 12, 31)
  private val january = UPSDeliveryService.DeliveryDateDetail("cms.stapp.jan", "2")

  @Test
  fun endOfDayUsesTheSuppliedTranslationAndTheUpcomingJanuary() {
    assertEquals(
        "Saturday, January 2, 2027\nTagesende",
        january.formatEstimate("cms.stapp.eod", "Tagesende", today, Locale.US))
    assertEquals(
        "Thursday, December 31, 2026\n3:00 PM",
        UPSDeliveryService.DeliveryDateDetail("cms.stapp.dec", "31")
            .formatEstimate("3:00 P.M.", "End of day", today.plusDays(1), Locale.US))
  }

  @Test
  fun anUnknownWindowKeepsOnlyTheDate() {
    for (window in listOf(null, " ", "cms.stapp.unknown")) {
      assertEquals(
          "Saturday, January 2, 2027",
          january.formatEstimate(window, "End of day", today, Locale.US))
    }
  }

  @Test
  fun invalidOptionalEstimatesDoNotInvalidateTracking() {
    val adapter = Moshi.Builder().build().adapter(UPSDeliveryService.DeliveryDateDetail::class.java)
    for (json in
        listOf(
            "{}",
            """{"monthCMSKey":"cms.stapp.feb","dayNum":"30"}""",
            """{"monthCMSKey":"other","dayNum":"1"}""",
            """{"monthCMSKey":"cms.stapp.jan","dayNum":"?"}""")) {
      assertNull(
          adapter.fromJson(json)!!.formatEstimate("cms.stapp.eod", "End of day", today, Locale.US))
    }
  }
}
