/*
 * Copyright (C) 2023-2024 cyberknight777
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.fastcharge.battery;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public class FastChargeTileService extends TileService implements
        FastChargeManager.OnFastChargeStateChangeListener {

    private FastChargeManager mFastChargeManager;

    @Override
    public void onStartListening() {
        super.onStartListening();
        mFastChargeManager = FastChargeManager.getInstance(this);
        mFastChargeManager.addListener(this);
        updateTile();
    }

    @Override
    public void onStopListening() {
        super.onStopListening();
        if (mFastChargeManager != null) {
            mFastChargeManager.removeListener(this);
        }
    }

    @Override
    public void onClick() {
        super.onClick();
        if (mFastChargeManager != null && mFastChargeManager.isSupported()) {
            mFastChargeManager.toggleEnabled();
        }
    }

    @Override
    public void onFastChargeStateChanged(boolean enabled) {
        updateTile();
    }

    private void updateTile() {
        final Tile tile = getQsTile();
        if (tile == null) return;

        if (mFastChargeManager == null || !mFastChargeManager.isSupported()) {
            tile.setState(Tile.STATE_UNAVAILABLE);
        } else {
            boolean enabled = mFastChargeManager.isEnabled();
            tile.setState(enabled ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        }
        
        tile.updateTile();
    }
}
