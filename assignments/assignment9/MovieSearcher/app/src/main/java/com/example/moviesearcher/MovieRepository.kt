package com.example.moviesearcher

import com.example.moviesearcher.api.OmdbApiService
import com.example.moviesearcher.api.OmdbMovieDetailResponse
import com.example.moviesearcher.api.OmdbSearchResponse
import kotlinx.coroutines.CancellationException

class MovieRepository(private val omdbApiService: OmdbApiService) {

    suspend fun searchMovies(query: String): Result<OmdbSearchResponse> {
        return try {
            val response = omdbApiService.searchMovies(query, API_KEY)
            Result.success(response)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMovieDetails(imdbId: String): Result<OmdbMovieDetailResponse> {
        return try {
            val response = omdbApiService.getMovieDetails(imdbId, API_KEY)
            Result.success(response)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        private const val API_KEY = "8211f14f"
    }
}