#!/usr/bin/env ruby

# Script to remove the Kotlin build phase and configure framework linking
require 'xcodeproj'

project_path = 'iosApp.xcodeproj'
project = Xcodeproj::Project.open(project_path)

# Find the iosApp target
target = project.targets.find { |t| t.name == 'iosApp' }

if target
  puts "Found target: #{target.name}"

  # Remove any "Compile Kotlin Framework" build phases
  target.shell_script_build_phases.each do |phase|
    if phase.name && (phase.name.include?("Kotlin") || phase.name.include?("Compile"))
      puts "Removing build phase: #{phase.name}"
      phase.remove_from_project
    end
  end

  # Add the framework search path
  target.build_configurations.each do |config|
    puts "Configuring #{config.name}..."

    # Set framework search paths
    framework_search_paths = config.build_settings['FRAMEWORK_SEARCH_PATHS'] || []
    framework_search_paths = [framework_search_paths] unless framework_search_paths.is_a?(Array)

    new_path = "$(PROJECT_DIR)/../composeApp/build/bin/iosSimulatorArm64/debugFramework"
    unless framework_search_paths.include?(new_path)
      framework_search_paths << new_path
      config.build_settings['FRAMEWORK_SEARCH_PATHS'] = framework_search_paths
      puts "  Added framework search path"
    end
  end

  # Find or create frameworks group
  frameworks_group = project.main_group.find_subpath('Frameworks', true)

  # Add ComposeApp.framework reference
  framework_path = '../composeApp/build/bin/iosSimulatorArm64/debugFramework/ComposeApp.framework'
  framework_ref = frameworks_group.new_file(framework_path)

  # Add framework to target
  target.frameworks_build_phase.add_file_reference(framework_ref)

  puts "Added ComposeApp.framework to project"

  project.save
  puts "✅ Project configured successfully!"
  puts ""
  puts "Next steps:"
  puts "1. Build the Kotlin framework manually:"
  puts "   cd .. && ./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64"
  puts "2. Open Xcode and build"
else
  puts "❌ Could not find iosApp target"
  exit 1
end
