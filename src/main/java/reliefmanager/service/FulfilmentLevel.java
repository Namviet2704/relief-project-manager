package reliefmanager.service;

/** The three fulfilment levels shown as marker colours on the map. */
public enum FulfilmentLevel {
    /** Below 40 % (red). */
    LOW,
    /** From 40 % to below 80 % (yellow). */
    MEDIUM,
    /** 80 % or more (green). */
    HIGH;

    public static FulfilmentLevel of(double percent) {
        if (percent < 40) {
            return LOW;
        }
        if (percent < 80) {
            return MEDIUM;
        }
        return HIGH;
    }
}