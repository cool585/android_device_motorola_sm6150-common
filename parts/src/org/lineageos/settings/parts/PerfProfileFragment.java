package org.lineageos.settings.parts;

import android.os.Bundle;

import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;

public class PerfProfileFragment extends PreferenceFragmentCompat
        implements Preference.OnPreferenceChangeListener {

    private static final String KEY_PERF_PROFILE = "perf_profile";

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        addPreferencesFromResource(R.xml.perf_profile_settings);
        ListPreference pref = findPreference(KEY_PERF_PROFILE);
        if (pref != null) {
            pref.setValue(String.valueOf(PerfProfileUtils.getProfile()));
            pref.setOnPreferenceChangeListener(this);
        }
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        if (KEY_PERF_PROFILE.equals(preference.getKey())) {
            PerfProfileUtils.setProfile(Integer.parseInt((String) newValue));
            return true;
        }
        return false;
    }
}
