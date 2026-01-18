package com.booblitic.pharmawatch.data

import androidx.lifecycle.LiveData

class MedicamentoRepository(private val medicamentoDao: MedicamentoDao) {
    
    val allMedicamentos: LiveData<List<Medicamento>> = medicamentoDao.getAllMedicamentos()
    
    suspend fun insert(medicamento: Medicamento): Long {
        return medicamentoDao.insert(medicamento)
    }
    
    suspend fun update(medicamento: Medicamento) {
        medicamentoDao.update(medicamento)
    }
    
    suspend fun delete(medicamento: Medicamento) {
        medicamentoDao.delete(medicamento)
    }
    
    suspend fun getMedicamentoById(id: Int): Medicamento? {
        return medicamentoDao.getMedicamentoById(id)
    }
    
    suspend fun getActiveMedicamentos(): List<Medicamento> {
        return medicamentoDao.getActiveMedicamentos()
    }
    
    suspend fun getMedicamentosByHora(hora: String): List<Medicamento> {
        return medicamentoDao.getMedicamentosByHora(hora)
    }
}
