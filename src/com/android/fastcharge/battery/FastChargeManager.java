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

import android.content.Context;
import android.content.SharedPreferences;
import androidx.preference.PreferenceManager;

import java.util.ArrayList;
import java.util.List;

public class FastChargeManager {

    private static FastChargeManager instance = null;
    private final FastChargeConfig mConfig;
    private final SharedPreferences mSharedPrefs;
    private final List<OnFastChargeStateChangeListener> mListeners = new ArrayList<>();

    public interface OnFastChargeStateChangeListener {
        void onFastChargeStateChanged(boolean enabled);
    }

    public static FastChargeManager getInstance(Context context) {
        if (instance == null) {
            instance = new FastChargeManager(context.getApplicationContext());
        }
        return instance;
    }

    private FastChargeManager(Context context) {
        mConfig = FastChargeConfig.getInstance(context);
        mSharedPrefs = PreferenceManager.getDefaultSharedPreferences(context);
    }

    public boolean isSupported() {
        return mConfig.getFastChargePath() != null && 
               !mConfig.getFastChargePath().isEmpty() && 
               com.android.fastcharge.utils.FileUtils.fileExists(mConfig.getFastChargePath());
    }

    public boolean isEnabled() {
        return mConfig.isCurrentlyEnabled(mConfig.getFastChargePath());
    }

    public boolean setEnabled(boolean enabled) {
        if (!isSupported()) {
            return false;
        }

        boolean success = mConfig.setFastChargeEnabled(enabled);
        if (success) {
            // Update SharedPreferences
            mSharedPrefs.edit().putBoolean(mConfig.FASTCHARGE_KEY, enabled).apply();
            
            // Notify listeners
            notifyListeners(enabled);
        }
        return success;
    }

    public boolean toggleEnabled() {
        return setEnabled(!isEnabled());
    }

    public void addListener(OnFastChargeStateChangeListener listener) {
        if (!mListeners.contains(listener)) {
            mListeners.add(listener);
        }
    }

    public void removeListener(OnFastChargeStateChangeListener listener) {
        mListeners.remove(listener);
    }

    private void notifyListeners(boolean enabled) {
        for (OnFastChargeStateChangeListener listener : mListeners) {
            listener.onFastChargeStateChanged(enabled);
        }
    }
}
