plugins {
    id("gradlebuild.collect-failed-tasks")
    id("gradlebuild.cache-miss-monitor")
}

description = "Provides plugins that are used by Gradle subprojects"

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

public class RunProcessExample {
    public static void main(String[] args) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(
            "myExecutable", "--flag", "value" // each argument is its own element
        );

        // Optional: set working directory
        pb.directory(new File("/path/to/working-dir"));

        // Combine stderr into stdout so you only read one stream
        pb.redirectErrorStream(true);

        // Optional: set or override environment variables
        pb.environment().put("MY_ENV_VAR", "someValue");

        Process process = pb.start();

        // Read output
        try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println("[child] " + line);
            }
        }

            // Wait with timeout
            boolean finished = process.waitFor(30, TimeUnit.SECONDS);
            if (!finished) {
                process.destroy(); // try graceful
                if (!process.waitFor(5, TimeUnit.SECONDS)) {
                    process.destroyForcibly(); // ensure termination
                }
                throw new RuntimeException("Process timed out");
            }

            int exit = process.exitValue();
            if (exit != 0) {
                throw new RuntimeException("Process failed with exit code: " + exit);
            }
        }
}import java.io.File;
import java.lang.ProcessBuilder.Redirect;

public class RedirectExample {
    public static void main(String[] args) throws Exception {
        ProcessBuilder pb = new ProcessBuilder("myExecutable");

        // Inherit parent process console
        pb.redirectOutput(Redirect.INHERIT);
        pb.redirectError(Redirect.INHERIT);

        // Or write to files:
        // pb.redirectOutput(new File("process.out"));
        // pb.redirectError(new File("process.err"));

        Process p = pb.start();
        int exit = p.waitFor();
        if (exit != 0) throw new RuntimeException("Exit code: " + exit);
    }
}tasks.register("check") {
    dependsOn(subprojects.map { "${it.name}:check" })
}

tasks.register("test") {
    dependsOn(subprojects.map { "${it.name}:test" })
}

val clean by tasks.registering {
    val buildLogicPropertiesFile = layout.projectDirectory.file("gradle.properties")
    val rootPropertiesFile = layout.projectDirectory.file("../gradle.properties")
    doLast {
        val buildLogicProperties = readProperties(buildLogicPropertiesFile.asFile)
        val rootProperties = readProperties(rootPropertiesFile.asFile)
        val jvmArgs = listOf(buildLogicProperties, rootProperties).map { it.getProperty("org.gradle.jvmargs") }.toSet()
        if (jvmArgs.size > 1) {
            throw GradleException("gradle.properties and build-logic/gradle.properties have different org.gradle.jvmargs " +
                "which may cause two daemons to be spawned on CI and in IDEA. " +
                "Use the same org.gradle.jvmargs for both builds.")
        }
    }
}

fun readProperties(propertiesFile: File) = java.util.Properties().apply {
    propertiesFile.inputStream().use { fis -> load(fis) }
}
