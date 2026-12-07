package com.pdm.dailydev.data.remote.dto

import com.google.gson.annotations.SerializedName

/** Resposta da busca de repositórios (GET search/repositories). */
data class RepoSearchResponseDto(
    @SerializedName("total_count")
    val totalCount: Int,

    @SerializedName("incomplete_results")
    val incompleteResults: Boolean,

    val items: List<GithubRepoDto>
)
