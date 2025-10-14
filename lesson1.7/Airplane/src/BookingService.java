import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;

public class BookingService {

    private FlightData flightData;
    private static final Path DATA_STORAGE = Paths.get("booking_data.dat");
    private static final int RESERVATION_TIMEOUT_MINUTES = 24;

    public BookingService() {
        this.flightData = loadData();

        if (this.flightData.getFlightSeats().isEmpty()) {
            System.out.println("Файл данных не найден или пуст. Создаю новую конфигурацию мест.");
            generateDefaultLayout();
            saveData();
        } else {
            System.out.println("Конфигурация мест успешно загружена.");
        }

        checkAndResetExpiredReservations();
        System.out.println("Дата вылета рейса: " + flightData.getFlightDate().toString().substring(0, 16));
    }

    private Map<String, Seat> getSeats() {
        return flightData.getFlightSeats();
    }

    private void generateDefaultLayout() {
        Map<String, Seat> seats = getSeats();

        for (int row = 1; row <= 5; row++) {
            for (char column = 'A'; column <= 'D'; column++) {
                seats.put(String.format("%d%c", row, column), new Seat(row, column, Class.Business));
            }
        }
        for (int row = 6; row <= 21; row++) {
            for (char column = 'A'; column <= 'F'; column++) {
                seats.put(String.format("%d%c", row, column), new Seat(row, column, Class.Economy));
            }
        }
    }

    private void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(DATA_STORAGE))) {
            oos.writeObject(flightData.getFlightSeats());
        } catch (IOException e) {
            System.err.println("Ошибка: Не удалось сохранить данные на диск: " + e.getMessage());
        }
    }

    private FlightData loadData() {
        if (!Files.exists(DATA_STORAGE)) {
            return new FlightData();
        }
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(DATA_STORAGE))) {
            @SuppressWarnings("unchecked")
            Map<String, Seat> loadedMap = (Map<String, Seat>) ois.readObject();

            return new FlightData(LocalDateTime.now().plusDays(3), loadedMap);
        } catch (Exception e) {
            System.err.println("Внимание: Ошибка при загрузке данных. Начинаем с чистого списка.");
            return new FlightData();
        }
    }

    public int checkAndResetExpiredReservations() {
        LocalDateTime currentTime = LocalDateTime.now();
        int resetCount = 0;

        for (Seat seat : getSeats().values()) {
            if (seat.getStatus() == BookingStatus.RESERVED) {
                long minutesPassed = ChronoUnit.MINUTES.between(seat.getBookingTime(), currentTime);

                if (minutesPassed > RESERVATION_TIMEOUT_MINUTES) {
                    seat.release();
                    resetCount++;
                }
            }
        }

        if (resetCount > 0) {
            saveData();
            System.out.printf("Внимание: Сброшено %d устаревших броней.\n", resetCount);
        }
        return resetCount;
    }

    private Seat getSeatById(String seatId) {
        String key = seatId.trim().toUpperCase();
        return getSeats().get(key);
    }

    public void displayAllSeats() {
        checkAndResetExpiredReservations();
        System.out.println("\n--- ТЕКУЩИЙ СПИСОК МЕСТ ---");
        for (Seat seat : getSeats().values()) {
            System.out.println(seat);
        }
    }

    public void performBooking(String seatId, String fullName) {
        Seat seat = getSeatById(seatId);

        if (seat == null) {
            System.out.printf("Ошибка: Место '%s' недействительно или не существует.\n", seatId.toUpperCase());
            return;
        }

        if (seat.isOccupied()) {
            System.out.printf("Место %s уже занято (%s).\n", seat.getSeatId(), seat.getStatus());
            return;
        }

        seat.reserve(new Passenger(fullName));
        saveData();
        System.out.printf("Успешно! Место %s забронировано (RESERVED) для %s. Бронь истечет через %d минут.\n",
                seat.getSeatId(), fullName, RESERVATION_TIMEOUT_MINUTES);
    }

    public void removeBooking(String seatId) {
        Seat seat = getSeatById(seatId);

        if (seat == null) {
            System.out.printf("Ошибка: Место '%s' недействительно или не существует.\n", seatId.toUpperCase());
            return;
        }

        if (seat.getStatus() == BookingStatus.FREE) {
            System.out.printf("Место %s уже свободно.\n", seat.getSeatId());
            return;
        }

        String formerName = seat.getOccupant().getFullName();
        seat.release();
        saveData();
        System.out.printf("Успешно! Бронь на место %s (Пассажир: %s) отменена.\n", seat.getSeatId(), formerName);
    }

    public void payForBooking(String seatId) {
        Seat seat = getSeatById(seatId);

        if (seat == null) {
            System.out.printf("Ошибка: Место '%s' недействительно или не существует.\n", seatId.toUpperCase());
            return;
        }

        if (seat.getStatus() == BookingStatus.PAID) {
            System.out.printf("Место %s уже оплачено.\n", seat.getSeatId());
            return;
        }

        if (seat.getStatus() == BookingStatus.RESERVED) {
            seat.pay();
            saveData();
            System.out.printf("Успешно! Бронь на место %s оплачена (PAID).\n", seat.getSeatId());
        } else {
            System.out.printf("Ошибка: Место %s имеет статус %s и не может быть оплачено (нужен статус RESERVED).\n", seat.getSeatId(), seat.getStatus());
        }
    }

    public void displaySeatDetails(String seatId) {
        checkAndResetExpiredReservations();
        Seat seat = getSeatById(seatId);

        if (seat == null) {
            System.out.printf("Ошибка: Место '%s' недействительно или не существует.\n", seatId.toUpperCase());
            return;
        }

        System.out.println("\n--- ПОДРОБНОСТИ О МЕСТЕ ---");
        System.out.println(seat);
    }

    public void printPlaneLayout() {
        checkAndResetExpiredReservations();

        System.out.println("\n================ СХЕМА САМОЛЁТА ================");

        System.out.println("\n  -- БИЗНЕС-КЛАСС --");
        System.out.println("  Ряд | ID/S ID/S | ID/S ID/S |");
        printLayoutSection(1, 5, 'D', 2);

        System.out.println("\n  -- ЭКОНОМ-КЛАСС --");
        System.out.println("  Ряд | ID/S ID/S ID/S | ID/S ID/S ID/S |");
        printLayoutSection(6, 21, 'F', 3);

        System.out.println("\nУсловные обозначения:");
        System.out.println("[ID/XX] - Свободно");
        System.out.println("[ID/RR] - Забронировано (RESERVED)");
        System.out.println("[ID/$$] - Оплачено (PAID)");
    }

    private void printLayoutSection(int startRow, int endRow, char maxCol, int aisleCol) {

        for (int row = startRow; row <= endRow; row++) {
            System.out.printf("  %02d  ", row);

            for (char col = 'A'; col <= maxCol; col++) {
                String seatId = String.format("%d%c", row, col);
                Seat seat = getSeats().get(seatId);

                String statusMarker;
                if (seat.getStatus() == BookingStatus.PAID) {
                    statusMarker = "$$";
                } else if (seat.getStatus() == BookingStatus.RESERVED) {
                    statusMarker = "RR";
                } else {
                    statusMarker = "XX";
                }

                String separator = (col - 'A' + 1 == aisleCol) ? " | " : " ";

                System.out.printf("[%s/%s]%s", seat.getSeatId(), statusMarker, separator);
            }
            System.out.println();
        }
    }
}