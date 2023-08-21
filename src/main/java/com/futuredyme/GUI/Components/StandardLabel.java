package com.futuredyme.GUI.Components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import static com.futuredyme.GUI.UISetup.DEFAULT_SANS_FONT;

public class StandardLabel extends JLabel {
    public StandardLabel(String text) {
        super(text);
        sharedSetupFunctions();
    }

    public StandardLabel() {
        sharedSetupFunctions();
    }

    private void sharedSetupFunctions() {
        this.setFont(DEFAULT_SANS_FONT);
        this.setBorder(new EmptyBorder(2,2,2,2));
        this.setHorizontalAlignment(CENTER);
    }
}
