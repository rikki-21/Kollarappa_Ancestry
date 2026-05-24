# 📚 Quick Reference Guide - Kollarappa Ancestry

## 🚀 Quick Start Commands

### Build & Run
```bash
# Set Java 17
export JAVA_HOME=$(/usr/libexec/java_home -v 17)

# Clean build
./gradlew clean

# Build Android Debug
./gradlew :composeApp:assembleDebug

# Install on connected device
./gradlew :composeApp:installDebug

# Run Android app
./gradlew :composeApp:installDebug
adb shell am start -n com.rikki.kollarappaancestry/.MainActivity
```

---

## 📁 Key Files & Locations

### Configuration
- `build.gradle.kts` - Root build config
- `composeApp/build.gradle.kts` - App build config
- `gradle/libs.versions.toml` - Dependency versions
- `google-services.json` - Firebase config (root)

### Code Organization
```
composeApp/src/commonMain/kotlin/com/rikki/kollarappaancestry/
├── models/
│   ├── Person.kt                    # Person data model
│   ├── Relationship.kt              # Relationship model + types
│   ├── PersonListState.kt           # UI state
│   ├── PersonListIntent.kt          # User actions
│   └── PersonListViewModel.kt       # Business logic
├── ui/
│   ├── AddScreen.kt                 # Add person/relationship
│   └── FamilyTreeScreen.kt          # Display tree
├── firebase/
│   ├── FirestoreService.kt          # Firebase operations
│   └── FirestoreServiceProvider.kt  # DI provider
└── App.kt                           # Navigation root
```

---

## 🏗️ Architecture Flow

```
User Action → Intent → ViewModel → Service → Firestore
                ↓
              State → UI Update
```

**Example:**
1. User clicks "Save Person" button
2. `AddScreen` sends `PersonListIntent.AddPerson`
3. `PersonListViewModel.handleIntent()` processes it
4. Calls `FirestoreService.addPerson()`
5. Updates `PersonListState` with result
6. UI recomposes with new state

---

## 📝 Common Tasks

### Add a New Intent
1. Add to `PersonListIntent.kt`:
```kotlin
data class MyNewIntent(val data: String) : PersonListIntent()
```

2. Handle in `PersonListViewModel.kt`:
```kotlin
when (intent) {
    is PersonListIntent.MyNewIntent -> handleMyNewIntent(intent.data)
    // ... existing cases
}
```

### Add to State
1. Update `PersonListState.kt`:
```kotlin
data class PersonListState(
    val myNewField: String = "",
    // ... existing fields
)
```

2. Update in ViewModel:
```kotlin
_state.value = _state.value.copy(myNewField = newValue)
```

### Add Firebase Operation
1. Add to `FirestoreService.kt`:
```kotlin
suspend fun myNewOperation(param: String) {
    firestore.collection("myCollection")
        .document(param)
        .set(data)
}
```

2. Call from ViewModel:
```kotlin
viewModelScope.launch {
    try {
        firestoreService.myNewOperation(data)
    } catch (e: Exception) {
        _state.value = _state.value.copy(error = e.message)
    }
}
```

---

## 🎨 UI Patterns

### Screen Template
```kotlin
@Composable
fun MyScreen(vm: PersonListViewModel, modifier: Modifier = Modifier) {
    val state by vm.state.collectAsState()
    
    Column(modifier.padding(16.dp)) {
        // Your UI here
        Text(state.someField)
        Button(onClick = { 
            vm.handleIntent(PersonListIntent.SomeAction) 
        }) {
            Text("Action")
        }
    }
}
```

### Loading State
```kotlin
if (state.isLoading) {
    LinearProgressIndicator(Modifier.fillMaxWidth())
}
```

### Error Display
```kotlin
state.error?.let { error ->
    Text(error, color = MaterialTheme.colorScheme.error)
}
```

---

## 🔍 Debugging Tips

### Check Logs
```bash
# Android logs
adb logcat | grep "KollarappaAncestry"

# Firestore logs
adb logcat | grep "Firestore"
```

### Common Issues

**Issue: Build fails with "JAVA_HOME" error**
```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
```

**Issue: Firebase not connecting**
1. Check `google-services.json` exists in root
2. Verify Firebase Console has Firestore enabled
3. Check network connectivity
4. Look for Firebase errors in logcat

**Issue: Search returns no results**
1. Verify Firestore has data
2. Check lowercase fields exist (`firstName_lowercase`, `lastName_lowercase`)
3. Add Firestore indexes if needed

**Issue: Relationships not showing**
1. Verify relationship query fix is applied (see FIXES_APPLIED.md)
2. Check person IDs match in relationships collection
3. Verify both persons exist in persons collection

---

## 📊 Firestore Structure

### Collections

**persons/**
```json
{
  "id": "uuid-string",
  "firstName": "John",
  "lastName": "Doe",
  "firstName_lowercase": "john",
  "lastName_lowercase": "doe",
  "birthDate": "01-01-1980",
  "gender": "Male"
}
```

**relationships/**
```json
{
  "id": "uuid-string",
  "person1Id": "person-uuid-1",
  "person2Id": "person-uuid-2",
  "relationshipType": "FATHER",
  "startDate": "01-01-2000",
  "notes": "Optional notes"
}
```

### Required Indexes
- Collection: `persons`
- Fields: `firstName_lowercase` (ascending), `lastName_lowercase` (ascending)

---

## 🧪 Testing Checklist

### Unit Tests (TODO)
- [ ] PersonListViewModel logic
- [ ] FirestoreService operations
- [ ] State management

### Integration Tests (TODO)
- [ ] Firebase connectivity
- [ ] Data persistence
- [ ] Search functionality

### Manual Tests
- [ ] Add person with all fields
- [ ] Search by first name
- [ ] Search by last name
- [ ] Create relationship
- [ ] View family tree
- [ ] Navigate between screens

---

## 🔧 Maintenance

### Update Dependencies
1. Edit `gradle/libs.versions.toml`
2. Update version numbers
3. Run `./gradlew clean build`
4. Test thoroughly

### Update Firebase SDK
```toml
[versions]
firebaseFirestore = "2.4.0"  # Update this
```

### Add New Dependency
```toml
[libraries]
myNewLib = { module = "com.example:library", version = "1.0.0" }

[plugins]
# Or add plugin
```

Then use in `build.gradle.kts`:
```kotlin
dependencies {
    implementation(libs.myNewLib)
}
```

---

## 📱 Platform-Specific

### Android
- Entry point: `MainActivity.kt`
- Manifest: `androidMain/AndroidManifest.xml`
- Firebase config: `google-services.json` (root)

### iOS
- Entry point: `MainViewController.kt`
- Swift UI: `iosApp/ContentView.swift`
- Firebase config: `GoogleService-Info.plist` (needs to be added)

---

## 🎯 Performance Tips

1. **Use Flow for reactive queries** ✅ (already implemented)
2. **Debounce search queries** ✅ (already implemented - 300ms)
3. **Add pagination** ⚠️ (TODO for large datasets)
4. **Cache person list** ⚠️ (TODO for offline support)
5. **Lazy loading** ⚠️ (LazyColumn used, but could optimize)

---

## 📚 Learn More

### Technologies Used
- [Kotlin](https://kotlinlang.org/)
- [Compose Multiplatform](https://www.jetbrains.com/lp/compose-multiplatform/)
- [Firebase KMP SDK](https://github.com/GitLiveApp/firebase-kotlin-sdk)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)

### Patterns
- [MVI Architecture](https://www.raywenderlich.com/817602-mvi-architecture-for-android-tutorial-getting-started)
- [State Management](https://developer.android.com/jetpack/compose/state)

---

## 🆘 Getting Help

1. Check `PROJECT_ANALYSIS.md` for detailed architecture
2. Check `FIXES_APPLIED.md` for recent changes
3. Check `BUILD_VERIFICATION.md` for build issues
4. Search issues in Firebase KMP SDK repo
5. Check Compose Multiplatform documentation

---

## ✅ Project Status Summary

| Aspect | Status | Notes |
|--------|--------|-------|
| Build | ✅ Working | Compiles successfully |
| Android | ✅ Working | APK generated |
| iOS | ⚠️ Not Tested | Needs macOS/Xcode |
| Firebase | ✅ Configured | Needs testing |
| Features | ✅ Core Done | See enhancement ideas |
| Tests | ❌ Missing | Should add |
| Documentation | ✅ Complete | This file + others |

---

**Last Updated:** January 31, 2026  
**Version:** 1.0 (After fixes)  
**Status:** ✅ Ready for development
