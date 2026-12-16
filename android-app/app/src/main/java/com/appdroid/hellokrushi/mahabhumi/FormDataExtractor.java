package com.appdroid.hellokrushi.mahabhumi;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FormDataExtractor {

    /**
     * Extracts the value of a given hidden field name from the server response.
     * @param rawResponse The complete response as String.
     * @param fieldName The hidden field name to extract (e.g., "__VIEWSTATE").
     * @return The extracted field value or an empty string if not found.
     */
    public static String getHiddenFieldValue(String rawResponse, String fieldName) {
        try {
            String regexPattern = "\\|\\d+\\|hiddenField\\|" + Pattern.quote(fieldName) + "\\|(.*?)\\|";
            Pattern pattern = Pattern.compile(regexPattern);
            Matcher matcher = pattern.matcher(rawResponse);
            if (matcher.find()) {
                return matcher.group(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }
}

