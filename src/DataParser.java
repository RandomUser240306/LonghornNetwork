import java.io.*;
import java.util.*;

/**
 * Class used to parse student info from file data
 */
public class DataParser {
    /**
     * Parses student data from a file
     * @param filename the name of the file that should be parsed
     * @return a List of student data
     * @throws IOException
     */
    public static List<UniversityStudent> parseStudents(String filename) throws IOException {
        List<UniversityStudent> studentList = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            int lineNumber = 0;

            Map<String, String> currentData = null;

            while ((line = br.readLine()) != null) {
                lineNumber++;
                line = line.trim();

                // Skip blank lines
                if (line.isEmpty()) {
                    continue;
                }

                // Start of a new student block
                if (line.equalsIgnoreCase("Student:")) {
                    // If we already have a student being built, finalize it
                    if (currentData != null && !currentData.isEmpty()) {
                        studentList.add(UniversityStudent.fromMap(currentData));
                    }

                    currentData = new HashMap<>();
                    continue;
                }

                // If data appears before "Student:", it's a formatting error
                if (currentData == null) {
                    throw new IllegalArgumentException(
                        "Formatting error on line " + lineNumber +
                        ": Data found outside of a 'Student:' block → \"" + line + "\""
                    );
                }

                // Must contain a colon
                int colonIndex = line.indexOf(':');
                if (colonIndex == -1) {
                    throw new IllegalArgumentException(
                        "Formatting error on line " + lineNumber +
                        ": Missing ':' separator → \"" + line + "\""
                    );
                }

                // Extract key and value
                String key = line.substring(0, colonIndex).trim();
                String value = line.substring(colonIndex + 1).trim();

                if (key.isEmpty()) {
                    throw new IllegalArgumentException(
                        "Formatting error on line " + lineNumber + ": Empty attribute name."
                    );
                }

                if (value.isEmpty()) {
                    throw new IllegalArgumentException(
                        "Formatting error on line " + lineNumber +
                        ": Missing value for attribute '" + key + "'."
                    );
                }

                currentData.put(key, value);
            }

            // At EOF, finalize last student
            if (currentData != null && !currentData.isEmpty()) {
                studentList.add(UniversityStudent.fromMap(currentData));
            }
        }

        return studentList;
    }
}
