package com.ia.walletx.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.ia.walletx.database.interfaces.IngresoProgramadoDao
import com.ia.walletx.database.interfaces.MetaDao
import com.ia.walletx.database.model.IngresoProgramadoEntity
import com.ia.walletx.database.model.MetaEntity

@Database(
    entities = [MetaEntity::class, IngresoProgramadoEntity::class],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun metaDao(): MetaDao
    abstract fun ingresoProgramadoDao(): IngresoProgramadoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "walletx_database"
                )
                    .fallbackToDestructiveMigration()  // ← IMPORTANTE
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
