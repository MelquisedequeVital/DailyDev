package com.pdm.dailydev.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "questoes",
    foreignKeys = [
        ForeignKey(
            entity = LicaoEntity::class,
            parentColumns = ["id"],
            childColumns = ["licaoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["licaoId"])]
)
data class QuestaoEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val licaoId: String,

    val ordem: Int,

    val enunciado: String,

    val alternativas: List<String>,

    val indiceCorreto: Int,

    val trechoCodigo: String?
)