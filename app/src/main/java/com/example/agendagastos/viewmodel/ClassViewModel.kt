package com.example.agendagastos.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.agendagastos.model.*
import kotlinx.coroutines.launch

class ConceptoViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ConceptoRepository = ConceptoRepository(application)
    val allConceptos: LiveData<List<Concepto>> = repository.allConceptos

    fun insert(concepto: Concepto) {
        viewModelScope.launch { repository.insert(concepto) }
    }

    fun delete(concepto: Concepto) {
        viewModelScope.launch { repository.delete(concepto) }
    }
}

class GastoViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: GastoRepository = GastoRepository(application)
    val allGastosView: LiveData<List<GastoView>> = repository.allGastosView

    fun insert(gasto: Gasto) {
        viewModelScope.launch { repository.insert(gasto) }
    }

    fun update(gasto: Gasto) {
        viewModelScope.launch { repository.update(gasto) }
    }

    fun delete(gasto: Gasto) {
        viewModelScope.launch { repository.delete(gasto) }
    }
}