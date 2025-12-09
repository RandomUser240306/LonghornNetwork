
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClientHandler {
    private List<UniversityStudent> students;
    private StudentGraph graph;
    private Map<UniversityStudent, List<String>> chatHistory;
    private Map<UniversityStudent, List<String>> friendRequestHistory;
    private int testNum;
    
    public ClientHandler() {
        chatHistory = new HashMap<>();
        friendRequestHistory = new HashMap<>();
    }
    public void importData(String data) {
        students = DataParser.parseStudents(data);
        graph = new StudentGraph(students);
        chatHistory = new HashMap<>();
        friendRequestHistory = new HashMap<>();
        for(UniversityStudent s : students) {
            chatHistory.put(s, new ArrayList<>());
            friendRequestHistory.put(s, new ArrayList<>());
        }
    }

    public List<String> findReferralPath(String startStudent, String targetCompany) {
        ReferralPathFinder finder = new ReferralPathFinder(graph);
        UniversityStudent start = null;
        for(UniversityStudent s : students) {
            if(s.getName().equals(startStudent)) start = s;
        }
        if(start==null) return null;
        List<UniversityStudent> path = finder.findReferralPath(start, targetCompany);
        List<String> stringPath = new ArrayList<>();
        for(UniversityStudent s : path) stringPath.add(s.getName());
        return stringPath;
    }
    public List<String> getStudents() {
        List<String> studentNames = new ArrayList<>();
        for(UniversityStudent s : students) {
            studentNames.add(s.getName());
        }
        return studentNames;
    }
    public Map<String, List<GraphEdge>> getGraph() {
        Map<String, List<GraphEdge>> stringGraph = new HashMap<>();
        for(UniversityStudent s : graph.getAllNodes()) {
            stringGraph.put(s.getName(), new ArrayList<>());
            for(StudentGraph.Edge e : graph.getNeighbors(s)) {
                stringGraph.get(s.getName()).add(new GraphEdge(e.neighbor.getName(), e.weight));
            }
        }
        return stringGraph;
    }
    public Map<String, String> matchRoommates() {
        students.forEach(s -> s.setRoommate(null));
        Map<String, String> roommates = new HashMap<>();
        Map<UniversityStudent, UniversityStudent> studentsMap = GaleShapley.assignRoommates(students);
        for(UniversityStudent s : studentsMap.keySet()) {
            roommates.put(s.getName(), studentsMap.get(s).getName());
        }
        return roommates;
    }

    public void addFriendRequest(String sender, String receiver) {
        UniversityStudent from = null;
        for(UniversityStudent s : students) {
            if(s.getName().equals(sender)) from = s;
        }
        if(from==null) return;
        friendRequestHistory.get(from).add(receiver);
    }
    public void addChatMessage(String sender, String receiver, String message) {
        UniversityStudent from = null;
        for(UniversityStudent s : students) {
            if(s.getName().equals(sender)) from = s;
        }
        if(from==null) return;
        chatHistory.get(from).add("To " + receiver + ": " + message);
    }

    public Map<String, List<String>> getChatHistory() {
        Map<String, List<String>> chatHistoryString = new HashMap<>();
        for(UniversityStudent s : chatHistory.keySet()) {
            chatHistoryString.put(s.getName(), chatHistory.get(s));
        }
        return chatHistoryString;
    }
    public Map<String, List<String>> getFriendRequestHistory() {
        Map<String, List<String>> friendRequestHistoryString = new HashMap<>();
        for(UniversityStudent s : friendRequestHistory.keySet()) {
            friendRequestHistoryString.put(s.getName(), friendRequestHistory.get(s));
        }
        return friendRequestHistoryString;
    }
    public String runTest() {
        testNum++;
        String output = "";
        output += ("=== Test Case " + testNum + " ===\n");
        // Print data
        for(UniversityStudent s : students) {
            output += (s.toString() + "\n");
        }
        output += "\n";
        int score = Main.gradeLab(this, students, testNum);
        output += "Test Case " + testNum + " Score: " + score + "\n\n";
        return output;
    }
}
