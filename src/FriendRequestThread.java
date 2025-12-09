import java.util.concurrent.Semaphore;

/**
 * Implementation of Runnable used for multithreading friend requests
 */
public class FriendRequestThread implements Runnable {
    private String sender;
    private String receiver;
    private ClientHandler server;
    private static final Semaphore semaphore = new Semaphore(1);
    /**
     * Constructor for FriendRequestThread
     * @param sender UniversityStudent sending the friend request
     * @param receiver UniversityStudent receiving the friend request
     */
    public FriendRequestThread(String sender, String receiver, ClientHandler server) {
        // Constructor
        this.sender = sender;
        this.receiver = receiver;
        this.server = server;
    }
    /**
     * Sets up a friend request from sender to receiver
     */
    @Override
    public void run() {
        try {
            semaphore.acquire();
            server.addFriendRequest(sender, receiver);
            System.out.println("FriendRequest (Thread-Safe): " + sender + " sent a friend request to " + receiver);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("FriendRequest interrupted: " + e.getMessage());
        } finally {
            semaphore.release();
        }
    }
}
