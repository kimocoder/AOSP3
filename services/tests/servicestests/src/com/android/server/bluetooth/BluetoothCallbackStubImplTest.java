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

import android.os.Message;

import androidx.test.filters.MediumTest;
import androidx.test.runner.AndroidJUnit4;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@MediumTest
@RunWith(AndroidJUnit4.class)
public class BluetoothCallbackStubImplTest {
    private Message mMessage;
    private BluetoothHandler mHandler;
    private BluetoothCallbackStubImpl mCallback;

    @Before
    public void setUp() throws Exception {
        mHandler = mock(BluetoothHandler.class);
        doAnswer(invocation -> {
            mMessage = (Message) invocation.getArguments()[0];
            return true;
        }).when(mHandler).sendMessageDelayed(any(), anyLong());

        mCallback = new BluetoothCallbackStubImpl(mHandler);
    }

    @Test
    public void testOnBluetoothStateChange() throws Exception {
        mCallback.onBluetoothStateChange(0, 1);

        verify(mHandler).sendMessageDelayed(any(), anyLong());
        Assert.assertNotNull(mMessage);
        Assert.assertTrue(mMessage.what == BluetoothHandler.MSG_BLUETOOTH_STATE_CHANGE);
        Assert.assertTrue(mMessage.arg1 == 0);
        Assert.assertTrue(mMessage.arg2 == 1);
    }
}
