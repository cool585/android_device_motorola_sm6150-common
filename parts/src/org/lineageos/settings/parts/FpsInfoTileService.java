package org.lineageos.settings.parts;

import android.content.Intent;
import android.content.SharedPreferences;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public class FpsInfoTileService extends TileService {
    private static final String PREF_FPS_ENABLED = "fps_info_enabled";

    @Override
    public void onStartListening() {
        super.onStartListening();
        updateTile(isEnabled());
    }

    @Override
    public void onClick() {
        super.onClick();
        boolean next = !isEnabled();
        getSharedPreferences("parts_prefs", MODE_PRIVATE)
                .edit()
                .putBoolean(PREF_FPS_ENABLED, next)
                .apply();

        Intent intent = new Intent(this, FpsInfoService.class);
        if (next) {
            startService(intent);
        } else {
            stopService(intent);
        }
        updateTile(next);
    }

    private boolean isEnabled() {
        SharedPreferences prefs = getSharedPreferences("parts_prefs", MODE_PRIVATE);
        return prefs.getBoolean(PREF_FPS_ENABLED, false);
    }

    private void updateTile(boolean enabled) {
        Tile tile = getQsTile();
        if (tile == null) return;
        tile.setState(enabled ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.updateTile();
    }
}
