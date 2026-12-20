package com.klugon.builder;

public class BuilderConfig {
    // HONOR Pad X9a performans ve ekonomi sabitleri
    public static final long MAX_BUDGET = 1_000_000L;
    public static final int TARGET_FPS = 60;
    public static final int SCAN_INTERVAL_TICKS = 5;
    public static final int MAX_SELECTED_DIG_BLOCKS = 2048;
    public static final boolean USE_LIGHTWEIGHT_UI = true;

    public static boolean builderEnabled = false;
    public static boolean autoBuyAh = true;
    public static boolean useScaffolding = true;
    public static boolean freecamEnabled = false;
    public static boolean autoDigEnabled = false;
    public static boolean dig3x3Mode = false;

    public static int blocksPerSecond = 1;
    public static long estimatedTotalCost = 0L;
    public static String statusText = "Hazır";
}
