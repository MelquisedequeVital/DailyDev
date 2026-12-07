package com.pdm.dailydev.model

/**
 * Níveis de carreira do aluno (RF07), conquistados com XP.
 * Não confundir com [NivelUsuario], que calibra a dificuldade das lições recomendadas.
 */
enum class NivelDev(val titulo: String, val xpMinimo: Int) {
    ESTAGIARIO("Estagiário", 0),
    JUNIOR("Júnior", 100),
    PLENO("Pleno", 300),
    SENIOR("Sênior", 600);

    /** Nível seguinte, ou null se já é o último. */
    val proximo: NivelDev?
        get() = values().getOrNull(ordinal + 1)

    companion object {
        /** Maior nível cujo XP mínimo o aluno já alcançou. */
        fun doXp(xp: Int): NivelDev = values().last { xp >= it.xpMinimo }
    }
}

/** XP ganho por questão certa. */
const val XP_POR_ACERTO = 10

/** XP total do aluno: cada acerto de cada tentativa do histórico vale [XP_POR_ACERTO]. */
fun List<Tentativa>.xpTotal(): Int = sumOf { it.acertos } * XP_POR_ACERTO

/** Onde o aluno está na trilha de níveis: nível atual e quanto falta para o próximo. */
data class ProgressoNivel(val xp: Int) {
    val nivel: NivelDev = NivelDev.doXp(xp)
    val proximoNivel: NivelDev? = nivel.proximo

    /** XP que falta para o próximo nível (0 no último nível). */
    val xpParaProximo: Int = proximoNivel?.let { it.xpMinimo - xp } ?: 0

    /** Quanto do nível atual já foi percorrido, de 0 a 1 (1 no último nível). */
    val fracaoNoNivel: Float = proximoNivel?.let {
        (xp - nivel.xpMinimo).toFloat() / (it.xpMinimo - nivel.xpMinimo)
    } ?: 1f
}

/** Atalho: progresso de nível calculado a partir do histórico. */
fun List<Tentativa>.progressoNivel(): ProgressoNivel = ProgressoNivel(xpTotal())
