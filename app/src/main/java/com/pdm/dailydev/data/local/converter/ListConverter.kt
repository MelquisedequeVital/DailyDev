package com.pdm.dailydev.data.local.converter

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ListConverter {

    private val gson = Gson()

    @TypeConverter
    fun fromStringList(lista: List<String>): String {
        return gson.toJson(lista)
    }

    @TypeConverter
    fun toStringList(valor: String): List<String> {
        val tipo = object : TypeToken<List<String>>() {}.type

        return gson.fromJson(valor, tipo)
    }
}