package com.AutomationExercises.utils.report;

import com.AutomationExercises.utils.FileIOUtils;
import com.AutomationExercises.utils.exceptions.FrameworkException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Utility class providing a Java wrapper to programmatically compile and serve the Allure report.
 */
public final class AllureReportGenerator {

    private static final Logger log = LoggerFactory.getLogger(AllureReportGenerator.class);

    // Prevent instantiation
    private AllureReportGenerator() {}

    /**
     * Programmatically compiles and serves the Allure report.
     * Executes mvn allure:report followed by mvn allure:serve.
     *
     * @throws FrameworkException if execution fails or is interrupted
     */
    public static void generateAndServeReport() {
        log.info("Initializing Allure Report compilation...");
        runMvnGoal(false, "allure:report");

        log.info("Launching Allure serving server...");
        runMvnGoal(true, "allure:serve");
    }

    private static void runMvnGoal(boolean runAsDaemon, String goal) {
        String[] command;
        if (FileIOUtils.isWindows()) {
            command = new String[]{"cmd.exe", "/c", "mvn " + goal};
        } else {
            command = new String[]{"sh", "-c", "mvn " + goal};
        }

        log.info("Starting ProcessBuilder for goal: '{}' with command: {}", goal, String.join(" ", command));

        try {
            ProcessBuilder builder = new ProcessBuilder(command);
            builder.redirectErrorStream(true);
            Process process = builder.start();

            if (runAsDaemon) {
                // Read input stream in background thread to prevent process hanging
                Thread streamReaderThread = new Thread(() -> {
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            log.info("[Allure Serve Output] {}", line);
                        }
                    } catch (IOException e) {
                        log.error("Exception reading allure:serve stream", e);
                    }
                });
                streamReaderThread.setDaemon(true);
                streamReaderThread.setName("allure-serve-stream-reader");
                streamReaderThread.start();
                log.info("Asynchronous background daemon started for 'mvn {}'", goal);
                
                // Allow process to spin up and server details to load
                Thread.sleep(3000);
            } else {
                // Synchronous wait for compilation
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        log.info("[Allure Report Output] {}", line);
                    }
                }
                int exitCode = process.waitFor();
                log.info("Process 'mvn {}' finished with exit code: {}", goal, exitCode);
                if (exitCode != 0) {
                    throw new FrameworkException("Process execution of 'mvn " + goal + "' failed with exit code: " + exitCode);
                }
            }

        } catch (IOException e) {
            String errorMsg = "IOException occurred during execution of 'mvn " + goal + "'";
            log.error(errorMsg, e);
            throw new FrameworkException(errorMsg, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            String errorMsg = "Execution of 'mvn " + goal + "' was interrupted";
            log.error(errorMsg, e);
            throw new FrameworkException(errorMsg, e);
        }
    }
}
