package util;

import main.*;
import persons.*;
import java.util.Iterator;

public class Sort {

    public static void appointment(List<Appointment> list, char key) {
        switch (key) {
            case 'P':
                sortByPatient(list);
                break;
            case 'L':
                sortByLocation(list);
                break;
            case 'A':
                sortByAppointment(list);
                break;

            default:
                throw new IllegalArgumentException("Invalid sort key: " + key);
        }
    }

    public static void provider(List<Provider> list) {
        boolean swapped;
        int n = list.size();
        // Bubble Sort Algorithm
        do {
            swapped = false;
            // Iterate through the list
            for (int i = 0; i < n - 1; i++) {
                Provider current = list.get(i);
                Provider next = list.get(i + 1);
                // Compare profiles of the current and next provider
                int comparisonResult = current.getProfile().compareTo(next.getProfile());
                // Swap if the current element is "greater" than the next element
                if (comparisonResult > 0) {
                    list.set(i, next);
                    list.set(i + 1, current);
                    swapped = true;
                }
            }
            n--;  // Reduce the range to check since the last element in each pass is sorted
        } while (swapped);
    }

//    public static void sortTechnicians(List<Technician> technicians) {
//        boolean swapped;
//        int n = technicians.size();
//
//        // Bubble Sort
//        do {
//            swapped = false;
//            for (int i = 0; i < n - 1; i++) {
//                Technician current = technicians.get(i);
//                Technician next = technicians.get(i + 1);
//
//                // Primary sorting by City Name
//                int comparisonResult = current.getLocation().getCity().compareToIgnoreCase(next.getLocation().getCity());
//
//                // Secondary sorting by County if City names are the same
//                if (comparisonResult == 0) {
//                    comparisonResult = current.getLocation().getCounty().compareToIgnoreCase(next.getLocation().getCounty());
//
//                    // Tertiary sorting by Date of Birth if locations are also the same
//                    if (comparisonResult == 0) {
//                        comparisonResult = current.getProfile().getDob().compareTo(next.getProfile().getDob());
//
//                        // Final sorting by Last Name if Date of Birth is also the same
//                        if (comparisonResult == 0) {
//                            comparisonResult = current.getProfile().getLname().compareToIgnoreCase(next.getProfile().getLname());
//                        }
//                    }
//                }
//
//                // Swap if the current element is "greater" than the next element
//                if (comparisonResult > 0) {
//                    technicians.set(i, next);
//                    technicians.set(i + 1, current);
//                    swapped = true;
//                }
//            }
//            n--;  // Reduce the range to check since the last element in each pass is sorted
//        } while (swapped);
//    }

    public static void sortPatientsByLastNameAndDOB(Patient[] patientsArray, int[] patientTotalCharges, int count) {
        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - i - 1; j++) {
                Patient patient1 = patientsArray[j];
                Patient patient2 = patientsArray[j + 1];

                // Compare by last name (case-insensitive)
                int comparisonResult = patient1.getProfile().getLname().compareToIgnoreCase(patient2.getProfile().getLname());

                // If last names are the same, compare by DOB
                if (comparisonResult == 0) {
                    comparisonResult = patient1.getProfile().getDob().compareTo(patient2.getProfile().getDob());
                }

                // Swap if necessary
                if (comparisonResult > 0) {
                    // Swap patients
                    Patient tempPatient = patientsArray[j];
                    patientsArray[j] = patientsArray[j + 1];
                    patientsArray[j + 1] = tempPatient;

                    // Swap corresponding charges (int)
                    int tempCharge = patientTotalCharges[j];
                    patientTotalCharges[j] = patientTotalCharges[j + 1];
                    patientTotalCharges[j + 1] = tempCharge;
                }
            }
        }
    }



    public static List<Patient> getSortedPatients(List<Appointment> appointments) {
        // Create a List to store unique patients
        List<Patient> patients = new List<>(); // Assuming 'List' is the correct non-ArrayList collection used

        // Add each patient from the appointments to the patients list
        for (Appointment appt : appointments) {
            Person person = appt.getPatient();
            if (person instanceof Patient) {
                Patient patient = (Patient) person;

                // Check if this patient is already in the list
                boolean exists = false;
                for (Patient p : patients) {
                    if (p.equals(patient)) {
                        exists = true;
                        break;
                    }
                }
                // Add only if not already in the list
                if (!exists) {
                    patients.add(patient);
                }
            }
        }

        // Now we sort the patients by last name, first name, and date of birth
        for (int i = 0; i < patients.size() - 1; i++) {
            for (int j = 0; j < patients.size() - i - 1; j++) {
                Patient p1 = patients.get(j);
                Patient p2 = patients.get(j + 1);

                // Compare by last name first
                int comparison = p1.getProfile().getLname().compareToIgnoreCase(p2.getProfile().getLname());

                if (comparison == 0) {
                    // If last names are the same, compare by first name
                    comparison = p1.getProfile().getFname().compareToIgnoreCase(p2.getProfile().getFname());

                    if (comparison == 0) {
                        // If first names are also the same, compare by date of birth
                        comparison = p1.getProfile().getDob().compareTo(p2.getProfile().getDob());
                    }
                }

                // Swap if necessary
                if (comparison > 0) {
                    Patient temp = patients.get(j);
                    patients.set(j, patients.get(j + 1));
                    patients.set(j + 1, temp);
                }
            }
        }

        return patients;
    }

    public static void sortProvidersByLastNameAndDOB(Provider[] providersArray, int[] providerTotalCharges, int providerCount) {
        // Bubble sort to sort providers by last name, then by date of birth
        for (int i = 0; i < providerCount - 1; i++) {
            for (int j = 0; j < providerCount - i - 1; j++) {
                String lastName1 = providersArray[j].getProfile().getLname();
                String lastName2 = providersArray[j + 1].getProfile().getLname();

                // Primary comparison by last name
                int comparisonResult = lastName1.compareToIgnoreCase(lastName2);

                // If last names are the same, compare by date of birth
                if (comparisonResult == 0) {
                    Date dob1 = providersArray[j].getProfile().getDob();
                    Date dob2 = providersArray[j + 1].getProfile().getDob();
                    comparisonResult = dob1.compareTo(dob2);
                }

                // If the first provider should come after the second, swap them
                if (comparisonResult > 0) {
                    // Swap providers
                    Provider tempProvider = providersArray[j];
                    providersArray[j] = providersArray[j + 1];
                    providersArray[j + 1] = tempProvider;

                    // Swap corresponding total charges
                    int tempCharge = providerTotalCharges[j];
                    providerTotalCharges[j] = providerTotalCharges[j + 1];
                    providerTotalCharges[j + 1] = tempCharge;
                }
            }
        }
    }



    private static void sortByPatient(List<Appointment> appointments) {
        for (int i = 0; i < appointments.size() - 1; i++) {
            for (int j = 0; j < appointments.size() - i - 1; j++) {
                Person patient1 = appointments.get(j).getPatient();
                Person patient2 = appointments.get(j + 1).getPatient();

                int comparisonResult = patient1.compareTo(patient2);

                // If patients are identical, compare appointment date and time
                if (comparisonResult == 0) {
                    // Compare appointment dates
                    comparisonResult = appointments.get(j).getDate().compareTo(appointments.get(j + 1).getDate());

                    if (comparisonResult == 0) {
                        // Compare timeslots if dates are the same
                        comparisonResult = appointments.get(j).getTimeslot().compareTo(appointments.get(j + 1).getTimeslot());
                    }
                }

                // Swap if the current element is "greater" than the next element
                if (comparisonResult > 0) {
                    Appointment temp = appointments.get(j);
                    appointments.set(j, appointments.get(j + 1));
                    appointments.set(j + 1, temp);
                }
            }
        }
    }
    private static void sortByLocation(List<Appointment> appointments) {
        for (int i = 0; i < appointments.size() - 1; i++) {
            for (int j = 0; j < appointments.size() - i - 1; j++) {
                Provider provider1 = (Provider) appointments.get(j).getProvider();
                Provider provider2 = (Provider) appointments.get(j + 1).getProvider();

                String county1 = provider1.getLocation().getCounty();
                String county2 = provider2.getLocation().getCounty();

                int comparisonResult = county1.compareToIgnoreCase(county2);

                if (comparisonResult == 0) {
                    comparisonResult = appointments.get(j).getDate().compareTo(appointments.get(j + 1).getDate());

                    if (comparisonResult == 0) {
                        comparisonResult = appointments.get(j).getTimeslot().compareTo(appointments.get(j + 1).getTimeslot());
                    }
                }

                if (comparisonResult > 0) {
                    Appointment temp = appointments.get(j);
                    appointments.set(j, appointments.get(j + 1));
                    appointments.set(j + 1, temp);
                }
            }
        }
    }
    private static void sortByAppointment(List<Appointment> appointments) {
        for (int i = 0; i < appointments.size() - 1; i++) {
            for (int j = 0; j < appointments.size() - i - 1; j++) {
                Appointment app1 = appointments.get(j);
                Appointment app2 = appointments.get(j + 1);

                // Primary comparison by date
                int comparisonResult = app1.getDate().compareTo(app2.getDate());

                if (comparisonResult == 0) {
                    // Secondary comparison by timeslot
                    comparisonResult = app1.getTimeslot().compareTo(app2.getTimeslot());

                    if (comparisonResult == 0) {
                        // Tertiary comparison by provider's first name
                        Provider provider1 = (Provider) app1.getProvider();
                        Provider provider2 = (Provider) app2.getProvider();

                        // Assuming Provider class has a getFirstName() method
                        String providerFirstName1 = provider1.getProfile().getLname();
                        String providerFirstName2 = provider2.getProfile().getLname();

                        // Compare the provider's first name
                        comparisonResult = providerFirstName1.compareToIgnoreCase(providerFirstName2);
                    }
                }

                // Swap if the current appointment should come after the next one
                if (comparisonResult > 0) {
                    appointments.set(j, app2);
                    appointments.set(j + 1, app1);
                }
            }
        }
    }

    public static void sortOfficeAppointments(List<Appointment> appointments) {
        for (int i = 0; i < appointments.size() - 1; i++) {
            for (int j = 0; j < appointments.size() - i - 1; j++) {
                Appointment app1 = appointments.get(j);
                Appointment app2 = appointments.get(j + 1);

                // Get the providers as Person objects
                Person person1 = app1.getProvider();
                Person person2 = app2.getProvider();

                // Skip comparison if either is not a Doctor
                if (!(person1 instanceof Doctor) || !(person2 instanceof Doctor)) {
                    continue;
                }

                // Cast to Doctor
                Doctor doctor1 = (Doctor) person1;
                Doctor doctor2 = (Doctor) person2;

                // Primary comparison by county (case-insensitive)
                int comparisonResult = doctor1.getLocation().getCounty()
                        .compareToIgnoreCase(doctor2.getLocation().getCounty());

                // If counties are the same, compare dates
                if (comparisonResult == 0) {
                    comparisonResult = app1.getDate().compareTo(app2.getDate());

                    // If dates are the same, compare timeslots
                    if (comparisonResult == 0) {
                        comparisonResult = app1.getTimeslot().compareTo(app2.getTimeslot());
                    }
                }

                // Swap if necessary
                if (comparisonResult > 0) {
                    appointments.set(j, app2);
                    appointments.set(j + 1, app1);
                }
            }
        }
    }



    public static void sortProvidersByName(String[] providerNames, int[] providerCredits) {
        int providerCount = providerNames.length;

        // Bubble sort by provider names, and sort corresponding credits
        for (int i = 0; i < providerCount - 1; i++) {
            for (int j = 0; j < providerCount - i - 1; j++) {
                if (providerNames[j].compareToIgnoreCase(providerNames[j + 1]) > 0) {
                    // Swap names
                    String tempName = providerNames[j];
                    providerNames[j] = providerNames[j + 1];
                    providerNames[j + 1] = tempName;

                    // Swap corresponding credits
                    int tempCredit = providerCredits[j];
                    providerCredits[j] = providerCredits[j + 1];
                    providerCredits[j + 1] = tempCredit;
                }
            }
        }
    }
    public static void sortImagingAppointments(List<Appointment> appointments) {
        for (int i = 0; i < appointments.size() - 1; i++) {
            for (int j = 0; j < appointments.size() - i - 1; j++) {
                Appointment app1 = appointments.get(j);
                Appointment app2 = appointments.get(j + 1);

                // Cast the provider to access location details
                Provider provider1 = (Provider) app1.getProvider();
                Provider provider2 = (Provider) app2.getProvider();

                // Primary sorting criterion: Compare by county (case-insensitive)
                int comparisonResult = provider1.getLocation().getCounty()
                        .compareToIgnoreCase(provider2.getLocation().getCounty());

                // If counties are the same, compare dates
                if (comparisonResult == 0) {
                    comparisonResult = app1.getDate().compareTo(app2.getDate());

                    // If dates are the same, compare by timeslot
                    if (comparisonResult == 0) {
                        comparisonResult = app1.getTimeslot().compareTo(app2.getTimeslot());

                        // If timeslots are the same, compare by technician's first name
                        if (comparisonResult == 0) {
                            comparisonResult = ((Technician) provider1).getProfile().getFname()
                                    .compareToIgnoreCase(((Technician) provider2).getProfile().getFname());
                        }
                    }
                }

                // Swap if necessary
                if (comparisonResult > 0) {
                    appointments.set(j, app2);
                    appointments.set(j + 1, app1);
                }
            }
        }
    }















}