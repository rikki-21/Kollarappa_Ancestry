package com.rikki.kollarappaancestry

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rikki.kollarappaancestry.firebase.FirestoreServiceProvider
import com.rikki.kollarappaancestry.models.PersonListViewModel
import kotlinx.serialization.Serializable
import com.rikki.kollarappaancestry.ui.AddScreen
import org.kollarappa.familytree.ui.FamilyTreeScreen

@Serializable object AddRoute
@Serializable object TreeRoute

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    val firestore = remember { FirestoreServiceProvider.provideFirestoreService() }
//    FirebaseInitializer.initialize()                     // first – safe no-op on iOS/Web
    val viewModel  = remember { PersonListViewModel(firestore) }

    MaterialTheme {
        val nav = rememberNavController()
        NavHost(nav, startDestination = AddRoute) {
            composable<AddRoute> {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("FamilyTree") },
                            actions = {
                                TextButton(onClick = { nav.navigate(TreeRoute) }) {
                                    Text("Tree")
                                }
                            }
                        )
                    }
                ) { padd ->
                    AddScreen(viewModel, Modifier.padding(padd))
                }
            }
            composable<TreeRoute> {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Family Tree") },
                            navigationIcon = {
                                TextButton(onClick = { nav.navigateUp() }) {
                                    Text("← Back")
                                }
                            }
                        )
                    }
                ) { padd ->
                    FamilyTreeScreen(viewModel, Modifier.padding(padd))
                }
            }
        }
    }
}
