
package com.pdm.dailydev.data

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import com.pdm.dailydev.data.local.CatalogoLocalDataSource
import com.pdm.dailydev.model.Assunto
import com.pdm.dailydev.model.Licao
import com.pdm.dailydev.model.Questao
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

class LicaoRepositoryFirestore(
    private val firestore: FirebaseFirestore,
    private val catalogoLocal: CatalogoLocalDataSource
) : LicaoRepository {

    private val assuntosCollection = firestore.collection("assuntos")
    private val licoesCollection = firestore.collection("licoes")

    override suspend fun obterTodosAssuntos(): List<Assunto> {
        return try {
            val snapshot = assuntosCollection
                .get(Source.SERVER)
                .await()

            val assuntosConvertidos = snapshot.documents.map { documento ->
                documentoParaAssunto(documento)
            }

            if (assuntosConvertidos.any { it == null }) {
                throw IllegalStateException(
                    "Um ou mais documentos de assuntos possuem dados inválidos."
                )
            }

            val assuntos = assuntosConvertidos.filterNotNull()

            catalogoLocal.substituirAssuntos(assuntos)

            assuntos
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            catalogoLocal.obterTodosAssuntos()
        }
    }

    override suspend fun obterTodasLicoes(): List<Licao> {
        return try {
            val snapshot = licoesCollection
                .get(Source.SERVER)
                .await()

            val licoesConvertidas = snapshot.documents.map { documento ->
                documentoParaLicao(documento)
            }

            if (licoesConvertidas.any { it == null }) {
                throw IllegalStateException(
                    "Um ou mais documentos do Firestore possuem dados inválidos."
                )
            }

            val licoes = licoesConvertidas.filterNotNull()

            catalogoLocal.substituirTodasLicoes(licoes)

            licoes
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            catalogoLocal.obterTodasLicoes()
        }
    }

    override suspend fun obterLicoesPorAssunto(
        assuntoId: UUID
    ): List<Licao> {
        return try {
            val snapshot = licoesCollection
                .whereEqualTo("assuntoId", assuntoId.toString())
                .get(Source.SERVER)
                .await()

            val licoesConvertidas = snapshot.documents.map { documento ->
                documentoParaLicao(documento)
            }

            if (licoesConvertidas.any { it == null }) {
                throw IllegalStateException(
                    "Uma ou mais lições possuem dados inválidos."
                )
            }

            val licoes = licoesConvertidas.filterNotNull()

            catalogoLocal.substituirLicoesPorAssunto(
                assuntoId = assuntoId,
                licoes = licoes
            )

            licoes
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            catalogoLocal.obterLicoesPorAssunto(assuntoId)
        }
    }

    override suspend fun obterLicaoPorId(id: UUID): Licao? {
        return try {
            val documento = licoesCollection
                .document(id.toString())
                .get(Source.SERVER)
                .await()

            if (!documento.exists()) {
                catalogoLocal.excluirLicaoPorId(id)
                return null
            }

            val licao = documentoParaLicao(documento)
                ?: return catalogoLocal.obterLicaoPorId(id)

            catalogoLocal.salvarLicoes(listOf(licao))

            licao
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            catalogoLocal.obterLicaoPorId(id)
        }
    }

    private fun documentoParaAssunto(
        doc: DocumentSnapshot
    ): Assunto? {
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

    private fun documentoParaLicao(
        doc: DocumentSnapshot
    ): Licao? {
        val idStr = doc.getString("id") ?: doc.id
        val titulo = doc.getString("titulo") ?: return null
        val textoExplicacao = doc.getString("textoExplicacao") ?: ""

        val dificuldade = (doc.getLong("dificuldade") ?: 1L)
            .toInt()
            .coerceIn(1, 10)

        val assuntoIdStr = doc.getString("assuntoId") ?: return null
        val assuntoNome = doc.getString("assuntoNome") ?: "Geral"

        val questoesRaw = doc.get("questoes") as? List<*>
            ?: return null

        // Todas as questões precisam ser válidas.
        val questoesConvertidas = questoesRaw.map { item ->
            val mapa = item as? Map<*, *> ?: return null
            mapaParaQuestao(mapa) ?: return null
        }

        if (questoesConvertidas.isEmpty()) {
            return null
        }

        return try {
            Licao(
                id = UUID.fromString(idStr),
                titulo = titulo,
                textoExplicacao = textoExplicacao,
                questoes = questoesConvertidas,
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
 * Converte um mapa do Firestore em uma questão.
 * Retorna null caso algum dado obrigatório seja inválido.
 */
internal fun mapaParaQuestao(map: Map<*, *>): Questao? {
    val enunciado = map["enunciado"] as? String ?: return null

    val alternativasRaw = map["alternativas"] as? List<*>
        ?: return null

    // Não ignora alternativas inválidas.
    val alternativas = alternativasRaw.map { alternativa ->
        alternativa as? String ?: return null
    }

    val indiceCorreto = (map["indiceCorreto"] as? Number)
        ?.toInt() ?: return null

    if (alternativas.size < 2 ||
        indiceCorreto !in alternativas.indices
    ) {
        return null
    }

    return Questao(
        enunciado = enunciado,
        alternativas = alternativas,
        indiceCorreto = indiceCorreto,
        trechoCodigo = (map["trechoCodigo"] as? String)
            ?.takeIf { it.isNotBlank() }
    )
}
