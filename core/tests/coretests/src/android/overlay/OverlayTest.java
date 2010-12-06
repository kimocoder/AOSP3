/*
 * Copyright (C) 2010 The Android Open Source Project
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

package android.overlay;

import com.android.frameworks.coretests.R;

import android.content.res.AssetManager;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.test.AndroidTestCase;
import android.test.suitebuilder.annotation.SmallTest;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public class OverlayTest extends AndroidTestCase {
    static private String OVERLAY_PACKAGE_PATH = "/system/overlay/overlay-FrameworksCoreTests.apk";

    private Resources mResources;

    private String readTextAsset(String path) {
        AssetManager am = mResources.getAssets();
        StringBuilder buf = new StringBuilder();
        try {
            InputStream is = am.open(path);
            int c;
            while ((c = is.read()) != -1) {
                buf.append((char)c);
            }
            is.close();
        } catch (IOException e) {
            fail(e.toString());
        }
        return buf.toString();
    }

    protected void setUp() {
        // verify invariant: overlay package present when running this test
        try {
            File file = new File(OVERLAY_PACKAGE_PATH);
            if (!file.isFile()) {
                throw new Exception();
            }
        } catch (Exception e) {
            fail("Expected overlay package " + OVERLAY_PACKAGE_PATH + " missing");
        }

        mResources = getContext().getResources();
    }

    @SmallTest
    public void testDoNotOverlayString() {
        String str = mResources.getString(R.string.do_not_overlay_string);
        assertEquals("foo", str);
    }

    @SmallTest
    public void testOverlayString() {
        String str = mResources.getString(R.string.overlay_string);
        assertEquals("bar", str);
    }

    @SmallTest
    public void testDoNotOverlayInteger() {
        int i = mResources.getInteger(R.integer.do_not_overlay_integer);
        assertEquals(0xcafebabe, i);
    }

    @SmallTest
    public void testOverlayInteger() {
        int i = mResources.getInteger(R.integer.overlay_integer);
        assertEquals(0x12341234, i);
    }

    @SmallTest
    public void testDoNotOverlayDrawable() {
        Drawable d = mResources.getDrawable(R.drawable.do_not_overlay_drawable);
        assertEquals(72, d.getIntrinsicWidth());
        assertEquals(72, d.getIntrinsicHeight());
    }

    @SmallTest
    public void testOverlayDrawable() {
        Drawable d = mResources.getDrawable(R.drawable.overlay_drawable);
        assertEquals(20, d.getIntrinsicWidth());
        assertEquals(20, d.getIntrinsicHeight());
    }

    @SmallTest
    public void testDoNotOverlayAsset() {
        String str = readTextAsset("do_not_overlay_asset.txt");
        assertEquals("foo", str);
    }

    @SmallTest
    public void testOverlayAsset() {
        String str = readTextAsset("overlay_asset.txt");
        assertEquals("overlay", str);
    }
}
