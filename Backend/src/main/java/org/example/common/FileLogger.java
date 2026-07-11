package org.example.common;

import org.springframework.stereotype.Component;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;

@Component
public class FileLogger {

    public synchronized void log(String fileName, String action, String details) {
        try (FileWriter fw = new FileWriter(fileName, true);
             PrintWriter pw = new PrintWriter(fw)) {

            String logEntry = String.format("[%s] [%s] %s",
                    LocalDateTime.now(),
                    action,
                    details
            );

            pw.println(logEntry);

        } catch (IOException e) {
            System.err.println("Failed to write log: " + e.getMessage());
        }
    }
}