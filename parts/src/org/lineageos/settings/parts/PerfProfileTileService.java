package org.lineageos.settings.parts;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public class PerfProfileTileService extends TileService {

    @Override
    public void onStartListening() {
        super.onStartListening();
        updateTile();
    }

    @Override
    public void onClick() {
        super.onClick();
        int next = (PerfProfileUtils.getProfile() + 1) % 3;
        PerfProfileUtils.setProfile(this, next);
        updateTile();
        // Keep the Settings activity list in sync if it is open underneath.
        requestListeningState(this,
                new android.content.ComponentName(this, PerfProfileTileService.class));
    }

    private void updateTile() {
        Tile tile = getQsTile();
        if (tile == null) return;
        int profile = PerfProfileUtils.getProfile();
        tile.setSubtitle(PerfProfileUtils.getProfileLabel(this, profile));
        tile.setState(profile == PerfProfileUtils.PROFILE_BATTERY
                ? Tile.STATE_INACTIVE : Tile.STATE_ACTIVE);
        tile.updateTile();
    }
}
