
package com.pdm.dailydev.data.local.mapper

import com.pdm.dailydev.data.local.entity.AssuntoEntity
import com.pdm.dailydev.data.local.entity.LicaoEntity
import com.pdm.dailydev.data.local.entity.QuestaoEntity
import com.pdm.dailydev.model.Assunto
import com.pdm.dailydev.model.Licao
import com.pdm.dailydev.model.Questao
import java.util.UUID

// Assunto
fun Assunto.toEntity(): AssuntoEntity {
    return AssuntoEntity(
        id = id.toString(),
        nome = nome
    )
}

fun AssuntoEntity.toModel(): Assunto {
    return Assunto(
        id = UUID.fromString(id),
        nome = nome
    )
}

// Lição
fun Licao.toEntity(): LicaoEntity {
    return LicaoEntity(
        id = id.toString(),
        titulo = titulo,
        textoExplicacao = textoExplicacao,
        assuntoId = assunto.id.toString(),
        dificuldade = dificuldade
    )
}

fun LicaoEntity.toModel(
    assunto: Assunto,
    questoes: List<Questao>
): Licao {
    return Licao(
        id = UUID.fromString(id),
        titulo = titulo,
        textoExplicacao = textoExplicacao,
        questoes = questoes,
        assunto = assunto,
        dificuldade = dificuldade
    )
}

// Questões
fun Questao.toEntity(
    licaoId: String,
    ordem: Int
): QuestaoEntity {
    return QuestaoEntity(
        licaoId = licaoId,
        ordem = ordem,
        enunciado = enunciado,
        alternativas = alternativas,
        indiceCorreto = indiceCorreto,
        trechoCodigo = trechoCodigo
    )
}

fun QuestaoEntity.toModel(): Questao {
    return Questao(
        enunciado = enunciado,
        alternativas = alternativas,
        indiceCorreto = indiceCorreto,
        trechoCodigo = trechoCodigo
    )
}
