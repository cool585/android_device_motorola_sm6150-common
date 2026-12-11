package org.lineageos.settings.parts;

import android.content.Context;
import android.os.SystemProperties;

public final class PerfProfileUtils {
    public static final String PROP_PERF_PROFILE = "persist.vendor.perf_profile";
    public static final int PROFILE_BATTERY = 0;
    public static final int PROFILE_BALANCED = 1;
    public static final int PROFILE_PERFORMANCE = 2;

    private PerfProfileUtils() {}

    public static int getProfile() {
        int val = SystemProperties.getInt(PROP_PERF_PROFILE, PROFILE_BALANCED);
        if (val < PROFILE_BATTERY || val > PROFILE_PERFORMANCE) {
            return PROFILE_BALANCED;
        }
        return val;
    }

    public static void setProfile(int profile) {
        if (profile < PROFILE_BATTERY || profile > PROFILE_PERFORMANCE) {
            profile = PROFILE_BALANCED;
        }
        SystemProperties.set(PROP_PERF_PROFILE, String.valueOf(profile));
    }

    public static String getProfileLabel(Context context, int profile) {
        switch (profile) {
            case PROFILE_BATTERY:
                return context.getString(R.string.perf_profile_battery);
            case PROFILE_PERFORMANCE:
                return context.getString(R.string.perf_profile_performance);
            case PROFILE_BALANCED:
            default:
                return context.getString(R.string.perf_profile_balanced);
        }
    }
}
