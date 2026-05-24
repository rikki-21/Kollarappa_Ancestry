package com.rikki.kollarappaancestry

import androidx.compose.ui.window.ComposeUIViewController
import com.rikki.kollarappaancestry.firebase.FirestoreServiceProvider
import com.rikki.kollarappaancestry.models.PersonListViewModel
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.initialize
import platform.Foundation.NSLog

fun MainViewController() = ComposeUIViewController {
    // Initialize Firebase for iOS
    try {
        Firebase.initialize()
        NSLog("iOS: Firebase initialized successfully")
    } catch (e: Exception) {
        // Firebase may already be initialized
        NSLog("iOS: Firebase initialization - ${e.message ?: "already initialized"}")
    }

    // Initialize ViewModel outside composable
    val firestore = FirestoreServiceProvider.provideFirestoreService()
    val viewModel = PersonListViewModel(firestore)

    App(viewModel)
}