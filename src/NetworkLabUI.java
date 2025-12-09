import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.*;
import java.util.List;
import javax.swing.*;

public class NetworkLabUI extends JFrame {
    private JTextArea testOutputArea;
    private GraphPanel graphPanel;
    private JTextField targetCompanyField;
    private boolean chatOpen;
    private ClientHandler server;

    public NetworkLabUI() {
        super("Longhorn Network Lab UI");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);
        server = new ClientHandler();
        
        add(createUIPanel());
    }

    private JPanel createUIPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel controls = new JPanel();
        ChatHistoryPanel chatPanel = new ChatHistoryPanel(server);
        JButton importButton = new JButton("Import Data");

        
        JButton testingButton = new JButton("Test Functionality");
        JButton roommatesButton = new JButton("Compute Roommates");
        JButton referralButton = new JButton("Find Referral Path");
        JButton chatButton = new JButton("Open Chat");
        JLabel targetCompanyLabel = new JLabel("Target Company:");
        chatOpen = false;
        importButton.addActionListener(e -> {
            JTextArea textArea = new JTextArea(8, 30);
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);

            JScrollPane scrollPane = new JScrollPane(textArea);

            int result = JOptionPane.showConfirmDialog(
                    null,
                    scrollPane,
                    "Enter student data",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result == JOptionPane.OK_OPTION) {
                String text = textArea.getText();
                server.importData(text);
                chatPanel.setStudents();
                graphPanel.setGraph(server.getGraph(), server.getStudents());
                roommatesButton.setVisible(true);
                targetCompanyField.setVisible(true);
                targetCompanyLabel.setVisible(true);
                chatButton.setVisible(true);
                testingButton.setVisible(true);
            }
        });
        
        roommatesButton.addActionListener(e -> {
            Map<String, String> roommates = server.matchRoommates();
            for (String s : roommates.keySet()) {
                if (roommates.containsKey(s) && s.compareTo(roommates.get(s)) < 0) {
                    graphPanel.recolorEdge(s, roommates.get(s), Color.RED);
                }
            }
        });
        targetCompanyField = new JTextField(10);
        targetCompanyField.addActionListener(e -> {
            if(targetCompanyField.getText().trim().isEmpty()) {
                referralButton.setVisible(false);
            } else {
                referralButton.setVisible(true);
            }
        });
        referralButton.addActionListener(e -> {
            String start = graphPanel.getSelected();
            String target = targetCompanyField.getText();
            if (start!=null && !target.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                List<String> path = server.findReferralPath(start, target);
                for(int i=0; i<path.size()-1; i++) {
                    String from = path.get(i);
                    String to = path.get(i+1);
                    graphPanel.recolorEdge(from, to, Color.BLUE);
                    graphPanel.recolorNode(to, Color.GREEN);
                    sb.append(path.get(i)).append(" -> ");
                }
                sb.append(path.get(path.size()-1)).append(" -> ");
                //if (!path.isEmpty()) sb.setLength(sb.length() - 4);
                System.out.println(sb.toString());
            }
        });
        chatButton.addActionListener(e -> {
            if(!chatOpen) {
                chatPanel.setVisible(true);
                chatOpen = true;
                chatButton.setText("Close Chat Viewer");
            } else {
                chatPanel.setVisible(false);
                chatOpen = false;
                chatButton.setText("Open Chat Viewer");
            }
        });
        testingButton.addActionListener(e -> {
            JTextArea textArea = new JTextArea(8, 30);
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);
            JScrollPane scrollPane = new JScrollPane(textArea);
            JFrame testResults = new JFrame("Test Results");
            testResults.setSize(500, 500);
            testResults.add(scrollPane);
            textArea.setText(server.runTest());
            testResults.setVisible(true);
        });
        controls.add(new JLabel("Import Data:"));
        controls.add(importButton);
        controls.add(chatButton);
        controls.add(roommatesButton);
        controls.add(targetCompanyLabel);
        controls.add(targetCompanyField); 
        controls.add(referralButton);
        controls.add(testingButton);
        referralButton.setVisible(false);
        targetCompanyField.setVisible(false);
        roommatesButton.setVisible(false);
        targetCompanyLabel.setVisible(false);
        chatButton.setVisible(false);
        chatPanel.setVisible(false);
        testingButton.setVisible(false);
        testOutputArea = new JTextArea();
        testOutputArea.setEditable(false);
        JScrollPane scroll = new JScrollPane(testOutputArea);
        panel.add(scroll, BorderLayout.WEST);
        panel.add(controls, BorderLayout.NORTH);
        graphPanel = new GraphPanel();
        panel.add(graphPanel, BorderLayout.CENTER);
        panel.add(chatPanel, BorderLayout.EAST);
        return panel;
    }


    // Custom panel to draw the graph
    private static class GraphPanel extends JPanel {
        private Map<String, List<GraphEdge>> graph;
        private List<String> nodes;
        private Map<String, Point> coords;
        private int nodeRadius;
        private String selectedStudent;
        private JLabel selectedStudentLabel;

        public GraphPanel() {
            // detect clicks
            this.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    Point p = new Point(e.getX(), e.getY());
                    for (String s : coords.keySet()) {
                        Point node = coords.get(s);
                        if (p.distance(node) < nodeRadius) {
                            if(selectedStudent!=null) {
                                recolorNode(selectedStudent, Color.BLACK);
                            }
                            selectedStudent = s;
                            selectedStudentLabel.setText("Selected Student: " + s);
                            recolorNode(s, Color.CYAN);
                        }
                    }
                }
            });
            selectedStudentLabel = new JLabel("Selected Student: None");
            selectedStudentLabel.setVisible(false);
            this.add(selectedStudentLabel);
        }

        public String getSelected() {
            return selectedStudent;
        }

        void setGraph(Map<String, List<GraphEdge>> g, List<String> data) {
            this.graph = g;
            this.nodes = data;
            int maxNameLength = 0;
            for(String s : nodes) {
                if(s.length()>maxNameLength) maxNameLength = s.length();
            }
            nodeRadius = maxNameLength*4;
            selectedStudent = null;
            selectedStudentLabel.setText("Selected Student: None");
            selectedStudentLabel.setVisible(true);
            repaint();
            
        }

        //will only paint edges between nodes that have already been drawn
        void recolorEdge(String from, String to, Color color) {
            Graphics2D g2 = (Graphics2D) this.getGraphics();
            g2.setColor(color);
            Point fromNode = coords.get(from);
            Point toNode = coords.get(to);
            g2.drawLine(fromNode.x, fromNode.y, toNode.x, toNode.y);
            g2.setColor(Color.BLACK);
            drawNodes(g2);
        }
        void recolorNode(String s, Color color) {
            Graphics2D g2 = (Graphics2D) this.getGraphics();
            drawNode(g2, s, color);
        }
        void drawNode(Graphics g, String s, Color color) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(color);
            Point p = coords.get(s);
            g2.fillOval(p.x - nodeRadius, p.y - nodeRadius, nodeRadius * 2, nodeRadius * 2);
            g2.setColor(Color.WHITE);
            g2.drawString(s, p.x - s.length()*3, p.y + 4);
            g2.setColor(Color.BLACK);

        }
        void drawNodes(Graphics g) {
            // Draw nodes
            for (String s : nodes) {
                drawNode(g, s, Color.BLACK);
            }
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (graph == null || nodes == null) return;
            int width = getWidth(), height = getHeight();
            int r = Math.min(width, height) / 3;
            int cx = width / 2, cy = height / 2;
            coords = new HashMap<>();
            int n = nodes.size();
            for (int i = 0; i < n; i++) {
                double angle = 2 * Math.PI * i / n;
                int x = cx + (int) (r * Math.cos(angle));
                int y = cy + (int) (r * Math.sin(angle));
                coords.put(nodes.get(i), new Point(x, y));
            }
            Graphics2D g2 = (Graphics2D) g;
            // Draw edges
            for (String s : nodes) {
                for (GraphEdge e : graph.get(s)) {
                    String t = e.neighbor;
                    if (nodes.indexOf(t) <= nodes.indexOf(s)) continue; // draw once
                    Point p1 = coords.get(s), p2 = coords.get(t);
                    g2.drawLine(p1.x, p1.y, p2.x, p2.y);
                    int mx = (p1.x + p2.x) / 2, my = (p1.y + p2.y) / 2;
                    g2.drawString(String.valueOf(e.weight), mx, my);
                }
            }
            drawNodes(g);
        }

    }
    

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new NetworkLabUI().setVisible(true));
    }
}

