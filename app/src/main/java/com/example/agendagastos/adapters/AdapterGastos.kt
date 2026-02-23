package com.example.agendagastos.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.agendagastos.databinding.RowGastoBinding
import com.example.agendagastos.model.GastoView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AdapterGastos(
    private val context: Context,
    private val longClickListener: OnGastoLongClickListener // Interfaz para borrar con clic largo
) : RecyclerView.Adapter<AdapterGastos.ViewHolder>() {

    private var dataList: List<GastoView> = emptyList()

    // Interfaz que implementará el MainActivity para el clic largo
    interface OnGastoLongClickListener {
        fun onLongClickGasto(gasto: GastoView): Boolean
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = RowGastoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(dataList[position])
    }

    override fun getItemCount(): Int = dataList.size

    fun setGastos(gastos: List<GastoView>) {
        this.dataList = gastos
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: RowGastoBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: GastoView) {
            // Formatear la fecha (el Long) a Día y Mes
            val formatoDia = SimpleDateFormat("dd", Locale.getDefault())
            val formatoMes = SimpleDateFormat("MMMM", Locale("es", "ES"))
            val fechaDate = Date(item.fecha)

            val diaStr = formatoDia.format(fechaDate)
            val mesStr = formatoMes.format(fechaDate).replaceFirstChar { it.uppercase() }

            binding.tvFecha.text = "$diaStr\n$mesStr"
            binding.tvConcepto.text = item.conceptoNombre
            binding.tvImporte.text = "${item.importe}€"

            // Guardamos el objeto entero en el Tag para poder recuperarlo al hacer clic
            binding.root.tag = item

            // Clic largo para borrar
            binding.root.setOnLongClickListener {
                longClickListener.onLongClickGasto(item)
                true
            }
        }
    }
}