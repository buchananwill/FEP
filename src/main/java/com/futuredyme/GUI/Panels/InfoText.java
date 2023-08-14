package com.futuredyme.GUI.Panels;

import javax.swing.*;

public class InfoText extends JPanel{

    private JEditorPane infoTextPane;
    public InfoText() {

    infoTextPane = new JEditorPane();
        infoTextPane.setContentType("text/html");

        infoTextPane.setEditable(false);
        infoTextPane.setDragEnabled(false);
        infoTextPane.setHighlighter(null);
        infoTextPane.setFocusable(false);
    this.add(infoTextPane);
    }

    public void setInfoText(String formattedHTML) {
        infoTextPane.setText(formattedHTML);
    }

}
