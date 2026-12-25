package hospital.ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Menu navigation from start to exit")
class ConsoleMenuTest {
    @TempDir
    Path folder;

    /** Runs the real menu with these input lines and returns everything it printed. */
    private static String session(String... lines) {
        ByteArrayInputStream in = new ByteArrayInputStream((String.join("\n", lines) + "\n").getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        new ConsoleMenu(in, new PrintStream(out)).run();
        return out.toString();
    }

    private static void assertShows(String output, String... expected) {
        for (String text : expected) {
            assertTrue(output.contains(text), "Missing \"" + text + "\" in:\n" + output);
        }
    }

    @Test
    @DisplayName("S1 Register, search and display a patient")
    void registerAndSearch() {
        assertShows(session("1", "", "Ayse Yilmaz", "2", "15", "10", "1", "9", "1", "0"),
                "Registered: Patient #1 Ayse Yilmaz", "Found: Patient #1 Ayse Yilmaz [2 - Very urgent, arrival 15, Waiting]",
                "Arrival time    : minute 15", "Goodbye.");
    }

    @Test
    @DisplayName("S5 Every option copes with an empty hospital")
    void everyOptionWhenEmpty() {
        for (int option = 3; option <= 22; option++) {
            if (option == 20 || option == 21) {
                continue; // Loading and measuring do not depend on registered patients.
            }
            String output = session(Integer.toString(option), "", "0");
            assertTrue(output.contains("No patients") || output.contains("No results yet") || option == 11, output);
            assertShows(output, "Goodbye.");
        }
    }

    @Test
    @DisplayName("S6 Invalid input is explained and the menu continues")
    void invalidInput() {
        assertShows(session("abc", "99", "-1", "", "1", "x", "1", "1", "Ali123", "1", "5", "Ali Kaya", "9", "three", "3", "-4", "0",
                        "1", "5", "10", "77", "0"),
                "Enter a whole number between 0 and 22.", "Patient ID must be a whole number.",
                "Patient name may contain only letters", "Enter a whole number between 1 and 5.",
                "Registered: Patient #5", "Patient ID 5 is already registered.", "No patient has ID 77.", "Goodbye.");
    }

    @Test
    @DisplayName("S7 Generate 120 patients, process them both ways and open every report")
    void fullSession() {
        String output = session("2", "", "", "3", "1", "1", "4", "5", "6", "", "200", "8", "11", "1", "12", "13", "", "14",
                "15", "16", "18", "7", "", "", "13", "2", "17", "", "0");
        assertShows(output, "Generated 120 patients with seed 2026.", "Strategy               : Priority Queue",
                "Strategy               : FIFO Queue", "Longest waits:", "Priority Queue, in order of treatment",
                "FIFO Queue, longest wait first", "Same 120 patients, 2 doctor(s)", "CRITICAL PATIENTS", "Goodbye.");
        assertFalse(output.contains("Error"), output);
    }

    @Test
    @DisplayName("Save and load through the menu; a missing file is reported")
    void saveAndLoad() {
        Path file = folder.resolve("p.csv");
        String output = session("20", folder.resolve("missing.csv").toString(), "2", "100", "3", "19", file.toString(),
                "20", file.toString(), "0");
        assertTrue(Files.exists(file));
        assertShows(output, "Error: The file could not be read", "Saved 100 patients", "Loaded 100 patients", "Goodbye.");
    }

    @Test
    @DisplayName("S6 The program ends cleanly when the input ends")
    void endOfInput() {
        assertShows(session("1", "", "Ali Kaya"), "Input ended. Goodbye.");
        assertEquals(1, session("0").split("Goodbye.", -1).length - 1);
    }

    @Test
    @DisplayName("S3 Treat the next patient through the menu until nobody is left")
    void treatNextPatient() {
        String output = session("1", "", "Ali Kaya", "5", "0", "1", "", "Elif Demir", "3", "2", "22", "1",
                "1", "", "Ayse Yilmaz", "1", "4", "22", "22", "22", "0");
        assertShows(output, "Minute 0: treatment starts for patient #1 Ali Kaya",
                "Minute 10: treatment starts for patient #3 Ayse Yilmaz [1 - Critical]", "waited 6 minutes",
                "Minute 40: treatment starts for patient #2 Elif Demir",
                "Nobody is left to treat. All treatments were completed by minute 60.");
    }
}
