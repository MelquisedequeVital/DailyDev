package com.pdm.dailydev.data

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.pdm.dailydev.model.Assunto
import com.pdm.dailydev.model.Licao
import com.pdm.dailydev.model.Questao
import java.util.UUID

class LicaoRepositoryFirestore(
    private val db: FirebaseFirestore
) : LicaoRepository {

    private val assuntosCollection = db.collection("assuntos")
    private val licoesCollection = db.collection("licoes")

    override suspend fun obterTodosAssuntos(): List<Assunto> {
        val snapshot = assuntosCollection.get().awaitResult()
        return snapshot.documents.mapNotNull { doc ->
            documentoParaAssunto(doc)
        }
    }

    override suspend fun obterTodasLicoes(): List<Licao> {
        val snapshot = licoesCollection.get().awaitResult()
        return snapshot.documents.mapNotNull { doc ->
            documentoParaLicao(doc)
        }
    }

    override suspend fun obterLicoesPorAssunto(assuntoId: UUID): List<Licao> {
        val snapshot = licoesCollection
            .whereEqualTo("assuntoId", assuntoId.toString())
            .get()
            .awaitResult()

        return snapshot.documents.mapNotNull { doc ->
            documentoParaLicao(doc)
        }
    }

    override suspend fun obterLicaoPorId(id: UUID): Licao? {
        val doc = licoesCollection.document(id.toString()).get().awaitResult()
        return if (doc.exists()) documentoParaLicao(doc) else null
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
