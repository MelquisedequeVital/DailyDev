package com.pdm.dailydev.model

import kotlin.math.roundToInt

/** Aproveitamento mínimo (70%) para considerar uma lição dominada. */
const val LIMIAR_DOMINIO = 0.7

/** Quantas lições diferentes o aluno já tentou. */
fun List<Tentativa>.licoesFeitas(): Int =
    map { it.licaoId }.distinct().size

/** Quantas lições o aluno dominou: a melhor tentativa delas chegou a [LIMIAR_DOMINIO]. */
fun List<Tentativa>.licoesDominadas(): Int =
    groupBy { it.licaoId }
        .count { (_, tentativas) -> tentativas.maxOf { it.aproveitamento } >= LIMIAR_DOMINIO }

/** Pontuação do aluno (0 a 100) em um conteúdo (RF05). */
data class PontuacaoConteudo(val assunto: Assunto, val pontuacao: Int)

/**
 * Pontuação de cada conteúdo do [catalogo]: média da melhor tentativa de cada lição dele,
 * contando 0 para as lições que o aluno ainda não fez. 100 = acertou tudo em todas as lições.
 * Mantém a ordem em que os conteúdos aparecem no catálogo.
 */
fun List<Tentativa>.pontuacaoPorConteudo(catalogo: List<Licao>): List<PontuacaoConteudo> {
    val melhorPorLicao = groupBy { it.licaoId }
        .mapValues { (_, tentativas) -> tentativas.maxOf { it.aproveitamento } }

    return catalogo.groupBy { it.assunto }.map { (assunto, licoes) ->
        val media = licoes.map { melhorPorLicao[it.id] ?: 0.0 }.average()
        PontuacaoConteudo(assunto, (media * 100).roundToInt())
    }
}
