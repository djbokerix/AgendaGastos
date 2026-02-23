package com.example.agendagastos.Util

import java.util.Date

class DataConverter {
    companion object {

        fun dateToTimestamp(date: Date?): Long? {
            return date?.time
        }
    }
}