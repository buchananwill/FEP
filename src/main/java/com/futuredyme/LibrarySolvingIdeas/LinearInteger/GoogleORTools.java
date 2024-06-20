package com.futuredyme.LibrarySolvingIdeas.LinearInteger;

import com.google.ortools.Loader;
import com.google.ortools.linearsolver.MPConstraint;
import com.google.ortools.linearsolver.MPObjective;
import com.google.ortools.linearsolver.MPSolver;
import com.google.ortools.linearsolver.MPSolver.ResultStatus;
import com.google.ortools.linearsolver.MPVariable;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class GoogleORTools {
    static {
        Loader.loadNativeLibraries();
    }

    public static void solve(
            Map<Integer, Integer> taskObjectives, // done
            Map<String, Integer> dailyTaskLimitMap, // done
            Map<String, Integer> workerDailyCapacity, // done
            Integer numDays, // done
            Integer numWorkers, // done
            Map<String, Integer> roomSuitability, // done
            Map<String, Integer> workerSuitability, // done
            Integer numRooms, // done
            Map<String, Integer> roomDailyCapacity // done
    ) {
        // Define the problem
        MPSolver solver = new MPSolver("TaskAssignment", MPSolver.OptimizationProblemType.CBC_MIXED_INTEGER_PROGRAMMING);

        // Define sets for tasks, days, workers, and rooms
        int numTasks = taskObjectives.size();

        int lengthOfTaskVariableRange = numDays * numWorkers * numRooms;
        int lengthOfDayVariableRange = numWorkers * numRooms;
        Function<List<Integer>, Integer> integerKeyFunction = getIntegerKeyFunction(numDays, numWorkers, numRooms);


        // Define binary variables
        // Define variables as arrays
        MPVariable[] x = new MPVariable[lengthOfTaskVariableRange*numTasks];
        MPVariable[] y = new MPVariable[numDays];
//        Map<Integer, MPVariable> x = new HashMap<>();
//        Map<Integer, MPVariable> y = new HashMap<>();
        for (int t = 0; t < numTasks; t++) {
            for (int d = 0; d < numDays; d++) {
                for (int w = 0; w < numWorkers; w++) {
                    for (int r = 0; r < numRooms; r++) {
                        x[(integerKeyFunction.apply(List.of(t, d, w, r)))] = solver.makeIntVar(0, 1, "x_" + t + "_" + d + "_" + w + "_" + r);
                    }
                }
                y[(t * numDays + d)] = solver.makeIntVar(0, 1, "y_" + t + "_" + d);
            }
        }

        // Task assignment constraint
        for (int t = 0; t < numTasks; t++) {
            MPConstraint constraint = solver.makeConstraint(taskObjectives.get(t), taskObjectives.get(t), "taskAssignment_" + t);
            for (int d = 0; d < numDays; d++) {
                for (int w = 0; w < numWorkers; w++) {
                    for (int r = 0; r < numRooms; r++) {
                        constraint.setCoefficient(x[(integerKeyFunction.apply(List.of(t, d, w, r)))], 1);
                    }
                }
            }
        }

        // Daily task throttling
        for (int t = 0; t < numTasks; t++) {
            for (int d = 0; d < numDays; d++) {
                MPConstraint constraint = solver.makeConstraint(0, dailyTaskLimitMap.getOrDefault(t + "_" + d, 0), "dailyTaskThrottle_" + t + "_" + d);
                for (int w = 0; w < numWorkers; w++) {
                    for (int r = 0; r < numRooms; r++) {
                        constraint.setCoefficient(x[(integerKeyFunction.apply(List.of(t, d, w, r)))], 1);
                    }
                }
                constraint.setCoefficient(y[t*numDays+ d], -1);
            }
        }

        // Worker availability
        for (int w = 0; w < numWorkers; w++) {
            for (int d = 0; d < numDays; d++) {
                MPConstraint constraint = solver.makeConstraint(0, workerDailyCapacity.getOrDefault(w + "_" + d, 0), "workerCapacity_" + w + "_" + d);
                for (int t = 0; t < numTasks; t++) {
                    for (int r = 0; r < numRooms; r++) {
                        constraint.setCoefficient(x[(integerKeyFunction.apply(List.of(t, d, w, r)))], 1);
                    }
                }
            }
        }

        // Room suitability
        for (int t = 0; t < numTasks; t++) {
            for (int d = 0; d < numDays; d++) {
                for (int w = 0; w < numWorkers; w++) {
                    for (int r = 0; r < numRooms; r++) {
                        if (roomSuitability.getOrDefault(t + "_" + r, 0) == 0) {
                            MPConstraint constraint = solver.makeConstraint(0, 0, "roomSuitability_" + t + "_" + d + "_" + w + "_" + r);
                            constraint.setCoefficient(x[(integerKeyFunction.apply(List.of(t, d, w, r)))], 1);
                        }
                    }
                }
            }
        }

        // Worker suitability
        for (int t = 0; t < numTasks; t++) {
            for (int d = 0; d < numDays; d++) {
                for (int w = 0; w < numWorkers; w++) {
                    for (int r = 0; r < numRooms; r++) {
                        if (workerSuitability.getOrDefault(t + "_" + w, 0) == 0) {
                            MPConstraint constraint = solver.makeConstraint(0, 0, "workerSuitability_" + t + "_" + d + "_" + w + "_" + r);
                            constraint.setCoefficient(x[(integerKeyFunction.apply(List.of(t, d, w, r)))], 1);
                        }
                    }
                }
            }
        }

        // Room daily capacity
        for (int r = 0; r < numRooms; r++) {
            for (int d = 0; d < numDays; d++) {
                MPConstraint constraint = solver.makeConstraint(0, roomDailyCapacity.getOrDefault(r + "_" + d, 0), "roomDailyCapacity_" + r + "_" + d);
                for (int t = 0; t < numTasks; t++) {
                    for (int w = 0; w < numWorkers; w++) {
                        constraint.setCoefficient(x[(integerKeyFunction.apply(List.of(t, d, w, r)))], 1);
                    }
                }
            }
        }

        // Objective function: maximize the number of assigned tasks
        MPObjective objective = solver.objective();
        for (int t = 0; t < numTasks; t++) {
            for (int d = 0; d < numDays; d++) {
                for (int w = 0; w < numWorkers; w++) {
                    for (int r = 0; r < numRooms; r++) {
                        objective.setCoefficient(x[(integerKeyFunction.apply(List.of(t, d, w, r)))], 1);
                    }
                }
            }
        }
        objective.setMaximization();

        // Solve the problem
        ResultStatus resultStatus = solver.solve();

        if (resultStatus == ResultStatus.OPTIMAL) {
            System.out.println("Solution found!");
            for (int i = 0, xLength = x.length; i < xLength; i++) {
                MPVariable entry = x[i];
                if (entry.solutionValue() > 0) {
                    System.out.println(i + " = " + entry.solutionValue());
                }
            }
        } else {
            System.out.println("No optimal solution found.");
        }
    }

    private static Function<List<Integer>, Integer> getIntegerKeyFunction(Integer numDays,
                                                                          Integer numWorkers, Integer numRooms) {
        return (integerList) -> integerList.get(0)*numDays*numWorkers*numRooms +
                integerList.get(1)*numWorkers*numRooms +
                integerList.get(2)*numRooms
                +integerList.get(3);
    }
}
