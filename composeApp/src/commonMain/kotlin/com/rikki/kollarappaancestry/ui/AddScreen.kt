package com.rikki.kollarappaancestry.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
//import androidx.compose.material3.icons.Icons
//import androidx.compose.material3.icons.filled.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.rikki.kollarappaancestry.models.Person
import com.rikki.kollarappaancestry.models.PersonListIntent
import kotlinx.coroutines.delay
import com.rikki.kollarappaancestry.models.RelationshipType
import com.rikki.kollarappaancestry.models.PersonListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddScreen(
    vm: PersonListViewModel,
    modifier: Modifier = Modifier
) {
    val state by vm.state.collectAsState()
    val scroll = rememberScrollState()

    /* auto-clear toast flags */
    LaunchedEffect(state.personAdded, state.relationshipAdded) {
        if (state.personAdded || state.relationshipAdded) {
            delay(2500)
            vm.handleIntent(PersonListIntent.ClearMessages)
        }
    }
    LaunchedEffect(Unit) { vm.handleIntent(PersonListIntent.LoadPersons) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (state.isLoading) LinearProgressIndicator(Modifier.fillMaxWidth())

        /* ---- Add Person card ---- */
        Card { Column(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp)) {
            Text("Add person", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(state.personFirstName,
                { vm.handleIntent(PersonListIntent.PersonFirstNameChanged(it)) },
                label = { Text("First name") })
            OutlinedTextField(state.personLastName,
                { vm.handleIntent(PersonListIntent.PersonLastNameChanged(it)) },
                label = { Text("Last name") })
            OutlinedTextField(state.personDob,
                { vm.handleIntent(PersonListIntent.PersonAgeChanged(it)) },
                label = { Text("Birth date (DD-MM-YYYY)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            // Gender selection
            var genderMenuExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(genderMenuExpanded, { genderMenuExpanded = it }) {
                OutlinedTextField(
                    value = state.gender.ifEmpty { "Select Gender" },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Gender") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(genderMenuExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(genderMenuExpanded, { genderMenuExpanded = false }) {
                    listOf("Male", "Female", "Other").forEach { gender ->
                        DropdownMenuItem(
                            text = { Text(gender) },
                            onClick = {
                                vm.handleIntent(PersonListIntent.PersonGenderChanged(gender))
                                genderMenuExpanded = false
                            }
                        )
                    }
                }
            }

            Button(
                onClick = { vm.handleIntent(PersonListIntent.AddPerson) },
                enabled = state.personFirstName.isNotBlank() && state.personLastName.isNotBlank()
            ) { Text("Save") }
        }}

        /* ---- Add Relationship ---- */
        Text("Add relationship", style = MaterialTheme.typography.titleLarge)

        PersonSearch(
            query = state.person1SearchQuery,
            results = state.person1SearchResults,
            selected = state.selectedPerson1,
            loading = state.isSearchingPerson1,
            onQuery = { vm.handleIntent(PersonListIntent.SearchPerson1(it)) },
            onSelect = { vm.handleIntent(PersonListIntent.SelectPerson1(it)) },
            onClear = { vm.handleIntent(PersonListIntent.ClearPerson1Selection) },
            label = "Person 1"
        )

        PersonSearch(
            query = state.person2SearchQuery,
            results = state.person2SearchResults,
            selected = state.selectedPerson2,
            loading = state.isSearchingPerson2,
            onQuery = { vm.handleIntent(PersonListIntent.SearchPerson2(it)) },
            onSelect = { vm.handleIntent(PersonListIntent.SelectPerson2(it)) },
            onClear = { vm.handleIntent(PersonListIntent.ClearPerson2Selection) },
            label = "Person 2"
        )

        var menu by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(menu, { menu = it }) {
            OutlinedTextField(
                value = state.selectedRelationshipType.displayName,
                onValueChange = {},
                readOnly = true,
                label = { Text("Type") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(menu) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(menu, { menu = false }) {
                RelationshipType.values().forEach {
                    DropdownMenuItem(
                        text = { Text(it.displayName) },
                        onClick = {
                            vm.handleIntent(PersonListIntent.RelationshipTypeChanged(it))
                            menu = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            state.relationshipStartDate,
            { vm.handleIntent(PersonListIntent.RelationshipStartDateChanged(it)) },
            label = { Text("Start date") })
        OutlinedTextField(
            state.relationshipEndDate,
            { vm.handleIntent(PersonListIntent.RelationshipEndDateChanged(it)) },
            label = { Text("End date") })
        OutlinedTextField(
            state.relationshipNotes,
            { vm.handleIntent(PersonListIntent.RelationshipNotesChanged(it)) },
            label = { Text("Notes") })

        Button(onClick = { vm.handleIntent(PersonListIntent.AddRelationship) }) {
            Text("Save relationship")
        }

        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (state.personAdded)      Text("Person saved!",      color = MaterialTheme.colorScheme.primary)
        if (state.relationshipAdded)Text("Relationship saved!",color = MaterialTheme.colorScheme.primary)
    }
}

/* ---------- small reusable search composable ---------- */
@Composable
private fun PersonSearch(
    query: String,
    results: List<Person>,
    selected: Person?,
    loading: Boolean,
    onQuery: (String) -> Unit,
    onSelect: (Person) -> Unit,
    onClear: () -> Unit,
    label: String
) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        OutlinedTextField(
            value = selected?.let { "${it.firstName} ${it.lastName}" } ?: query,
            onValueChange = {
                onQuery(it)
                expanded = it.isNotBlank()
            },
            label = { Text(label) },
            trailingIcon = {
                if (selected != null || query.isNotEmpty()) {
                    TextButton(onClick = { onClear(); expanded = false }) {
                        Text("✕")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        DropdownMenu(
            expanded = expanded && !loading,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            if (results.isEmpty()) {
                DropdownMenuItem(
                    text = { Text("No results") },
                    onClick = {},
                    enabled = false
                )
            } else {
                results.forEach {
                    DropdownMenuItem(
                        text = { Text("${it.firstName} ${it.lastName}") },
                        onClick = {
                            onSelect(it)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
