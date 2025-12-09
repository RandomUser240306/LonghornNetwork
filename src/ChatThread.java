
import java.util.concurrent.Semaphore;

/**
 * Implementation of Runnable used to allow multithreading in student chats
 */
public class ChatThread implements Runnable {
    private String sender;
    private String receiver;
    private String message;
    private ClientHandler server;
    private static final Semaphore semaphore = new Semaphore(1);
    /**
     * Constructor for ChatThread
     * @param sender the UniversityStudent sending the message
     * @param receiver the UniversityStudent receiving the message
     * @param message the contents of the message
     */
    public ChatThread(String sender, String receiver, String message, ClientHandler server) {
        // Constructor
        this.sender = sender;
        this.receiver = receiver;
        this.message = message;
        this.server = server;
    }

    /**
     * Sets up chat between sender and receiver
     */
    @Override
    public void run() {
        try {
            semaphore.acquire();
            server.addChatMessage(sender, receiver, message);
            System.out.println("Chat (Thread-Safe): " + sender + " to " + receiver + ": " + message);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Chat interrupted: " + e.getMessage());
        } finally {
            semaphore.release();
        }
    }
}
