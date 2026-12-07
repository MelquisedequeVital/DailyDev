package com.pdm.dailydev.ui.telas.principal

import com.pdm.dailydev.model.Licao
import com.pdm.dailydev.model.NivelUsuario
import com.pdm.dailydev.model.Tentativa
import com.pdm.dailydev.model.Usuario
import com.pdm.dailydev.model.licoesDominadas

/** Uma linha do histórico do Início: a tentativa e a lição a que ela pertence. */
data class ItemHistorico(
    val tentativa: Tentativa,
    val titulo: String,
    val assunto: String
)

/**
 * Tudo o que a tela Início precisa para se desenhar, já calculado.
 * A tela não faz contas: só lê estes campos.
 */
data class PrincipalUiState(
    val carregando: Boolean = false,
    val erro: String? = null,
    val nomeAluno: String = "",
    val nivel: NivelUsuario = NivelUsuario.INICIANTE,
    val proximaLicao: Licao? = null,
    val historicoRecente: List<ItemHistorico> = emptyList(),
    val licoesDominadas: Int = 0,
    val totalLicoes: Int = 0
) {
    /** Com erro, o botão vira "Tentar novamente" e chama o recarregamento. */
    val mostrarTentarNovamente: Boolean
        get() = erro != null

    val textoBotao: String
        get() = when {
            carregando -> "Carregando lições..."
            erro != null -> "Tentar novamente"
            proximaLicao != null -> "Iniciar Lição Recomendada"
            else -> "Todas as lições concluídas"
        }

    val botaoAtivo: Boolean
        get() = !carregando && (erro != null || proximaLicao != null)
}

/** Monta o estado do Início a partir dos dados do app. Função pura: fácil de testar. */
fun montarPrincipalUiState(
    usuario: Usuario,
    catalogo: List<Licao>,
    proximaLicao: Licao?,
    carregando: Boolean,
    erro: String?
): PrincipalUiState {
    val licoesPorId = catalogo.associateBy { it.id }
    return PrincipalUiState(
        carregando = carregando,
        erro = erro,
        nomeAluno = usuario.nome,
        nivel = usuario.nivel,
        proximaLicao = proximaLicao,
        // Mais recente primeiro
        historicoRecente = usuario.historico.asReversed().map { tentativa ->
            val licao = licoesPorId[tentativa.licaoId]
            ItemHistorico(
                tentativa = tentativa,
                titulo = licao?.titulo ?: "Lição concluída",
                assunto = licao?.assunto?.nome ?: ""
            )
        },
        licoesDominadas = usuario.historico.licoesDominadas(),
        totalLicoes = catalogo.size
    )
}
