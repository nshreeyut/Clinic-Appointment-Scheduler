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
                        // Tertiary comparison by provider name, regardless of provider type
                        Provider provider1 = (Provider) app1.getProvider();
                        Provider provider2 = (Provider) app2.getProvider();

                        // Using provider names for comparison
                        String providerName1 = provider1.getName();
                        String providerName2 = provider2.getName();
                        comparisonResult = providerName1.compareToIgnoreCase(providerName2);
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

                // Cast providers to access location details
                Provider provider1 = (Provider) app1.getProvider();
                Provider provider2 = (Provider) app2.getProvider();

                // Primary sort by county
                int comparisonResult = provider1.getLocation().getCounty()
                        .compareToIgnoreCase(provider2.getLocation().getCounty());

                // If counties are the same, sort by date
                if (comparisonResult == 0) {
                    comparisonResult = app1.getDate().compareTo(app2.getDate());

                    // If dates are also the same, sort by timeslot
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
    public static void sortImagingAppointments(List<Appointment> appointments) {
        for (int i = 0; i < appointments.size() - 1; i++) {
            for (int j = 0; j < appointments.size() - i - 1; j++) {
                Appointment app1 = appointments.get(j);
                Appointment app2 = appointments.get(j + 1);

                // Cast the provider to access location details
                Provider provider1 = (Provider) app1.getProvider();
                Provider provider2 = (Provider) app2.getProvider();

                // Primary comparison by county
                int comparisonResult = provider1.getLocation().getCounty()
                        .compareToIgnoreCase(provider2.getLocation().getCounty());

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


    public static List<Patient> getSortedPatients(List<Appointment> appointments) {
        List<Patient> patients = new List<>();

        // Extract patients from appointments
        for (int i = 0; i < appointments.size(); i++) {
            Person person = appointments.get(i).getPatient();

            if (person instanceof Patient) {
                patients.add((Patient) person);
            }
        }
        // Sort the patients by profile
        boolean swapped;
        int n = patients.size();
        do {
            swapped = false;
            for (int i = 0; i < n - 1; i++) {
                Patient current = patients.get(i);
                Patient next = patients.get(i + 1);
                // Compare based on profile (you can customize this to other criteria if needed)
                int comparisonResult = current.getProfile().compareTo(next.getProfile());

                if (comparisonResult > 0) {
                    // Swap if the current element is greater than the next element
                    patients.set(i, next);
                    patients.set(i + 1, current);
                    swapped = true;
                }
            }
            n--; // Reduce the range to check since the last element in each pass is sorted
        } while (swapped);

        return patients;
    }
















}