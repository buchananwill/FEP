package com.futuredyme.Entities.ui;

import com.futuredyme.Dto.Generic.Primary.ColorDto;
import lombok.extern.slf4j.Slf4j;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class ColorDtoUtil {


    // Updated pattern to handle both space-separated and comma-separated formats
    private static final Pattern RGB_PATTERN = Pattern.compile(
            "rgb\\(\\s*(\\d{1,3})\\s*[,\\s]\\s*(\\d{1,3})\\s*[,\\s]\\s*(\\d{1,3})(?:\\s*[,\\s]\\s*(\\d{1,3})%)?\\s*\\)");

    public static ColorDto fromCssRgb(String cssRgb, String name) {
        if (cssRgb == null || name == null) {
            log.warn("null color value or name");
            return null;
        }

        Matcher matcher = RGB_PATTERN.matcher(cssRgb);

        if (!matcher.matches()) {
            log.error("Invalid CSS rgb format: {}", cssRgb);
            return null;
        }

        short r = Short.parseShort(matcher.group(1));
        short g = Short.parseShort(matcher.group(2));
        short b = Short.parseShort(matcher.group(3));

        // If the alpha group is missing, default to full opacity (255)
        short a = matcher.group(4) != null
                ? (short) (Integer.parseInt(matcher.group(4)) * 255 / 100)
                : 255;

        return new ColorDto(null, r, g, b, a, name);
    }
}


