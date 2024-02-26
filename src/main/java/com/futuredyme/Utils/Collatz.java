package com.futuredyme.Utils;

import com.futuredyme.Data.Domain.EducationScheduling.Functions.TimetableQuery;

import java.util.ArrayList;
import java.util.List;

public class Collatz {

    public static final int PRINCIPAL_SEED = 6375;

    public static List<Integer> fullSequence(int number) {
        List<Integer> outcome = new ArrayList<>();
        conjecture(number, outcome);
        return outcome;
    }

    private static void conjecture(int currentNumber, List<Integer> outcome) {
        if (currentNumber == 1) {
            outcome.add(currentNumber);
        } else if (currentNumber % 2 == 1) {
            outcome.add(currentNumber);
            conjecture(next(currentNumber), outcome);
        } else {
            outcome.add(currentNumber);
            conjecture(next(currentNumber), outcome);
        }
    }

    public static int next(int number) {
        if (number == 1) {
            return number;
        }

        while (number % 2 == 0) {
            number = number / 2;
        }

        number = number * 3 + 1;

        while (number % 2 == 0) {
            number = number / 2;
        }

        return number;
    }

    public static double mantissaBase2(int number) {
        double logBase2 = ((Math.log(number)) / Math.log(2));
        return normalise(logBase2);
    }

    public static double normalise(double logBase2) {
            if (logBase2 > 0) {
                return logBase2 - Math.floor(logBase2);
            } else {
                return Math.ceil(logBase2) - logBase2;
            }
        }


    public static long nextCoordinateInSeconds(int number){
        double daysAngle = mantissaBase2(number);
        return (long) daysAngle * TimetableQuery.SECONDS_IN_A_DAY;
    }

}
