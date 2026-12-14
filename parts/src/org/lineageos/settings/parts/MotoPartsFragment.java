package org.lineageos.settings.parts;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.SwitchPreferenceCompat;

import com.android.settingslib.widget.SettingsBasePreferenceFragment;

/**
 * MotoParts panel rendered by the SettingsLib MD3 Expressive stack
 * (same as MotoActions): collapsing toolbar + rounded preference
 * cards + pill switches, themed via Theme.SubSettingsBase.Expressive.
 */
public class MotoPartsFragment extends SettingsBasePreferenceFragment {

    private static final String KEY_PERF_PROFILE = "perf_profile";
    private static final String KEY_BATTERY_SAVER = "battery_saver_with_profile";
    private static final String KEY_SUSTAINED = "sustained_performance";
    private static final String KEY_FPS_INFO = "fps_info_enabled";

    private ListPreference mProfilePref;
    private SwitchPreferenceCompat mSaverPref;
    private SwitchPreferenceCompat mSustainedPref;

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.motoparts_panel, rootKey);

        mProfilePref = findPreference(KEY_PERF_PROFILE);
        if (mProfilePref != null) {
            mProfilePref.setValue(String.valueOf(PerfProfileUtils.getProfile()));
            mProfilePref.setOnPreferenceChangeListener((preference, newValue) -> {
                int profile;
                try {
                    profile = Integer.parseInt((String) newValue);
                } catch (NumberFormatException e) {
                    profile = PerfProfileUtils.PROFILE_BALANCED;
                }
                PerfProfileUtils.setProfile(getContext(), profile);
                refreshTileAndSaver(profile);
                return true;
            });
        }

        mSaverPref = findPreference(KEY_BATTERY_SAVER);
        if (mSaverPref != null) {
            mSaverPref.setChecked(PerfProfileUtils.isBatterySaverWithProfile(getContext()));
            mSaverPref.setOnPreferenceChangeListener((preference, newValue) -> {
                PerfProfileUtils.setBatterySaverWithProfile(
                        getContext(), (Boolean) newValue);
                return true;
            });
        }

        mSustainedPref = findPreference(KEY_SUSTAINED);
        if (mSustainedPref != null) {
            mSustainedPref.setChecked(PerfProfileUtils.isSustainedPerformance(getContext()));
            mSustainedPref.setOnPreferenceChangeListener((preference, newValue) -> {
                PerfProfileUtils.setSustainedPerformance(getContext(), (Boolean) newValue);
                return true;
            });
        }

        SwitchPreferenceCompat fpsPref = findPreference(KEY_FPS_INFO);
        if (fpsPref != null) {
            fpsPref.setChecked(PerfProfileUtils.isFpsInfoEnabled(getContext()));
            fpsPref.setOnPreferenceChangeListener((preference, newValue) -> {
                PerfProfileUtils.setFpsInfoEnabled(getContext(), (Boolean) newValue);
                return true;
            });
        }

        refreshSaverEnabled();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Profile/toggles may have changed from QS tiles while paused.
        if (mProfilePref != null) {
            mProfilePref.setValue(String.valueOf(PerfProfileUtils.getProfile()));
        }
        if (mSaverPref != null) {
            mSaverPref.setChecked(PerfProfileUtils.isBatterySaverWithProfile(getContext()));
        }
        if (mSustainedPref != null) {
            mSustainedPref.setChecked(PerfProfileUtils.isSustainedPerformance(getContext()));
        }
        refreshSaverEnabled();
    }

    private void refreshSaverEnabled() {
        if (mSaverPref != null) {
            mSaverPref.setEnabled(PerfProfileUtils.getProfile()
                    == PerfProfileUtils.PROFILE_BATTERY);
        }
        if (mSustainedPref != null) {
            // Sustained modes are force-cleared on Battery (LOW_POWER
            // owns the HAL); grey the switch there to match.
            mSustainedPref.setEnabled(PerfProfileUtils.getProfile()
                    != PerfProfileUtils.PROFILE_BATTERY);
        }
    }

    private void refreshTileAndSaver(int profile) {
        android.content.ComponentName tile = new android.content.ComponentName(
                getContext(), PerfProfileTileService.class);
        android.service.quicksettings.TileService.requestListeningState(getContext(), tile);
        refreshSaverEnabled();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            requireActivity().getOnBackPressedDispatcher().onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
