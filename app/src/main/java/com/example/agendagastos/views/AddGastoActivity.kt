package com.example.agendagastos.views

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.agendagastos.databinding.ActivityAddGastoBinding
import com.example.agendagastos.model.Concepto
import com.example.agendagastos.model.GastoView
import com.example.agendagastos.viewmodel.ConceptoViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AddGastoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddGastoBinding
    private lateinit var conceptoViewModel: ConceptoViewModel
    private var listaConceptos: List<Concepto> = emptyList()
    private var conceptoSeleccionado: Concepto? = null
    private var fechaSeleccionada: Long = System.currentTimeMillis()
    private var gastoEditar: GastoView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddGastoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar el ViewModel de conceptos
        conceptoViewModel = ViewModelProvider(this)[ConceptoViewModel::class.java]

        //Comprobar si venimos de pulsar un gasto para editarlo

        gastoEditar = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("gasto", GastoView::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra("gasto")
        }

        loadData()
        configurarBotones()
        cargarDatosSiEsEdicion()
    }

    private fun loadData() {
        // Observamos los conceptos de la BD y rellenamos el Spinner
        conceptoViewModel.allConceptos.observe(this) { conceptos ->
            listaConceptos = conceptos
            configurarSpinner()
        }
    }

    private fun configurarSpinner() {
        // Mapeamos a String.
        val conceptosTxt = listaConceptos.map { it.nombre }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, conceptosTxt)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerConcepto.adapter = adapter

        binding.spinnerConcepto.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                conceptoSeleccionado = listaConceptos[position]
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Si estamos editando, autoseleccionar el concepto del gasto
        gastoEditar?.let { gasto ->
            val posicion = listaConceptos.indexOfFirst { it.id == gasto.conceptoId }
            if (posicion != -1) {
                binding.spinnerConcepto.setSelection(posicion)
            }
        }
    }

    private fun cargarDatosSiEsEdicion() {
        if (gastoEditar != null) {
            fechaSeleccionada = gastoEditar!!.fecha
            binding.etImporte.setText(gastoEditar!!.importe.toString())
        }
        actualizarTextoFecha()
    }

    private fun configurarBotones() {
        binding.btnFecha.setOnClickListener { clickDatePicker() }
        binding.btnAddConcepto.setOnClickListener { clickAddConcepto() }
        binding.btnDeleteConcepto.setOnClickListener { clickBorrarConcepto() }
        binding.btnAceptar.setOnClickListener { clickBtnAceptar() }
    }

    private fun clickDatePicker() {
        val cal = Calendar.getInstance()
        cal.timeInMillis = fechaSeleccionada // Abrir el calendario en la fecha que ya tenemos

        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH)
        val day = cal.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(this, { _, y, m, d ->
            val calendarioElegido = Calendar.getInstance()
            calendarioElegido.set(y, m, d)
            fechaSeleccionada = calendarioElegido.timeInMillis
            actualizarTextoFecha()
        }, year, month, day).show()
    }

    private fun actualizarTextoFecha() {
        val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        binding.tvFechaSeleccionada.text = formato.format(Date(fechaSeleccionada))
    }

    private fun clickAddConcepto() {
        val etNuevoConcepto = EditText(this)
        etNuevoConcepto.hint = "Nombre del concepto"

        AlertDialog.Builder(this)
            .setTitle("Nuevo Concepto")
            .setView(etNuevoConcepto)
            .setPositiveButton("Añadir") { _, _ ->
                val nombre = etNuevoConcepto.text.toString().trim()
                if (nombre.isNotEmpty()) {
                    // Le pasamos id = null para que Room genere el siguiente número
                    conceptoViewModel.insert(Concepto(id = null, nombre = nombre))
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun clickBorrarConcepto() {
        conceptoSeleccionado?.let { concepto ->
            AlertDialog.Builder(this)
                .setTitle("Eliminar Concepto")
                .setMessage("¿Seguro que quieres borrar '${concepto.nombre}'? \n¡Se borrarán TODOS los gastos asociados a él!")
                .setPositiveButton("Sí") { _, _ ->
                    conceptoViewModel.delete(concepto)
                }
                .setNegativeButton("No", null)
                .show()
        }
    }

    private fun clickBtnAceptar() {
        val importeStr = binding.etImporte.text.toString()

        if (importeStr.isBlank() || conceptoSeleccionado == null) {
            Toast.makeText(this, "Rellena el importe y elige un concepto", Toast.LENGTH_SHORT).show()
            return
        }

        val importe = importeStr.toDoubleOrNull()
        if (importe == null) {
            Toast.makeText(this, "Importe no válido", Toast.LENGTH_SHORT).show()
            return
        }

        // Creamos el objeto GastoView a devolver
        val gastoDevolver = GastoView(
            id = gastoEditar?.id ?: 0, // Si editamos usamos su ID, si es nuevo usamos 0 (Room lo autogenera)
            fecha = fechaSeleccionada,
            conceptoNombre = conceptoSeleccionado!!.nombre,
            conceptoId = conceptoSeleccionado!!.id!!,
            importe = importe
        )

        // Devolvemos el resultado a la MainActivity
        val resultIntent = Intent()
        resultIntent.putExtra("gasto_devuelto", gastoDevolver)
        setResult(Activity.RESULT_OK, resultIntent)
        finish()
    }
}