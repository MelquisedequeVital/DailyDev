
package com.pdm.dailydev.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.pdm.dailydev.data.local.entity.AssuntoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AssuntoDao {

    @Upsert
    suspend fun salvar(assunto: AssuntoEntity)

    @Upsert
    suspend fun salvarTodos(assuntos: List<AssuntoEntity>)

    @Query("SELECT * FROM assuntos")
    fun listarTodos(): Flow<List<AssuntoEntity>>

    @Query("SELECT * FROM assuntos WHERE id = :id")
    suspend fun buscarPorId(id: String): AssuntoEntity?

    @Query("DELETE FROM assuntos WHERE id NOT IN (:ids)")
    suspend fun excluirExceto(ids: List<String>)

    @Query("DELETE FROM assuntos")
    suspend fun excluirTodos()
}
