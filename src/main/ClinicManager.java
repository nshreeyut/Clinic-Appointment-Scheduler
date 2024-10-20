package main;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
import java.util.StringTokenizer;

import persons.Provider;
import persons.Technician;
import persons.Person;
import persons.Doctor;
import persons.Patient;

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
        while (true) {
            command = scanner.nextLine().trim();
            if (command.equals("Q")) {
                System.out.println("Clinic Manager terminated.");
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

        if ((cmdType.equals("D") || cmdType.equals("T"))) {
            if (hasSevenValues(command)) {
                if (cmdType.equals("D")) scheduleOfficeAppointment(st);
                else scheduleImagingAppointment(st);
            }
        } else if (cmdType.equals("C")) cancelAppointment(st);
        else if (cmdType.equals("R")) rescheduleAppointment(st);
        else if (cmdType.equals("PA") || cmdType.equals("PP") || cmdType.equals("PL")) {
            if (appointments.isEmpty()) {
                System.out.println("Schedule calendar is empty.");
            } else {
                char sortKey = cmdType.charAt(1);
                Sort.appointment(appointments, sortKey);
                System.out.println(cmdType.equals("PA") ? "\n** List of appointments, ordered by date/time/provider. **" :
                        cmdType.equals("PL") ? "\n** List of appointments, ordered by county/date/time. **" :
                                "\n** List of appointments ordered by patient/date/time **");
                printAll();
                System.out.println("** end of the list **");
            }
        } else if (cmdType.equals("PS")) displayBillingStatements();
        else if (cmdType.equals("PO") || cmdType.equals("PI")) {
            if (appointments.isEmpty()) System.out.println("Schedule calendar is empty.");
            else if (cmdType.equals("PO")) displayOfficeAppointments();
            else displayImagingAppointments();
        } else if (cmdType.equals("PC")) displayProviderPayment();
        else System.out.println("Invalid command!");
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
                return; }
            if (isDuplicateAppointment(profile, appointmentDate, timeslot)) {
                return; }
            if (!isTimeslotAvailable(provider, appointmentDate, timeslot)) {
                System.out.printf("%s is not available at slot %d%n", provider, timeslot.getSlotNumber());
                return; }
            Patient patient = new Patient(profile);
            Appointment newAppointment = new Appointment(appointmentDate, timeslot, patient, provider);
            appointments.add(newAppointment);
            Visit newVisit = new Visit(newAppointment);
            if (patient.getVisit() == null) {
                patient.setVisit(newVisit);
            } else {
                Visit currentVisit = patient.getVisit();
                while (currentVisit.getNext() != null) {
                    currentVisit = currentVisit.getNext();
                }
                currentVisit.setNext(newVisit);
            }

            System.out.printf("%s %s %s %s booked.%n",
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
                    break; }
                technicianIndex = (technicianIndex + 1) % rotationList.size();
            } while (technicianIndex != startIdx);
            if (technician == null) {
                System.out.printf("Cannot find an available technician at all locations for %s at slot %d.%n",
                        providerService.toUpperCase(), timeslot.getSlotNumber());
                return; }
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
                return; }
            Timeslot newTimeslot = parseTimeslot(tokenizer.nextToken());
            if (newTimeslot == null || oldTimeslot.equals(newTimeslot)) {
                System.out.printf("%s is already scheduled at %s %s\n", patientProfile.getFullName(), date, newTimeslot);
                return; }
            for (Appointment appt : appointments) {
                if (appt.getDate().equals(date) && appt.getTimeslot().equals(newTimeslot) &&
                        appt.getPatient().getProfile().equals(patientProfile)) {
                    System.out.printf("%s %s has an existing appointment at %s %s\n", patientProfile.getFullName(), patientProfile.getDob(), date, newTimeslot);
                    return; } }
            Provider provider = (Provider) existingAppointment.getProvider();
            if (isTimeslotBooked(date, newTimeslot, provider)) {
                System.out.printf("Provider %s has an existing appointment at %s %s\n", provider.getName(), date, newTimeslot);
                return; }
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
        if (appointments.isEmpty()) {
            System.out.println("Schedule calendar is empty.");
            return;
        }
        List<Appointment> doctorAppointments = new List<>();
        for (Appointment appt : appointments) {
            Person person = appt.getProvider();
            if (person instanceof Doctor) {
                doctorAppointments.add(appt);
            }
        }

        if (doctorAppointments.isEmpty()) {
            System.out.println("No office appointments scheduled with doctors.");
            return;
        }
        Sort.sortOfficeAppointments(doctorAppointments);
        System.out.println("\n** List of office appointments ordered by county/date/time.");
        for (Appointment appt : doctorAppointments) {
            System.out.println(appt); // Print sorted doctor appointments
        }
        System.out.println("** end of list **");
    }

    /**
     * Method that uses Sorting Algorithm from Sort Class to List Imaging Appointment.
     */
    private void displayImagingAppointments() {
        if (appointments.isEmpty()) {
            System.out.println("Schedule calendar is empty.");
            return;
        }
        List<Appointment> imagingAppointments = new List<>();
        for (Appointment appt : appointments) {
            if (appt instanceof Imaging) {
                imagingAppointments.add(appt);
            }
        }
        if (imagingAppointments.isEmpty()) {
            System.out.println("Schedule calendar is empty.");
            return;
        }
        // Sort the imaging appointments by county, date, and time
        Sort.sortImagingAppointments(imagingAppointments);
        System.out.println("\n** List of radiology appointments ordered by county/date/time.");
        for (Appointment appt : imagingAppointments) {
            System.out.println(appt);
        }
        System.out.println("** end of list **");
    }

    /**
     * Display the provider payment information, credit amount ordered by provider.
      */
    private void displayProviderPayment() {
        if (appointments.isEmpty()) {
            System.out.println("Schedule calendar is empty.");
            return; }
        Provider[] providersArray = new Provider[appointments.size()]; // Adjust the size if necessary
        int[] providerTotalCharges = new int[appointments.size()]; // Corresponding charges for providers
        int providerCount = 0;
        for (Appointment appointment : appointments) {
            Person providerPerson = appointment.getProvider();
            if (providerPerson instanceof Provider) {
                Provider provider = (Provider) providerPerson;
                int index = -1;
                for (int i = 0; i < providerCount; i++) {
                    if (providersArray[i].equals(provider)) {
                        index = i; // Found existing provider
                        break; } }
                if (index == -1) {
                    providersArray[providerCount] = provider;
                    index = providerCount;
                    providerCount++; }
                if (provider instanceof Doctor) {
                    Specialty specialty = ((Doctor) provider).getSpecialty();
                    providerTotalCharges[index] += specialty.getCharge();
                } else if (provider instanceof Technician && appointment instanceof Imaging) {
                    int technicianRate = ((Technician) provider).rate();
                    providerTotalCharges[index] += technicianRate; } } }
        Sort.sortProvidersByLastNameAndDOB(providersArray, providerTotalCharges, providerCount);
        System.out.println("\n** Credit amount ordered by provider. **");
        for (int i = 0; i < providerCount; i++) {
            System.out.printf("(%d) %s %s [credit amount: $%.2f]%n",
                    (i + 1),
                    providersArray[i].getProfile().getFullName().toUpperCase(),
                    providersArray[i].getProfile().getDob(),
                    (double) providerTotalCharges[i]); }
        System.out.println("** end of list **");
    }


    /**
     * Method to display the billing statements.
     */
    private void displayBillingStatements() {
        if (appointments.isEmpty()) {
            System.out.println("Schedule calendar is empty.");
            return; }

        System.out.println("\n** Billing statement ordered by patient. **");

        int appointmentCount = appointments.size();
        Patient[] uniquePatients = new Patient[appointmentCount];
        int[] totalCharges = new int[appointmentCount];
        int patientCount = accumulatePatientCharges(appointments, uniquePatients, totalCharges);

        Sort.sortPatientsByLastNameAndDOB(uniquePatients, totalCharges, patientCount);
        displaySortedBillingStatements(uniquePatients, totalCharges, patientCount);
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
     * Helper method to accumulate unique patients and their total charges.
     *
     * @param appointments The list of appointments.
     * @param uniquePatients Array to store unique patients.
     * @param totalCharges Array to store total charges for each patient.
     * @return The number of unique patients.
     */
    private int accumulatePatientCharges(List<Appointment> appointments, Patient[] uniquePatients, int[] totalCharges) {
        int patientCount = 0;
        for (int i = 0; i < appointments.size(); i++) {
            Appointment appointment = appointments.get(i);
            Patient patient = (Patient) appointment.getPatient();
            Provider provider = (Provider) appointment.getProvider();
            int visitCharge = provider.rate();
            boolean found = false;
            for (int j = 0; j < patientCount; j++) {
                Patient existingPatient = uniquePatients[j];
                if (existingPatient.getProfile().equals(patient.getProfile())) {
                    // Patient already exists, so add the charge to their total
                    totalCharges[j] += visitCharge;
                    found = true;
                    break;
                }
            }
            if (!found) {
                uniquePatients[patientCount] = patient;
                totalCharges[patientCount] = visitCharge;
                patientCount++;
            }
        }
        return patientCount;
    }

    /**
     * Helper method to display the sorted billing statements.
     *
     * @param uniquePatients Array of sorted patients.
     * @param totalCharges Array of total charges corresponding to each patient.
     * @param patientCount The total number of unique patients.
     */
    private void displaySortedBillingStatements(Patient[] uniquePatients, int[] totalCharges, int patientCount) {
        // Output the sorted patients with their total due
        for (int i = 0; i < patientCount; i++) {
            Patient patient = uniquePatients[i];
            int totalDue = totalCharges[i];
            System.out.printf("(%d) %s [due: $%.2f]%n", i + 1, patient.getProfile().toString(), (double) totalDue);
        }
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
                throw new IllegalArgumentException(String.format("Appointment date: %s is not a valid calendar date", dateStr));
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
                throw new IllegalArgumentException(String.format("Patient dob: %s is not a valid calendar date", dateStr));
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
