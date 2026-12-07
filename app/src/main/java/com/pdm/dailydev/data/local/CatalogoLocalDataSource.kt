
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

    // Salva ou atualiza assuntos no banco local.
    suspend fun salvarAssuntos(assuntos: List<Assunto>) {
        database.withTransaction {
            assuntoDao.salvarTodos(
                assuntos.map { it.toEntity() }
            )
        }
    }

    // Salva lições e seus respectivos assuntos e questões.
    // Utilizado quando recebemos apenas parte do catálogo.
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

    // Substitui todas as lições armazenadas pelo catálogo recebido.
    // Utilizado quando buscamos todas as lições no Firestore.
    suspend fun substituirTodasLicoes(licoes: List<Licao>) {
        database.withTransaction {
            // Remove as lições antigas.
            // As questões são removidas pela chave estrangeira CASCADE.
            licaoDao.excluirTodas()

            // Salva os assuntos relacionados às novas lições.
            val assuntos = licoes
                .map { it.assunto }
                .distinctBy { it.id }

            assuntoDao.salvarTodos(
                assuntos.map { it.toEntity() }
            )

            // Salva as novas lições.
            licaoDao.salvarTodas(
                licoes.map { it.toEntity() }
            )

            // Salva as questões de cada lição.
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

    // Recupera todos os assuntos.
    suspend fun obterTodosAssuntos() =
        assuntoDao.listarTodos()
            .first()
            .map { it.toModel() }

    // Recupera todas as lições, reconstruindo assuntos e questões.
    suspend fun obterTodasLicoes(): List<Licao> {
        val assuntos = assuntoDao.listarTodos()
            .first()
            .associateBy { it.id }

        val licoes = licaoDao.listarTodas().first()

        return licoes.mapNotNull { licao ->
            val assunto = assuntos[licao.assuntoId]
                ?: return@mapNotNull null

            val questoes = questaoDao
                .listarPorLicao(licao.id)
                .first()
                .map { it.toModel() }

            if (questoes.isEmpty()) {
                return@mapNotNull null
            }

            licao.toModel(
                assunto = assunto.toModel(),
                questoes = questoes
            )
        }
    }

    // Recupera as lições de um assunto específico.
    suspend fun obterLicoesPorAssunto(assuntoId: UUID): List<Licao> {
        val licoes = licaoDao
            .listarPorAssunto(assuntoId.toString())
            .first()

        val assuntos = assuntoDao.listarTodos()
            .first()
            .associateBy { it.id }

        return licoes.mapNotNull { licao ->
            val assunto = assuntos[licao.assuntoId]
                ?: return@mapNotNull null

            val questoes = questaoDao
                .listarPorLicao(licao.id)
                .first()
                .map { it.toModel() }

            if (questoes.isEmpty()) {
                return@mapNotNull null
            }

            licao.toModel(
                assunto = assunto.toModel(),
                questoes = questoes
            )
        }
    }

    // Recupera uma lição específica pelo ID.
    suspend fun obterLicaoPorId(id: UUID): Licao? {
        val licao = licaoDao.buscarPorId(id.toString())
            ?: return null

        val assunto = assuntoDao.buscarPorId(licao.assuntoId)
            ?: return null

        val questoes = questaoDao
            .listarPorLicao(licao.id)
            .first()
            .map { it.toModel() }

        if (questoes.isEmpty()) {
            return null
        }

        return licao.toModel(
            assunto = assunto.toModel(),
            questoes = questoes
        )
    }
}
