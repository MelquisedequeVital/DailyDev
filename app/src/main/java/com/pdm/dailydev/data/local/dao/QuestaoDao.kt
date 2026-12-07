package com.pdm.dailydev.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.pdm.dailydev.data.local.entity.QuestaoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestaoDao {

    @Upsert
    suspend fun salvar(questao: QuestaoEntity)

    @Upsert
    suspend fun salvarTodas(questoes: List<QuestaoEntity>)

    @Query("SELECT * FROM questoes")
    fun listarTodas(): Flow<List<QuestaoEntity>>

    @Query("SELECT * FROM questoes WHERE id = :id")
    suspend fun buscarPorId(id: Long): QuestaoEntity?

    @Query("SELECT * FROM questoes WHERE licaoId = :licaoId ORDER BY ordem ASC")
    fun listarPorLicao(licaoId: String): Flow<List<QuestaoEntity>>

    @Query("DELETE FROM questoes")
    suspend fun excluirTodas()

    @Query("DELETE FROM questoes WHERE licaoId = :licaoId")
    suspend fun excluirPorLicao(licaoId: String)
}