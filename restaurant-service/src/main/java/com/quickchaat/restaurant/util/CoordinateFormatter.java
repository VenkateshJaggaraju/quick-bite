package com.quickchaat.restaurant.util;

import com.quickchaat.restaurant.constants.LatitudeDirection;
import com.quickchaat.restaurant.constants.LongitudeDirection;

import java.util.Locale;

public final class CoordinateFormatter {
    private CoordinateFormatter() {
    }

    public static String formatLatitude(Double latitude) {
        if (latitude == null) return null;
        LatitudeDirection direction = latitude < 0 ? LatitudeDirection.SOUTH : LatitudeDirection.NORTH;
        String symbol = direction == LatitudeDirection.NORTH ? "N" : "S";
        return String.format(Locale.ROOT, "%.6f° %s", Math.abs(latitude), symbol);
    }

    public static String formatLongitude(Double longitude) {
        if (longitude == null) return null;
        LongitudeDirection direction = longitude < 0 ? LongitudeDirection.WEST : LongitudeDirection.EAST;
        String symbol = direction == LongitudeDirection.EAST ? "E" : "W";
        return String.format(Locale.ROOT, "%.6f° %s", Math.abs(longitude), symbol);
    }
}
