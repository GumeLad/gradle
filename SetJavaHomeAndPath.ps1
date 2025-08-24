# Replace with your actual JDK path
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
[Environment]::SetEnvironmentVariable("JAVA_HOME", $env:JAVA_HOME, "User")
# Append JDK bin to PATH
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
[Environment]::SetEnvironmentVariable("Path", $env:Path, "User")
