package org.kollarappa.familytree.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rikki.kollarappaancestry.firebase.FirestoreService
import com.rikki.kollarappaancestry.firebase.FirestoreServiceProvider
import com.rikki.kollarappaancestry.models.Person
import com.rikki.kollarappaancestry.models.Relationship
import com.rikki.kollarappaancestry.models.PersonListViewModel
import com.rikki.kollarappaancestry.models.PersonListIntent

@Composable
fun FamilyTreeScreen(
    vm: PersonListViewModel,
    modifier: Modifier = Modifier
) {
//    val firestoreService = FirestoreServiceProvider.provideFirestoreService()
    val state by vm.state.collectAsState()
    LaunchedEffect(Unit) { vm.handleIntent(PersonListIntent.LoadPersons) }

    Column(modifier.padding(16.dp)) {
        Text("Family Tree", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))

        when {
            state.isLoading -> LinearProgressIndicator(Modifier.fillMaxWidth())
            state.allPersons.isEmpty() -> Text("No family members.")
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(state.allPersons) { p ->
                    PersonCard(
                        person = p,
                        allPersons = state.allPersons,
                        viewModel = vm
                    )
                }
            }
        }
    }
}

@Composable
fun PersonCard(person: Person, allPersons: List<Person>, viewModel: PersonListViewModel) {
    var relationships by remember { mutableStateOf<List<Relationship>>(emptyList()) }

    LaunchedEffect(person.id) {
        // Fetch relationships for this person
        viewModel.getRelationshipsForPerson(person.id) { result ->
            relationships = result ?: emptyList()
        }    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Person details
            Text(
                "${person.firstName} ${person.lastName}",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                "Birth date: ${person.birthDate ?: "Unknown"}",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                "Gender: ${person.gender ?: "Unknown"}",
                style = MaterialTheme.typography.bodyMedium
            )

            // Relationships section
            if (relationships.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Relationships:", style = MaterialTheme.typography.titleSmall)

                relationships.forEach { relationship ->
                    val relatedPersonId = if (relationship.person1Id == person.id)
                        relationship.person2Id else relationship.person1Id
                    val relatedPerson = allPersons.find { it.id == relatedPersonId }

                    if (relatedPerson != null) {
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = {  }) {
                                Text("down arrow")
                            }
                            Text(
                                "${relationship.relationshipType.name.lowercase().capitalize()} to " +
                                        "${relatedPerson.firstName} ${relatedPerson.lastName}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}
