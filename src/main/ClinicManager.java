package main;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
import java.util.StringTokenizer;

import persons.Doctor;
import persons.Provider;
import persons.Technician;
import util.List;
import util.Location;
import util.Sort;
import util.Date;


public class ClinicManager {
    private List<Provider> providers;
    private List<Appointment> appointments;
    private List<Technician> rotationList;

    public ClinicManager() {
        providers = new List<>();
        appointments = new List<>();
        rotationList = new List<>();
    }

    public void run() {
        loadProviders();
        System.out.println("Providers loaded to the list.");
        displayProviders();
        System.out.println("Rotation list for the technicians.");
        displayRotationList();

        Scanner scanner = new Scanner(System.in);
        System.out.println("Clinic Manager is running...");
        String command;

        while (true) {
            command = scanner.nextLine().trim();
            if (command.equals("Q")) {
                System.out.println("Clinic Manager terminated");
                break;
            }
            processCommand(command);
        }
        scanner.close();
    }

    private void processCommand(String command) {
        StringTokenizer st = new StringTokenizer(command, ",");
        String cmdType = st.nextToken();

        switch (cmdType) {
            case "D":
                scheduleOfficeAppointment(st);
                break;
            case "T":
                scheduleImagingAppointment(st);
                break;
            case "C":
                cancelAppointment(st);
                break;
            case "PO":
                displayOfficeAppointments();
                break;
            case "PI":
                displayImagingAppointments();
                break;
            case "PC":
                displayProviderCredits();
                break;
            default:
                System.out.println("Invalid command!");
        }
    }

    private void scheduleOfficeAppointment(StringTokenizer st) {
        try {
            Date appointmentDate = parseDate(st.nextToken(), true);
            Timeslot timeslot = parseTimeslot(st.nextToken());
            String firstName = st.nextToken();
            String lastName = st.nextToken();
            Date dob = parseDate(st.nextToken(), false);
            Profile patientProfile = new Profile(firstName, lastName, dob);
            Provider provider = parseProvider(st.nextToken());

            // Add appointment processing logic here
            System.out.println("Office appointment scheduled for " + firstName + " " + lastName);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private void scheduleImagingAppointment(StringTokenizer st) {
        try {
            Date appointmentDate = parseDate(st.nextToken(), true);
            Timeslot timeslot = parseTimeslot(st.nextToken());
            String firstName = st.nextToken();
            String lastName = st.nextToken();
            Date dob = parseDate(st.nextToken(), false);
            String imagingType = st.nextToken();

            // Add imaging appointment processing logic here
            System.out.println("Imaging appointment scheduled for " + firstName + " " + lastName);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private void cancelAppointment(StringTokenizer st) {
        try {
            Date appointmentDate = parseDate(st.nextToken(), true);
            Timeslot timeslot = parseTimeslot(st.nextToken());
            String firstName = st.nextToken();
            String lastName = st.nextToken();
            Date dob = parseDate(st.nextToken(), false);

            // Add cancellation processing logic here
            System.out.println("Appointment for " + firstName + " " + lastName + " has been canceled.");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private void loadProviders() {
        try {
            Scanner fileScanner = new Scanner(new File("providers.txt"));
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                StringTokenizer st = new StringTokenizer(line);

                String type = st.nextToken();
                String firstName = st.nextToken();
                String lastName = st.nextToken();
                String dob = st.nextToken();
                String location = st.nextToken();
                Date dateOfBirth = parseDate(dob, false);
                Location loc = Location.valueOf(location.toUpperCase());

                if (type.equals("D")) {
                    String specialty = st.nextToken();
                    String npi = st.nextToken();
                    Profile profile = new Profile(firstName, lastName, dateOfBirth);
                    Doctor doctor = new Doctor(profile, loc, specialty, npi);
                    providers.add(doctor);
                } else if (type.equals("T")) {
                    int rate = Integer.parseInt(st.nextToken());
                    Technician technician = new Technician(firstName, lastName, dateOfBirth, loc, rate);
                    rotationList.add(technician);
                }
            }
            fileScanner.close();
            Sort.provider(providers);
        } catch (FileNotFoundException e) {
            System.out.println("Error: providers.txt file not found.");
        }
    }

    private void displayProviders() {
        for (Provider provider : providers) {
            if (provider instanceof Doctor) {
                Doctor doctor = (Doctor) provider;
                System.out.println("[" + doctor.getFullName() + " " + doctor.getDOB() + ", " + doctor.getLocation() +
                        ", " + doctor.getSpecialty() + ", #" + doctor.getNPI() + "]");
            } else if (provider instanceof Technician) {
                Technician technician = (Technician) provider;
                System.out.println("[" + technician.getFullName() + " " + technician.getDOB() + ", " + technician.getLocation() +
                        "][rate: $" + technician.getRate() + ".00]");
            }
        }
    }

    private void displayRotationList() {
        for (Technician tech : rotationList) {
            System.out.print(tech.getFullName() + " (" + tech.getLocation() + ") --> ");
        }
        System.out.println();
    }

    private void displayOfficeAppointments() {
        System.out.println("** List of office appointments ordered by county/date/time.");
        for (Appointment appt : appointments) {
            System.out.println(appt);
        }
        System.out.println("** end of list **");
    }

    private void displayImagingAppointments() {
        System.out.println("** List of radiology appointments ordered by county/date/time.");
        for (Appointment appt : appointments) {
            System.out.println(appt);
        }
        System.out.println("** end of list **");
    }

    private void displayProviderCredits() {
        System.out.println("** Credit amount ordered by provider. **");
        for (Provider provider : providers) {
            System.out.println(provider.getFullName() + " [credit amount: $" + provider.rate() + "]");
        }
        System.out.println("** end of list **");
    }

    private Date parseDate(String dateStr, boolean isAppointmentDate) {
        String[] parts = dateStr.split("/");
        if (parts.length != 3) throw new IllegalArgumentException("Invalid date format.");
        int month = Integer.parseInt(parts[0]);
        int day = Integer.parseInt(parts[1]);
        int year = Integer.parseInt(parts[2]);

        Date date = new Date(year, month, day);
        if (isAppointmentDate) {
            if (!date.isValid()) {
                throw new IllegalArgumentException(String.format("Appointment date: %s is not a valid calendar date.", dateStr));
            }
            if (date.isInPast()) {
                throw new IllegalArgumentException(String.format("Appointment date: %s is today or a date before today.", dateStr));
            }
            if (date.isMoreThanSixMonthsAhead()) {
                throw new IllegalArgumentException(String.format("Appointment date: %s is not within six months.", dateStr));
            }
            if (date.isWeekend()) {
                throw new IllegalArgumentException(String.format("Appointment date: %s is Saturday or Sunday.", dateStr));
            }
        } else {
            if (!date.isValid()) {
                throw new IllegalArgumentException(String.format("Patient dob: %s is not a valid calendar date.", dateStr));
            }
            if (date.isFutureDate()) {
                throw new IllegalArgumentException(String.format("Patient dob: %s is today or a date after today.", dateStr));
            }
        }
        return date;
    }

    private Timeslot parseTimeslot(String timeslotStr) {
        try {
            int slotNumber = Integer.parseInt(timeslotStr);
            return Timeslot.valueOf("SLOT" + slotNumber);
        } catch (Exception e) {
            throw new IllegalArgumentException(timeslotStr + " is not a valid time slot.");
        }
    }

    private Provider parseProvider(String providerStr) {
        for (Provider provider : providers) {
            if (provider.getNPI().equals(providerStr)) {
                return provider;
            }
        }
        throw new IllegalArgumentException(providerStr + " - provider doesn't exist.");
    }
}
