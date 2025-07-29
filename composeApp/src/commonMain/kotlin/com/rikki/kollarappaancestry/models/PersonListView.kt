package com.rikki.kollarappaancestry.models


//@Composable
//fun PersonListView(viewModel: PersonListViewModel) {
//    val state = viewModel.state.collectAsState().value
//    val scope = rememberCoroutineScope()
//
//    when (state) {
//        PersonListState.Loading -> Text("Loading...")
//        is PersonListState.Success.Success -> {
//            state.persons.forEach { person ->
//                Text(person.firstName + " " + person.lastName)
//            }
//        }
//        is PersonListState.Error.Error -> Text("Error: ${state.message}")
//    }
//
//    scope.launch {
//        viewModel.processIntent(PersonListIntent.LoadPersons)
//    }
//}