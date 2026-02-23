package com.example.agendagastos.views

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.agendagastos.adapters.AdapterGastos
import com.example.agendagastos.databinding.ActivityMainBinding
import com.example.agendagastos.databinding.ContentMainBinding
import com.example.agendagastos.model.GastoView
import com.example.agendagastos.model.toGasto
import com.example.agendagastos.viewmodel.GastoViewModel
import com.example.agendagastos.model.Concepto
import com.example.agendagastos.model.Gasto
import com.example.agendagastos.Util.DataConverter
import com.example.agendagastos.viewmodel.ConceptoViewModel

// Implementamos la interfaz del Adapter para el clic largo
class MainActivity : AppCompatActivity(), AdapterGastos.OnGastoLongClickListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var contentBinding: ContentMainBinding
    private lateinit var adapter: AdapterGastos
    private lateinit var gastoViewModel: GastoViewModel
    private lateinit var conceptoViewModel: ConceptoViewModel

    // Launcher moderno para abrir AddGastoActivity y esperar su GastoView de vuelta
    private lateinit var addGastoLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configurar ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        contentBinding = binding.contentMain
        setSupportActionBar(binding.toolbar)

        // Inicializar componentes
        initViewModel()
        initRV()
        configurarLauncher()
        observeData()

        // Comprobar si es la primera vez que se ejecuta la app para poblar la BD
        val prefs = getSharedPreferences("MisPreferencias", MODE_PRIVATE)
        val isFirstRun = prefs.getBoolean("isFirstRun", true)

        if (isFirstRun) {
            populateDB()
            // Marcamos que ya no es la primera vez para que no se dupliquen datos al reabrir la app
            prefs.edit().putBoolean("isFirstRun", false).apply()
        }

        // Botón flotante para añadir un nuevo Gasto (no le pasamos datos extra)
        binding.fab.setOnClickListener {
            val intent = Intent(this, AddGastoActivity::class.java)
            addGastoLauncher.launch(intent)
        }
    }

    private fun initViewModel() {
        // Pedimos el ViewModel que se encargará de gestionar los datos en segundo plano
        gastoViewModel = ViewModelProvider(this)[GastoViewModel::class.java]
        conceptoViewModel = ViewModelProvider(this)[ConceptoViewModel::class.java]
    }

    private fun initRV() {
        // Al adaptador le pasamos el contexto y la propia MainActivity como listener (this)
        adapter = AdapterGastos(this, this)
        contentBinding.rvGastos.layoutManager = LinearLayoutManager(this)
        contentBinding.rvGastos.adapter = adapter
    }

    private fun observeData() {
        //Cada vez que cambie algo en la BD, la lista se actualiza sola
        gastoViewModel.allGastosView.observe(this) { gastos ->
            adapter.setGastos(gastos)
        }
    }

    //Esta parte de condigurarLauncher no me aclaraba muy bien
    private fun configurarLauncher() {
        // Registrar el ActivityResultLauncher
        addGastoLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {

                // Extraer el objeto devuelto, con compatibilidad para versiones modernas de Android
                val gastoDevuelto = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    result.data?.getParcelableExtra("gasto_devuelto", GastoView::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    result.data?.getParcelableExtra<GastoView>("gasto_devuelto")
                }

                gastoDevuelto?.let { gView ->
                    // Transformamos la vista en Entidad
                    val gastoReal = gView.toGasto()

                    // Si el id es 0, es uno nuevo (Room le asignará ID autoincremental). Si tiene otro, es edición.
                    if (gView.id == 0) {
                        gastoReal.id = null
                        gastoViewModel.insert(gastoReal)
                    } else {
                        gastoViewModel.update(gastoReal)
                    }
                }
            }
        }
    }

    //--Los clicks--

    //Clic corto: viene de row_gasto.xml
    fun onClickGasto(v: View) {
        // Rescatamos el objeto desde el tag
        val gastoView = v.tag as GastoView

        // Preparamos el Intent y metemos el objeto para editarlo
        val intent = Intent(this, AddGastoActivity::class.java)
        intent.putExtra("gasto", gastoView)
        addGastoLauncher.launch(intent)
    }

    //Clic largo: Viene desde la interfaz implementada del AdapterGastos
    override fun onLongClickGasto(gasto: GastoView): Boolean {
        AlertDialog.Builder(this)
            .setTitle("Eliminar Gasto")
            .setMessage("¿Estás seguro de que quieres borrar el gasto de ${gasto.importe}€ en ${gasto.conceptoNombre}?")
            .setPositiveButton("Sí") { _, _ ->
                // Borramos usando el viewModel, transformando previamente a Entidad Gasto
                gastoViewModel.delete(gasto.toGasto())
            }
            .setNegativeButton("No", null)
            .show()
        return true // True indica que hemos consumido el evento del clic largo
    }

    //Para que hayan datos ya puestos

    private fun populateDB() {
        // Conceptos
        conceptoViewModel.insert(Concepto(null, "Cine"))
        conceptoViewModel.insert(Concepto(null, "Combustible"))
        conceptoViewModel.insert(Concepto(null, "Tabaco"))
        conceptoViewModel.insert(Concepto(null, "Restaurante"))
        conceptoViewModel.insert(Concepto(null, "Supermercado"))
        conceptoViewModel.insert(Concepto(null, "Ropa"))
        conceptoViewModel.insert(Concepto(null, "Complemento"))
        conceptoViewModel.insert(Concepto(null, "Regalo"))
        conceptoViewModel.insert(Concepto(null, "Transporte"))
        conceptoViewModel.insert(Concepto(null, "Bar"))

        // Gastos
        var sdf = java.text.SimpleDateFormat("dd-MM-yyyy")

        // Ahora sí usamos el DataConverter exactamente igual que la captura del profesor
        gastoViewModel.insert(Gasto(null, DataConverter.dateToTimestamp(sdf.parse("01-02-2026"))!!, 5, 10.99))
        gastoViewModel.insert(Gasto(null, DataConverter.dateToTimestamp(sdf.parse("02-02-2026"))!!, 5, 20.99))
        gastoViewModel.insert(Gasto(null, DataConverter.dateToTimestamp(sdf.parse("03-02-2026"))!!, 5, 30.99))
        gastoViewModel.insert(Gasto(null, DataConverter.dateToTimestamp(sdf.parse("04-02-2026"))!!, 5, 40.99))
        gastoViewModel.insert(Gasto(null, DataConverter.dateToTimestamp(sdf.parse("05-02-2026"))!!, 5, 50.99))
        gastoViewModel.insert(Gasto(null, DataConverter.dateToTimestamp(sdf.parse("05-02-2026"))!!, 5, 60.99))
        gastoViewModel.insert(Gasto(null, DataConverter.dateToTimestamp(sdf.parse("04-02-2026"))!!, 5, 70.99))
        gastoViewModel.insert(Gasto(null, DataConverter.dateToTimestamp(sdf.parse("04-02-2026"))!!, 5, 80.99))
        gastoViewModel.insert(Gasto(null, DataConverter.dateToTimestamp(sdf.parse("04-02-2026"))!!, 5, 90.99))
        gastoViewModel.insert(Gasto(null, DataConverter.dateToTimestamp(sdf.parse("04-02-2026"))!!, 5, 100.99))
        gastoViewModel.insert(Gasto(null, DataConverter.dateToTimestamp(sdf.parse("04-02-2026"))!!, 5, 110.99))
        gastoViewModel.insert(Gasto(null, DataConverter.dateToTimestamp(sdf.parse("04-02-2026"))!!, 5, 120.99))
    }


}