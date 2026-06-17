package com.algorithmvisualizer.algorithms;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BubbleSort extends Algorithm {

    public BubbleSort() {
        this.name = "Bubble Sort";
        this.description = "Repeatedly steps through the list, compares adjacent elements, and swaps them if they are in the wrong order.";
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
            for (int j = 0; j < n - i - 1; j++) {
                comparisons++;
                steps.add(new AlgorithmStep(arr, new int[]{j, j + 1},
                        AlgorithmStep.StepType.COMPARE,
                        "Comparing arr[" + j + "]=" + arr[j] + " with arr[" + (j+1) + "]=" + arr[j+1],
                        comparisons, swaps));

                if (arr[j] > arr[j + 1]) {
                    int temp = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = temp;
                    swaps++;
                    steps.add(new AlgorithmStep(arr, new int[]{j, j + 1},
                            AlgorithmStep.StepType.SWAP,
                            "Swapping arr[" + j + "] and arr[" + (j+1) + "]",
                            comparisons, swaps));
                }
            }
            steps.add(new AlgorithmStep(arr, new int[]{n - i - 1},
                    AlgorithmStep.StepType.SORTED,
                    "Element " + arr[n - i - 1] + " is now in its sorted position",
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
