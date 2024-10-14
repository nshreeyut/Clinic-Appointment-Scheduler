package main;

public class Timeslot implements Comparable<Timeslot> {
    private int hour;
    private int minute;

    // Constructor
    public Timeslot(int hour, int minute) {
        this.hour = hour;
        this.minute = minute;
    }

    // Factory method to create Timeslot based on slot number with 30-minute increments starting at 9:00 AM
    public static Timeslot fromSlotNumber(int slotNumber) {
        if (slotNumber < 1 || slotNumber > 12) {
            throw new IllegalArgumentException(slotNumber + " is not a valid time slot.");
        }

        int startHour = 9; // Start time at 9:00 AM
        int totalMinutes = (slotNumber - 1) * 30;
        int hour = startHour + (totalMinutes / 60);
        int minute = totalMinutes % 60;

        return new Timeslot(hour, minute);
    }

    // Getter for the slot number based on increments from 9:00 AM in 30-minute intervals
    public int getSlotNumber() {
        int startHour = 9;
        int totalMinutes = ((hour - startHour) * 60) + minute;
        return (totalMinutes / 30) + 1;
    }

    // toString to represent time in 12-hour format with AM/PM
    @Override
    public String toString() {
        int hour12 = (hour == 0 || hour == 12) ? 12 : (hour > 12 ? hour - 12 : hour);
        String period = (hour < 12) ? "AM" : "PM";
        return String.format("%d:%02d %s", hour12, minute, period);
    }

    // equals method to compare Timeslot objects based on hour and minute
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Timeslot)) return false;
        Timeslot other = (Timeslot) obj;
        return this.hour == other.hour && this.minute == other.minute;
    }

    // compareTo method to sort Timeslot objects by hour, then minute
    @Override
    public int compareTo(Timeslot other) {
        if (this.hour != other.hour) {
            return Integer.compare(this.hour, other.hour);
        }
        return Integer.compare(this.minute, other.minute);
    }
}
