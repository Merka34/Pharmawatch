package com.booblitic.pharmawatch.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.booblitic.pharmawatch.R
import com.booblitic.pharmawatch.alarm.AlarmScheduler
import com.booblitic.pharmawatch.data.Medicamento
import com.booblitic.pharmawatch.viewmodel.MedicamentoViewModel
import com.booblitic.pharmawatch.widget.WidgetUpdateService

class MainActivity : AppCompatActivity() {
    
    private lateinit var viewModel: MedicamentoViewModel
    private lateinit var adapter: MedicamentoAdapter
    private lateinit var rvMedicamentos: RecyclerView
    private lateinit var tvEmptyMessage: TextView
    private lateinit var btnAdd: Button
    private lateinit var alarmScheduler: AlarmScheduler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        viewModel = ViewModelProvider(this).get(MedicamentoViewModel::class.java)
        alarmScheduler = AlarmScheduler(this)
        
        rvMedicamentos = findViewById(R.id.rv_medicamentos)
        tvEmptyMessage = findViewById(R.id.tv_empty_message)
        btnAdd = findViewById(R.id.btn_add_medicamento)
        
        // Iniciar servicio de actualización del widget
        val serviceIntent = Intent(this, WidgetUpdateService::class.java)
        startService(serviceIntent)
        
        setupRecyclerView()
        setupObservers()
        setupClickListeners()
    }
    
    private fun setupRecyclerView() {
        adapter = MedicamentoAdapter(
            onEdit = { medicamento ->
                val intent = Intent(this, AddEditMedicamentoActivity::class.java).apply {
                    putExtra("medicamento_id", medicamento.id)
                }
                startActivity(intent)
            },
            onDelete = { medicamento ->
                showDeleteConfirmationDialog(medicamento)
            }
        )
        
        rvMedicamentos.layoutManager = LinearLayoutManager(this)
        rvMedicamentos.adapter = adapter
    }
    
    private fun setupObservers() {
        viewModel.allMedicamentos.observe(this) { medicamentos ->
            if (medicamentos.isEmpty()) {
                rvMedicamentos.visibility = android.view.View.GONE
                tvEmptyMessage.visibility = android.view.View.VISIBLE
            } else {
                rvMedicamentos.visibility = android.view.View.VISIBLE
                tvEmptyMessage.visibility = android.view.View.GONE
                adapter.updateList(medicamentos)
                
                // Programar alarmas para todos los medicamentos activos
                medicamentos.forEach { medicamento ->
                    if (medicamento.activo) {
                        alarmScheduler.scheduleMedicamento(medicamento)
                    }
                }
            }
        }
    }
    
    private fun setupClickListeners() {
        btnAdd.setOnClickListener {
            val intent = Intent(this, AddEditMedicamentoActivity::class.java)
            startActivity(intent)
        }
    }
    
    private fun showDeleteConfirmationDialog(medicamento: Medicamento) {
        AlertDialog.Builder(this)
            .setTitle("Confirmar eliminación")
            .setMessage(getString(R.string.confirmar_eliminar))
            .setPositiveButton(getString(R.string.si)) { _, _ ->
                viewModel.delete(medicamento)
                alarmScheduler.cancelMedicamento(medicamento.id)
            }
            .setNegativeButton(getString(R.string.no), null)
            .show()
    }
}
