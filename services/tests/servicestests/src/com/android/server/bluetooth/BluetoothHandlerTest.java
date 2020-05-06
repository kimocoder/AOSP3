/*
 * Copyright 2020 The Android Open Source Project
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

import static org.mockito.Mockito.*;

import android.bluetooth.IBluetoothManagerCallback;
import android.bluetooth.IBluetoothStateChangeCallback;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteCallbackList;

import androidx.test.filters.MediumTest;
import androidx.test.runner.AndroidJUnit4;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.HashMap;

@MediumTest
@RunWith(AndroidJUnit4.class)
public class BluetoothHandlerTest {
    private Message mMessage;
    private BluetoothHandler mHandler;
    private Looper mLooper;
    private HandlerThread mHandlerThread;

    private BluetoothContext mBluetoothContext;
    private RemoteCallbackList<IBluetoothManagerCallback> mManagerCallbacks;
    private RemoteCallbackList<IBluetoothStateChangeCallback> mStateChangeCallbacks;
    private HashMap<Integer, BluetoothProfileProxies> mProfileProxies;

    @Before
    public void setUp() throws Exception {
        mHandlerThread = new HandlerThread("TestThread");
        mHandlerThread.start();
        mLooper = mHandlerThread.getLooper();
        Assert.assertNotNull(mLooper);

        mBluetoothContext = mock(BluetoothContext.class);
        mManagerCallbacks = new RemoteCallbackList<IBluetoothManagerCallback>();
        mStateChangeCallbacks = new RemoteCallbackList<IBluetoothStateChangeCallback>();
        mProfileProxies = new HashMap<Integer, BluetoothProfileProxies>();
        mHandler = new BluetoothHandler(mLooper, mBluetoothContext, mManagerCallbacks,
                                        mStateChangeCallbacks, mProfileProxies);

    }

    @Test
    public void testDummy() throws Exception {
    }

    private void waitForLooper() {
        Handler handler = new Handler(mLooper);
        SyncRunnable sr = new SyncRunnable(() -> {
            // do nothing, just need to make sure looper finishes current task
        });
        handler.post(sr);
        sr.waitForComplete();
    }

    /**
     * Helper class used to run synchronously a runnable action on a looper.
     */
    private final class SyncRunnable implements Runnable {
        private final Runnable mTarget;
        private volatile boolean mComplete = false;

        SyncRunnable(Runnable target) {
            mTarget = target;
        }

        @Override
        public void run() {
            mTarget.run();
            synchronized (this) {
                mComplete = true;
                notifyAll();
            }
        }

        public void waitForComplete() {
            synchronized (this) {
                while (!mComplete) {
                    try {
                        wait();
                    } catch (InterruptedException e) {
                    }
                }
            }
        }
    }
}
