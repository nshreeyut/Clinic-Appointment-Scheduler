package util;

import main.*;
import persons.*;

import java.util.Iterator;

public class Sort {

    public static void appointment(List<Appointment> list, char key) {
        for (int i = 0; i < list.size(); i++) {
            for (int j = i + 1; j < list.size(); j++) {
                if (list.get(i).compareTo(list.get(j)) > 0) {
                    list temp = list.get(i);
                    list.set(i, list.get(j));
                    list.set(j, temp);
                }
            }
        }
    }

    public static void provider(List<Provider> list) {
        boolean swapped;
        do {
            swapped = false;
            Iterator<Provider> iter = list.iterator();
            Provider current = iter.next();  // Start with the first provider

            while (iter.hasNext()) {
                Provider next = iter.next();  // The next provider in the list

                // Compare profiles of the current and next provider
                int comparisonResult = current.getProfile().compareTo(next.getProfile());

                // Swap if the current element is "greater" than the next element
                if (comparisonResult > 0) {
                    // Perform the swap within the List (swap current and next)
                    int currentIndex = list.indexOf(current);
                    int nextIndex = list.indexOf(next);

                    Provider temp = list.get(currentIndex);
                    list.set(currentIndex, list.get(nextIndex));
                    list.set(nextIndex, temp);

                    swapped = true;
                }

                // Move to the next pair of providers
                current = next;
            }
        } while (swapped);
    }

}
