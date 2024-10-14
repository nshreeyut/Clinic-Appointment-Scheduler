package util;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class List<E> implements Iterable<E> {
    private E[] objects;
    private int size;
    private static final int INITIAL_CAPACITY = 4;

    // Constructor
    @SuppressWarnings("unchecked")
    public List() {
        objects = (E[]) new Object[INITIAL_CAPACITY]; // Initialize with capacity 4
        size = 0;
    }

    // Adds an element to the list
    public void add(E e) {
        if (size == objects.length) {
            grow();
        }
        objects[size++] = e;
    }

    // Removes an element from the list
    public void remove(E e) {
        int index = find(e);
        if (index != -1) {
            for (int i = index; i < size - 1; i++) {
                objects[i] = objects[i + 1];
            }
            objects[--size] = null; // Clear the last element
        }
    }

    // Checks if the list contains the element
    public boolean contains(E e) {
        return find(e) != -1;
    }

    // Returns the index of the element, -1 if not found
    private int find(E e) {
        for (int i = 0; i < size; i++) {
            if ((objects[i] == null && e == null) || (objects[i] != null && objects[i].equals(e))) {
                return i;
            }
        }
        return -1;
    }

    // Checks if the list is empty
    public boolean isEmpty() {
        return size == 0;
    }

    // Returns the size of the list
    public int size() {
        return size;
    }

    // Returns the element at the specified index
    public E get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        return objects[index];
    }

    // Sets the element at the specified index
    public void set(int index, E e) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        objects[index] = e;
    }

    // Returns the index of the specified element
    public int indexOf(E e) {
        return find(e);
    }

    // Iterator implementation
    @Override
    public Iterator<E> iterator() {
        return new ListIterator();
    }

    // Private method to grow the internal array
    @SuppressWarnings("unchecked")
    private void grow() {
        E[] newObjects = (E[]) new Object[objects.length * 2];
        System.arraycopy(objects, 0, newObjects, 0, size);
        objects = newObjects;
    }

    // Inner class implementing the iterator
    private class ListIterator implements Iterator<E> {
        private int currentIndex = 0;

        @Override
        public boolean hasNext() {
            return currentIndex < size;
        }

        @Override
        public E next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            return objects[currentIndex++];
        }
    }

    // Clears all elements from the list
    public void clear() {
        for (int i = 0; i < size; i++) {
            objects[i] = null; // Set each element to null
        }
        size = 0; // Reset the size to zero, effectively emptying the list
    }

}
