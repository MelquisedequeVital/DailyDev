package com.pdm.dailydev.data.remote

import com.pdm.dailydev.data.remote.dto.RepoSearchResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface GithubApi {

    @GET("search/repositories")
    suspend fun searchRepositories(
        @Query("q") query: String
    ): RepoSearchResponseDto
}