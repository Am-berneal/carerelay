package com.carerelay.core;

import java.util.List;

/** Turns numbers into SVG coordinates so charts are drawn on the server, without any chart library. */
public final class ChartMath {

    private ChartMath() { }

    /** "x1,y1 x2,y2 ..." for an SVG polyline. Values are drawn from bottom (0) to top (max). */
    public static String polyline(List<Integer> values, double width, double height, double padX, double max) {
        if (values.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        double step = values.size() == 1 ? 0 : (width - 2 * padX) / (values.size() - 1);
        for (int i = 0; i < values.size(); i++) {
            double x = padX + i * step;
            double y = height - (values.get(i) / max) * height;
            if (i > 0) sb.append(' ');
            sb.append(Math.round(x * 10) / 10.0).append(',').append(Math.round(y * 10) / 10.0);
        }
        return sb.toString();
    }

    /** Length of the visible part of a donut segment (circumference share). */
    public static double arc(int part, int total, double radius) {
        if (total == 0) return 0;
        return 2 * Math.PI * radius * part / total;
    }
}
