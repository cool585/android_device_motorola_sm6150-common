package org.lineageos.settings.parts;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public class FpsInfoTileService extends TileService {

    @Override
    public void onStartListening() {
        super.onStartListening();
        updateTile(PerfProfileUtils.isFpsInfoEnabled(this));
    }

    @Override
    public void onClick() {
        super.onClick();
        boolean next = !PerfProfileUtils.isFpsInfoEnabled(this);
        PerfProfileUtils.setFpsInfoEnabled(this, next);
        updateTile(next);
    }

    private void updateTile(boolean enabled) {
        Tile tile = getQsTile();
        if (tile == null) return;
        tile.setState(enabled ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.updateTile();
    }
}
