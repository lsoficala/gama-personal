package com.gama.field.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.gama.field.data.dao.InventoryDao
import com.gama.field.data.dao.UserDao
import com.gama.field.data.model.Converters
import com.gama.field.data.model.InventoryItem
import com.gama.field.data.model.InventoryPhoto
import com.gama.field.data.model.User

@Database(
    entities = [InventoryItem::class, User::class, InventoryPhoto::class],
    version = 7,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun inventoryDao(): InventoryDao
    abstract fun userDao(): UserDao
    abstract fun photoDao(): com.gama.field.data.dao.PhotoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gama_field_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
