/*
 * Copyright (C) 2020 YAAP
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

import android.os.Bundle;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreferenceCompat;

import com.android.fastcharge.R;

public class FastChargeFragment extends PreferenceFragmentCompat implements
        Preference.OnPreferenceChangeListener,
        FastChargeManager.OnFastChargeStateChangeListener {

    private SwitchPreferenceCompat mFastChargePreference;
    private FastChargeManager mFastChargeManager;

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.fastcharge_settings, rootKey);
        
        mFastChargeManager = FastChargeManager.getInstance(getContext());
        mFastChargePreference = (SwitchPreferenceCompat) findPreference(FastChargeConfig.FASTCHARGE_KEY);
        
        if (mFastChargeManager.isSupported()) {
            mFastChargePreference.setEnabled(true);
            mFastChargePreference.setOnPreferenceChangeListener(this);
        } else {
            mFastChargePreference.setSummary(R.string.fast_charging_summary_not_supported);
            mFastChargePreference.setEnabled(false);
        }

        updatePreferenceState();
    }

    @Override
    public void onResume() {
        super.onResume();
        mFastChargeManager.addListener(this);
        updatePreferenceState();
    }

    @Override
    public void onPause() {
        super.onPause();
        mFastChargeManager.removeListener(this);
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        if (FastChargeConfig.FASTCHARGE_KEY.equals(preference.getKey())) {
            boolean enabled = (Boolean) newValue;
            return mFastChargeManager.setEnabled(enabled);
        }
        return false;
    }

    @Override
    public void onFastChargeStateChanged(boolean enabled) {
        updatePreferenceState();
    }

    private void updatePreferenceState() {
        if (mFastChargePreference != null) {
            mFastChargePreference.setChecked(mFastChargeManager.isEnabled());
        }
    }
}
