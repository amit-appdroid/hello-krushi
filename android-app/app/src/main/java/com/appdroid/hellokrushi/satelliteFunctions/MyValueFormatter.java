package com.appdroid.hellokrushi.satelliteFunctions;

import java.text.DecimalFormat;

public class MyValueFormatter extends com.github.mikephil.charting.formatter.ValueFormatter {
    private DecimalFormat mFormat;

    public MyValueFormatter() {
        // Use one decimal digit
        mFormat = new DecimalFormat("0.00");
    }

    @Override
    public String getFormattedValue(float value) {
        // Write your logic here to determine what to display for each value type
        return mFormat.format(value);
    }

}
