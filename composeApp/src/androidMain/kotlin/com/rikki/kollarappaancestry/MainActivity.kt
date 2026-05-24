package com.rikki.kollarappaancestry

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.rikki.kollarappaancestry.firebase.FirestoreService
import com.rikki.kollarappaancestry.firebase.FirestoreServiceProvider
import com.rikki.kollarappaancestry.models.PersonListViewModel
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.initialize

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        try {
            // Initialize Firebase first
            Firebase.initialize(this)
            Log.d("MainActivity", "Firebase initialized successfully")

            setContent {
                val firestore = FirestoreServiceProvider.provideFirestoreService()
                val viewModel = PersonListViewModel(firestore)
                App(viewModel)
            }
        } catch (e: Exception) {
            Log.e("MainActivity", "Error initializing Firebase", e)
            // Still show the app, but it will handle errors in FirestoreService
            setContent {
                val firestore = FirestoreServiceProvider.provideFirestoreService()
                val viewModel = PersonListViewModel(firestore)
                App(viewModel)
            }
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    // Use a mock ViewModel for previews to avoid Firebase initialization
//    class MockFirestoreService : FirestoreService() {
//        // Override methods to return mock data
//    }

    val mockViewModel = PersonListViewModel(FirestoreService())
    App(mockViewModel)
}