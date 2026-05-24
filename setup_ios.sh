#!/bin/bash

# iOS Setup Script for Kollarappa Ancestry
# This script sets up the iOS environment

set -e

echo "🚀 Starting iOS setup for Kollarappa Ancestry..."

# Check if running on macOS
if [[ "$OSTYPE" != "darwin"* ]]; then
    echo "❌ Error: This script must be run on macOS"
    exit 1
fi

# Check if Xcode is installed
if ! command -v xcodebuild &> /dev/null; then
    echo "❌ Error: Xcode is not installed or command-line tools are not configured"
    echo "Please install Xcode from the App Store and run:"
    echo "  sudo xcode-select --install"
    exit 1
fi

echo "✅ Xcode is installed"

# Check if CocoaPods is installed
if ! command -v pod &> /dev/null; then
    echo "⚠️  CocoaPods not found. Installing..."
    sudo gem install cocoapods
fi

echo "✅ CocoaPods is ready"

# Navigate to iOS directory
cd "$(dirname "$0")/iosApp"

# Install pods
echo "📦 Installing iOS dependencies..."
pod install

echo "✅ Pods installed successfully"

# Build the Kotlin framework
echo "🔨 Building Kotlin framework for iOS..."
cd ..
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64

echo "✅ Framework built successfully"

echo ""
echo "🎉 iOS setup complete!"
echo ""
echo "Next steps:"
echo "1. Open iosApp/iosApp.xcworkspace in Xcode"
echo "2. Select your development team in Signing & Capabilities"
echo "3. Build and run on simulator or device"
echo ""
