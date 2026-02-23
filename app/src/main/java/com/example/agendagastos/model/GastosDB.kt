package com.example.agendagastos.model

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Concepto::class, Gasto::class], version = 1, exportSchema = false)
abstract class GastosDB : RoomDatabase() {

    abstract fun conceptoDao(): ConceptoDao
    abstract fun gastoDao(): GastoDao

    companion object {
        @Volatile
        private var INSTANCE: GastosDB? = null

        fun getDatabase(context: Context): GastosDB {
            val tempInstance = INSTANCE
            if (tempInstance != null) {
                return tempInstance
            }
            synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GastosDB::class.java, "gastosDB"
                ).build()
                INSTANCE = instance
                return instance
            }
        }
    }
}