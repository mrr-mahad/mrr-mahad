package com.algorithmvisualizer.algorithms;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SelectionSort extends Algorithm {

    public SelectionSort() {
        this.name = "Selection Sort";
        this.description = "Divides the array into sorted and unsorted regions, repeatedly finding the minimum element from the unsorted region.";
        this.timeComplexity = "O(n²)";
        this.spaceComplexity = "O(1)";
    }

    @Override
    public List<AlgorithmStep> generateSteps(int[] array) {
        List<AlgorithmStep> steps = new ArrayList<>();
        int[] arr = Arrays.copyOf(array, array.length);
        int n = arr.length;
        int comparisons = 0;
        int swaps = 0;

        for (int i = 0; i < n - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < n; j++) {
                comparisons++;
                steps.add(new AlgorithmStep(arr, new int[]{minIdx, j},
                        AlgorithmStep.StepType.COMPARE,
                        "Comparing arr[" + j + "]=" + arr[j] + " with current min arr[" + minIdx + "]=" + arr[minIdx],
                        comparisons, swaps));
                if (arr[j] < arr[minIdx]) {
                    minIdx = j;
                    steps.add(new AlgorithmStep(arr, new int[]{minIdx},
                            AlgorithmStep.StepType.MIN_FOUND,
                            "New minimum found: arr[" + minIdx + "]=" + arr[minIdx],
                            comparisons, swaps));
                }
            }
            if (minIdx != i) {
                int temp = arr[minIdx];
                arr[minIdx] = arr[i];
                arr[i] = temp;
                swaps++;
                steps.add(new AlgorithmStep(arr, new int[]{i, minIdx},
                        AlgorithmStep.StepType.SWAP,
                        "Swapping minimum " + arr[i] + " to position " + i,
                        comparisons, swaps));
            }
            steps.add(new AlgorithmStep(arr, new int[]{i},
                    AlgorithmStep.StepType.SORTED,
                    "Position " + i + " is sorted with value " + arr[i],
                    comparisons, swaps));
        }
        steps.add(new AlgorithmStep(arr, new int[]{},
                AlgorithmStep.StepType.SORTED, "Array is fully sorted!", comparisons, swaps));
        return steps;
    }

    @Override
    public List<AlgorithmStep> generateSteps(int[] array, int target) {
        return generateSteps(array);
    }
}
