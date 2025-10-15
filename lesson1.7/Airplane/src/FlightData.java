import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class FlightData implements Serializable {

    private final Map<String, Seat> flightSeats;
    private final LocalDateTime flightDate;

    public FlightData(LocalDateTime flightDate, Map<String, Seat> flightSeats) {
        this.flightDate = flightDate;
        this.flightSeats = flightSeats;
    }

    public FlightData() {
        this.flightDate = LocalDateTime.now().plusDays(3).withMinute(0).withSecond(0).withNano(0);
        this.flightSeats = new HashMap<>();
    }

    public Map<String, Seat> getFlightSeats() {
        return flightSeats;
    }

    public LocalDateTime getFlightDate() {
        return flightDate;
    }

    @Override
    public String toString() {
        return "FlightData{" +
                "flightDate=" + flightDate.toString().substring(0, 16) +
                ", totalSeats=" + flightSeats.size() +
                '}';
    }
}