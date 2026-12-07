package com.pdm.dailydev.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "assuntos")
data class AssuntoEntity(

    @PrimaryKey
    val id: String,

    val nome: String
)