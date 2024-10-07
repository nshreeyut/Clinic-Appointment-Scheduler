package persons;

import main.Profile;
import util.Location;

public class Technician extends Provider {
    private double ratePerVisit;

    // Constructor for Technician
    public Technician(Profile profile, Location location, double ratePerVisit) {
        super(profile, location); // Call the Provider constructor
        this.ratePerVisit = ratePerVisit;
    }

    // Method to get the rate per visit for the technician
    @Override
    public double rate() {
        return ratePerVisit; // Return the technician's rate per visit
    }

    // Override toString to return Technician information
    @Override
    public String toString() {
        return String.format("Technician: %s [%s]", profile.toString(), location.toString());
    }
}
