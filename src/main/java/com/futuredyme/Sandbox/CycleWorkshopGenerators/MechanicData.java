package com.futuredyme.Sandbox.CycleWorkshopGenerators;

import java.util.List;

public class MechanicData {

    // Names
    public static final String KAMERON_VALLELEY = "Kameron Valleley";

    public static final String TOM_DIXON = "Tom Dixon";
    public static final String CHRIS_HOGBEN = "Chris Hogben";
    public static final String TOM_STANLEY = "Tom Stanley";
    public static final String PHIL_BEER = "Phil Beer";
    public static final String IAN_STEPHENS = "Ian Stephens";

    // SKills
    public static final List<Integer> KAMERON_VALLELEY_SKILLS = List.of(5, 5, 5, 4, 0, 4, 0, 5, 3, 4, 3, 4);
    public static final List<Integer> TOM_DIXON_SKILLS = List.of(5,5, 5, 3, 4, 4, 0, 1, 0, 5, 5, 5);
    public static final List<Integer> CHRIS_HOGBEN_SKILLS =  List.of(5,5, 5, 4, 0, 4, 0, 4, 5, 3, 4, 2);
    public static final List<Integer> TOM_STANLEY_SKILLS =  List.of(5,5, 5, 5, 0, 4, 0, 2, 4, 3, 3, 4);
    public static final List<Integer> PHIL_BEER_SKILLS =  List.of(5,5, 5, 4, 5, 5, 0, 3, 0, 2, 3, 0);
    public static final List<Integer> IAN_STEPHENS_SKILLS =  List.of(0,0, 0, 0, 0, 0, 5, 0, 0, 0, 1, 0);

    // Availability

    public static final List<Boolean> KAMERON_VALLELEY_AVAIL = List.of(true, true, true, true, true, true);
    public static final List<Boolean> TOM_DIXON_AVAIL = List.of(true, true, false, true, true, true);
    public static final List<Boolean> CHRIS_HOGBEN_AVAIL = List.of(false, true, true, true, false, true);
    public static final List<Boolean> TOM_STANLEY_AVAIL = List.of(false, false, true, true, true, true);
    public static final List<Boolean> PHIL_BEER_AVAIL = List.of(false, false, false, false, true, false);
    public static final List<Boolean> IAN_STEPHENS_AVAIL = List.of(true, true, true, true, true, false);

    // Lists of lists.
    public static final List<String> NAMES_LIST = List.of(KAMERON_VALLELEY, TOM_DIXON, CHRIS_HOGBEN, TOM_STANLEY, PHIL_BEER, IAN_STEPHENS);
    public static final List<List<Integer>> SKILLS_LIST = List.of(KAMERON_VALLELEY_SKILLS, TOM_DIXON_SKILLS, CHRIS_HOGBEN_SKILLS, TOM_STANLEY_SKILLS, PHIL_BEER_SKILLS, IAN_STEPHENS_SKILLS);
    public static final List<List<Boolean>> AVAILABILITY_LIST = List.of(KAMERON_VALLELEY_AVAIL, TOM_DIXON_AVAIL, CHRIS_HOGBEN_AVAIL, TOM_STANLEY_AVAIL, PHIL_BEER_AVAIL, IAN_STEPHENS_AVAIL);
}
