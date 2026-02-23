package com.example.agendagastos.model

import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize
@Entity(tableName = "concepto")
data class Concepto(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    var id: Int? = 0,

    @ColumnInfo(name = "nombre")
    var nombre: String = ""
)

@Entity(
    tableName = "gasto",
    foreignKeys = [
        ForeignKey(
            entity = Concepto::class,
            parentColumns = arrayOf("id"),
            childColumns = arrayOf("conceptoId"),
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Gasto(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    var id: Int? = 0,

    @ColumnInfo(name = "fecha")
    var fecha: Long = 0L,

    @ColumnInfo(name = "conceptoId")
    var conceptoId: Int = 0,

    @ColumnInfo(name = "importe")
    var importe: Double = 0.0
)

@Parcelize
data class GastoView(
    var id: Int? = 0,
    var fecha: Long = 0L,
    var conceptoNombre: String = "",
    var conceptoId: Int = 0,
    var importe: Double = 0.0
) : Parcelable

fun GastoView.toGasto(): Gasto {
    return Gasto(
        id = this.id,
        fecha = this.fecha,
        conceptoId = this.conceptoId,
        importe = this.importe
    )
}