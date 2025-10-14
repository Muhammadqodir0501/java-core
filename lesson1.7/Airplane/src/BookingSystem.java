public class BookingSystem {

    private final BookingService service;

    public BookingSystem() {
        this.service = new BookingService();
    }

    public void displayAllSeats() {
        service.displayAllSeats();
    }

    public void printPlaneLayout() {
        service.printPlaneLayout();
    }

    public void performBooking(String seatId, String fullName) {
        service.performBooking(seatId, fullName);
    }

    public void removeBooking(String seatId) {
        service.removeBooking(seatId);
    }

    public void displaySeatDetails(String seatId) {
        service.displaySeatDetails(seatId);
    }

    public void payForBooking(String seatId) {
        service.payForBooking(seatId);
    }
}