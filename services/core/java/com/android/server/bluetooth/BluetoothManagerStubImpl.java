/*
 * Copyright (C) 2020 The Android Open Source Project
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

package com.android.server.bluetooth;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.IBluetooth;
import android.bluetooth.IBluetoothGatt;
import android.bluetooth.IBluetoothManager;
import android.bluetooth.IBluetoothManagerCallback;
import android.bluetooth.IBluetoothProfileServiceConnection;
import android.bluetooth.IBluetoothStateChangeCallback;
import android.content.Context;
import android.os.IBinder;

import java.io.FileDescriptor;
import java.io.PrintWriter;

class BluetoothManagerStubImpl extends IBluetoothManager.Stub {
    private BluetoothHandler mHandler;
    private final BluetoothBroadcastReceiver mReceiver;

    BluetoothManagerStubImpl(Context context, BluetoothHandler handler) {
        // Initialize helper instances
        mHandler = handler;
        mReceiver = new BluetoothBroadcastReceiver(context, handler);
    }

    /**
     * Send enable message and set adapter name and address. Called when the boot phase becomes
     * PHASE_SYSTEM_SERVICES_READY.
     */
    public void handleOnBootPhase() {
        // TODO WIP
    }

    /**
     * Called when switching to a different foreground user.
     */
    public void handleOnSwitchUser(int userHandle) {
        // TODO WIP
    }

    /**
     * Called when user is unlocked.
     */
    public void handleOnUnlockUser(int userHandle) {
        // TODO WIP
    }

    @Override
    public IBluetooth registerAdapter(IBluetoothManagerCallback callback) {
        // TODO WIP
        return null;
    }

    @Override
    public void unregisterAdapter(IBluetoothManagerCallback callback) {
        // TODO WIP
    }

    @Override
    public void registerStateChangeCallback(IBluetoothStateChangeCallback callback) {
        // TODO WIP
    }

    @Override
    public void unregisterStateChangeCallback(IBluetoothStateChangeCallback callback) {
        // TODO WIP
    }

    @Override
    public boolean isEnabled() {
        // TODO WIP
        return false;
    }

    @Override
    public boolean enable(String packageName) {
        // TODO WIP
        return false;
    }

    @Override
    public boolean enableNoAutoConnect(String packageName) {
        // TODO WIP
        return false;
    }

    @Override
    public boolean disable(String packageName, boolean persist) {
        // TODO WIP
        return false;
    }

    @Override
    public int getState() {
        // TODO WIP
        return BluetoothAdapter.STATE_OFF;
    }

    @Override
    public IBluetoothGatt getBluetoothGatt() {
        // TODO WIP
        return null;
    }

    @Override
    public boolean bindBluetoothProfileService(int bluetoothProfile,
            IBluetoothProfileServiceConnection proxy) {
        // TODO WIP
        return false;
    }

    @Override
    public void unbindBluetoothProfileService(int bluetoothProfile,
            IBluetoothProfileServiceConnection proxy) {
        // TODO WIP
    }

    @Override
    public String getAddress() {
        // TODO WIP
        return null;
    }

    @Override
    public String getName() {
        // TODO WIP
        return null;
    }

    // @Override
    public boolean onFactoryReset() {
        // TODO WIP
        return false;
    }

    @Override
    public boolean isBleScanAlwaysAvailable() {
        // TODO WIP
        return false;
    }

    @Override
    public boolean enableBle(String packageName, IBinder token) {
        // TODO WIP
        return false;
    }

    @Override
    public boolean disableBle(String packageName, IBinder token) {
        // TODO WIP
        return false;
    }

    @Override
    public boolean isBleAppPresent() {
        // TODO WIP
        return false;
    }

    @Override
    public boolean isHearingAidProfileSupported() {
        // TODO WIP
        return false;
    }

    // @Override
    /** @hide */
    public java.util.List<String> getSystemConfigEnabledProfilesForPackage(String packageName) {
        // TODO WIP
        return null;
    }

    @Override
    public void dump(FileDescriptor fd, PrintWriter writer, String[] args) {
    }
}
