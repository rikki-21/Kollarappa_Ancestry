# iOS Setup - Manual Steps

## ✅ What's Already Done

1. ✅ GoogleService-Info.plist created in `iosApp/iosApp/`
2. ✅ Bundle identifier configured: `com.rikki.kollarappaancestry`
3. ✅ Firebase pods added to Podfile
4. ✅ Firebase initialization added to iOSApp.swift
5. ✅ Kotlin framework configuration ready

---

## 🛠️ Required Steps (YOU NEED TO DO)

### Step 1: Open Terminal and Install CocoaPods (if not installed)

```bash
# Check if CocoaPods is installed
pod --version

# If not installed, install it:
sudo gem install cocoapods
```

### Step 2: Install Firebase Pods

```bash
cd /Users/prajwal.niranjana/AndroidStudioProjects/KollarappaAncestry/iosApp
pod install
```

This will download Firebase SDK and create `iosApp.xcworkspace`.

### Step 3: Open Xcode Workspace

```bash
open iosApp.xcworkspace
```

**IMPORTANT:** Open `.xcworkspace`, NOT `.xcodeproj`!

### Step 4: Configure Xcode Project

1. **Select the iosApp target** in Xcode
2. **Go to "Signing & Capabilities" tab**
3. **Select your Team** (Apple Developer account)
   - If you don't have one, Xcode will create a free personal team
4. **Verify Bundle Identifier:** `com.rikki.kollarappaancestry`

### Step 5: Add Kotlin Framework to Xcode

1. In Xcode, select the **iosApp target**
2. Go to **"General" tab**
3. Scroll to **"Frameworks, Libraries, and Embedded Content"**
4. Click **"+"** button
5. Click **"Add Other" → "Add Files..."**
6. Navigate to: `composeApp/build/bin/iosSimulatorArm64/debugFramework/ComposeApp.framework`
7. Select it and click **"Add"**
8. Make sure it's set to **"Embed & Sign"**

### Step 6: Build Kotlin Framework First

Before running in Xcode, build the Kotlin framework:

```bash
cd /Users/prajwal.niranjana/AndroidStudioProjects/KollarappaAncestry
export JAVA_HOME=$(/usr/libexec/java_home -v 17)

# For iOS Simulator (M1/M2 Mac):
./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64

# For Physical Device:
./gradlew :composeApp:linkDebugFrameworkIosArm64
```

### Step 7: Add Build Phase Script (IMPORTANT!)

This ensures the Kotlin framework is rebuilt when you build in Xcode.

1. In Xcode, select **iosApp target**
2. Go to **"Build Phases" tab**
3. Click **"+"** → **"New Run Script Phase"**
4. Name it: **"Build Kotlin Framework"**
5. **Drag it above "Compile Sources"**
6. Paste this script:

```bash
cd "$SRCROOT/.."
export JAVA_HOME=$(/usr/libexec/java_home -v 17)

# Determine which framework to build based on configuration
if [ "$PLATFORM_NAME" == "iphonesimulator" ]; then
    if [ "$ARCHS" == "arm64" ]; then
        ./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64
    else
        ./gradlew :composeApp:linkDebugFrameworkIosX64
    fi
else
    ./gradlew :composeApp:linkDebugFrameworkIosArm64
fi
```

7. Check **"Run script only when installing"** to speed up builds

### Step 8: Configure Firebase in Xcode

1. **Verify GoogleService-Info.plist is in project:**
   - Should be in `iosApp/iosApp/GoogleService-Info.plist`
   - Should appear in Xcode file navigator
   - If not visible, drag it into Xcode from Finder

2. **Make sure it's included in target:**
   - Select GoogleService-Info.plist in Xcode
   - Check "Target Membership" in right panel
   - Ensure "iosApp" is checked

### Step 9: Update Firebase Console (IMPORTANT!)

Since iOS uses a different certificate, you need to add iOS app to Firebase:

1. Go to: https://console.firebase.google.com/project/kollarappa-family-tree
2. Click **"Add app"** → Select **iOS**
3. Enter Bundle ID: `com.rikki.kollarappaancestry`
4. Download the **NEW** `GoogleService-Info.plist` for iOS
5. **Replace** the one in `iosApp/iosApp/GoogleService-Info.plist`
6. Continue through the setup wizard

### Step 10: Build and Run

1. Select **iPhone simulator** (any model)
2. Click **▶ Run** button or press `Cmd+R`
3. Wait for build to complete
4. App should launch on simulator

---

## 🔍 Troubleshooting

### Error: "No such module 'FirebaseCore'"

**Solution:** Pods not installed. Run:
```bash
cd iosApp
pod install
```

### Error: "Framework not found ComposeApp"

**Solution:** Build the framework first:
```bash
./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64
```

### Error: "Signing requires a development team"

**Solution:** 
1. Open Xcode → Preferences → Accounts
2. Add your Apple ID
3. Select the team in Signing & Capabilities

### Error: "Google configuration not found"

**Solution:**
1. Verify GoogleService-Info.plist is in `iosApp/iosApp/`
2. Check it's included in Xcode target
3. Download correct iOS plist from Firebase Console

### App crashes on launch

**Solution:** Check Xcode console for errors. Common issues:
- Firebase not initialized
- Framework not linked
- Wrong bundle identifier

---

## 🧪 Testing Checklist

After app launches:

- [ ] App doesn't crash
- [ ] Console shows: "iOS: Firebase initialized successfully"
- [ ] Can navigate between tabs
- [ ] Can add a person (test Firebase connection)
- [ ] Person appears in family tree
- [ ] Search works

---

## 📱 Running on Physical Device

1. Connect iPhone to Mac
2. Select your device in Xcode
3. Build for device: `./gradlew :composeApp:linkDebugFrameworkIosArm64`
4. Run in Xcode

---

## 🚀 Quick Setup (One Command)

If you have everything installed, run:

```bash
cd /Users/prajwal.niranjana/AndroidStudioProjects/KollarappaAncestry
./setup_ios.sh
```

Then open Xcode and complete steps 4, 5, 7, and 9 above.

---

## ⚡ Development Tips

1. **Rebuild Framework After Code Changes:**
   ```bash
   ./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64
   ```

2. **Clean Build in Xcode:**
   - Product → Clean Build Folder (Shift+Cmd+K)

3. **View Logs:**
   - Xcode console shows NSLog output
   - Look for "iOS: Firebase initialized successfully"

4. **Hot Reload:**
   - Not available for iOS
   - Must rebuild framework and restart app

---

## 🎯 Summary

**What's automated:**
- GoogleService-Info.plist created
- Podfile configured
- Firebase initialization code added
- Bundle identifier set

**What YOU must do:**
1. Install CocoaPods
2. Run `pod install`
3. Open Xcode workspace
4. Add Kotlin framework
5. Configure signing
6. Add build script
7. Register iOS app in Firebase Console
8. Build and run

**Estimated Time:** 20-30 minutes for first-time setup
