package com.gama.field.data.repository

import com.gama.field.data.dao.UserDao
import com.gama.field.data.model.User
import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {
    
    val allUsers: Flow<List<User>> = userDao.getAllUsers()
    
    suspend fun insert(user: User): Long {
        return userDao.insertUser(user)
    }
    
    suspend fun update(user: User) {
        userDao.updateUser(user)
    }
    
    suspend fun delete(user: User) {
        userDao.deleteUser(user)
    }

    suspend fun deleteAll() {
        userDao.deleteAll()
    }
    
    suspend fun getById(id: Long): User? {
        return userDao.getUserById(id)
    }
}
