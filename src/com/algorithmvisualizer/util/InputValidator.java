package com.algorithmvisualizer.util;

public class InputValidator {

    public static int[] validateAndParse(String input) throws IllegalArgumentException {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Input cannot be empty. Please enter comma-separated integers.");
        }

        String[] parts = input.trim().split("[,\\s]+");
        if (parts.length < 2) {
            throw new IllegalArgumentException("Please enter at least 2 numbers separated by commas.");
        }
        if (parts.length > 20) {
            throw new IllegalArgumentException("Please enter at most 20 numbers for clear visualization.");
        }

        int[] array = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                array[i] = Integer.parseInt(parts[i].trim());
                if (array[i] < 1 || array[i] > 999) {
                    throw new IllegalArgumentException("Values must be between 1 and 999.");
                }
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("'" + parts[i].trim() + "' is not a valid integer.");
            }
        }
        return array;
    }

    public static int validateTarget(String input, int[] array) throws IllegalArgumentException {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a target value to search for.");
        }
        try {
            return Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Target must be a valid integer.");
        }
    }
}
