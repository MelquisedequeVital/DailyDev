package com.pdm.dailydev.ui.telas.principal

import com.pdm.dailydev.model.Licao
import com.pdm.dailydev.model.ProgressoNivel
import com.pdm.dailydev.model.Usuario
import com.pdm.dailydev.model.diasSeguidos
import com.pdm.dailydev.model.progressoNivel
import com.pdm.dailydev.model.licoesDominadas

/** Tudo o que a tela Início mostra. Os campos de baixo são calculados a partir dos de cima. */
data class PrincipalUiState(
    val usuario: Usuario,
    val catalogoLicoes: List<Licao> = emptyList(),
    val proximaLicao: Licao? = null,
    val carregando: Boolean = false,
    val erro: String? = null
) {
    // O botão muda conforme o estado: carregando, erro (tentar de novo) ou normal
    val textoBotao: String = when {
        carregando -> "Carregando lições..."
        erro != null -> "Tentar novamente"
        proximaLicao != null -> "Iniciar Lição Recomendada"
        else -> "Todas as lições concluídas"
    }
    val botaoAtivo: Boolean = !carregando && (erro != null || proximaLicao != null)
    val licoesDominadas: Int = usuario.historico.licoesDominadas()
    // RF05: dias seguidos estudando (streak)
    val diasSeguidos: Int = usuario.historico.diasSeguidos()
    val textoSequencia: String = if (diasSeguidos == 1) "1 dia" else "$diasSeguidos dias"
    // RF07: nível de carreira e XP que falta para o próximo
    val progressoNivel: ProgressoNivel = usuario.historico.progressoNivel()
    val textoXpProximo: String = progressoNivel.proximoNivel
        ?.let { "Faltam ${progressoNivel.xpParaProximo} XP para ${it.titulo}" }
        ?: "Nível máximo alcançado"
}
