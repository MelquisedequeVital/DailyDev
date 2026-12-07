
package com.pdm.dailydev.data.local

import androidx.room.withTransaction
import com.pdm.dailydev.data.local.dao.AssuntoDao
import com.pdm.dailydev.data.local.dao.LicaoDao
import com.pdm.dailydev.data.local.dao.QuestaoDao
import com.pdm.dailydev.data.local.mapper.toEntity
import com.pdm.dailydev.data.local.mapper.toModel
import com.pdm.dailydev.model.Assunto
import com.pdm.dailydev.model.Licao
import java.util.UUID
import kotlinx.coroutines.flow.first

class CatalogoLocalDataSource(
    private val database: DailyDevDatabase,
    private val assuntoDao: AssuntoDao,
    private val licaoDao: LicaoDao,
    private val questaoDao: QuestaoDao
) {

    suspend fun salvarAssuntos(assuntos: List<Assunto>) {
        database.withTransaction {
            assuntoDao.salvarTodos(
                assuntos.map { it.toEntity() }
            )
        }
    }

    // Substitui os assuntos armazenados pelos recebidos do Firestore.
    suspend fun substituirAssuntos(assuntos: List<Assunto>) {
        database.withTransaction {
            val ids = assuntos.map { it.id.toString() }

            if (ids.isEmpty()) {
                assuntoDao.excluirTodos()
            } else {
                assuntoDao.excluirExceto(ids)
            }

            assuntoDao.salvarTodos(
                assuntos.map { it.toEntity() }
            )
        }
    }

    // Salva lições e seus respectivos assuntos e questões.
    suspend fun salvarLicoes(licoes: List<Licao>) {
        database.withTransaction {
            val assuntos = licoes
                .map { it.assunto }
                .distinctBy { it.id }

            assuntoDao.salvarTodos(
                assuntos.map { it.toEntity() }
            )

            licaoDao.salvarTodas(
                licoes.map { it.toEntity() }
            )

            licoes.forEach { licao ->
                val licaoId = licao.id.toString()

                // Evita duplicação das questões.
                questaoDao.excluirPorLicao(licaoId)

                questaoDao.salvarTodas(
                    licao.questoes.mapIndexed { index, questao ->
                        questao.toEntity(
                            licaoId = licaoId,
                            ordem = index
                        )
                    }
                )
            }
        }
    }

    // Substitui as lições de um assunto específico.
    suspend fun substituirLicoesPorAssunto(
        assuntoId: UUID,
        licoes: List<Licao>
    ) {
        database.withTransaction {
            licaoDao.excluirPorAssunto(assuntoId.toString())

            val assuntos = licoes
                .map { it.assunto }
                .distinctBy { it.id }

            assuntoDao.salvarTodos(
                assuntos.map { it.toEntity() }
            )

            licaoDao.salvarTodas(
                licoes.map { it.toEntity() }
            )

            licoes.forEach { licao ->
                questaoDao.salvarTodas(
                    licao.questoes.mapIndexed { index, questao ->
                        questao.toEntity(
                            licaoId = licao.id.toString(),
                            ordem = index
                        )
                    }
                )
            }
        }
    }

    // Remove uma lição específica do cache.
    suspend fun excluirLicaoPorId(id: UUID) {
        licaoDao.excluirPorId(id.toString())
    }

    // Substitui todas as lições armazenadas.
    suspend fun substituirTodasLicoes(licoes: List<Licao>) {
        database.withTransaction {
            licaoDao.excluirTodas()

            val assuntos = licoes
                .map { it.assunto }
                .distinctBy { it.id }

            assuntoDao.salvarTodos(
                assuntos.map { it.toEntity() }
            )

            licaoDao.salvarTodas(
                licoes.map { it.toEntity() }
            )

            licoes.forEach { licao ->
                questaoDao.salvarTodas(
                    licao.questoes.mapIndexed { index, questao ->
                        questao.toEntity(
                            licaoId = licao.id.toString(),
                            ordem = index
                        )
                    }
                )
            }
        }
    }

    suspend fun obterTodosAssuntos(): List<Assunto> {
        return assuntoDao.listarTodos()
            .first()
            .map { it.toModel() }
    }

    suspend fun obterTodasLicoes(): List<Licao> {
        val assuntos = assuntoDao.listarTodos()
            .first()
            .associateBy { it.id }

        return licaoDao.listarTodas()
            .first()
            .mapNotNull { licaoEntity ->
                val assunto = assuntos[licaoEntity.assuntoId]
                    ?: return@mapNotNull null

                val questoes = questaoDao
                    .listarPorLicao(licaoEntity.id)
                    .first()
                    .map { it.toModel() }

                if (questoes.isEmpty()) {
                    return@mapNotNull null
                }

                licaoEntity.toModel(
                    assunto = assunto.toModel(),
                    questoes = questoes
                )
            }
    }

    suspend fun obterLicoesPorAssunto(
        assuntoId: UUID
    ): List<Licao> {
        val assunto = assuntoDao
            .buscarPorId(assuntoId.toString())
            ?: return emptyList()

        return licaoDao
            .listarPorAssunto(assuntoId.toString())
            .first()
            .mapNotNull { licaoEntity ->
                val questoes = questaoDao
                    .listarPorLicao(licaoEntity.id)
                    .first()
                    .map { it.toModel() }

                if (questoes.isEmpty()) {
                    return@mapNotNull null
                }

                licaoEntity.toModel(
                    assunto = assunto.toModel(),
                    questoes = questoes
                )
            }
    }

    suspend fun obterLicaoPorId(id: UUID): Licao? {
        val licaoEntity = licaoDao.buscarPorId(id.toString())
            ?: return null

        val assunto = assuntoDao.buscarPorId(licaoEntity.assuntoId)
            ?: return null

        val questoes = questaoDao
            .listarPorLicao(licaoEntity.id)
            .first()
            .map { it.toModel() }

        if (questoes.isEmpty()) {
            return null
        }

        return licaoEntity.toModel(
            assunto = assunto.toModel(),
            questoes = questoes
        )
    }
}
