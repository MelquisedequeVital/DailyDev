
package com.pdm.dailydev.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.pdm.dailydev.data.local.entity.LicaoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LicaoDao {

    @Upsert
    suspend fun salvar(licao: LicaoEntity)

    @Upsert
    suspend fun salvarTodas(licoes: List<LicaoEntity>)

    @Query("SELECT * FROM licoes")
    fun listarTodas(): Flow<List<LicaoEntity>>

    @Query("SELECT * FROM licoes WHERE id = :id")
    suspend fun buscarPorId(id: String): LicaoEntity?

    @Query("SELECT * FROM licoes WHERE assuntoId = :assuntoId")
    fun listarPorAssunto(assuntoId: String): Flow<List<LicaoEntity>>

    @Query("DELETE FROM licoes WHERE assuntoId = :assuntoId")
    suspend fun excluirPorAssunto(assuntoId: String)

    @Query("DELETE FROM licoes WHERE id = :id")
    suspend fun excluirPorId(id: String)

    @Query("DELETE FROM licoes")
    suspend fun excluirTodas()
}
