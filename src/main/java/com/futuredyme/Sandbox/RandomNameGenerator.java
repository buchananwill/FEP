package com.futuredyme.Sandbox;
import com.futuredyme.Entities.Party.Person.PersonName;
import org.hibernate.Session;

import java.util.*;

public class RandomNameGenerator {

    public static void accept(Session session) {
        List<String> names = new ArrayList<>(FIRST_NAMES);
        names.addAll(LAST_NAMES);
        names.stream().map(PersonName::new).forEach(session::persist);
    }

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

    public static final String NO_MORE_NAMES = "No more names available!";
    private final List<NameEntry> firstNames;
    private final List<NameEntry> lastNames;

    public boolean isUseEntityMap() {
        return useEntityMap;
    }

    private final boolean useEntityMap;
    private final Map<String, PersonName> personNameEntityMap = new HashMap<>();

    private final Set<String> usedNames = new HashSet<>();
    private final Random random = new Random();

    public RandomNameGenerator() {
        firstNames = initializeNames(FIRST_NAMES);
        lastNames = initializeNames(LAST_NAMES);
        useEntityMap = false;
    }

    public RandomNameGenerator(Session openSession) {
        List<PersonName> fromPersonName = openSession.createSelectionQuery("from PersonName ", PersonName.class)
                .getResultList();
        List<String> nameStringList = fromPersonName.stream().map(PersonName::toString).toList();
        this.firstNames = initializeNames(nameStringList);
        this.lastNames = initializeNames(nameStringList);
        useEntityMap = true;
        fromPersonName.forEach(personName -> personNameEntityMap.put(personName.toString(), personName));
        this.firstNames.stream().filter(nameEntry -> !personNameEntityMap.containsKey(nameEntry.name)).forEach(nameEntry -> {
            PersonName personName = new PersonName(nameEntry.getName());
            openSession.persist(personName);
            personNameEntityMap.put(personName.toString(), personName);
        });
        this.lastNames.stream().filter(nameEntry -> !personNameEntityMap.containsKey(nameEntry.name)).forEach(nameEntry -> {
            PersonName personName = new PersonName(nameEntry.getName());
            openSession.persist(personName);
            personNameEntityMap.put(personName.toString(), personName);
        });
    }

    public String getNextName() {
        String firstName = selectName(firstNames);
        String lastName = selectName(lastNames);

        if (firstName != null && lastName != null) {
            String fullName = firstName + " " + lastName;
            while (usedNames.contains(fullName)) {
                lastName = reselectName(lastNames, lastName);
                fullName = firstName + " " + lastName;
            }
            return fullName;
        }

        return NO_MORE_NAMES;
    }

    public List<PersonName> getNextPersonName() {
        if (!useEntityMap) throw new IllegalStateException("Entity map not available.");
        String firstName = selectName(firstNames);
        String lastName = selectName(lastNames);
        if (firstName != null && lastName != null) {
            return List.of(personNameEntityMap.get(firstName), personNameEntityMap.get(lastName));
        }
        else return new ArrayList<>();
    }

    private String reselectName(List<NameEntry> lastNames, String lastName) {
        lastNames.stream()
                .filter(nameEntry -> nameEntry.name.equals(lastName))
                .forEach(NameEntry::incrementCounter);
        return selectName(lastNames);

    }

    private List<NameEntry> initializeNames(List<String> names) {
        List<NameEntry> nameEntries = new ArrayList<>();
        Set<String> addedNames = new HashSet<>(names);
        for (String name : names) {
            nameEntries.add(new NameEntry(name));
        }
        FIRST_NAMES.stream().filter(o -> !addedNames.contains(o)).map(NameEntry::new).forEach(nameEntries::add);
        LAST_NAMES.stream().filter(o -> !addedNames.contains(o)).map(NameEntry::new).forEach(nameEntries::add);
        return nameEntries;
    }

    private String selectName(List<NameEntry> names) {
        int totalCounter = names.stream().mapToInt(NameEntry::getCounter).sum();

        if (totalCounter == 0) return null;


        int selection = random.nextInt(totalCounter) + 1;
        int currentSum = 0;

        for (NameEntry entry : names) {
            currentSum += entry.getCounter();
            if (selection <= currentSum) {
                entry.decrementCounter();
                return entry.getName();
            }
        }

        return null;
    }

    private static class NameEntry {
        private final String name;
        private int counter;

        public NameEntry(String name) {
            this.name = name;
            this.counter = 60; // Initial count can be adjusted if needed
        }

        public String getName() {
            return name;
        }

        public int getCounter() {
            return counter;
        }

        public void decrementCounter() {
            if (counter > 0) {
                counter--;
            }
        }

        public void incrementCounter() {
            counter++;
        }
    }
}



