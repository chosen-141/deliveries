// SPDX-License-Identifier: GPL-3.0-or-later
package dev.itsvic.parceltracker.db

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import dev.itsvic.parceltracker.api.Service
import kotlinx.coroutines.flow.Flow

@Entity
data class Parcel(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val humanName: String,
    val parcelId: String,
    val postalCode: String?,
    val service: Service,
    @ColumnInfo(defaultValue = "0") val isArchived: Boolean = false,
    @ColumnInfo(defaultValue = "0") val archivePromptDismissed: Boolean = false,
)

data class ParcelWithStatus(
    @Embedded val parcel: Parcel,
    @Relation(parentColumn = "id", entityColumn = "parcelId") val status: ParcelStatus?,
)

@Dao
interface ParcelDao {
  @Query("SELECT * FROM parcel") fun getAll(): Flow<List<Parcel>>

  @Transaction @Query("SELECT * FROM parcel") fun getAllWithStatus(): Flow<List<ParcelWithStatus>>

  @Transaction
  @Query("SELECT * FROM parcel WHERE isArchived = 0")
  suspend fun getAllNonArchivedWithStatusAsync(): List<ParcelWithStatus>

  @Query("SELECT * FROM parcel WHERE id=:id LIMIT 1") fun getById(id: Int): Flow<Parcel>

  @Transaction
  @Query("SELECT * FROM Parcel WHERE id=:id")
  fun getWithStatusById(id: Int): Flow<ParcelWithStatus>

  @Insert suspend fun insert(parcel: Parcel): Long

  @Query(
      "SELECT EXISTS(SELECT 1 FROM Parcel WHERE service = :service AND trim(parcelId) = :trackingId COLLATE NOCASE)")
  suspend fun isTracked(service: Service, trackingId: String): Boolean

  // Serialize the check and the insert, including two quick taps on Add.
  @Transaction
  suspend fun insertIfNew(parcel: Parcel): Long? {
    val trackingId = parcel.parcelId.trim()
    if (isTracked(parcel.service, trackingId)) return null
    return insert(parcel.copy(parcelId = trackingId))
  }

  @Update suspend fun update(parcel: Parcel)

  @Delete suspend fun delete(parcel: Parcel)
}
