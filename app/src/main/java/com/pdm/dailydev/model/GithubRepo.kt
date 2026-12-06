package com.pdm.dailydev.model

/** Repositório do GitHub como o app usa (sem depender do formato do JSON). */
data class GithubRepo(
    val name: String,
    val fullName: String,
    val description: String?,
    val htmlUrl: String,
    val stars: Int,
    val language: String?
)
