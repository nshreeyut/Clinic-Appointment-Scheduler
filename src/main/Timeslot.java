package main;

public class Timeslot implements Comparable<Timeslot> {
    private int hour;
    private int minute;

    // Constructor
    public Timeslot(int hour, int minute) {
        this.hour = hour;
        this.minute = minute;
    }

    // Factory method to create Timeslot based on slot number with custom mapping
    public static Timeslot fromSlotNumber(int slotNumber) {
        switch (slotNumber) {
            case 1: return new Timeslot(9, 0);    // 9:00 AM
            case 2: return new Timeslot(9, 30);   // 9:30 AM
            case 3: return new Timeslot(10, 0);   // 10:00 AM
            case 4: return new Timeslot(10, 30);  // 10:30 AM
            case 5: return new Timeslot(11, 0);   // 11:00 AM
            case 6: return new Timeslot(11, 30);  // 11:30 AM
            // Skipping lunch break from 12:00 PM - 1:30 PM
            case 7: return new Timeslot(2, 0);    // 2:00 PM
            case 8: return new Timeslot(2, 30);   // 2:30 PM
            case 9: return new Timeslot(3, 0);    // 3:00 PM
            case 10: return new Timeslot(3, 30);  // 3:30 PM
            case 11: return new Timeslot(4, 0);   // 4:00 PM
            case 12: return new Timeslot(4, 30);  // 4:30 PM
            default:
                throw new IllegalArgumentException(slotNumber + " is not a valid time slot.");
        }
    }

    // Getter for the slot number based on custom mapping
    public int getSlotNumber() {
        if (hour == 9 && minute == 0) return 1;
        if (hour == 9 && minute == 30) return 2;
        if (hour == 10 && minute == 0) return 3;
        if (hour == 10 && minute == 30) return 4;
        if (hour == 11 && minute == 0) return 5;
        if (hour == 11 && minute == 30) return 6;
        if (hour == 2 && minute == 0) return 7;
        if (hour == 2 && minute == 30) return 8;
        if (hour == 3 && minute == 0) return 9;
        if (hour == 3 && minute == 30) return 10;
        if (hour == 4 && minute == 0) return 11;
        if (hour == 4 && minute == 30) return 12;
        throw new IllegalArgumentException("Time does not match a valid slot.");
    }

    // toString to represent time in 12-hour format with AM/PM
    @Override
    public String toString() {
        int hour12 = (hour == 0 || hour == 12) ? 12 : (hour > 12 ? hour - 12 : hour);
        String period = (hour < 12) ? "AM" : "PM";

        // Explicitly set AM for morning hours (9:00 to 11:30)
        if (hour >= 9 && hour < 12) {
            period = "AM";
        }
        // Explicitly set PM for afternoon hours (2:00 PM onwards)
        else if (hour <= 8) {
            period = "PM";
        }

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
