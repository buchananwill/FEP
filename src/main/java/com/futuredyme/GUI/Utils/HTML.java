package com.futuredyme.GUI.Utils;

public class HTML {
public static String wrapInHTML(String textToWrap){
        StringBuilder content = new StringBuilder("<html><body><p align=\"center\">");

        content.append(textToWrap);

        content.append("</body></html>");

        return content.toString();
    }
}
