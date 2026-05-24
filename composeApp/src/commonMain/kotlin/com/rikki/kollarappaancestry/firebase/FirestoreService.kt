package com.rikki.kollarappaancestry.firebase

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.DocumentSnapshot
import dev.gitlive.firebase.firestore.FirebaseFirestore
import dev.gitlive.firebase.firestore.firestore
import dev.gitlive.firebase.firestore.where
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
//import kotlinx.coroutines.tasks.await
import com.rikki.kollarappaancestry.models.Person
import com.rikki.kollarappaancestry.models.Relationship
import com.rikki.kollarappaancestry.models.RelationshipType
import kotlin.text.set


open class FirestoreService {
    private val firestore by lazy { Firebase.firestore }
    private val personCollection by lazy { firestore.collection("persons") }
    private val relationshipCollection by lazy { firestore.collection("relationships") }


    open suspend fun addPerson(person: Person) {
        try {
            // Create a map to include the original data plus lowercase fields for searching
            val personData = mapOf(
                "id" to person.id,
                "firstName" to person.firstName,
                "lastName" to person.lastName,
                "birthDate" to person.birthDate,
                "gender" to person.gender,
                // Add lowercase fields for case-insensitive search
                "firstName_lowercase" to person.firstName.lowercase(),
                "lastName_lowercase" to person.lastName.lowercase()
            )
            println("FirestoreService: Adding person with ID: ${person.id}")
            personCollection.document(person.id).set(personData)
            println("FirestoreService: Person added successfully: ${person.firstName} ${person.lastName}")
        } catch (e: Exception) {
            println("FirestoreService ERROR: Failed to add person - ${e.message}")
            e.printStackTrace()
            throw e
        }
    }

    fun getPersonFlow(personId: String): Flow<Person?> = flow {
        try {
            val documentSnapshot = personCollection.document(personId).get()
            if (documentSnapshot.exists) {
                emit(mapDocumentToPerson(documentSnapshot))
            } else {
                emit(null)
            }
        } catch (e: Exception) {
            emit(null)
        }
    }

    fun getAllPersonsFlow(): Flow<List<Person>> = flow {
        try {
            val snapshot = personCollection.get()
            val persons = snapshot.documents.mapNotNull { document ->
                mapDocumentToPerson(document)
            }
            emit(persons)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    private fun mapDocumentToPerson(document: DocumentSnapshot): Person? {
        return try {
            Person(
                id = document.get<String>("id") as String,
                firstName = document.get<String>("firstName") as String,
                lastName = document.get<String>("lastName") as String,
                birthDate = document.get<String>("birthDate") as String,
                gender = document.get<String>("gender") as String,
            )
        } catch (e: Exception) {
            // Handle mapping errors (e.g., log the error)
            println("Error mapping document to Person: ${e.message}, document: ${document.id}")
            null
        }
    }

    suspend fun addRelationship(relationship: Relationship) {
        relationshipCollection.document(relationship.id).set(relationship)
    }

    fun getAllRelationships(): Flow<List<Relationship>> = flow {
        try {
            val snapshot = relationshipCollection.get()
            val relationships = snapshot.documents.mapNotNull { document ->
                mapDocumentToRelationship(document)
            }
            emit(relationships)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    private fun mapDocumentToRelationship(document: DocumentSnapshot): Relationship? {
        return try {
            Relationship(
                id = document.get<String>("id") as String,
                person1Id = document.get<String>("person1Id") as String,
                person2Id = document.get<String>("person2Id") as String,
                relationshipType = document.get<RelationshipType>("relationshipType"),
                startDate = document.get<String>("startDate") as String,
                notes = document.get<String>("notes") as String
            )
        } catch (e: Exception) {
            // Handle mapping errors (e.g., log the error)
            println("Error mapping document to Relationship: ${e.message}, document: ${document.id}")
            null
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    suspend fun getRelationshipsForPerson(personId: String): List<Relationship>? {
        return try {
            // Firestore doesn't support OR queries directly, so we need two queries
            val snapshot1 = firestore.collection("relationships")
                .where("person1Id", "==", personId)
                .get()

            val snapshot2 = firestore.collection("relationships")
                .where("person2Id", "==", personId)
                .get()

            // Combine results and remove duplicates
            val relationships = (snapshot1.documents + snapshot2.documents)
                .mapNotNull { document: DocumentSnapshot ->
                    mapDocumentToRelationship(document)
                }
                .distinctBy { it.id }

            relationships
        } catch (e: Exception) {
            // Log the error or handle it as needed
            println("Error fetching relationships for person: ${e.message}")
            null
        }
    }


    suspend fun searchPersonsByName(nameQuery: String, limit: Int = 10): List<Person> {
        if (nameQuery.isBlank()) {
            return emptyList()
        }
        // Convert the search query to lowercase for case-insensitive matching
        val searchQuery = nameQuery.lowercase()
        return try {
            // Query against the new lowercase fields.
            // Ensure you have appropriate indexes in Firestore for these queries.
            val firstNameSnapshot = personCollection
                .orderBy("firstName_lowercase") // Query the lowercase field
                .startAt(searchQuery)
                .endAt(searchQuery + '\uf8ff') // '\uf8ff' is a high Unicode character
                .limit(limit.toLong())
                .get()

            val lastNameSnapshot = personCollection
                .orderBy("lastName_lowercase") // Query the lowercase field
                .startAt(searchQuery)
                .endAt(searchQuery + '\uf8ff')
                .limit(limit.toLong())
                .get()

            val persons = (firstNameSnapshot.documents.mapNotNull { mapDocumentToPerson(it) } +
                    lastNameSnapshot.documents.mapNotNull { mapDocumentToPerson(it) })
                .distinctBy { it.id } // Remove duplicates if any
                .take(limit)

            persons
        } catch (e: Exception) {
            println("Error searching persons: ${e.message}")
            emptyList()
        }
    }
}