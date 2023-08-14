package com.futuredyme.GUI;

import com.formdev.flatlaf.FlatLightLaf;

import java.awt.*;

public class UISetup {

    public static final Font DEFAULT_SANS_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
    public static void initLAF() {
        FlatLightLaf.setup();
    }
}
