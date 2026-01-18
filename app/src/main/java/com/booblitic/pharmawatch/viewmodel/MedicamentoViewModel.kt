package com.booblitic.pharmawatch.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.booblitic.pharmawatch.data.Medicamento
import com.booblitic.pharmawatch.data.MedicamentoRepository
import com.booblitic.pharmawatch.data.PharmaDatabase
import kotlinx.coroutines.launch

class MedicamentoViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: MedicamentoRepository
    val allMedicamentos: LiveData<List<Medicamento>>
    
    init {
        val dao = PharmaDatabase.getDatabase(application).medicamentoDao()
        repository = MedicamentoRepository(dao)
        allMedicamentos = repository.allMedicamentos
    }
    
    fun insert(medicamento: Medicamento) = viewModelScope.launch {
        repository.insert(medicamento)
    }
    
    fun update(medicamento: Medicamento) = viewModelScope.launch {
        repository.update(medicamento)
    }
    
    fun delete(medicamento: Medicamento) = viewModelScope.launch {
        repository.delete(medicamento)
    }
    
    fun getMedicamentoById(id: Int, callback: (Medicamento?) -> Unit) = viewModelScope.launch {
        val medicamento = repository.getMedicamentoById(id)
        callback(medicamento)
    }
}
