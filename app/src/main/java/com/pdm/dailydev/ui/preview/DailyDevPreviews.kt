package com.pdm.dailydev.ui.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pdm.dailydev.filtro.FaixaDificuldade
import com.pdm.dailydev.filtro.FiltroLicoes
import com.pdm.dailydev.filtro.StatusLicao
import com.pdm.dailydev.model.Assunto
import com.pdm.dailydev.model.Licao
import com.pdm.dailydev.model.NivelUsuario
import com.pdm.dailydev.model.Questao
import com.pdm.dailydev.model.Usuario
import com.pdm.dailydev.ui.telas.LicaoScreenConteudo
import com.pdm.dailydev.ui.telas.TelaLicoesConteudo
import com.pdm.dailydev.ui.telas.TelaMenuConteudo
import com.pdm.dailydev.ui.telas.TelaPrincipalConteudo
import com.pdm.dailydev.ui.telas.licao.etapas.EtapaExplicacao
import com.pdm.dailydev.ui.telas.licao.etapas.EtapaQuestao
import com.pdm.dailydev.ui.telas.licao.etapas.EtapaResultado
import com.pdm.dailydev.ui.telas.licoes.LicoesUiState
import com.pdm.dailydev.ui.telas.menu.MenuUiState
import com.pdm.dailydev.ui.telas.principal.PrincipalUiState

private object DadosPreview {
    val assuntoKotlin = Assunto(nome = "Variáveis e Tipos")
    val assuntoGit = Assunto(nome = "Git")

    val licaoVal = Licao(
        titulo = "Variáveis Imutáveis vs Mutáveis",
        textoExplicacao = "Em Kotlin, 'val' cria uma referência imutável e 'var' cria uma variável mutável.",
        assunto = assuntoKotlin,
        dificuldade = 1,
        questoes = listOf(
            Questao(
                enunciado = "Qual palavra-chave cria uma variável imutável em Kotlin?",
                alternativas = listOf("var", "val", "let", "const"),
                indiceCorreto = 1
            ),
            Questao(
                enunciado = "O que ocorre ao reatribuir uma variável 'val'?",
                alternativas = listOf("Atualiza normalmente", "Erro de compilação"),
                indiceCorreto = 1,
                trechoCodigo = "val nome = \"Ana\"\nnome = \"Bia\""
            )
        )
    )

    val licaoGit = Licao(
        titulo = "Branches e Merge no Git",
        textoExplicacao = "Branches isolam o desenvolvimento de novas funcionalidades.",
        assunto = assuntoGit,
        dificuldade = 3,
        questoes = listOf(
            Questao(
                enunciado = "Qual comando cria e troca para a branch 'feature'?",
                alternativas = listOf("git branch feature", "git checkout -b feature"),
                indiceCorreto = 1
            )
        )
    )

    val catalogo = listOf(licaoVal, licaoGit)

    fun usuarioNovo() = Usuario(nome = "Dev", email = "preview@dailydev.com", senhaHash = "")

    fun usuarioComHistorico() = usuarioNovo()
        .copy(nivel = NivelUsuario.INTERMEDIARIO)
        .registrarTentativa(licaoVal, listOf(1, 1))
        .registrarTentativa(licaoGit, listOf(0))
}

@Preview(name = "Principal - vazio", showBackground = true, showSystemUi = true)
@Composable
private fun TelaPrincipalVaziaPreview() {
    TelaPrincipalConteudo(
        uiState = PrincipalUiState(
            usuario = DadosPreview.usuarioNovo(),
            catalogoLicoes = DadosPreview.catalogo,
            proximaLicao = DadosPreview.licaoVal
        ),
        onIniciarClick = {}
    )
}

@Preview(name = "Principal - com histórico", showBackground = true, showSystemUi = true)
@Composable
private fun TelaPrincipalHistoricoPreview() {
    TelaPrincipalConteudo(
        uiState = PrincipalUiState(
            usuario = DadosPreview.usuarioComHistorico(),
            catalogoLicoes = DadosPreview.catalogo,
            proximaLicao = null
        ),
        onIniciarClick = {}
    )
}

@Preview(name = "Lições por assunto", showBackground = true, showSystemUi = true)
@Composable
private fun TelaLicoesPreview() {
    TelaLicoesConteudo(
        uiState = LicoesUiState(
            catalogoLicoes = DadosPreview.catalogo,
            historico = emptyList(),
            filtro = FiltroLicoes()
        ),
        onFiltroChange = {},
        onLicaoClick = {}
    )
}

@Preview(name = "Lições - filtro marcado", showBackground = true, showSystemUi = true)
@Composable
private fun TelaLicoesFiltradaPreview() {
    val usuario = DadosPreview.usuarioComHistorico()
    TelaLicoesConteudo(
        uiState = LicoesUiState(
            catalogoLicoes = DadosPreview.catalogo,
            historico = usuario.historico,
            filtro = FiltroLicoes(faixa = FaixaDificuldade.FACIL, status = StatusLicao.DOMINADA)
        ),
        onFiltroChange = {},
        onLicaoClick = {}
    )
}

@Preview(name = "Menu / perfil", showBackground = true, showSystemUi = true)
@Composable
private fun TelaMenuPreview() {
    TelaMenuConteudo(
        uiState = MenuUiState(usuario = DadosPreview.usuarioComHistorico(), catalogo = DadosPreview.catalogo),
        onGithubClick = {}
    )
}

// Os estados da lição vêm das próprias etapas, sem precisar de ViewModel
@Preview(name = "Lição - explicação", showBackground = true, showSystemUi = true)
@Composable
private fun LicaoExplicacaoPreview() {
    val licao = DadosPreview.licaoVal
    LicaoScreenConteudo(
        licao = licao,
        uiState = EtapaExplicacao().toUiState(licao, respostas = emptyMap())
    )
}

@Preview(name = "Lição - questão", showBackground = true, showSystemUi = true)
@Composable
private fun LicaoQuestaoPreview() {
    val licao = DadosPreview.licaoVal
    LicaoScreenConteudo(
        licao = licao,
        uiState = EtapaQuestao(indice = 0).toUiState(licao, respostas = mapOf(0 to 1))
    )
}

@Preview(name = "Lição - questão com código", showBackground = true, showSystemUi = true)
@Composable
private fun LicaoQuestaoComCodigoPreview() {
    val licao = DadosPreview.licaoVal
    LicaoScreenConteudo(
        licao = licao,
        uiState = EtapaQuestao(indice = 1).toUiState(licao, respostas = emptyMap())
    )
}

@Preview(name = "Lição - resultado", showBackground = true, showSystemUi = true)
@Composable
private fun LicaoResultadoPreview() {
    val licao = DadosPreview.licaoGit
    LicaoScreenConteudo(
        licao = licao,
        uiState = EtapaResultado().toUiState(licao, respostas = mapOf(0 to 1))
    )
}
