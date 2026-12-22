// SPDX-License-Identifier: GPL-3.0-or-later
package dev.itsvic.parceltracker.ui.views

import dev.itsvic.parceltracker.api.Service
import dev.itsvic.parceltracker.db.Parcel
import dev.itsvic.parceltracker.db.ParcelWithStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ParcelSearchTest {
  private val first =
      ParcelWithStatus(Parcel(1, "Office chair", "ABC-123", null, Service.EXAMPLE), null)
  private val archived =
      ParcelWithStatus(
          Parcel(2, "Chair cover", "XY987", null, Service.EXAMPLE, isArchived = true), null)
  private val all = listOf(first, archived)

  @Test
  fun findsPartialNamesAndIdsRegardlessOfCase() {
    assertEquals(listOf(first), filterParcels(all, " bC-1 "))
    assertEquals(listOf(archived), filterParcels(all, "COV"))
    assertEquals(all, filterParcels(all, "cHaIr"))
  }

  @Test
  fun clearingReturnsEveryRowAndPunctuationIsLiteral() {
    assertTrue(filterParcels(all, ".*").isEmpty())
    assertEquals(all, filterParcels(all, "  "))
    assertTrue(filterParcels(emptyList(), "chair").isEmpty())
    assertEquals(listOf(archived), filterParcels(listOf(archived), "chair"))
  }
}
