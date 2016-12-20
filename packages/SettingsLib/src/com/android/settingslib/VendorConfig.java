/*
 * Copyright (C) 2018 The Android Open Source Project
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

package com.android.settingslib;

import android.content.Context;
import android.content.res.Resources;

import java.util.HashSet;
import java.util.Set;

public final class VendorConfig {

    public static boolean isBlockableNotificationPackages(Resources resources, String
            packageName) {
        Set<String> blockableNotificationList = new HashSet<String>();

        for (String s : resources.getStringArray(
                com.android.internal.R.array.config_blockableNotificationPackages)) {
            blockableNotificationList.add(s);
        }

        for (String s : resources.getStringArray(
                com.android.internal.R.array.config_operatorBlockableNotificationPackages)) {
            blockableNotificationList.add(s);
        }

        return blockableNotificationList.contains(packageName);
    }

    // avoid instantiation
    private VendorConfig() {
    }
}
