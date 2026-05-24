#!/usr/bin/env ruby

# Script to fix PRODUCT_NAME in Xcode project
require 'xcodeproj'

project_path = 'iosApp.xcodeproj'
project = Xcodeproj::Project.open(project_path)

# Find the iosApp target
target = project.targets.find { |t| t.name == 'iosApp' }

if target
  puts "Found target: #{target.name}"

  target.build_configurations.each do |config|
    puts "Updating configuration: #{config.name}"

    # Set PRODUCT_NAME explicitly
    config.build_settings['PRODUCT_NAME'] = 'iosApp'
    config.build_settings['PRODUCT_BUNDLE_IDENTIFIER'] = 'com.rikki.kollarappaancestry'

    # Remove any xcconfig reference that might be interfering
    # config.base_configuration_reference = nil

    puts "  PRODUCT_NAME set to: #{config.build_settings['PRODUCT_NAME']}"
  end

  project.save
  puts "✅ Project saved successfully!"
else
  puts "❌ Could not find iosApp target"
  exit 1
end
