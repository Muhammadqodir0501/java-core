
import java.io.Serializable;

class Passenger implements Serializable {
    private final String fullName;

    public Passenger(String fullName) {
        this.fullName = fullName;
    }

    public String getFullName() { return fullName; }

    @Override
    public String toString() {
        return String.format("Пассажир: %s", fullName);
    }
}