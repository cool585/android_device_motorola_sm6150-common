package org.lineageos.settings.parts;

import android.os.Bundle;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceFragment;

public class PerfProfileFragment extends PreferenceFragment
        implements Preference.OnPreferenceChangeListener {

    private static final String KEY_PERF_PROFILE = "perf_profile";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        addPreferencesFromResource(R.xml.perf_profile_settings);
        ListPreference pref = (ListPreference) findPreference(KEY_PERF_PROFILE);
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
