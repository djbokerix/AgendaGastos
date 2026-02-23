package com.example.agendagastos.model

import android.app.Application
import androidx.lifecycle.LiveData

class ConceptoRepository(application: Application) {
    val conceptoDao = GastosDB.getDatabase(application).conceptoDao()
    val allConceptos: LiveData<List<Concepto>> = conceptoDao.getAllConceptos()

    suspend fun insert(concepto: Concepto) {
        conceptoDao.insert(concepto)
    }

    suspend fun delete(concepto: Concepto) {
        conceptoDao.delete(concepto)
    }
}

class GastoRepository(application: Application) {
    val gastoDao = GastosDB.getDatabase(application).gastoDao()
    val allGastosView: LiveData<List<GastoView>> = gastoDao.getAllGastosView()

    suspend fun insert(gasto: Gasto) {
        gastoDao.insert(gasto)
    }

    suspend fun update(gasto: Gasto) {
        gastoDao.update(gasto)
    }

    suspend fun delete(gasto: Gasto) {
        gastoDao.delete(gasto)
    }
}