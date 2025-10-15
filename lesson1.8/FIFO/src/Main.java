import java.util.LinkedList;
import java.util.Queue;
import java.util.Scanner;
import java.util.HashSet;
import java.util.Arrays;
import java.util.stream.Collectors;

public class Main {

    private static final Queue<String> userQueue = new LinkedList<>();
    private static int nextTicketNumber = 101;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("--- 1. ЭЛЕКТРОННАЯ ОЧЕРЕДЬ ---");

        addUserToQueue("Иван");
        addUserToQueue("Мария");
        System.out.println("Текущая очередь: " + userQueue);
        processUserFromQueue();
        System.out.println("Очередь после обработки: " + userQueue);

        System.out.println("\n--- 2. ПАРСИНГ УНИКАЛЬНЫХ ЦИФР ---");
        System.out.print("Введите цифры через пробел (1 2 3 4 5): ");
        String inputLine = scanner.nextLine();
        parseAndDisplayUniqueNumbers(inputLine);

        System.out.println("\n--- 3. СЛОВАРЬ КНИГ ---");
        BookService bookService = new BookService();
        bookService.displayAllBooks();

        scanner.close();
    }

    private static void addUserToQueue(String name) {
        String ticket = name + " (#" + nextTicketNumber + ")";
        userQueue.offer(ticket);
        System.out.println("-> Добавлен: " + name + ". Ваш номер: " + nextTicketNumber);
        nextTicketNumber++;
    }

    private static void processUserFromQueue() {
        String processedUser = userQueue.poll();
        if (processedUser != null) {
            System.out.println("<- Обработан и удален: " + processedUser);
        } else {
            System.out.println("Очередь пуста.");
        }
    }
    private static void parseAndDisplayUniqueNumbers(String input) {
        HashSet<Integer> uniqueNumbers = Arrays.stream(input.split(" "))
                .filter(s -> !s.isEmpty())
                .map(s -> {
                    try {
                        return Integer.parseInt(s);
                    } catch (NumberFormatException e) {
                        return null;
                    }
                })
                .filter(n -> n != null)
                .collect(Collectors.toCollection(HashSet::new));

        System.out.println("Уникальные цифры: " + uniqueNumbers);
    }
}