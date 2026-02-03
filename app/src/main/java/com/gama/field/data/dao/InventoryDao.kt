package com.gama.field.data.dao

import androidx.room.*
import com.gama.field.data.model.InventoryItem
import kotlinx.coroutines.flow.Flow

@Dao
interface InventoryDao {
    @Query("SELECT * FROM inventory ORDER BY createdAt DESC")
    fun getAllInventory(): Flow<List<InventoryItem>>
    
    @Query("SELECT * FROM inventory WHERE id = :id")
    suspend fun getInventoryById(id: Long): InventoryItem?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventory(item: InventoryItem): Long
    
    @Update
    suspend fun updateInventory(item: InventoryItem)
    
    @Delete
    suspend fun deleteInventory(item: InventoryItem)
    
    @Query("DELETE FROM inventory")
    suspend fun deleteAll()
}
