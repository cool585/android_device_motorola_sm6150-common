package org.lineageos.settings.parts;

import android.os.Bundle;

import com.android.settingslib.collapsingtoolbar.CollapsingToolbarBaseActivity;

/**
 * MotoParts hub activity: hosts MotoPartsFragment inside the
 * SettingsLib collapsing-toolbar shell so the panel gets the MD3
 * Expressive treatment (same host MotoActions uses).
 */
public class MotoPartsActivity extends CollapsingToolbarBaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(com.android.settingslib.collapsingtoolbar.R.id.content_frame,
                        new MotoPartsFragment())
                .commit();
    }
}
