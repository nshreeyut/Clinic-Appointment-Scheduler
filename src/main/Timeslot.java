package main;

public class Timeslot implements Comparable<Timeslot>{
    private int hour;
    private int minute;
    public int getHour(){
        return hour;
    }
    private int getMinute(){
        return minute;
    }
    public Timeslot(int hour, int minute){
        this.hour = hour;
        this.minute = minute;
    }
    @Override
    public int compareTo(Timeslot other){
        if(this.hour != other.hour){
            return this.hour - other.hour;
        }
        return this.minute - other.minute;
    }
    @Override
    public String toString(){
        return String.format("%02d:%02d", hour, minute);
    }
    @Override
    public boolean equals(Object obj){
        if(this == obj) return true;
        if(obj == null || getClass() != obj.getClass()) return false;
        Timeslot other = (Timeslot) obj;
        return this.hour == other.hour && this.minute == other.minute;
    }
}
