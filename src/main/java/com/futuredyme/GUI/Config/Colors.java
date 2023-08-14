package com.futuredyme.GUI.Config;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Colors {

    private static final List<Color> colorList = List.of(
            new Color(220, 50, 75),
            new Color(50, 220, 75),
            new Color(75, 50, 225),
            new Color(190, 125, 75),
            new Color(190, 190, 75),
            new Color(150, 75, 150)
    );
    public static Color getColor(int colorChoice) {
        return colorList.get(colorChoice%(colorList.size()));
        }
    }

