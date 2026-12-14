package org.lineageos.settings.parts;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.IBinder;
import android.os.PowerManager;
import android.os.ServiceManager;
import android.os.SystemProperties;
import android.service.quicksettings.TileService;
import android.util.Log;

import java.lang.reflect.Method;

public final class PerfProfileUtils {
    private static final String TAG = "MotoParts-PerfProfile";

    public static final String PROP_PERF_PROFILE = "persist.sys.perf_profile";
    public static final int PROFILE_BATTERY = 0;
    public static final int PROFILE_BALANCED = 1;
    public static final int PROFILE_PERFORMANCE = 2;

    // Persisted MotoParts prefs (SharedPreferences "parts_prefs").
    // Battery saver is decoupled from the Battery profile's HAL caps:
    // saver brings framework side-effects (no blur, restricted
    // background work, FPS overlay can stop drawing) that users may
    // not want, while LOW_POWER caps in powerhint.json still apply.
    static final String PREFS_NAME = "parts_prefs";
    static final String PREF_BATTERY_SAVER = "battery_saver_with_profile";
    static final String PREF_SUSTAINED = "sustained_performance";
    static final String PREF_FPS_ENABLED = "fps_info_enabled";

    // android.hardware.power.Mode values (see
    // hardware/interfaces/power/aidl .../Mode.aidl and
    // android.os.PowerManagerInternal.MODE_*). Mirrored as literals:
    // IPowerManager is @hide, so resolve its Stub reflectively.
    // PowerManagerService enforces DEVICE_POWER on setPowerMode,
    // which MotoParts already holds.
    private static final int MODE_LOW_POWER = 1;
    private static final int MODE_SUSTAINED_PERFORMANCE = 2;
    private static final int MODE_EXPENSIVE_RENDERING = 6;

    private PerfProfileUtils() {}

    public static int getProfile() {
        int val = SystemProperties.getInt(PROP_PERF_PROFILE, PROFILE_BALANCED);
        if (val < PROFILE_BATTERY || val > PROFILE_PERFORMANCE) {
            return PROFILE_BALANCED;
        }
        return val;
    }

    /** Whether Battery profile also enables framework battery saver. Default off. */
    public static boolean isBatterySaverWithProfile(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(PREF_BATTERY_SAVER, false);
    }

    public static void setBatterySaverWithProfile(Context context, boolean enabled) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putBoolean(PREF_BATTERY_SAVER, enabled).apply();
        // Apply immediately if Battery is the active profile; saver is
        // Battery-only by design (Balanced/Performance always clear it).
        if (getProfile() == PROFILE_BATTERY) {
            PowerManager pm = context.getSystemService(PowerManager.class);
            if (pm != null) {
                pm.setPowerSaveModeEnabled(enabled);
            }
        }
        Log.i(TAG, "battery_saver_with_profile=" + enabled);
    }

    public static void setProfile(Context context, int profile) {
        if (profile < PROFILE_BATTERY || profile > PROFILE_PERFORMANCE) {
            profile = PROFILE_BALANCED;
        }
        SystemProperties.set(PROP_PERF_PROFILE, String.valueOf(profile));
        PowerManager pm = context.getSystemService(PowerManager.class);
        if (pm != null) {
            // Battery saver only on Battery profile AND only if the
            // user opted in. Default off preserves blur/FPS overlay.
            boolean saver = profile == PROFILE_BATTERY
                    && isBatterySaverWithProfile(context);
            pm.setPowerSaveModeEnabled(saver);
        }
        // Drive HAL modes directly as well: PowerManagerService refuses
        // battery saver while powered (USB/AC), so LOW_POWER caps would
        // silently not apply on the charger. IPowerManager.setPowerMode
        // is not power-gated. Verified on liber Dec 2026. LOW_POWER
        // follows the profile, not the saver toggle.
        setPowerMode(MODE_LOW_POWER, profile == PROFILE_BATTERY);
        // Burst Performance (default): NO sustained modes. The HAL
        // suppresses INTERACTION/LAUNCH boosts and caps clocks under
        // SUSTAINED_PERFORMANCE, which measured slower than Balanced
        // bursts on liber (Dec 2026). Sustained modes now follow
        // their own opt-in switch below.
        applySustainedModes(context);
        Log.i(TAG, "perf_profile=" + profile + " (" + getProfileLabel(context, profile) + ")");
    }

    /**
     * Sustained Performance opt-in (separate from Performance profile).
     * When on (and profile is Balanced/Performance), enables HAL
     * SUSTAINED_PERFORMANCE + EXPENSIVE_RENDERING: steady capped
     * clocks for long gaming sessions, at the cost of burst speed.
     * Battery profile always clears them (LOW_POWER owns the HAL).
     */
    public static boolean isSustainedPerformance(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(PREF_SUSTAINED, false);
    }

    public static void setSustainedPerformance(Context context, boolean enabled) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putBoolean(PREF_SUSTAINED, enabled).apply();
        applySustainedModes(context);
        Log.i(TAG, "sustained_performance=" + enabled);
    }

    private static void applySustainedModes(Context context) {
        boolean on = isSustainedPerformance(context)
                && getProfile() != PROFILE_BATTERY;
        setPowerMode(MODE_SUSTAINED_PERFORMANCE, on);
        setPowerMode(MODE_EXPENSIVE_RENDERING, on);
    }

    /** FPS overlay state, shared by Settings toggle and QS tile. */
    public static boolean isFpsInfoEnabled(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(PREF_FPS_ENABLED, false);
    }

    public static void setFpsInfoEnabled(Context context, boolean enabled) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putBoolean(PREF_FPS_ENABLED, enabled).apply();
        Intent intent = new Intent(context, FpsInfoService.class);
        if (enabled) {
            context.startService(intent);
        } else {
            context.stopService(intent);
        }
        TileService.requestListeningState(context,
                new ComponentName(context, FpsInfoTileService.class));
        Log.i(TAG, "fps_info_enabled=" + enabled);
    }

    /**
     * There is no public PowerManager mode setter on Android 17;
     * PowerManager itself only wraps setPowerSaveModeEnabled.
     * Resolve IPowerManager.Stub.asInterface reflectively so MotoParts
     * still compiles if the hidden interface moves, and degrades to
     * init.rc-only behavior. MotoParts is platform-signed, so the
     * reflective call passes hidden-API enforcement.
     */
    private static void setPowerMode(int mode, boolean enabled) {
        try {
            IBinder binder = ServiceManager.getService("power");
            if (binder == null) {
                Log.w(TAG, "power service not found");
                return;
            }
            Class<?> stub = Class.forName("android.os.IPowerManager$Stub");
            Method asInterface = stub.getMethod("asInterface", IBinder.class);
            Object service = asInterface.invoke(null, binder);
            Method m = service.getClass().getMethod("setPowerMode", int.class, boolean.class);
            m.invoke(service, mode, enabled);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.w(TAG, "setPowerMode(" + mode + ", " + enabled + ") failed: "
                    + e.getMessage());
        }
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
