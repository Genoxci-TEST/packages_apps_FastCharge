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
import android.content.res.Resources;

import com.android.fastcharge.utils.FileUtils;

public class FastChargeConfig {

    private static FastChargeConfig instance = null;

    public static FastChargeConfig getInstance(Context context) {
        if (instance == null) {
            instance = new FastChargeConfig(context.getApplicationContext());
        }
        return instance;
    }

    public static final String FASTCHARGE_KEY = "fast_charging";

    private final String config_FastChargePath;
    private final String config_FastChargeEnabledValue;
    private final String config_FastChargeDisabledValue;

    private FastChargeConfig(Context context) {
        Resources res = context.getResources();
        config_FastChargePath = res.getString(com.android.fastcharge.R.string.config_FastChargePath);
        config_FastChargeEnabledValue = res.getString(com.android.fastcharge.R.string.config_FastChargeEnabledValue);
        config_FastChargeDisabledValue = res.getString(com.android.fastcharge.R.string.config_FastChargeDisabledValue);
    }

    public String getFastChargePath() {
        return config_FastChargePath;
    }

    public String getFastChargeEnabledValue() {
        return config_FastChargeEnabledValue;
    }

    public String getFastChargeDisabledValue() {
        return config_FastChargeDisabledValue;
    }

    public boolean isCurrentlyEnabled(String node) {
        String currentValue = FileUtils.readOneLine(node);
        if (currentValue != null) {
            return config_FastChargeEnabledValue.equals(currentValue.trim());
        }
        return false;
    }

    public boolean setFastChargeEnabled(boolean enabled) {
        String value = enabled ? config_FastChargeEnabledValue : config_FastChargeDisabledValue;
        return FileUtils.writeLine(config_FastChargePath, value);
    }
}
