package com.qaagent.tools;

import dev.langchain4j.agent.tool.Tool;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;

/**
 * Gives the agent a feedback loop: after writing a test file, it can compile
 * and run just that class via Maven and read back real pass/fail output,
 * including the stack trace on failure. This is what turns "generate once"
 * into "generate, verify, self-correct".
 */
public class BuildTools {

    private final String projectRoot;

    public BuildTools(String projectRoot) {
        this.projectRoot = projectRoot;
    }

    @Tool("Compile and run a single generated TestNG test class via Maven. testClassName must " +
          "match the .java file name without extension. Returns PASS or FAIL plus the relevant " +
          "console output (including stack trace on failure) so you can diagnose and fix issues.")
    public String compileAndRun(String testClassName) {
        try {
            ProcessBuilder pb = new ProcessBuilder(
                    isWindows() ? "mvn.cmd" : "mvn",
                    "test", "-Dtest=" + testClassName, "-q"
            );
            pb.directory(new File(projectRoot));
            pb.redirectErrorStream(true);
            Process process = pb.start();

            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                    if (output.length() > 6000) {
                        output.append("...[output truncated]\n");
                        break;
                    }
                }
            }

            boolean finished = process.waitFor(120, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                return "TIMEOUT running " + testClassName + " (killed after 120s)";
            }

            int exitCode = process.exitValue();
            return (exitCode == 0 ? "PASS\n" : "FAIL (exit code " + exitCode + ")\n") + output;

        } catch (IOException | InterruptedException e) {
            return "ERROR running build: " + e.getMessage();
        }
    }

    private boolean isWindows() {
        return System.getProperty("os.name").toLowerCase().contains("win");
    }
}
