package com.booblitic.pharmawatch.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.booblitic.pharmawatch.R
import com.booblitic.pharmawatch.alarm.AlarmScheduler
import com.booblitic.pharmawatch.data.Medicamento
import com.booblitic.pharmawatch.viewmodel.MedicamentoViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddEditMedicamentoActivity : AppCompatActivity() {
    
    private lateinit var viewModel: MedicamentoViewModel
    private lateinit var alarmScheduler: AlarmScheduler
    private lateinit var etNombre: EditText
    private lateinit var etDescripcion: EditText
    private lateinit var etDosis: EditText
    private lateinit var etHora: EditText
    private lateinit var etNotas: EditText
    private lateinit var etIntervalo: EditText
    private lateinit var etUltimaToma: EditText
    private lateinit var etDuracion: EditText
    private lateinit var btnSave: Button
    private lateinit var btnCancel: Button
    private lateinit var btnDeleteForm: Button
    private lateinit var btnIndefinido: Button
    
    private var medicamentoId: Int = -1
    private var currentMedicamento: Medicamento? = null
    private var duracionIndefinida = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_medicamento)
        
        viewModel = ViewModelProvider(this).get(MedicamentoViewModel::class.java)
        alarmScheduler = AlarmScheduler(this)
        
        etNombre = findViewById(R.id.et_nombre)
        etDescripcion = findViewById(R.id.et_descripcion)
        etDosis = findViewById(R.id.et_dosis)
        etHora = findViewById(R.id.et_hora)
        etNotas = findViewById(R.id.et_notas)
        etIntervalo = findViewById(R.id.et_intervalo)
        etUltimaToma = findViewById(R.id.et_ultima_toma)
        etDuracion = findViewById(R.id.et_duracion)
        btnSave = findViewById(R.id.btn_save)
        btnCancel = findViewById(R.id.btn_cancel)
        btnDeleteForm = findViewById(R.id.btn_delete_form)
        btnIndefinido = findViewById(R.id.btn_indefinido)
        
        medicamentoId = intent.getIntExtra("medicamento_id", -1)
        
        if (medicamentoId != -1) {
            setupForEdit()
        } else {
            setupForNew()
        }
        
        setupClickListeners()
    }
    
    private fun setupForNew() {
        title = getString(R.string.title_nuevo_medicamento)
        btnDeleteForm.visibility = android.view.View.GONE
        
        // Por defecto, última toma es ahora
        val horaActual = SimpleDateFormat("HH:mm", Locale.getDefault()).format(System.currentTimeMillis())
        etUltimaToma.setText(horaActual)
    }
    
    private fun setupForEdit() {
        title = getString(R.string.title_editar_medicamento)
        btnDeleteForm.visibility = android.view.View.VISIBLE
        
        viewModel.getMedicamentoById(medicamentoId) { medicamento ->
            if (medicamento != null) {
                currentMedicamento = medicamento
                etNombre.setText(medicamento.nombre)
                etDescripcion.setText(medicamento.descripcion)
                etDosis.setText(medicamento.dosis)
                etHora.setText(medicamento.hora)
                etNotas.setText(medicamento.notas)
                etIntervalo.setText(medicamento.intervalo.toString())
                
                val ultimaToma = SimpleDateFormat("HH:mm", Locale.getDefault())
                    .format(medicamento.ultimaToma)
                etUltimaToma.setText(ultimaToma)
                
                if (medicamento.duracionDias == -1) {
                    duracionIndefinida = true
                    etDuracion.setText("Indefinido")
                    etDuracion.isEnabled = false
                } else {
                    etDuracion.setText(medicamento.duracionDias.toString())
                }
            }
        }
    }
    
    private fun setupClickListeners() {
        btnSave.setOnClickListener {
            saveMedicamento()
        }
        
        btnCancel.setOnClickListener {
            finish()
        }
        
        btnIndefinido.setOnClickListener {
            duracionIndefinida = !duracionIndefinida
            if (duracionIndefinida) {
                etDuracion.setText("Indefinido")
                etDuracion.isEnabled = false
                btnIndefinido.setBackgroundColor(getColor(R.color.green_500))
            } else {
                etDuracion.setText("")
                etDuracion.isEnabled = true
                btnIndefinido.setBackgroundColor(getColor(R.color.blue_500))
            }
        }
        
        btnDeleteForm.setOnClickListener {
            showDeleteConfirmationDialog()
        }
    }
    
    private fun saveMedicamento() {
        val nombre = etNombre.text.toString().trim()
        val descripcion = etDescripcion.text.toString().trim()
        val dosis = etDosis.text.toString().trim()
        val hora = etHora.text.toString().trim()
        val notas = etNotas.text.toString().trim()
        val intervalo = etIntervalo.text.toString().trim().toIntOrNull() ?: 0
        val ultimaToma = etUltimaToma.text.toString().trim()
        val duracion = if (duracionIndefinida) -1 else {
            etDuracion.text.toString().trim().toIntOrNull() ?: -1
        }
        
        if (nombre.isEmpty() || dosis.isEmpty() || hora.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_campos_vacios), Toast.LENGTH_SHORT).show()
            return
        }
        
        // Calcular ultimaToma en timestamp
        val ultimaTomaTimestamp = if (ultimaToma.isNotEmpty()) {
            val partes = ultimaToma.split(":")
            Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, partes[0].toInt())
                set(Calendar.MINUTE, partes[1].toInt())
                set(Calendar.SECOND, 0)
            }.timeInMillis
        } else {
            System.currentTimeMillis()
        }
        
        val medicamento = if (medicamentoId != -1) {
            currentMedicamento?.copy(
                nombre = nombre,
                descripcion = descripcion,
                dosis = dosis,
                hora = hora,
                notas = notas,
                intervalo = intervalo,
                ultimaToma = ultimaTomaTimestamp,
                duracionDias = duracion
            ) ?: return
        } else {
            Medicamento(
                nombre = nombre,
                descripcion = descripcion,
                dosis = dosis,
                hora = hora,
                notas = notas,
                intervalo = intervalo,
                ultimaToma = ultimaTomaTimestamp,
                duracionDias = duracion,
                fechaInicio = System.currentTimeMillis()
            )
        }
        
        if (medicamentoId != -1) {
            viewModel.update(medicamento)
            alarmScheduler.cancelMedicamento(medicamentoId)
            alarmScheduler.scheduleMedicamento(medicamento)
        } else {
            viewModel.insert(medicamento)
            viewModel.allMedicamentos.observe(this) { medicamentos ->
                val lastMedicamento = medicamentos.lastOrNull()
                if (lastMedicamento?.nombre == nombre) {
                    alarmScheduler.scheduleMedicamento(lastMedicamento)
                }
            }
        }
        
        Toast.makeText(this, getString(R.string.medicamento_guardado), Toast.LENGTH_SHORT).show()
        finish()
    }
    
    private fun showDeleteConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Confirmar eliminación")
            .setMessage(getString(R.string.confirmar_eliminar))
            .setPositiveButton(getString(R.string.si)) { _, _ ->
                currentMedicamento?.let {
                    viewModel.delete(it)
                    alarmScheduler.cancelMedicamento(medicamentoId)
                    Toast.makeText(this, getString(R.string.medicamento_eliminado), Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .setNegativeButton(getString(R.string.no), null)
            .show()
    }
}
