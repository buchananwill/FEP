package com.futuredyme.Sandbox;

import java.util.Arrays;
import java.util.List;

public class RandomNameGenerator {


    private static final List<String> FIRST_NAMES = Arrays.asList(
            "Mohammed", "Juan", "Olivia", "Sofia", "Ethan", "Emma", "Satoshi", "Aiden", "Fatima",
            "Chloe", "Arjun", "Isabella", "Levi", "Mia", "Jing", "Alexander", "Aaliyah", "Liam",
            "Nia", "Noah", "Ravi", "Ava", "Yusuf", "Lucas", "Zara", "Emily", "Tyrone", "Sophia",
            "Ken", "Grace", "William", "Michael", "David", "James", "Brian", "George", "Mary",
            "Linda", "Patricia", "Elizabeth", "Barbara", "Sarah", "Jason", "Jessica", "Amanda",
            "Melissa", "Laura", "Karen"
    );

    private static final List<String> LAST_NAMES = Arrays.asList(
            "Smith", "Kim", "Garcia", "Patel", "Nguyen", "Johnson", "Tanaka", "Brown",
            "Hernandez", "Chen", "Jones", "Davis", "Martinez", "Taylor", "Anderson", "Thomas",
            "Jackson", "White", "Harris", "Nelson", "Hall", "Adams", "Thompson", "Lee", "Walker",
            "Turner", "Perez", "Lewis", "Hill", "Roberts", "Clark", "Mitchell", "Wright", "Green",
            "Baker", "Scott", "Phillips", "Carter", "Evans", "Edwards", "Collins", "Stewart", "Sanchez",
            "Morris", "Rogers", "Reed", "Cook", "Morgan", "Bell"
    );

    public static String getRandomFirstName() {
        return FIRST_NAMES.get(Math.round((float) Math.floor(Math.random()*FIRST_NAMES.size())));
    }
    public static String getRandomLastName() {
        return LAST_NAMES.get(Math.round((float) Math.floor(Math.random()*FIRST_NAMES.size())));
    }


}



