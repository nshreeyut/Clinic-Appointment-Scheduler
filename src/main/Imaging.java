package main;
import persons.Patient;
import persons.Technician;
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

    // Check if a room is available at the given time for the specified location
    public static boolean isRoomAvailable(Date appointmentDate, Timeslot timeslot, Technician technician, Radiology room, List<Appointment> appointments) {
        for (Appointment appointment : appointments) {
            // Check if the appointment is of type Imaging and matches the requested location and room type
            if (appointment instanceof Imaging) {
                Imaging imagingAppointment = (Imaging) appointment;
                // Same technician, room, date, and timeslot indicates a conflict
                if (imagingAppointment.getProvider().equals(technician) &&
                        imagingAppointment.getRoom() == room &&
                        imagingAppointment.getDate().equals(appointmentDate) &&
                        imagingAppointment.getTimeslot().equals(timeslot)) {
                    return false; // Room is not available
                }
            }
        }
        return true; // Room is available
    }
    // Helper method to check if a room is available at a given location for the specific radiology service
    private boolean isRoomAvailableAtLocation(Date appointmentDate, Timeslot timeslot, Technician technician, Radiology room, List<Appointment> appointments) {
        for (Appointment appointment : appointments) {
            // Check if the appointment is of type Imaging
            if (appointment instanceof Imaging) {
                Imaging imagingAppointment = (Imaging) appointment;

                // Cast the provider to access the getLocation() method
                Provider provider = (Provider) imagingAppointment.getProvider();

                // Check if the location, room, date, and timeslot match
                if (provider.getLocation().equals(technician.getLocation()) &&
                        imagingAppointment.getRoom() == room &&
                        imagingAppointment.getDate().equals(appointmentDate) &&
                        imagingAppointment.getTimeslot().equals(timeslot)) {
                    return false; // Room is not available at this location
                }
            }
        }
        return true; // Room is available at this location
    }



    @Override
    public String toString() {
        return String.format("%s Imaging Type: %s", super.toString(), room);
    }
}
