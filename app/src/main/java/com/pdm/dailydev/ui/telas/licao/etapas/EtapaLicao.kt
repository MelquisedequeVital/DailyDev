package com.pdm.dailydev.ui.telas.licao.etapas

import com.pdm.dailydev.model.Licao
import com.pdm.dailydev.ui.telas.licao.LicaoUiState

/**
 * Uma etapa da lição (explicação, uma questão ou o resultado).
 * A etapa não conhece o ViewModel: recebe os dados e só diz o que vem a seguir.
 */
interface EtapaLicao {
    /** Como esta etapa aparece na tela. [respostas]: índice da questão -> alternativa escolhida. */
    fun toUiState(licao: Licao, respostas: Map<Int, Int>): LicaoUiState

    /** O que acontece ao tocar no botão principal. */
    fun avancar(licao: Licao): Transicao

    /** O que acontece ao voltar (seta ou gesto do Android). */
    fun voltar(): Transicao
}

/** Próximo passo depois de avançar ou voltar. Quem executa é o LicaoViewModel. */
sealed interface Transicao {
    data class Ir(val etapa: EtapaLicao) : Transicao
    data object Concluir : Transicao
    data object Sair : Transicao
}

/** Explicação + uma etapa por questão + resultado. */
fun Licao.totalEtapas(): Int = questoes.size + 2

/** Respostas na ordem das questões; -1 = questão sem resposta. */
fun Licao.respostasOrdenadas(respostas: Map<Int, Int>): List<Int> =
    questoes.indices.map { respostas[it] ?: -1 }
