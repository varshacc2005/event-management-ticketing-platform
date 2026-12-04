package com.training.day17;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Day 17 (Task 1): Maven Project Structure, POM, Dependencies, Lifecycle & Profiles.
 *
 * Demonstrates reading configuration from src/main/resources/application.properties
 * and summarizing the Maven build lifecycle phases and profile resolution.
 */
public class MavenProjectDemoApp {
    public static void main(String[] args) {
        System.out.println("=== Day 17: Maven Project Structure & Lifecycle Demo ===");

        Properties props = loadAppProperties();
        String appName = props.getProperty("app.name", "maven-fundamentals-demo");
        String defaultProfile = props.getProperty("app.default.profile", "dev");

        System.out.println("Application Name : " + appName);
        System.out.println("Default Profile  : " + defaultProfile);

        System.out.println("\nMaven Default Lifecycle Phases (in order):");
        String[] phases = {
                "validate  -> verify project & pom.xml are correct",
                "compile   -> compile src/main/java into target/classes",
                "test      -> run unit tests in src/test/java",
                "package   -> bundle compiled code into target/*.jar",
                "verify    -> run integration checks on package",
                "install   -> install artifact into local ~/.m2 repository",
                "deploy    -> publish artifact to remote repository"
        };
        for (String phase : phases) {
            System.out.println("  - " + phase);
        }
    }

    private static Properties loadAppProperties() {
        Properties props = new Properties();
        try (InputStream in = MavenProjectDemoApp.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            System.err.println("Failed to load application.properties: " + e.getMessage());
        }
        return props;
    }
}
