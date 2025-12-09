import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.Headers;

import java.io.IOException;
import java.io.OutputStream;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;
import com.google.gson.Gson;

public class NetworkLabServer {

    private static final Gson gson = new Gson();
    private static final ClientHandler handler = new ClientHandler();
    public static class ImportDataReq { public String data; }
    public static class RefReq {
            public String start;
            public String target;
    }
    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/api/importData", NetworkLabServer::handleImportData);
        server.createContext("/api/students", NetworkLabServer::handleStudents);
        server.createContext("/api/graph", NetworkLabServer::handleGraph);
        server.createContext("/api/referralPath", NetworkLabServer::handleReferralPath);
        server.createContext("/api/matchRoommates", NetworkLabServer::handleMatchRoommates);
        server.createContext("/api/friendRequest", NetworkLabServer::handleFriendRequest);
        server.createContext("/api/chatMessage", NetworkLabServer::handleChatMessage);
        server.createContext("/api/chatHistory", NetworkLabServer::handleChatHistory);
        server.createContext("/api/friendRequestHistory", NetworkLabServer::handleFriendRequestHistory);
        server.createContext("/api/runTest", NetworkLabServer::handleRunTest);

        System.out.println("Server running on http://localhost:8080/");
        server.start();
    }

    // -------------------------------
    // CORS helper
    // -------------------------------
    private static void addCORS(HttpExchange ex) {
        Headers headers = ex.getResponseHeaders();
        headers.add("Access-Control-Allow-Headers", "*");
        headers.add("Access-Control-Allow-Origin", "*"); // allow all origins, or replace with frontend URL
        headers.add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        headers.add("Access-Control-Allow-Headers", "Content-Type");
    }

    private static boolean handleOPTIONS(HttpExchange ex) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
            addCORS(ex);
            ex.sendResponseHeaders(204, -1); // No content
            return true;
        }
        return false;
    }

    // -------------------------------
    // Utility helpers
    // -------------------------------
    private static String readBody(HttpExchange ex) throws IOException {
        InputStream is = ex.getRequestBody();
        return new String(is.readAllBytes(), StandardCharsets.UTF_8);
    }

    private static void sendJson(HttpExchange ex, Object obj) throws IOException {
        addCORS(ex);
        String json = gson.toJson(obj);
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);

        Headers headers = ex.getResponseHeaders();
        headers.add("Content-Type", "application/json");

        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
            os.flush();
        }
    }

    private static void sendText(HttpExchange ex, String text) throws IOException {
        addCORS(ex);
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);

        ex.getResponseHeaders().add("Content-Type", "text/plain");
        ex.sendResponseHeaders(200, bytes.length);

        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
            os.flush();  // ensures data is sent
        }
    }

    private static boolean ensurePOST(HttpExchange ex) throws IOException {
        if (!ex.getRequestMethod().equalsIgnoreCase("POST")) {
            ex.sendResponseHeaders(405, -1);
            return false;
        }
        return true;
    }

    // -------------------------------
    // API handlers
    // -------------------------------

    private static void handleImportData(HttpExchange ex) throws IOException {
    try {
        // Handle preflight
        if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
            addCORS(ex);
            ex.sendResponseHeaders(204, -1);
            return;
        }

        // Only allow POST
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            addCORS(ex);
            ex.sendResponseHeaders(405, -1);
            return;
        }

        // Parse request body
        String body = readBody(ex).trim();
        
        ImportDataReq req = gson.fromJson(body, ImportDataReq.class);
        if (req == null || req.data == null) {
            System.out.println(req);
            ex.sendResponseHeaders(400, -1); // Bad request
            return;
        }
        handler.importData(req.data);
        sendText(ex, "OK");

    } catch (Exception e) {
        e.printStackTrace();
        addCORS(ex);
        ex.sendResponseHeaders(500, -1);
    }
}


    private static void handleStudents(HttpExchange ex) throws IOException {
        try {
            // Handle preflight
            if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
                addCORS(ex);
                ex.sendResponseHeaders(204, -1);
                return;
            }

            sendJson(ex, handler.getStudents());
            sendText(ex, "OK");

        } catch (Exception e) {
            e.printStackTrace();
            addCORS(ex);
            ex.sendResponseHeaders(500, -1);
        }
    }

    private static void handleGraph(HttpExchange ex) throws IOException {
        if (handleOPTIONS(ex)) return;
        sendJson(ex, handler.getGraph());
    }

    private static void handleReferralPath(HttpExchange ex) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
            addCORS(ex);
            ex.sendResponseHeaders(204, -1);
            return;
        }

        //if (!ensurePOST(ex)) return;
        System.out.println("Making referral path");
        String body = readBody(ex).trim();
        System.out.println(body);
        RefReq req = gson.fromJson(body, RefReq.class);
        System.out.println(req);
        List<String> path = handler.findReferralPath(req.start, req.target);
        System.out.println(path);
        sendJson(ex, path);
    }

    private static void handleMatchRoommates(HttpExchange ex) throws IOException {
        if (handleOPTIONS(ex)) return;
        sendJson(ex, handler.matchRoommates());
    }

    private static void handleFriendRequest(HttpExchange ex) throws IOException {
        if (handleOPTIONS(ex)) return;
        if (!ensurePOST(ex)) return;

        class FRReq {
            String sender;
            String receiver;
        }

        FRReq req = gson.fromJson(readBody(ex), FRReq.class);
        handler.addFriendRequest(req.sender, req.receiver);

        sendText(ex, "OK");
    }

    private static void handleChatMessage(HttpExchange ex) throws IOException {
        if (handleOPTIONS(ex)) return;
        if (!ensurePOST(ex)) return;

        class ChatReq {
            String sender;
            String receiver;
            String message;
        }

        ChatReq req = gson.fromJson(readBody(ex), ChatReq.class);
        handler.addChatMessage(req.sender, req.receiver, req.message);

        sendText(ex, "OK");
    }

    private static void handleChatHistory(HttpExchange ex) throws IOException {
        if (handleOPTIONS(ex)) return;
        sendJson(ex, handler.getChatHistory());
    }

    private static void handleFriendRequestHistory(HttpExchange ex) throws IOException {
        if (handleOPTIONS(ex)) return;
        sendJson(ex, handler.getFriendRequestHistory());
    }

    private static void handleRunTest(HttpExchange ex) throws IOException {
        if (handleOPTIONS(ex)) return;
        sendText(ex, handler.runTest());
    }
}
