package com.pdm.dailydev.ui.telas.menu

import com.pdm.dailydev.model.Licao
import com.pdm.dailydev.model.PontuacaoConteudo
import com.pdm.dailydev.model.Usuario
import com.pdm.dailydev.model.licoesDominadas
import com.pdm.dailydev.model.licoesFeitas
import com.pdm.dailydev.model.progressoNivel
import com.pdm.dailydev.model.pontuacaoPorConteudo

/** Como terminou o pedido de excluir a conta (a tela mostra o aviso e depois limpa). */
enum class ResultadoExclusao { SUCESSO, FALHA }

/** Tudo o que a tela Menu mostra. Os campos de baixo são calculados a partir dos de cima. */
data class MenuUiState(
    val usuario: Usuario,
    // Lições do app: definem quais conteúdos existem para a pontuação
    val catalogo: List<Licao> = emptyList(),
    // null = nenhum aviso pendente
    val resultadoExclusao: ResultadoExclusao? = null
) {
    val licoesFeitas: Int = usuario.historico.licoesFeitas()
    val licoesDominadas: Int = usuario.historico.licoesDominadas()
    // RF07: nível de carreira, calculado pelo XP do histórico
    private val progressoNivel = usuario.historico.progressoNivel()
    val nomeNivel: String = progressoNivel.nivel.titulo
    val xp: Int = progressoNivel.xp
    val pontuacoes: List<PontuacaoConteudo> = usuario.historico.pontuacaoPorConteudo(catalogo)
}
