// File: composeApp/src/commonMain/kotlin/com/rikki/kollarappaancestry/di/FirestoreServiceProvider.kt
package com.rikki.kollarappaancestry.firebase

object FirestoreServiceProvider {
    fun provideFirestoreService(): FirestoreService = FirestoreService()
}