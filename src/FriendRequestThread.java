import java.util.concurrent.Semaphore;

/**
 * Implementation of Runnable used for multithreading friend requests
 */
public class FriendRequestThread implements Runnable {
    private UniversityStudent sender;
    private UniversityStudent receiver;
    private static final Semaphore semaphore = new Semaphore(1);
    /**
     * Constructor for FriendRequrestThread
     * @param sender UniversityStudent sending the friend request
     * @param receiver UniversityStudent receiving the friend request
     */
    public FriendRequestThread(UniversityStudent sender, UniversityStudent receiver) {
        // Constructor
        this.sender = sender;
        this.receiver = receiver;
    }
    /**
     * Sets up a friend request from sender to receiver
     */
    @Override
    public void run() {
        try {
            semaphore.acquire();
            System.out.println("FriendRequest (Thread-Safe): " + sender.name + " sent a friend request to " + receiver.name);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("FriendRequest interrupted: " + e.getMessage());
        } finally {
            semaphore.release();
        }
    }
}
