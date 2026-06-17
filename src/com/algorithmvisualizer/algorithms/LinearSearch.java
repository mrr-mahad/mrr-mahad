package com.algorithmvisualizer.algorithms;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LinearSearch extends Algorithm {

    public LinearSearch() {
        this.name = "Linear Search";
        this.description = "Sequentially checks each element in the list until a match is found or the entire list is searched.";
        this.timeComplexity = "O(n)";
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
        int comparisons = 0;

        for (int i = 0; i < arr.length; i++) {
            comparisons++;
            AlgorithmStep step = new AlgorithmStep(arr, new int[]{i},
                    AlgorithmStep.StepType.COMPARE,
                    "Checking arr[" + i + "]=" + arr[i] + " == target " + target + "?",
                    comparisons, 0);
            step.setTarget(target);
            step.setSearchRange(0, arr.length - 1, i);
            steps.add(step);

            if (arr[i] == target) {
                AlgorithmStep found = new AlgorithmStep(arr, new int[]{i},
                        AlgorithmStep.StepType.FOUND,
                        "Found target " + target + " at index " + i + "!",
                        comparisons, 0);
                found.setTarget(target);
                steps.add(found);
                return steps;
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
