package com.gama.field.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.gama.field.data.model.InventoryPhoto
import kotlinx.coroutines.flow.Flow

@Dao
interface PhotoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoto(photo: InventoryPhoto): Long

    @Query("SELECT * FROM inventory_photos WHERE item = :item")
    fun getPhotosForItem(item: String): Flow<List<InventoryPhoto>>

    @Query("SELECT * FROM inventory_photos")
    fun getAllPhotos(): Flow<List<InventoryPhoto>>

    @Query("SELECT * FROM inventory_photos WHERE syncStatus = 'PENDIENTE'")
    suspend fun getPendingPhotos(): List<InventoryPhoto>

    @Query("SELECT MAX(consecutivo) FROM inventory_photos")
    suspend fun getMaxConsecutivo(): Int?

    @Query("UPDATE inventory_photos SET syncStatus = 'SYNCED' WHERE id = :id")
    suspend fun markAsSynced(id: Long)

    @Query("DELETE FROM inventory_photos")
    suspend fun deleteAll()

    @Query("DELETE FROM inventory_photos WHERE id = :id")
    suspend fun deleteById(id: Long)
}
