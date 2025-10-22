import java.util.Scanner;

public class Main {
    private static String message = null;
    private static int processedCount = 0;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        Thread[] subscribers = new Thread[4];
        for (int i = 0; i < 4; i++) {
            final int subscriberId = i + 1;
            subscribers[i] = new Thread(() -> {
                while (true) {
                    String currentMessage;
                    synchronized (Main.class) {
                        currentMessage = message;
                        if (currentMessage == null) {
                            continue;
                        }
                    }
                    if (currentMessage.equals("exit")) {
                        return;
                    }
                    try {
                        Thread.sleep(500 * subscriberId);
                        System.out.println("Subscriber" + subscriberId + ": " + currentMessage);
                        synchronized (Main.class) {
                            processedCount++;
                            if (processedCount == 4) {
                                message = null;
                                processedCount = 0;
                                Main.class.notifyAll();
                            }
                        }
                    } catch (InterruptedException e) {
                        return;
                    }
                }
            }, "Subscriber" + subscriberId);
            subscribers[i].start();
        }

        while (true) {
            System.out.print("Publisher: ");
            String input = scanner.nextLine();
            synchronized (Main.class) {
                message = input;
                processedCount = 0;
                Main.class.notifyAll();
                if (input.equals("exit")) {
                    break;
                }
                while (message != null) {
                    try {
                        Main.class.wait();
                    } catch (InterruptedException e) {
                        break;
                    }
                }
            }
        }

        scanner.close();
        for (Thread subscriber : subscribers) {
            try {
                subscriber.join();
            } catch (InterruptedException e) {
                break;
            }
        }
    }
}