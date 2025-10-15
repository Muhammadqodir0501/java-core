import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        BookingSystem bookingSystem = new BookingSystem();
        Scanner scanner = new Scanner(System.in);
        int option = -1;

        do {
            System.out.println("\n===== СИСТЕМА БРОНИРОВАНИЯ АВИАБИЛЕТОВ =====");
            System.out.println("1. Показать все места (список)");
            System.out.println("2. Показать схему самолета");
            System.out.println("3. Забронировать место (RESERVED)");
            System.out.println("4. Отменить бронь");
            System.out.println("5. Проверить информацию о месте");
            System.out.println("6. Оплатить бронь (PAID)");
            System.out.println("0. Выйти из программы");
            System.out.print("Ваш выбор: ");

            try {
                if (scanner.hasNextInt()) {
                    option = scanner.nextInt();
                    scanner.nextLine();
                } else {
                    System.out.println("Неверный ввод! Пожалуйста, введите число.");
                    scanner.nextLine();
                    option = -1;
                    continue;
                }

                switch (option) {
                    case 1 -> bookingSystem.displayAllSeats();
                    case 2 -> bookingSystem.printPlaneLayout();
                    case 3 -> handleReservation(bookingSystem, scanner);
                    case 4 -> handleCancellation(bookingSystem, scanner);
                    case 5 -> handleViewInfo(bookingSystem, scanner);
                    case 6 -> handlePayment(bookingSystem, scanner);
                    case 0 -> System.out.println("Программа завершает работу...");
                    default -> System.out.println("Неизвестный пункт меню. Попробуйте снова.");
                }
            } catch (Exception e) {
                System.out.println("Произошла непредвиденная ошибка: " + e.getMessage());
                option = -1;
            }
        } while (option != 0);

        scanner.close();
    }

    private static void handleReservation(BookingSystem service, Scanner sc) {
        System.out.print("Введите номер места (например, 1A, 12C): ");
        String seatId = sc.nextLine().trim();
        System.out.print("Введите полное имя пассажира: ");
        String passengerName = sc.nextLine().trim();
        service.performBooking(seatId, passengerName);
    }

    private static void handleCancellation(BookingSystem service, Scanner sc) {
        System.out.print("Введите номер места для отмены (например, 1A, 12C): ");
        String seatId = sc.nextLine().trim();
        service.removeBooking(seatId);
    }

    private static void handleViewInfo(BookingSystem service, Scanner sc) {
        System.out.print("Введите номер места для проверки (например, 1A, 12C): ");
        String seatId = sc.nextLine().trim();
        service.displaySeatDetails(seatId);
    }

    private static void handlePayment(BookingSystem service, Scanner sc) {
        System.out.print("Введите номер места для оплаты (статус RESERVED): ");
        String seatId = sc.nextLine().trim();
        service.payForBooking(seatId);
    }
}