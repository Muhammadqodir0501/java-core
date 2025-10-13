
import java.io.Serializable;

public class Seat implements Serializable {
    private final String seatIdentifier;
    private final Class flightClass;

    private boolean occupiedStatus;
    private Passenger currentPassenger;

    public Seat(int row, char column, Class flightClass) {
        this.seatIdentifier = String.format("%d%c", row, column);
        this.flightClass = flightClass;
        this.occupiedStatus = false;
        this.currentPassenger = null;
    }

    public String getSeatId() { return seatIdentifier; }
    public Class getFlightClass() { return flightClass; }
    public boolean checkStatus() { return occupiedStatus; }
    public Passenger getOccupant() { return currentPassenger; }

    public void assign(Passenger passenger) {
        this.currentPassenger = passenger;
        this.occupiedStatus = true;
    }

    public void release() {
        this.currentPassenger = null;
        this.occupiedStatus = false;
    }

    @Override
    public String toString() {
        String status = occupiedStatus ? ("ЗАНЯТО, бронь на имя " + currentPassenger.getFullName()) : "СВОБОДНО";
        return String.format("%-5s [%-8s] - %s",
                seatIdentifier, flightClass.name(), status);
    }
}