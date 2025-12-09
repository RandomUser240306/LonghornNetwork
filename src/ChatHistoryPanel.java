import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class ChatHistoryPanel extends JPanel {

    private List<String> data;               // list of all student names
    private ClientHandler server;

    private JTextArea displayArea;
    private JButton refreshButton;
    private JComboBox<String> studentFilterBox;

    public ChatHistoryPanel(ClientHandler server) {
        this.server = server;

        setLayout(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        // ======== TOP BAR ========
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        topPanel.add(new JLabel("Filter by Student:"));

        // placeholder combo box (populated in setStudents())
        studentFilterBox = new JComboBox<>();
        studentFilterBox.addItem("All Students");  // default option
        topPanel.add(studentFilterBox);

        refreshButton = new JButton("Refresh History");
        topPanel.add(refreshButton);

        add(topPanel, BorderLayout.NORTH);

        // ======== DISPLAY AREA ========
        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setLineWrap(true);
        displayArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(displayArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Message & Friend Request History"));

        add(scrollPane, BorderLayout.CENTER);

        // ======== SELECTOR LISTENER ====== 
        studentFilterBox.addActionListener(e -> refreshHistory());
        // ======== BUTTON LISTENER ========
        refreshButton.addActionListener(e -> refreshHistory());
    }

    /**
     * Called externally when the server has a list of student names.
     * Populates the JComboBox with the student list.
     */
    public void setStudents() {
        this.data = server.getStudents();

        studentFilterBox.removeAllItems();
        studentFilterBox.addItem("All Students");   // always keep this

        if (data != null) {
            for (String name : data) {
                studentFilterBox.addItem(name);
            }
        }
    }

    private void refreshHistory() {
        displayArea.setText("");

        try {
            Map<String, List<String>> chatHistory = server.getChatHistory();
            Map<String, List<String>> friendHistory = server.getFriendRequestHistory();

            String selected = (String) studentFilterBox.getSelectedItem();
            boolean filterEnabled = (selected != null && !selected.equals("All Students"));

            StringBuilder sb = new StringBuilder();

            // ===== FRIEND REQUESTS =====
            sb.append("=== FRIEND REQUESTS ===\n\n");
            if (friendHistory.isEmpty()) {
                sb.append("No friend requests.\n\n");
            } else {
                friendHistory.forEach((sender, list) -> {
                    if (filterEnabled && !sender.equalsIgnoreCase(selected))
                        return;

                    sb.append(sender).append(":\n");
                    for (String req : list) {
                        sb.append("  → ").append(req).append("\n");
                    }
                    sb.append("\n");
                });
            }

            // ===== CHAT MESSAGES =====
            sb.append("\n=== CHAT MESSAGES ===\n\n");
            if (chatHistory.isEmpty()) {
                sb.append("No chat messages.\n");
            } else {
                chatHistory.forEach((sender, list) -> {
                    if (filterEnabled && !sender.equalsIgnoreCase(selected))
                        return;

                    sb.append(sender).append(":\n");
                    for (String msg : list) {
                        sb.append("  → ").append(msg).append("\n");
                    }
                    sb.append("\n");
                });
            }

            displayArea.setText(sb.toString());

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error retrieving history: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
