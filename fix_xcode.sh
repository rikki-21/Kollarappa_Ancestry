#!/bin/bash

# Fix Xcode build configuration for iOS app

echo "🔧 Fixing Xcode configuration..."

cd "$(dirname "$0")/iosApp"

# Clean derived data
echo "Cleaning Xcode derived data..."
rm -rf ~/Library/Developer/Xcode/DerivedData/iosApp-*

# Clean build folder
echo "Cleaning build folder..."
xcodebuild clean -workspace iosApp.xcworkspace -scheme iosApp 2>/dev/null || true

echo "✅ Cleanup complete"
echo ""
echo "Now open Xcode and:"
echo "1. Product → Clean Build Folder (Shift+Cmd+K)"
echo "2. File → Workspace Settings → Build System → Legacy Build System"
echo "3. Try building again"
