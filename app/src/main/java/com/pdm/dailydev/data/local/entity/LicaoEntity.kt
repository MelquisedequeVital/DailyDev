package com.pdm.dailydev.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "licoes",
    foreignKeys = [
        ForeignKey(
            entity = AssuntoEntity::class,
            parentColumns = ["id"],
            childColumns = ["assuntoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["assuntoId"])]
)
data class LicaoEntity(

    @PrimaryKey
    val id: String,

    val titulo: String,

    val textoExplicacao: String,

    val assuntoId: String,

    val dificuldade: Int
)