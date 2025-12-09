package com.ia.walletx.database.interfaces

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.ia.walletx.database.model.MetaEntity

@Dao
interface MetaDao {

    @Insert
    suspend fun insert(meta: MetaEntity)

    @Query("SELECT * FROM metas ORDER BY id DESC")
    suspend fun getAll(): List<MetaEntity>
}
