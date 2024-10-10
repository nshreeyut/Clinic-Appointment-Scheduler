package main;
import util.Date;
public class Timeslot implements Comparable<Timeslot> {

    private Date date; // Date of the timeslot
    private int time; // Time of the timeslot

    /**
     * Constructor for a new Timeslot.
     *
     * @param date The date of the timeslot.
     * @param time The time of the timeslot.
     */
    public Timeslot(Date date, int time) {
        this.date = date;
        this.time = time;
    }

    /**
     * Getter for the date of the timeslot.
     *
     * @return The date of the timeslot.
     */
    public Date getDate() {
        return date;
    }

    /**
     * Setter for the date of the timeslot.
     *
     * @param date The new date for the timeslot.
     */
    public void setDate(Date date) {
        this.date = date;
    }

    /**
     * Getter for the time of the timeslot.
     *
     * @return The time of the timeslot.
     */
    public int getTime() {
        return time;
    }

    /**
     * Setter for the time of the timeslot.
     *
     * @param time The new time for the timeslot.
     */
    public void setTime(int time) {
        this.time = time;
    }

    /**
     * toString method to provide a string representation of the Timeslot.
     *
     * @return String representation of the timeslot, including date and time details.
     */
    @Override
    public String toString() {
        return String.format("%s at %d", date.toString(), time);
    }

    /**
     * equals method to check if two timeslots are equal based on their date and time.
     *
     * @param obj The object to compare with.
     * @return true if the timeslots' dates and times are equal, false otherwise.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Timeslot)) return false;

        Timeslot other = (Timeslot) obj;
        return this.date.equals(other.date) && this.time == other.time;
    }
    @Override
    public int compareTo(Timeslot other) {
        int dateComparison = this.date.compareTo(other.date);
        if (dateComparison != 0) {
            return dateComparison;
        }
        return Integer.compare(this.time, other.time);
    }

}
