package com.pdm.dailydev.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.pdm.dailydev.model.GithubRepo

/** Formato do repositório como vem no JSON da API do GitHub. */
data class GithubRepoDto(
    val name: String,

    @SerializedName("full_name")
    val fullName: String,

    val description: String?,

    @SerializedName("html_url")
    val htmlUrl: String,

    @SerializedName("stargazers_count")
    val stars: Int,

    val language: String?
)

fun GithubRepoDto.toModel() = GithubRepo(
    name = name,
    fullName = fullName,
    description = description,
    htmlUrl = htmlUrl,
    stars = stars,
    language = language
)
