package com.ocenia.hotel.util;

public final class Constants {
    private Constants() {}

    public static final String APP_TITLE = "OCENIA Hotel Management System";
    public static final String VERSION = "1.0.0";

    // Service prices
    public static final double FOOD_PRICE = 500.0;
    public static final double LAUNDRY_PRICE = 200.0;
    public static final double SPA_PRICE = 1500.0;

    // Thread intervals (ms)
    public static final long AUTO_SAVE_INTERVAL = 60_000;       // 1 min
    public static final long HOUSEKEEPING_INTERVAL = 120_000;   // 2 min
    public static final long COMPLAINT_INTERVAL = 180_000;      // 3 min
    public static final long OVERDUE_CHECK_INTERVAL = 30_000;   // 30 sec
}
