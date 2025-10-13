import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class Booking {

    private final Map<String, Seat> flightSeats;
    private static final Path DATA_STORAGE = Paths.get("booking_data.dat");

    public Booking() {
        this.flightSeats = loadData();
        if (flightSeats.isEmpty()) {
            System.out.println("Файл данных не найден или пуст. Создаю новую конфигурацию мест.");
            generateDefaultLayout();
        } else {
            System.out.println("Конфигурация мест успешно загружена.");
        }
    }

    private void generateDefaultLayout() {

        for (int row = 1; row <= 5; row++) {
            for (char column = 'A'; column <= 'D'; column++) {
                Seat seat = new Seat(row, column, Class.Business);
                flightSeats.put(seat.getSeatId(), seat);
            }
        }

        for (int row = 6; row <= 21; row++) {
            for (char column = 'A'; column <= 'F'; column++) {
                Seat seat = new Seat(row, column, Class.Economy);
                flightSeats.put(seat.getSeatId(), seat);
            }
        }
    }

    private void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(DATA_STORAGE))) {
            oos.writeObject(flightSeats);
        } catch (IOException e) {
            System.err.println("Ошибка: Не удалось сохранить данные на диск: " + e.getMessage());
        }
    }

    private Map<String, Seat> loadData() {
        if (!Files.exists(DATA_STORAGE)) {
            return new HashMap<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(DATA_STORAGE))) {
            @SuppressWarnings("unchecked")
            Map<String, Seat> loadedMap = (Map<String, Seat>) ois.readObject();
            return loadedMap;
        } catch (Exception e) {
            System.err.println("Внимание: Ошибка при загрузке данных. Начинаем с чистого списка.");
            return new HashMap<>();
        }
    }

    private Optional<Seat> getSeatById(String seatId) {
        String key = seatId.trim().toUpperCase();
        return Optional.ofNullable(flightSeats.get(key));
    }

    public void displayAllSeats() {
        System.out.println("\n--- ТЕКУЩИЙ СПИСОК МЕСТ ---");
        flightSeats.values().forEach(System.out::println);
    }

    public void performBooking(String seatId, String fullName) {
        Optional<Seat> optSeat = getSeatById(seatId);

        if (optSeat.isEmpty()) {
            System.out.printf("Ошибка: Место '%s' недействительно или не существует.\n", seatId.toUpperCase());
            return;
        }

        Seat seat = optSeat.get();
        if (seat.checkStatus()) {
            System.out.printf("Место %s уже забронировано на имя %s.\n", seat.getSeatId(), seat.getOccupant().getFullName());
            return;
        }

        seat.assign(new Passenger(fullName));
        saveData();
        System.out.printf("Успешно! Место %s забронировано для %s.\n", seat.getSeatId(), fullName);
    }

    public void removeBooking(String seatId) {
        Optional<Seat> optSeat = getSeatById(seatId);

        if (optSeat.isEmpty()) {
            System.out.printf("Ошибка: Место '%s' недействительно или не существует.\n", seatId.toUpperCase());
            return;
        }

        Seat seat = optSeat.get();
        if (!seat.checkStatus()) {
            System.out.printf("Место %s уже свободно.\n", seat.getSeatId());
            return;
        }

        String formerName = seat.getOccupant().getFullName();
        seat.release();
        saveData();
        System.out.printf("Успешно! Бронь на место %s (Пассажир: %s) отменена.\n", seat.getSeatId(), formerName);
    }

    public void displaySeatDetails(String seatId) {
        Optional<Seat> optSeat = getSeatById(seatId);

        if (optSeat.isEmpty()) {
            System.out.printf("Ошибка: Место '%s' недействительно или не существует.\n", seatId.toUpperCase());
            return;
        }

        Seat seat = optSeat.get();
        System.out.println("\n--- ПОДРОБНОСТИ О МЕСТЕ ---");
        System.out.println(seat);
    }

    public void printPlaneLayout() {
        System.out.println("\n================ СХЕМА САМОЛЁТА ================");
        final String RESET = "\u001B[0m";

        System.out.println("\n  -- БИЗНЕС-КЛАСС --");
        System.out.println("  Ряд | A   B | C   D |");
        printLayoutSection(1, 5, 'D', 2);

        System.out.println("\n  -- ЭКОНОМ-КЛАСС --");
        System.out.println("  Ряд | A B C | D E F |");
        printLayoutSection(6, 21, 'F', 3);

        System.out.println("\nУсловные обозначения: \u001B[31m[XX]\u001B[0m - Занято, \u001B[32m[XX]\u001B[0m - Свободно.");
    }

    private void printLayoutSection(int startRow, int endRow, char maxCol, int aisleCol) {
        final String RED = "\u001B[31m";
        final String GREEN = "\u001B[32m";
        final String RESET = "\u001B[0m";

        for (int row = startRow; row <= endRow; row++) {
            System.out.printf("  %02d  ", row);

            for (char col = 'A'; col <= maxCol; col++) {
                String seatId = String.format("%d%c", row, col);
                Seat seat = flightSeats.get(seatId);

                String color = seat.checkStatus() ? RED : GREEN;

                String separator = (col - 'A' + 1 == aisleCol) ? " | " : " ";

                System.out.printf("%s[%s]%s%s", color, seat.getSeatId(), RESET, separator);
            }
            System.out.println();
        }
    }
}