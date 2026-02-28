package com.gama.field.data.repository

import com.gama.field.data.dao.InventoryDao
import com.gama.field.data.model.InventoryItem
import kotlinx.coroutines.flow.Flow

class InventoryRepository(private val inventoryDao: InventoryDao) {
    
    val allInventory: Flow<List<InventoryItem>> = inventoryDao.getAllInventory()
    
    suspend fun insert(item: InventoryItem): Long {
        return inventoryDao.insertInventory(item)
    }
    
    suspend fun update(item: InventoryItem) {
        inventoryDao.updateInventory(item)
    }
    
    suspend fun delete(item: InventoryItem) {
        inventoryDao.deleteInventory(item)
    }

    suspend fun deleteAll() {
        inventoryDao.deleteAll()
    }
    
    suspend fun getById(id: Long): InventoryItem? {
        return inventoryDao.getInventoryById(id)
    }
}
