package main;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
import java.util.StringTokenizer;

import persons.*;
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
        loadProviders();
        System.out.println("Providers loaded to the list.");
        displayProviders();
        System.out.println("Rotation list for the technicians.");
        displayRotationList();
        printRotationList(rotationList);

    }
    private void printRotationList(List<Technician> rotationList) {
        // Sort the list first, if needed

        System.out.println("Rotation List of Technicians sorted by city, county, date of birth, and last name:");

        for (Technician technician : rotationList) {
            System.out.println(technician);
        }

        System.out.println("End of Rotation List.");
    }

    public void run() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Clinic Manager is running...");
        String command;
        //printTechnicians(rotationList);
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

        if (cmdType.equals("D")) {
            if(hasSevenValues(command)){
            scheduleOfficeAppointment(st);}
        } else if (cmdType.equals("T")) {
            if(hasSevenValues(command)){
            scheduleImagingAppointment(st);}
        } else if (cmdType.equals("C")) {
            cancelAppointment(st);
        } else if (cmdType.equals("PA") || cmdType.equals("PP") || cmdType.equals("PL")) {
            if (appointments.isEmpty()) {
                System.out.println("The schedule calendar is empty.");
            } else {
                // Call the Sort class to sort based on the command type
                Sort.appointment(appointments, cmdType.charAt(1));
                // After sorting, print the appointments list (assuming a print method exists)
                printAll();
            }
        } else if (cmdType.equals("PS")) {
            displayBillingStatements();
        } else if (cmdType.equals("PO") || cmdType.equals("PI")) {
            if (appointments.isEmpty()) {
                System.out.println("The schedule calendar is empty.");
            } else {
                if (cmdType.equals("PO")) displayOfficeAppointments();
                else displayImagingAppointments();
            }
        } else if (cmdType.equals("PC")) {
            displayProviderPayment();
        } else {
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
            Profile profile = new Profile(firstName, lastName, dob);
            Provider provider = parseDoctor(st.nextToken());

            if (provider == null || timeslot == null) {
                return;
            }
            if (isDuplicateAppointment(profile, appointmentDate, timeslot)) {
                return;
            }
            if (!isTimeslotAvailable(provider, appointmentDate, timeslot)) {
                return;
            }
            Person person = new Person(profile) {
            };

            Appointment newAppointment = new Appointment(appointmentDate, timeslot, person, provider);
            appointments.add(newAppointment);
            System.out.printf("%s %s %s %s booked.\n",
                    appointmentDate,
                    timeslot,
                    profile.getFullName() + " " + dob,
                    provider);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private void scheduleImagingAppointment(StringTokenizer st) {
        try {
            // Parse appointment details
            Date appointmentDate = parseDate(st.nextToken(), true);
            Timeslot timeslot = parseTimeslot(st.nextToken());
            String firstName = st.nextToken();
            String lastName = st.nextToken();
            Date dob = parseDate(st.nextToken(), false);
            Profile profile = new Profile(firstName, lastName, dob);
            String providerService = st.nextToken();

            // Parse the requested radiology room type
            Radiology room;
            try {
                room = Radiology.valueOf(providerService.toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println(providerService + " - imaging service not provided.");
                return;
            }

            Technician technician = null;
            for (int i = 0; i < rotationList.size(); i++) {
                Technician currentTech = rotationList.get(i);

                // Check if the timeslot is available for the technician and the room is available at their location
                if (isTimeslotAvailable(currentTech, appointmentDate, timeslot) &&
                        Imaging.isRoomAvailable(appointmentDate, timeslot, currentTech, room, appointments)) {
                    technician = currentTech;
                    break;
                }
            }

            if (technician == null || timeslot == null) {
                System.out.println("No available technician or invalid timeslot.");
                return;
            }

            // Check for duplicates
            if (isDuplicateAppointment(profile, appointmentDate, timeslot)) {
                return;
            }

            // Create a Patient and Imaging appointment
            Patient patient = new Patient(profile, new Visit(null)); // Temporary Visit as a placeholder
            Imaging newImagingAppointment = new Imaging(appointmentDate, timeslot, patient, technician, room);
            appointments.add(newImagingAppointment);

            // Print confirmation
            System.out.printf("%s %s %s [%s] [%s] booked.\n",
                    appointmentDate,
                    timeslot,
                    profile.getFullName() + " " + dob,
                    technician,
                    room.getServiceName());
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

    public void printAll() {
        for (Appointment appointment : appointments) {
            System.out.println(appointment.toString());
        }
    }

    private void displayOfficeAppointments() {
        if(appointments.isEmpty()){
            System.out.println("The schedule calendar is empty.");
        }
        System.out.println("** List of office appointments ordered by county/date/time.");
        for (Appointment appt : appointments) {
            // SORTING ALGORITHM CALL HERE
            System.out.println(appt);
        }
        System.out.println("** end of list **");
    }

    private void displayImagingAppointments() {
        if(appointments.isEmpty()){
            System.out.println("The schedule calendar is empty.");
        }
        System.out.println("** List of radiology appointments ordered by county/date/time.");
        for (Appointment appt : appointments) {
            // SORTING ALGORITHM CALL HERE
            System.out.println(appt);
        }
        System.out.println("** end of list **");
    }

    // WHAT THEY ARE EXPECTED TO BE PAID
    private void displayProviderPayment() {
        if(appointments.isEmpty()){
            System.out.println("The schedule calendar is empty.");
        } else {
            System.out.println("** Credit amount ordered by provider. **");
            for (Provider provider : providers) {
                System.out.println(provider.getFullName() + " [credit amount: $" + provider.rate() + "]");
            }
            System.out.println("** end of list **");
        }
    }

    /**
     * Helper method to check if the command input has exactly 6 comma-separated values.
     * @param command The command input string to check.
     * @return True if the input contains exactly 6 values, false otherwise.
     */
    private boolean hasSevenValues(String command) {
        StringTokenizer st = new StringTokenizer(command, ",");
        int tokenCount = st.countTokens();

        if (tokenCount <= 6) {
            System.out.println("Missing data tokens.");
            return false;
        } else if (tokenCount > 7) {
            System.out.println("Too many data tokens.");
            return false;
        }
        return true; // Passes only if exactly 7 tokens are present
    }


    private boolean isDuplicateAppointment(Profile profile, Date appointmentDate, Timeslot timeslot) {
        for (Appointment appointment : appointments) {
            if (appointment.getDate().equals(appointmentDate) &&
                    appointment.getTimeslot().equals(timeslot) &&
                    appointment.getPatient().getProfile().equals(profile)) {
                System.out.printf("%s %s has an existing appointment at the same time slot.%n",
                        profile.getFullName(),
                        profile.getDob());
                return true;
            }
        }
        return false;
    }

    private boolean isTimeslotAvailable(Provider provider, Date appointmentDate, Timeslot timeslot) {
        for (Appointment appointment : appointments) {
            if (appointment.getDate().equals(appointmentDate) &&
                    appointment.getTimeslot().equals(timeslot) &&
                    appointment.getProvider().equals(provider)) {
                System.out.printf("%s is not available at slot %d%n",
                        provider,
                        timeslot.getSlotNumber());
                return false;
            }
        }
        return true;
    }


    private void displayBillingStatements() {
        if (appointments.isEmpty()) {
            System.out.println("The schedule calendar is empty.");
            return;
        }
        List<Patient> sortedPatients = Sort.getSortedPatients(appointments);
        if (sortedPatients.isEmpty()) {
            System.out.println("No completed appointments found.");
            return;
        }
        System.out.println("\n** Billing statement ordered by patient **");
        for (int i = 0; i < sortedPatients.size(); i++) {
            Patient patient = sortedPatients.get(i);
            if (patient == null) continue;

            double totalCharge = calculateTotalCharge(patient);
            System.out.printf("(%d) %s [amount due: $%,.2f]\n",
                    i + 1, patient.getProfile().toString(), totalCharge);
        }
        System.out.println("** end of list **");
        clearAppointmentCalendar();
    }

    private void clearAppointmentCalendar() {
        appointments.clear();
    }

    /**
     * Method to calculate the total charge for a Patient according to their visits.
     * @return total charge for all visits.
     */
    public int calculateTotalCharge(Patient patient) {
        Visit currentVisit = patient.getVisit();  // Assuming visits is a field of type Visit
        int totalCharge = 0;

        while (currentVisit != null) {
            Appointment appointment = currentVisit.getAppointment();
            Person provider = appointment.getProvider();

            // Check if the provider is a Doctor or a Technician
            if (provider instanceof Doctor) {
                Specialty specialty = ((Doctor) provider).getSpecialty();
                totalCharge += specialty.getCharge();
            } else if (provider instanceof Technician) {
                // Imaging charges depend on the technician's rate and type of radiology service
                if (appointment instanceof Imaging) {
                    int roomCharge = ((Technician) provider).rate(); // Cast provider to Technician to call rate()
                    totalCharge += roomCharge;
                }
            }

            currentVisit = currentVisit.getNext();
        }
        return totalCharge;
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
                String locationStr = st.nextToken();
                Date dateOfBirth = parseDate(dob, false);
                Location loc = Location.valueOf(locationStr.toUpperCase());

                Profile profile = new Profile(firstName, lastName, dateOfBirth); // Create a Profile object for both Technician and Doctor

                if (type.equals("D")) {
                    String specialtyStr = st.nextToken().toUpperCase();
                    Specialty specialty = Specialty.valueOf(specialtyStr);
                    String npi = st.nextToken();
                    Doctor doctor = new Doctor(profile, loc, specialty, npi);
                    providers.add(doctor);
                } else if (type.equals("T")) {
                    int rate = Integer.parseInt(st.nextToken());
                    Technician technician = new Technician(profile, loc, rate); // Use the Profile object here
                    providers.add(technician);
                    rotationList.add(technician);
                }
            }
            fileScanner.close();
        } catch (FileNotFoundException e) {
            System.out.println("Error: providers.txt file not found.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: Invalid data format in providers file - " + e.getMessage());
        }
    }

    private void displayProviders() {
        Sort.provider(providers);
        for (Provider provider : providers) {
            System.out.println(provider.toString());
        }
        System.out.println();
    }

    private void displayRotationList() {
        // Reverse the order of rotationList in-place
        reverseList(rotationList);
        // Display the list in the new reversed order
        for (int i = 0; i < rotationList.size(); i++) {
            Technician tech = rotationList.get(i);
            System.out.printf("%s (%s)", tech.getProfile().getFullName(), tech.getLocation().getCity());

            // Print the separator arrow for all but the last technician
            if (i < rotationList.size() - 1) {
                System.out.print(" --> ");
            }
        }
        System.out.println();
        System.out.println();
    }

    private void reverseList(List<Technician> rotationList) {
        int n = rotationList.size();

        // Use two-pointer technique to reverse the list in place
        for (int i = 0; i < n / 2; i++) {
            Technician temp = rotationList.get(i);
            rotationList.set(i, rotationList.get(n - 1 - i));
            rotationList.set(n - 1 - i, temp);
        }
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
            return Timeslot.fromSlotNumber(slotNumber);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(timeslotStr + " is not a valid time slot.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return null; // Return null if the slot number is invalid
        }
    }

    private Doctor parseDoctor(String providerNpi) {
        if (providerNpi.matches("\\d+")) {  // Check if providerNpi is numeric
            for (Provider provider : providers) {
                if (provider instanceof Doctor) {
                    Doctor doctor = (Doctor) provider;
                    if (doctor.getNpi().equals(providerNpi)) {
                        return doctor;  // Found the Doctor by NPI
                    }
                }
            }
            System.out.println(providerNpi + " - provider doesn't exist.");
        } else {
            System.out.println(providerNpi + " - provider doesn't exist.");  // Non-numeric NPI for a Doctor
        }
        return null;
    }

    private Technician parseTechnician(String providerService) {
        try {
            // Attempt to find a matching Radiology service
            Radiology service = Radiology.valueOf(providerService.toUpperCase());

            // Search for a Technician who can perform this Radiology service
            for (Provider provider : providers) {
                if (provider instanceof Technician) {
                    Technician technician = (Technician) provider;
                    return technician;  // Return the Technician
                }
            }
            System.out.println(service + " - technician not available for this service.");
        } catch (IllegalArgumentException e) {
            System.out.println(providerService + " - imaging service not provided.");
        }
        return null;
    }

}
