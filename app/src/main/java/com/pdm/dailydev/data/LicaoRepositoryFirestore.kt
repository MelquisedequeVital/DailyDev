package com.pdm.dailydev.data

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.pdm.dailydev.model.Assunto
import com.pdm.dailydev.model.Licao
import com.pdm.dailydev.model.Questao
import java.util.UUID
import com.pdm.dailydev.data.local.CatalogoLocalDataSource
import kotlinx.coroutines.CancellationException

class LicaoRepositoryFirestore(
    private val db: FirebaseFirestore,
    private val catalogoLocal: CatalogoLocalDataSource
) : LicaoRepository {

    private val assuntosCollection = db.collection("assuntos")
    private val licoesCollection = db.collection("licoes")

    override suspend fun obterTodosAssuntos(): List<Assunto> {
        return try {
            val snapshot = assuntosCollection.get().awaitResult()

            val assuntos = snapshot.documents.mapNotNull { doc ->
                documentoParaAssunto(doc)
            }

            catalogoLocal.salvarAssuntos(assuntos)

            assuntos
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            catalogoLocal.obterTodosAssuntos()
        }
    }

    override suspend fun obterTodasLicoes(): List<Licao> {
        return try {
            val snapshot = licoesCollection.get().awaitResult()

            val licoes = snapshot.documents.mapNotNull { doc ->
                documentoParaLicao(doc)
            }

            catalogoLocal.substituirTodasLicoes(licoes)

            licoes
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            catalogoLocal.obterTodasLicoes()
        }
    }

    override suspend fun obterLicoesPorAssunto(assuntoId: UUID): List<Licao> {
        return try {
            val snapshot = licoesCollection
                .whereEqualTo("assuntoId", assuntoId.toString())
                .get()
                .awaitResult()

            val licoes = snapshot.documents.mapNotNull { doc ->
                documentoParaLicao(doc)
            }

            catalogoLocal.salvarLicoes(licoes)

            licoes
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            catalogoLocal.obterLicoesPorAssunto(assuntoId)
        }
    }

    override suspend fun obterLicaoPorId(id: UUID): Licao? {
        return try {
            val doc = licoesCollection
                .document(id.toString())
                .get()
                .awaitResult()

            if (!doc.exists()) {
                return null
            }

            val licao = documentoParaLicao(doc) ?: return null

            catalogoLocal.salvarLicoes(listOf(licao))

            licao
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            catalogoLocal.obterLicaoPorId(id)
        }
    }

    private fun documentoParaAssunto(doc: DocumentSnapshot): Assunto? {
        val idStr = doc.getString("id") ?: doc.id
        val nome = doc.getString("nome") ?: return null
        return try {
            Assunto(
                id = UUID.fromString(idStr),
                nome = nome
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun documentoParaLicao(doc: DocumentSnapshot): Licao? {
        val idStr = doc.getString("id") ?: doc.id
        val titulo = doc.getString("titulo") ?: return null
        val textoExplicacao = doc.getString("textoExplicacao") ?: ""
        val dificuldade = (doc.getLong("dificuldade") ?: 1L).toInt().coerceIn(1, 10)
        val assuntoIdStr = doc.getString("assuntoId") ?: return null
        val assuntoNome = doc.getString("assuntoNome") ?: "Geral"

        val questoesRaw = doc.get("questoes") as? List<*> ?: return null
        val questoes = questoesRaw.mapNotNull { item -> (item as? Map<*, *>)?.let(::mapaParaQuestao) }

        if (questoes.isEmpty()) return null

        return try {
            Licao(
                id = UUID.fromString(idStr),
                titulo = titulo,
                textoExplicacao = textoExplicacao,
                questoes = questoes,
                assunto = Assunto(
                    id = UUID.fromString(assuntoIdStr),
                    nome = assuntoNome
                ),
                dificuldade = dificuldade
            )
        } catch (e: Exception) {
            null
        }
    }
}

/**
 * Converte um item da lista "questoes" do Firestore em Questao.
 * Devolve null se faltar campo obrigatório ou se o índice correto não existir.
 * "trechoCodigo" é opcional: ausente ou em branco vira null.
 */
internal fun mapaParaQuestao(map: Map<*, *>): Questao? {
    val enunciado = map["enunciado"] as? String ?: return null
    val alternativas = (map["alternativas"] as? List<*>)
        ?.mapNotNull { it as? String }
        ?: return null
    val indiceCorreto = (map["indiceCorreto"] as? Number)?.toInt() ?: return null

    if (alternativas.size < 2 || indiceCorreto !in alternativas.indices) return null

    return Questao(
        enunciado = enunciado,
        alternativas = alternativas,
        indiceCorreto = indiceCorreto,
        trechoCodigo = (map["trechoCodigo"] as? String)?.takeIf { it.isNotBlank() }
    )
}
