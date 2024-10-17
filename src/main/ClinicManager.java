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

/**
 * Main user interface class that handles all the command inputs and outputs.
 * @author Shreeyut
 * @author Andy
 */
public class ClinicManager {
    private List<Provider> providers;
    private List<Appointment> appointments;
    private List<Technician> rotationList;

    /**
     * ClinicManager Constructor
     */
    public ClinicManager() {
        providers = new List<>();
        appointments = new List<>();
        rotationList = new List<>();
        loadProviders();
        System.out.println("Providers loaded to the list.");
        displayProviders();
        System.out.println("Rotation list for the technicians.");
        displayRotationList();
    }

    /**
     * Run method that starts the whole program.
     */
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

    /**
     * Helper method for the RUN command that processes the command.
     * @param command
     */
    private void processCommand(String command) {
        if (command == null || command.trim().isEmpty()) {
            System.out.println("Invalid command!");
            return;
        }
        StringTokenizer st = new StringTokenizer(command, ",");
        String cmdType = st.nextToken();
        if (cmdType.equals("D")) {
            if (hasSevenValues(command)) {scheduleOfficeAppointment(st); }
        } else if (cmdType.equals("T")) {
            if (hasSevenValues(command)) {scheduleImagingAppointment(st); }
        } else if (cmdType.equals("C")) {cancelAppointment(st);
        } else if (cmdType.equals("R")) {rescheduleAppointment(st);
        } else if (cmdType.equals("PA") || cmdType.equals("PP") || cmdType.equals("PL")) {
            if (appointments.isEmpty()) {System.out.println("The schedule calendar is empty.");
            } else {Sort.appointment(appointments, cmdType.charAt(1));
                printAll(); }
        } else if (cmdType.equals("PS")) {displayBillingStatements();
        } else if (cmdType.equals("PO") || cmdType.equals("PI")) {
            if (appointments.isEmpty()) {
                System.out.println("The schedule calendar is empty.");
            } else {
                if (cmdType.equals("PO"))
                    displayOfficeAppointments();
                else displayImagingAppointments(); }
        } else if (cmdType.equals("PC")) {displayProviderPayment();
        } else {System.out.println("Invalid command!"); }
    }

    /**
     * Method that helps schedule all office appointments.
     * @param st String that is passed in.
     */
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
                System.out.printf("%s is not available at slot %d%n",
                        provider,
                        timeslot.getSlotNumber());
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

    /**
     * Method that helps schedule all imaging appointment
     * @param st String Passed in.
     */
    private void scheduleImagingAppointment(StringTokenizer st) {
        try {
            Date appointmentDate = parseDate(st.nextToken(), true);
            Timeslot timeslot = parseTimeslot(st.nextToken());
            if (timeslot == null) return;
            Profile profile = new Profile(st.nextToken(), st.nextToken(), parseDate(st.nextToken(), false));
            String providerService = st.nextToken();
            Radiology room;
            try {
                room = Radiology.valueOf(providerService.toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println(providerService + " - imaging service not provided.");
                return;
            }
            if (isDuplicateAppointment(profile, appointmentDate, timeslot)) return;
            Technician technician = null;
            int startIdx = technicianIndex;
            do {
                Technician currentTech = rotationList.get(technicianIndex);
                if (isTimeslotAvailable(currentTech, appointmentDate, timeslot) &&
                        isRoomAvailableAtLocation(appointmentDate, timeslot, currentTech, room, appointments)) {
                    technician = currentTech;
                    technicianIndex = (technicianIndex + 1) % rotationList.size();
                    break;
                }
                technicianIndex = (technicianIndex + 1) % rotationList.size();
            } while (technicianIndex != startIdx);

            if (technician == null) {
                System.out.printf("Cannot find an available technician at all locations for %s at slot %d.%n",
                        providerService.toUpperCase(), timeslot.getSlotNumber());
                return;
            }

            Imaging newImagingAppointment = new Imaging(appointmentDate, timeslot, new Patient(profile), technician, room);
            Visit visit = new Visit(newImagingAppointment);
            Patient patient = new Patient(profile, visit);
            newImagingAppointment.setPatient(patient);
            appointments.add(newImagingAppointment);

            System.out.printf("%s %s %s %s[%s] booked.\n", appointmentDate, timeslot,
                    profile.getFullName() + " " + profile.getDob(), technician, room.getServiceName());
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    } private int technicianIndex = 0;

    /**
     * Method that helps cancel and remove an appointment from the List.
     * @param tokenizer Passed in Tokenizer.
     */
    private void cancelAppointment(StringTokenizer tokenizer) {
        if (tokenizer.countTokens() < 5) {
            System.out.println("Missing data tokens.");
            return;
        }

        try {
            Date date = parseDate(tokenizer.nextToken(), true);
            Timeslot timeslot = parseTimeslot(tokenizer.nextToken());
            String firstName = tokenizer.nextToken();
            String lastName = tokenizer.nextToken();
            Date dob = parseDate(tokenizer.nextToken(), false);
            Profile patientProfile = new Profile(firstName, lastName, dob);
            Appointment appointmentToCancel = null;
            for (int i = 0; i < appointments.size(); i++) {
                Appointment appointment = appointments.get(i);
                if (appointment.getDate().equals(date) &&
                        appointment.getTimeslot().equals(timeslot) &&
                        appointment.getPatient().getProfile().equals(patientProfile)) {
                    appointmentToCancel = appointment;
                    break;
                }
            }
            if (appointmentToCancel != null && appointments.contains(appointmentToCancel)) {
                appointments.remove(appointmentToCancel);
                System.out.printf("%s %s %s %s - appointment has been canceled.\n", date, timeslot, firstName + " " + lastName, dob);
            } else {
                System.out.printf("%s %s %s %s - appointment does not exist.\n", date, timeslot, firstName + " " + lastName, dob);
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    /**
     * Method that helps reschedule an appointment from the List.
     * @param tokenizer Passed in tokenizer.
     */
    private void rescheduleAppointment(StringTokenizer tokenizer) {
        if (tokenizer.countTokens() < 6) {
            System.out.println("Missing data tokens.");
            return;
        }
        try {
            Date date = parseDate(tokenizer.nextToken(), true);
            Timeslot oldTimeslot = parseTimeslot(tokenizer.nextToken());
            Profile patientProfile = new Profile(tokenizer.nextToken(), tokenizer.nextToken(), parseDate(tokenizer.nextToken(), false));
            Appointment existingAppointment = findAppointmentWithoutProvider(date, oldTimeslot, patientProfile);
            if (existingAppointment == null) {
                System.out.printf("%s %s %s %s does not exist.\n", date, oldTimeslot, patientProfile.getFullName(), patientProfile.getDob());
                return;
            }
            Timeslot newTimeslot = parseTimeslot(tokenizer.nextToken());
            if (newTimeslot == null || oldTimeslot.equals(newTimeslot)) {
                System.out.printf("%s is already scheduled at %s %s\n", patientProfile.getFullName(), date, newTimeslot);
                return;
            }
            for (Appointment appt : appointments) {
                if (appt.getDate().equals(date) && appt.getTimeslot().equals(newTimeslot) &&
                        appt.getPatient().getProfile().equals(patientProfile)) {
                    System.out.printf("%s has an existing appointment at %s %s\n", patientProfile.getFullName(), date, newTimeslot);
                    return;
                }
            }
            Provider provider = (Provider) existingAppointment.getProvider();
            if (isTimeslotBooked(date, newTimeslot, provider)) {
                System.out.printf("Provider %s has an existing appointment at %s %s\n", provider.getName(), date, newTimeslot);
                return;
            }
            appointments.remove(existingAppointment);
            appointments.add(new Appointment(date, newTimeslot, existingAppointment.getPatient(), provider));
            System.out.printf("Rescheduled to %s %s %s %s %s\n", date, newTimeslot, patientProfile.getFullName(), patientProfile.getDob(), provider);

        } catch (Exception e) {
            System.out.println("Error during rescheduling: " + e.getMessage());
        }
    }

    /**
     * Method that uses Sorting Algorithm from Sort class to List office Appointments.
     */
    private void displayOfficeAppointments() {
        if(appointments.isEmpty()){
            System.out.println("The schedule calendar is empty.");
        }
        System.out.println("** List of office appointments ordered by county/date/time.");
        for (Appointment appt : appointments) {
            Sort.sortOfficeAppointments(appointments); // Sort the appointments by county, date, time
            System.out.println(appt);
        }
        System.out.println("** end of list **");
    }

    /**
     * Method that uses Sorting Algorithm from Sort Class to List Imaging Appointment.
     */
    private void displayImagingAppointments() {
        if (appointments.isEmpty()) {
            System.out.println("The schedule calendar is empty.");
            return;
        }
        List<Appointment> imagingAppointments = new List<>();
        for (Appointment appt : appointments) {
            if (appt instanceof Imaging) {
                imagingAppointments.add(appt);
            }
        }
        if (imagingAppointments.isEmpty()) {
            System.out.println("The schedule calendar is empty.");
            return;
        }
        Sort.sortImagingAppointments(imagingAppointments);
        System.out.println("** List of radiology appointments ordered by county/date/time.");
        for (Appointment appt : imagingAppointments) {
            System.out.println(appt);
        }
        System.out.println("** end of list **");
    }


    /**
     * Display the provider payment information, credit amount ordered by provider.
      */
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
     * Print Billing statements for Patient.
     */
    private void displayBillingStatements() {
        if (appointments.isEmpty()) {
            System.out.println("The schedule calendar is empty.");
            return;
        }
        List<Patient> sortedPatients = Sort.getSortedPatients(appointments);
        if (sortedPatients.isEmpty()) {
            System.out.println("The schedule calendar is empty.");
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

    /**
     * Method that helps print All the appointment from a passed in List.
     */
    public void printAll() {
        for (Appointment appointment : appointments) {
            System.out.println(appointment.toString());
        }
    }

    /**
     * Helper method to check if the command input has exactly 7 comma-separated values.
     * @param command The command input string to check.
     * @return True if the input contains exactly 7 values, false otherwise.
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

    /**
     * Method that checks for a duplicate appointment.
     * @param profile Passed in profile
     * @param appointmentDate Passed in Appointment date.
     * @param timeslot Passed in timeslot of the appointment.
     * @return Ture or False
     */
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

    /**
     * Checks if a given timeslot is available for a specified provider on a particular date.
     *
     * @param provider       the provider to check availability for
     * @param appointmentDate the date of the appointment
     * @param timeslot       the timeslot of the appointment
     * @return true if the timeslot is available for the provider on the given date, false otherwise
     */
    private boolean isTimeslotAvailable(Provider provider, Date appointmentDate, Timeslot timeslot) {
        for (Appointment appointment : appointments) {
            if (appointment.getDate().equals(appointmentDate) &&
                    appointment.getTimeslot().equals(timeslot) &&
                    appointment.getProvider().equals(provider)) {
                return false; // Only return false, no print statement
            }
        }
        return true;
    }

    /**
     * Checks if a radiology room is available at a technician's location on a specified date and timeslot.
     *
     * @param appointmentDate the date of the appointment
     * @param timeslot       the timeslot of the appointment
     * @param technician     the technician associated with the appointment
     * @param room           the radiology room to check availability for
     * @param appointments   the list of existing appointments
     * @return true if the room is available at the location, false otherwise
     */
    private boolean isRoomAvailableAtLocation(Date appointmentDate, Timeslot timeslot, Technician technician, Radiology room, List<Appointment> appointments) {
        for (Appointment appointment : appointments) {
            // Check if the appointment is of type Imaging
            if (appointment instanceof Imaging) {
                Imaging imagingAppointment = (Imaging) appointment;

                // Cast getProvider() to Provider to access getLocation()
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

    /**
     * Finds an appointment by date, timeslot, and patient profile without requiring a provider.
     *
     * @param date           the date of the appointment
     * @param timeslot       the timeslot of the appointment
     * @param patientProfile the profile of the patient
     * @return the appointment if found, null otherwise
     */
    private Appointment findAppointmentWithoutProvider(Date date, Timeslot timeslot, Profile patientProfile) {
        for (Appointment appointment : appointments) {
            if (appointment.getDate().equals(date) &&
                    appointment.getTimeslot().equals(timeslot) &&
                    appointment.getPatient().getProfile().equals(patientProfile)) {
                return appointment;
            }
        }
        return null; // Return null if no matching appointment is found
    }

    /**
     * Checks if a timeslot is booked by a specified provider on a particular date, and prints availability status.
     *
     * @param date      the date of the timeslot
     * @param timeslot  the timeslot to check
     * @param provider  the provider associated with the timeslot
     * @return true if the timeslot is booked by the provider, false otherwise
     */
    private boolean isTimeslotBooked(Date date, Timeslot timeslot, Provider provider) {
        for (Appointment appointment : appointments) {
            if (appointment.getDate().equals(date) &&
                    appointment.getTimeslot().equals(timeslot) &&
                    appointment.getProvider().equals(provider)) {
                System.out.printf("%s is not available at slot %d%n", provider.getName(), timeslot.getSlotNumber());
                return true; // Timeslot is already booked by the provider
            }
        }
        return false; // Timeslot is available
    }

    /**
     * Clears all appointments from the calendar.
     */
    private void clearAppointmentCalendar() {
        appointments.clear();
    }

    /**
     * Calculates the total charge for all appointments associated with a patient.
     *
     * @param patient the patient whose appointments are to be totaled
     * @return the total charge for the patient's appointments
     */
    private int calculateTotalCharge(Patient patient) {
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

    /**
     * Loads providers from a text file and adds them to the provider list.
     */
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

    /**
     * Displays the list of providers, sorted according to specific criteria.
     */
    private void displayProviders() {
        Sort.provider(providers);
        for (Provider provider : providers) {
            System.out.println(provider.toString());
        }
        System.out.println();
    }

    /**
     * Displays the rotation list of technicians, in reverse order, with formatted output.
     */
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

    /**
     * Reverses the order of the technicians in the rotation list.
     *
     * @param rotationList the list of technicians to be reversed
     */
    private void reverseList(List<Technician> rotationList) {
        int n = rotationList.size();
        for (int i = 0; i < n / 2; i++) {
            Technician temp = rotationList.get(i);
            rotationList.set(i, rotationList.get(n - 1 - i));
            rotationList.set(n - 1 - i, temp);
        }
    }

    /**
     * Parses a date string and creates a Date object, validating its format and logical constraints.
     *
     * @param dateStr           the date string to parse
     * @param isAppointmentDate a flag indicating if the date is for an appointment (applies specific validations)
     * @return the Date object created from the string
     * @throws IllegalArgumentException if the date format is invalid or fails other logical constraints
     */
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

    /**
     * Parses a timeslot string and creates a Timeslot object, validating its range.
     *
     * @param timeslotStr the string representation of the timeslot
     * @return the Timeslot object created from the string, or null if invalid
     */
    private Timeslot parseTimeslot(String timeslotStr) {
        try {
            int slotNumber = Integer.parseInt(timeslotStr);
            if (slotNumber < 1 || slotNumber > 12) {
                System.out.println(slotNumber + " is not a valid time slot.");
                return null;
            }
            return Timeslot.fromSlotNumber(slotNumber);
        } catch (NumberFormatException e) {
            System.out.println(timeslotStr + " is not a valid time slot.");
            return null;
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return null;
        }
    }

    /**
     * Finds a Doctor by their NPI number from the list of providers.
     *
     * @param providerNpi the NPI number of the doctor
     * @return the Doctor object if found, null otherwise
     */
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

}
