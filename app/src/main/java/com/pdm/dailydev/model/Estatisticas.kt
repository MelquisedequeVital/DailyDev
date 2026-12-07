package com.pdm.dailydev.model

import java.util.TimeZone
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

private const val MILLIS_POR_DIA = 24 * 60 * 60 * 1000L

/** Número do dia (no fuso do aluno) em que [millis] caiu: dias seguidos têm números seguidos. */
private fun diaLocal(millis: Long, fuso: TimeZone): Long =
    Math.floorDiv(millis + fuso.getOffset(millis), MILLIS_POR_DIA)

/**
 * Sequência de dias seguidos estudando (streak, RF05): conta para trás a partir de hoje.
 * Se o aluno ainda não estudou hoje, a sequência que terminou ontem continua valendo
 * (ela só zera quando passa um dia inteiro sem estudo).
 */
fun List<Tentativa>.diasSeguidos(
    agoraMillis: Long = System.currentTimeMillis(),
    fuso: TimeZone = TimeZone.getDefault()
): Int {
    val diasEstudados = map { diaLocal(it.dataHoraMillis, fuso) }.toSet()

    var dia = diaLocal(agoraMillis, fuso)
    if (dia !in diasEstudados) dia-- // hoje ainda não: começa a contar de ontem

    var sequencia = 0
    while (dia in diasEstudados) {
        sequencia++
        dia--
    }
    return sequencia
}
