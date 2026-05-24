#!/bin/bash

# iOS Setup Verification Script
# Checks if all necessary files and configurations are in place

echo "🔍 Verifying iOS Setup for Kollarappa Ancestry..."
echo ""

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

errors=0
warnings=0

# Check GoogleService-Info.plist
if [ -f "iosApp/iosApp/GoogleService-Info.plist" ]; then
    echo -e "${GREEN}✅${NC} GoogleService-Info.plist exists"

    # Verify bundle ID in plist
    bundle_id=$(grep -A1 "BUNDLE_ID" iosApp/iosApp/GoogleService-Info.plist | tail -1 | sed 's/.*<string>\(.*\)<\/string>.*/\1/')
    if [ "$bundle_id" == "com.rikki.kollarappaancestry" ]; then
        echo -e "${GREEN}✅${NC} Bundle ID correct: $bundle_id"
    else
        echo -e "${YELLOW}⚠️${NC}  Bundle ID in plist: $bundle_id"
        warnings=$((warnings+1))
    fi
else
    echo -e "${RED}❌${NC} GoogleService-Info.plist missing in iosApp/iosApp/"
    errors=$((errors+1))
fi

# Check Config.xcconfig
if [ -f "iosApp/Configuration/Config.xcconfig" ]; then
    echo -e "${GREEN}✅${NC} Config.xcconfig exists"

    # Verify bundle ID in config
    bundle_id=$(grep "PRODUCT_BUNDLE_IDENTIFIER" iosApp/Configuration/Config.xcconfig | cut -d'=' -f2 | tr -d ' ')
    if [ "$bundle_id" == "com.rikki.kollarappaancestry" ]; then
        echo -e "${GREEN}✅${NC} Bundle ID in Config.xcconfig: $bundle_id"
    else
        echo -e "${YELLOW}⚠️${NC}  Bundle ID in config: $bundle_id"
        warnings=$((warnings+1))
    fi
else
    echo -e "${RED}❌${NC} Config.xcconfig missing"
    errors=$((errors+1))
fi

# Check Podfile
if [ -f "iosApp/Podfile" ]; then
    echo -e "${GREEN}✅${NC} Podfile exists"

    # Check if Firebase pods are included
    if grep -q "Firebase" iosApp/Podfile; then
        echo -e "${GREEN}✅${NC} Firebase pods configured in Podfile"
    else
        echo -e "${RED}❌${NC} Firebase pods missing from Podfile"
        errors=$((errors+1))
    fi
else
    echo -e "${RED}❌${NC} Podfile missing"
    errors=$((errors+1))
fi

# Check iOSApp.swift
if [ -f "iosApp/iosApp/iOSApp.swift" ]; then
    echo -e "${GREEN}✅${NC} iOSApp.swift exists"

    # Check if Firebase is imported and configured
    if grep -q "FirebaseCore" iosApp/iosApp/iOSApp.swift; then
        echo -e "${GREEN}✅${NC} Firebase import in iOSApp.swift"
    else
        echo -e "${RED}❌${NC} FirebaseCore import missing from iOSApp.swift"
        errors=$((errors+1))
    fi

    if grep -q "FirebaseApp.configure" iosApp/iosApp/iOSApp.swift; then
        echo -e "${GREEN}✅${NC} Firebase.configure() called"
    else
        echo -e "${RED}❌${NC} FirebaseApp.configure() missing"
        errors=$((errors+1))
    fi
else
    echo -e "${RED}❌${NC} iOSApp.swift missing"
    errors=$((errors+1))
fi

# Check MainViewController.kt
if [ -f "composeApp/src/iosMain/kotlin/com/rikki/kollarappaancestry/MainViewController.kt" ]; then
    echo -e "${GREEN}✅${NC} MainViewController.kt exists"

    # Check Firebase initialization
    if grep -q "Firebase.initialize" composeApp/src/iosMain/kotlin/com/rikki/kollarappaancestry/MainViewController.kt; then
        echo -e "${GREEN}✅${NC} Firebase initialization in MainViewController"
    else
        echo -e "${RED}❌${NC} Firebase.initialize() missing from MainViewController"
        errors=$((errors+1))
    fi
else
    echo -e "${RED}❌${NC} MainViewController.kt missing"
    errors=$((errors+1))
fi

# Check if Xcode project exists
if [ -d "iosApp/iosApp.xcodeproj" ]; then
    echo -e "${GREEN}✅${NC} Xcode project exists"
else
    echo -e "${RED}❌${NC} Xcode project missing"
    errors=$((errors+1))
fi

# Check if workspace exists
if [ -d "iosApp/iosApp.xcworkspace" ]; then
    echo -e "${GREEN}✅${NC} Xcode workspace exists"
else
    echo -e "${YELLOW}⚠️${NC}  Xcode workspace doesn't exist yet (will be created by 'pod install')"
    warnings=$((warnings+1))
fi

# Check Java
if command -v /usr/libexec/java_home &> /dev/null; then
    java_home=$(/usr/libexec/java_home -v 17 2>&1)
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✅${NC} Java 17 available"
    else
        echo -e "${YELLOW}⚠️${NC}  Java 17 not found"
        warnings=$((warnings+1))
    fi
else
    echo -e "${YELLOW}⚠️${NC}  Java check failed"
    warnings=$((warnings+1))
fi

# Check CocoaPods
if command -v pod &> /dev/null; then
    pod_version=$(pod --version)
    echo -e "${GREEN}✅${NC} CocoaPods installed (version $pod_version)"
else
    echo -e "${RED}❌${NC} CocoaPods not installed"
    echo -e "    ${YELLOW}Install with:${NC} sudo gem install cocoapods"
    errors=$((errors+1))
fi

# Check Xcode
if command -v xcodebuild &> /dev/null; then
    xcode_version=$(xcodebuild -version 2>&1 | head -1)
    echo -e "${GREEN}✅${NC} Xcode available ($xcode_version)"
else
    echo -e "${YELLOW}⚠️${NC}  Xcode command-line tools not configured"
    echo -e "    ${YELLOW}Run:${NC} sudo xcode-select --install"
    warnings=$((warnings+1))
fi

echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

if [ $errors -eq 0 ] && [ $warnings -eq 0 ]; then
    echo -e "${GREEN}🎉 All checks passed!${NC}"
    echo ""
    echo "Next steps:"
    echo "1. Run: cd iosApp && pod install"
    echo "2. Run: open iosApp.xcworkspace"
    echo "3. Configure signing in Xcode"
    echo "4. Build and run!"
elif [ $errors -eq 0 ]; then
    echo -e "${YELLOW}⚠️  $warnings warning(s) found${NC}"
    echo ""
    echo "Setup is mostly complete. Check warnings above."
else
    echo -e "${RED}❌ $errors error(s) found${NC}"
    if [ $warnings -gt 0 ]; then
        echo -e "${YELLOW}⚠️  $warnings warning(s) found${NC}"
    fi
    echo ""
    echo "Please fix the errors above before proceeding."
fi

echo ""
exit $errors
