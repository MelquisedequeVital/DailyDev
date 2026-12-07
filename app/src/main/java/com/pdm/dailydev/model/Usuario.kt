package com.pdm.dailydev.model

import java.util.UUID

/**
 * Aluno, imutável: para mudar algo, cria-se uma cópia (copy / registrarTentativa).
 * Quem guarda o aluno atual e avisa as telas quando ele muda é o SessaoRepository (StateFlow).
 */
data class Usuario(
    val id: UUID = UUID.randomUUID(),
    val nome: String,
    val email: String,
    val senhaHash: String,
    val nivel: NivelUsuario = NivelUsuario.INICIANTE,
    val historico: List<Tentativa> = emptyList()
) {
    /** Corrige as respostas e monta a tentativa, sem alterar o aluno. */
    fun criarTentativa(licao: Licao, respostas: List<Int>): Tentativa =
        Tentativa(
            usuarioId = id,
            licaoId = licao.id,
            acertos = licao.calcularAcertos(respostas),
            totalQuestoes = licao.questoes.size
        )

    /** Cópia do aluno com [tentativa] no fim do histórico. */
    fun comTentativa(tentativa: Tentativa): Usuario =
        copy(historico = historico + tentativa)

    /** Atalho: cria a tentativa e devolve o aluno já com ela no histórico. */
    fun registrarTentativa(licao: Licao, respostas: List<Int>): Usuario =
        comTentativa(criarTentativa(licao, respostas))

    fun aproveitamentoPorAssunto(assunto: Assunto, catalogo: List<Licao>): Double? {
        val licoesDoAssuntoIds = catalogo
            .filter { it.assunto == assunto }
            .map { it.id }
            .toSet()

        val tentativasDoAssunto = historico.filter { it.licaoId in licoesDoAssuntoIds }
        if (tentativasDoAssunto.isEmpty()) return null

        return tentativasDoAssunto.map { it.aproveitamento }.average()
    }
}
