package com.rikki.kollarappaancestry

import androidx.compose.ui.window.ComposeUIViewController
import com.rikki.kollarappaancestry.firebase.FirestoreServiceProvider
import com.rikki.kollarappaancestry.models.PersonListViewModel
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.initialize

fun MainViewController() = ComposeUIViewController {
    // Initialize Firebase for iOS
    try {
        Firebase.initialize()
    } catch (e: Exception) {
        // Firebase may already be initialized
    }

    val firestore = FirestoreServiceProvider.provideFirestoreService()
    val viewModel = PersonListViewModel(firestore)
    App(viewModel)
}