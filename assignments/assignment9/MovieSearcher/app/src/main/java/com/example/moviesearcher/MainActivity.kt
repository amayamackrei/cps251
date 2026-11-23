package com.example.moviesearcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.moviesearcher.api.RetrofitInstance
import com.example.moviesearcher.ui.theme.MovieSearcherTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repository = MovieRepository(RetrofitInstance.omdbApiService)
        val movieViewModel: MovieViewModel by viewModels {
            MovieViewModel.provideFactory(repository)
        }

        setContent {
            MovieSearcherTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = "movie_search"
                    ) {
                        composable("movie_search") {
                            MovieSearchScreen(navController, movieViewModel)
                        }
                        composable(
                            route = "movie_details/{imdbId}",
                            arguments = listOf(navArgument("imdbId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val imdbId = backStackEntry.arguments?.getString("imdbId") ?: ""
                            MovieDetailsScreen(navController, imdbId, movieViewModel)
                        }
                    }
                }
            }
        }
    }
}

//1. Explain the role of Retrofit in this project. How does it simplify interacting with the OMDb API
// compared with making raw HTTP requests?

//2. What is the purpose of the data classes (for example, OmdbMovieDetailResponse and MovieSearchItem)
//in this project? How do they relate to the JSON responses from the OMDb API?

//3. Why is a MovieRepository included in this project's architecture? What are the benefits of having
// a separate repository layer for data fetching, especially in a larger application?

//4. What are the primary responsibilities of the MovieViewModel? How does it help separate concerns
// between the UI and the data layer, and what advantages does this provide?

//5. Describe how navigation between MovieSearch and MovieDetails is handled in this project. How is an
// argument such as imdbId passed between composables during navigation?