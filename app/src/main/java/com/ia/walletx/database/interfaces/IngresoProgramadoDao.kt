package com.ia.walletx.database.interfaces

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ia.walletx.database.model.IngresoProgramadoEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) para la tabla de ingresos_programados.
 * Proporciona métodos para insertar, actualizar y obtener datos.
 */
@Dao
interface IngresoProgramadoDao {

    // Obtiene todos los ingresos programados y los emite en tiempo real (Flow)
    @Query("SELECT * FROM ingresos_programados ORDER BY fecha ASC, hora ASC")
    fun getAllIngresosProgramados(): Flow<List<IngresoProgramadoEntity>>

    // Inserta un nuevo ingreso programado (reemplazando si ya existe un conflicto en la clave primaria)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIngresoProgramado(ingreso: IngresoProgramadoEntity)

    // Actualiza un ingreso programado existente
    @Update
    suspend fun updateIngresoProgramado(ingreso: IngresoProgramadoEntity)

    // Elimina un ingreso programado
    @Delete
    suspend fun deleteIngresoProgramado(ingreso: IngresoProgramadoEntity)

    // Obtener un ingreso programado por su ID
    @Query("SELECT * FROM ingresos_programados WHERE id = :ingresoId")
    suspend fun getIngresoProgramadoById(ingresoId: Int): IngresoProgramadoEntity?

    @Query("SELECT SUM(cantidad) FROM ingresos_programados WHERE type = 'Ingreso'")
    suspend fun getTotalIngresos(): Double?

    @Query("SELECT SUM(cantidad) FROM ingresos_programados WHERE type = 'Egreso'")
    suspend fun getTotalEgresos(): Double?

    @Query("SELECT SUM(cantidad) FROM ingresos_programados WHERE type = 'Ingreso' AND fecha >= :fechaInicio")
    suspend fun getTotalIngresosDesdeFecha(fechaInicio: String): Double?

}