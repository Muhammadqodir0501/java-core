import java.io.Serializable;
import java.time.LocalDateTime;

public class Seat implements Serializable {
    private final String seatIdentifier;
    private final Class flightClass;

    private BookingStatus status;
    private Passenger currentPassenger;
    private LocalDateTime bookingTime;

    public Seat(int row, char column, Class flightClass) {
        this.seatIdentifier = String.format("%d%c", row, column);
        this.flightClass = flightClass;
        this.status = BookingStatus.FREE;
        this.currentPassenger = null;
        this.bookingTime = null;
    }

    public String getSeatId() { return seatIdentifier; }
    public Class getFlightClass() { return flightClass; }
    public BookingStatus getStatus() { return status; }
    public Passenger getOccupant() { return currentPassenger; }
    public LocalDateTime getBookingTime() { return bookingTime; }

    public boolean isOccupied() { return status != BookingStatus.FREE; }

    public void reserve(Passenger passenger) {
        if (this.status == BookingStatus.FREE) {
            this.currentPassenger = passenger;
            this.status = BookingStatus.RESERVED;
            this.bookingTime = LocalDateTime.now();
        }
    }

    public void pay() {
        if (this.status == BookingStatus.RESERVED) {
            this.status = BookingStatus.PAID;
        }
    }

    public void release() {
        this.currentPassenger = null;
        this.status = BookingStatus.FREE;
        this.bookingTime = null;
    }

    @Override
    public String toString() {
        if (status == BookingStatus.FREE) {
            return String.format("%s [%s] - СВОБОДНО", seatIdentifier, flightClass.name());
        } else {
            String name = (currentPassenger != null) ? currentPassenger.getFullName() : "Неизвестно";
            String time = (bookingTime != null) ? bookingTime.toString().substring(0, 16) : "Н/Д";
            return String.format("%s [%s] - %s на имя %s (с %s)",
                    seatIdentifier, flightClass.name(), status.name(), name, time);
        }
    }
}