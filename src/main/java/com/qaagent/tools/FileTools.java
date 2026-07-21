package com.qaagent.tools;

import dev.langchain4j.agent.tool.Tool;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Lets the agent persist generated test files to disk, and keep a simple
 * running record of which scenarios it has already covered so repeated runs
 * don't regenerate duplicate tests. The coverage file is a flat JSON array
 * of short scenario descriptions - intentionally simple; swap for a real
 * DB/vector store later if the project grows.
 */
public class FileTools {

    private final String testSourceDir;
    private final String coverageFilePath;

    public FileTools(String testSourceDir, String coverageFilePath) {
        this.testSourceDir = testSourceDir;
        this.coverageFilePath = coverageFilePath;
    }

    @Tool("Write a generated Java TestNG test class to disk. className must match the public " +
          "class name exactly (no .java extension). code must be the complete, compilable file " +
          "content including package declaration and imports.")
    public String writeTestFile(String className, String code) {
        try {
            Path dir = Paths.get(testSourceDir);
            Files.createDirectories(dir);
            Path file = dir.resolve(className + ".java");
            Files.writeString(file, code);
            return "Wrote " + file.toAbsolutePath();
        } catch (IOException e) {
            return "ERROR writing file: " + e.getMessage();
        }
    }

    @Tool("Get the list of test scenarios already covered in previous runs, so you don't " +
          "regenerate duplicates. Returns a JSON array of short descriptions.")
    public String getCoveredScenarios() {
        try {
            Path p = Paths.get(coverageFilePath);
            if (!Files.exists(p)) return "[]";
            String content = Files.readString(p).trim();
            return content.isEmpty() ? "[]" : content;
        } catch (IOException e) {
            return "[]";
        }
    }

    @Tool("Record a short description of a newly covered test scenario, once its test passes, " +
          "so future runs skip it.")
    public String recordCoveredScenario(String scenarioDescription) {
        try {
            Path p = Paths.get(coverageFilePath);
            Files.createDirectories(p.getParent());
            String existing = Files.exists(p) ? Files.readString(p).trim() : "";
            String entry = "\"" + escape(scenarioDescription) + "\"";

            String updated;
            if (existing.isEmpty() || existing.equals("[]")) {
                updated = "[" + entry + "]";
            } else {
                updated = existing.substring(0, existing.length() - 1) + ", " + entry + "]";
            }
            Files.writeString(p, updated);
            return "Recorded scenario: " + scenarioDescription;
        } catch (IOException e) {
            return "ERROR recording scenario: " + e.getMessage();
        }
    }

    private String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
