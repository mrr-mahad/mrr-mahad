package com.algorithmvisualizer.algorithms;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BinarySearch extends Algorithm {

    public BinarySearch() {
        this.name = "Binary Search";
        this.description = "Efficiently searches a sorted array by repeatedly halving the search range until the target is found.";
        this.timeComplexity = "O(log n)";
        this.spaceComplexity = "O(1)";
    }

    @Override
    public List<AlgorithmStep> generateSteps(int[] array) {
        return generateSteps(array, -1);
    }

    @Override
    public List<AlgorithmStep> generateSteps(int[] array, int target) {
        List<AlgorithmStep> steps = new ArrayList<>();
        int[] arr = Arrays.copyOf(array, array.length);
        // Ensure sorted for binary search
        Arrays.sort(arr);

        int low = 0, high = arr.length - 1;
        int comparisons = 0;

        while (low <= high) {
            int mid = (low + high) / 2;
            comparisons++;

            AlgorithmStep rangeStep = new AlgorithmStep(arr, new int[]{low, mid, high},
                    AlgorithmStep.StepType.SEARCH_RANGE,
                    "Search range: [" + low + ".." + high + "], Mid index=" + mid + ", arr[mid]=" + arr[mid],
                    comparisons, 0);
            rangeStep.setSearchRange(low, high, mid);
            rangeStep.setTarget(target);
            steps.add(rangeStep);

            if (arr[mid] == target) {
                AlgorithmStep found = new AlgorithmStep(arr, new int[]{mid},
                        AlgorithmStep.StepType.FOUND,
                        "Found target " + target + " at index " + mid + "!",
                        comparisons, 0);
                found.setSearchRange(low, high, mid);
                found.setTarget(target);
                steps.add(found);
                return steps;
            } else if (arr[mid] < target) {
                AlgorithmStep step = new AlgorithmStep(arr, new int[]{mid},
                        AlgorithmStep.StepType.COMPARE,
                        "arr[" + mid + "]=" + arr[mid] + " < " + target + " → search RIGHT half",
                        comparisons, 0);
                step.setSearchRange(low, high, mid);
                step.setTarget(target);
                steps.add(step);
                low = mid + 1;
            } else {
                AlgorithmStep step = new AlgorithmStep(arr, new int[]{mid},
                        AlgorithmStep.StepType.COMPARE,
                        "arr[" + mid + "]=" + arr[mid] + " > " + target + " → search LEFT half",
                        comparisons, 0);
                step.setSearchRange(low, high, mid);
                step.setTarget(target);
                steps.add(step);
                high = mid - 1;
            }
        }

        AlgorithmStep notFound = new AlgorithmStep(arr, new int[]{},
                AlgorithmStep.StepType.NOT_FOUND,
                "Target " + target + " not found in array.",
                comparisons, 0);
        notFound.setTarget(target);
        steps.add(notFound);
        return steps;
    }
}
