
import java.util.concurrent.Semaphore;

/**
 * Implementation of Runnable used to allow multithreading in student chats
 */
public class ChatThread implements Runnable {
    private UniversityStudent sender;
    private UniversityStudent receiver;
    private String message;
    private static final Semaphore semaphore = new Semaphore(1);
    /**
     * Constructor for ChatThread
     * @param sender the UniversityStudent sending the message
     * @param receiver the UniversityStudent receiving the message
     * @param message the contents of the message
     */
    public ChatThread(UniversityStudent sender, UniversityStudent receiver, String message) {
        // Constructor
        this.sender = sender;
        this.receiver = receiver;
        this.message = message;
    }

    /**
     * Sets up chat between sender and receiver
     */
    @Override
    public void run() {
        try {
            semaphore.acquire();
            System.out.println("Chat (Thread-Safe): " + sender.name + " to " + receiver.name + ": " + message);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Chat interrupted: " + e.getMessage());
        } finally {
            semaphore.release();
        }
    }
}
