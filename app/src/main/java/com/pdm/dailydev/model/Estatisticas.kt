package com.pdm.dailydev.model

/** Aproveitamento mínimo (70%) para considerar uma lição dominada. */
const val LIMIAR_DOMINIO = 0.7

/** Quantas lições diferentes o aluno já tentou. */
fun List<Tentativa>.licoesFeitas(): Int =
    map { it.licaoId }.distinct().size

/** Quantas lições o aluno dominou: a melhor tentativa delas chegou a [LIMIAR_DOMINIO]. */
fun List<Tentativa>.licoesDominadas(): Int =
    groupBy { it.licaoId }
        .count { (_, tentativas) -> tentativas.maxOf { it.aproveitamento } >= LIMIAR_DOMINIO }
