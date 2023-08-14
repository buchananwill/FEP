package com.futuredyme.GUI.Panels;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Example: a week viewed horizontally across the screen.
 * */
public class WideJP extends JPanel {
    public WideJP(List<TallJP> tallJPList) {
        this.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
        tallJPList.forEach(this::add);

    }
}
