import java.util.*;
/**
 * Class used to represent data of a university student
 */
public class UniversityStudent extends Student {
    private UniversityStudent roommate;
    
    /**
     * Constructor
     * @param name name of student
     * @param age age of student
     * @param gender gender of student
     * @param year year of student
     * @param major major of student
     * @param gpa GPA of student
     * @param roommatePreferences preference list for roommates
     * @param previousInternships previous internships of student
     */
    public UniversityStudent(String name, int age, String gender, int year, String major, double gpa, List<String> roommatePreferences, List<String> previousInternships) {
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.year = year;
        this.major = major;
        this.gpa = gpa;
        this.roommatePreferences = roommatePreferences;
        this.previousInternships = previousInternships;
        this.roommate = null;
    }

    public String getName() {
        return name;
    }

    /**
     * Sets student's roommate
     * @param roommate roommate to be set to
     */
    public void setRoommate(UniversityStudent roommate) {
        this.roommate = roommate;
    }

    /**
     * Gets student's current roommate
     * @return student's roommate
     */
    public UniversityStudent getRoommate() {
        return roommate;
    }

    /**
     * Converts a map of attribute data into a UniversityStudent
     * @param data map of attribute data
     * @return created UniversityStudent
     */
    public static UniversityStudent fromMap(Map<String, String> data) {
        String name = data.get("Name");
        String ageStr = data.get("Age");
        String gender = data.get("Gender");
        String yearStr = data.get("Year");
        String major = data.get("Major");
        String gpaStr = data.get("GPA");
        String roommatePrefStr = data.get("RoommatePreferences");
        String previousInternshipsStr = data.get("PreviousInternships");
        //check all fields are full
        if (name == null) {
            throw new IllegalArgumentException("Missing required field \"Name\" in student entry.");
        }
        if (ageStr == null) {
            throw new IllegalArgumentException("Missing required field \"Age\" in student entry for " + name + ".");
        }
        if (gender == null) {
            throw new IllegalArgumentException("Missing required field \"Gender\" in student entry for " + name + ".");
        }
        if (yearStr == null) {
            throw new IllegalArgumentException("Missing required field \"Year\" in student entry for " + name + ".");
        }
        if (major == null) {
            throw new IllegalArgumentException("Missing required field \"Major\" in student entry for " + name + ".");
        }
        if (gpaStr == null) {
            throw new IllegalArgumentException("Missing required field \"GPA\" in student entry for " + name + ".");
        }
        if (roommatePrefStr == null) {
            throw new IllegalArgumentException("Missing required field \"RoommatePreferences\" in student entry for " + name + ".");
        }
        if (previousInternshipsStr == null) {
            throw new IllegalArgumentException("Missing required field \"PreviousInternships\" in student entry for " + name + ".");
        }
        //try to parse strings into numbers
        int age;
        int year;
        double gpa;
        try {
            age = Integer.parseInt(ageStr);
        } catch (NumberFormatException e) {
            throw new NumberFormatException("Invalid number format for age: \"" + ageStr + "\" in student entry for " + name + ".");
        }
        try {
            year = Integer.parseInt(yearStr);
        } catch (NumberFormatException e) {
            throw new NumberFormatException("Invalid number format for year: \"" + yearStr + "\" in student entry for " + name + ".");
        }
        try {
            gpa = Double.parseDouble(gpaStr);
        } catch (NumberFormatException e) {
            throw new NumberFormatException("Invalid number format for gpa: \"" + gpaStr + "\" in student entry for " + name + ".");
        }

        //parse command-separated fields
        List<String> roommatePreferences = new ArrayList<>();
        for (String pref : roommatePrefStr.split(",")) {
            pref = pref.trim();
            if(!pref.isEmpty()) {
                roommatePreferences.add(pref);
            }
        }

        List<String> previousInternships = new ArrayList<>();
        if (!previousInternshipsStr.equalsIgnoreCase("None")) {
            for (String intern : previousInternshipsStr.split(",")) {
                intern = intern.trim();
                if(!intern.isEmpty()) {
                    previousInternships.add(intern);
                }
            }
        }

        return new UniversityStudent(name, age, gender, year, major, gpa, roommatePreferences, previousInternships);
    }

    @Override
    public int calculateConnectionStrength(Student other) {
        int strength = 0;
        if(other instanceof UniversityStudent) {
            UniversityStudent o = (UniversityStudent) other;
            if(this.roommate != null && this.roommate.equals(o)) {
                strength += 4;
            }
            for (String internship : this.previousInternships) {
                if (o.previousInternships.contains(internship)) {
                    strength += 3;
                }
            }
            if (this.major.equals(o.major)) {
                strength += 2;
            }
            if (this.age == o.age) {
                strength += 1;
            }
        }
        return strength;
    }

    @Override
    public String toString() {
        return String.format("UniversityStudent{name='%s', age=%d, gender='%s', year=%d, major='%s', GPA=%.1f, roommatePreferences=%s, previousInternships=%s, roommate=%s}", name, age, gender, year, major, gpa, roommatePreferences.toString(), previousInternships.toString(), (roommate!=null) ? roommate.name : "None");
    }
    

}

