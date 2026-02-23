package com.example.agendagastos.model

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface ConceptoDao {
    @Query("SELECT * FROM concepto ORDER BY nombre ASC")
    fun getAllConceptos(): LiveData<List<Concepto>>

    @Insert
    suspend fun insert(concepto: Concepto)

    @Delete
    suspend fun delete(concepto: Concepto)
}

@Dao
interface GastoDao {
    @Query("""
        SELECT g.id, g.fecha, c.nombre AS conceptoNombre, g.conceptoId, g.importe 
        FROM gasto g 
        INNER JOIN concepto c ON g.conceptoId = c.id 
        ORDER BY g.fecha DESC
    """)
    fun getAllGastosView(): LiveData<List<GastoView>>

    @Insert
    suspend fun insert(gasto: Gasto)

    @Update
    suspend fun update(gasto: Gasto)

    @Delete
    suspend fun delete(gasto: Gasto)
}