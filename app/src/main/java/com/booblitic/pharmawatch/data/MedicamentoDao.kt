package com.booblitic.pharmawatch.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface MedicamentoDao {
    
    @Insert
    suspend fun insert(medicamento: Medicamento): Long
    
    @Update
    suspend fun update(medicamento: Medicamento)
    
    @Delete
    suspend fun delete(medicamento: Medicamento)
    
    @Query("SELECT * FROM medicamentos WHERE id = :id")
    suspend fun getMedicamentoById(id: Int): Medicamento?
    
    @Query("SELECT * FROM medicamentos ORDER BY hora ASC")
    fun getAllMedicamentos(): LiveData<List<Medicamento>>
    
    @Query("SELECT * FROM medicamentos WHERE activo = 1 ORDER BY hora ASC")
    suspend fun getActiveMedicamentos(): List<Medicamento>
    
    @Query("SELECT * FROM medicamentos WHERE hora = :hora")
    suspend fun getMedicamentosByHora(hora: String): List<Medicamento>
}
