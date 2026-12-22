// SPDX-License-Identifier: GPL-3.0-or-later
package dev.itsvic.parceltracker.db

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import dev.itsvic.parceltracker.api.Service
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class DuplicateParcelTest {
  private val db =
      Room.inMemoryDatabaseBuilder(
              ApplicationProvider.getApplicationContext(), AppDatabase::class.java)
          .build()
  private val parcel =
      Parcel(humanName = "Book", parcelId = "AB123", postalCode = null, service = Service.DHL)

  @After fun close() = db.close()

  @Test
  fun existingRowsArePreservedAndTheCarrierIsPartOfTheKey() = runBlocking {
    val saved = parcel.copy(parcelId = " AB123 ", isArchived = true)
    val id = db.parcelDao().insert(saved)
    assertNull(db.parcelDao().insertIfNew(parcel.copy(humanName = "Another", parcelId = "ab123")))
    assertEquals(saved.copy(id = id.toInt()), db.parcelDao().getById(id.toInt()).first())
    assertNotNull(db.parcelDao().insertIfNew(parcel.copy(service = Service.UPS)))
    assertNotNull(db.parcelDao().insertIfNew(parcel.copy(parcelId = "AB124")))
  }

  @Test
  fun simultaneousAddsOnlyCreateOneRow() = runBlocking {
    val ids = List(2) { async { db.parcelDao().insertIfNew(parcel) } }.awaitAll()
    assertEquals(1, ids.filterNotNull().size)
    assertEquals(1, db.parcelDao().getAll().first().size)
  }
}
