package com.gama.field.data.repository

import com.gama.field.data.dao.PhotoDao
import com.gama.field.data.model.InventoryPhoto
import kotlinx.coroutines.flow.Flow

class PhotoRepository(private val photoDao: PhotoDao) {
    val allPhotos: Flow<List<InventoryPhoto>> = photoDao.getAllPhotos()

    suspend fun insertPhoto(photo: InventoryPhoto): Long {
        return photoDao.insertPhoto(photo)
    }

    fun getPhotosForItem(item: String): Flow<List<InventoryPhoto>> {
        return photoDao.getPhotosForItem(item)
    }

    suspend fun getPendingPhotos(): List<InventoryPhoto> {
        return photoDao.getPendingPhotos()
    }

    suspend fun getMaxConsecutivo(): Int {
        return photoDao.getMaxConsecutivo() ?: 0
    }

    suspend fun markAsSynced(id: Long) {
        photoDao.markAsSynced(id)
    }

    suspend fun deleteById(id: Long) {
        photoDao.deleteById(id)
    }

    suspend fun deleteAll() {
        photoDao.deleteAll()
    }
}
