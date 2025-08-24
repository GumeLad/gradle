# Replace with your actual JDK path
$env:JAVA_HOME = "C:\Program Files\JetBrains\WebStorm 2025.2\plugins\station-plugin\toolbox\Android Studio\plugins\java"
[Environment]::SetEnvironmentVariable("JAVA_HOME", $env:JAVA_HOME, "User")
# Append JDK bin to PATH
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
[Environment]::SetEnvironmentVariable("Path", $env:Path, "User")

# From your project root
.\gradlew build --info --stacktrace
