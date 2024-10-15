package main;
import persons.Patient;
import persons.Technician;
import persons.Provider;
import util.Date;
import util.List;

public class Imaging extends Appointment {
    private Radiology room; // X-ray, Ultrasound, CAT Scan

    // Constructor for Imaging appointment
    public Imaging(Date date, Timeslot timeslot, Patient patient, Technician technician, Radiology room) {
        super(date, timeslot, patient, technician); // Call parent constructor
        this.room = room;
    }

    // Getter for the imaging room
    public Radiology getRoom() {
        return room;
    }

    @Override
    public String toString() {
        return String.format("%s Imaging Type: %s", super.toString(), room);
    }
}
