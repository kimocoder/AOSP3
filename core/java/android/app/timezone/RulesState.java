/*
 * Copyright (C) 2017 The Android Open Source Project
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

package android.app.timezone;

import android.annotation.SystemApi;
import android.os.Parcel;
import android.os.Parcelable;

import static android.app.timezone.Utils.validateNotNull;
import static android.app.timezone.Utils.validateRulesVersion;

/**
 * Description of the state of time zone rules on a device.
 *
 * <p>The following properties are included:
 * <ul>
 *     <li>
 *         systemRulesVersion - the IANA rules version that shipped with the OS. Always present.
 *         e.g. "2017a".
 *     </li>
 *     <li>
 *         distroFormatVersionSupported - the distro format version supported by this device.
 *         Always present.
 *     </li>
 *     <li>
 *         operationInProgress - {@code true} if there is an install / uninstall operation currently
 *         happening. The fields below will be left unset in this case. Always present.
 *     </li>
 *     <li>
 *         distroInstalled - {@code true} if there is a time zone distro installed,
 *         {@code false} otherwise. Installed distros currently require a reboot to become active.
 *     </li>
 *     <li>
 *         distroRulesVersion - [present if distroInstalled == true], the rules version of
 *         the installed distro.
 *     </li>
 * </ul>
 *
 * @hide
 */
@SystemApi
public final class RulesState implements Parcelable {

    private static final byte BYTE_FALSE = 0;
    private static final byte BYTE_TRUE = 1;

    private final String mSystemRulesVersion;
    private final DistroFormatVersion mDistroFormatVersionSupported;
    private final boolean mOperationInProgress;
    private final boolean mDistroInstalled;
    private final DistroRulesVersion mDistroRulesVersion;

    public RulesState(String systemRulesVersion, DistroFormatVersion distroFormatVersionSupported,
            boolean operationInProgress, boolean distroInstalled,
            DistroRulesVersion distroRulesVersion) {
        this.mSystemRulesVersion = validateRulesVersion("systemRulesVersion", systemRulesVersion);
        this.mDistroFormatVersionSupported =
                validateNotNull("distroFormatVersionSupported", distroFormatVersionSupported);
        this.mOperationInProgress = operationInProgress;
        this.mDistroInstalled = distroInstalled;
        this.mDistroRulesVersion = distroRulesVersion;
    }

    public String getSystemRulesVersion() {
        return mSystemRulesVersion;
    }

    public boolean isOperationInProgress() {
        return mOperationInProgress;
    }

    public boolean isDistroInstalled() {
        return mDistroInstalled;
    }

    public DistroRulesVersion getDistroRulesVersion() {
        return mDistroRulesVersion;
    }

    /**
     * Returns true if a distro in the specified format is supported on this device.
     */
    public boolean isDistroFormatVersionSupported(DistroFormatVersion distroFormatVersion) {
        return mDistroFormatVersionSupported.supports(distroFormatVersion);
    }

    /**
     * Returns true if the distro IANA rules version supplied is newer or the same as the version in
     * the system image data files.
     */
    public boolean isSystemVersionOlderThan(DistroRulesVersion distroRulesVersion) {
        return mSystemRulesVersion.compareTo(distroRulesVersion.getRulesVersion()) < 0;
    }

    /**
     * Returns true if the rules version supplied is better than the one currently installed. If
     * there
     */
    public boolean isInstalledDistroWorseThan(DistroRulesVersion distroRulesVersion) {
        if (mOperationInProgress) {
            throw new IllegalStateException("Distro state not known: operation in progress.");
        }
        if (!mDistroInstalled) {
            throw new IllegalStateException("No distro installed.");
        }
        return mDistroRulesVersion.isWorseThan(distroRulesVersion);
    }

    public static final Parcelable.Creator<RulesState> CREATOR
            = new Parcelable.Creator<RulesState>() {
        public RulesState createFromParcel(Parcel in) {
            return RulesState.createFromParcel(in);
        }

        public RulesState[] newArray(int size) {
            return new RulesState[size];
        }
    };

    private static RulesState createFromParcel(Parcel in) {
        String systemRulesVersion = in.readString();
        DistroFormatVersion distroFormatVersionSupported = in.readParcelable(null);
        boolean operationInProgress = in.readByte() == BYTE_TRUE;
        boolean distroInstalled = in.readByte() == BYTE_TRUE;
        DistroRulesVersion distroRulesVersion;
        if (distroInstalled) {
            distroRulesVersion = in.readParcelable(null);
        } else {
            distroRulesVersion = null;
        }
        return new RulesState(systemRulesVersion, distroFormatVersionSupported, operationInProgress,
                distroInstalled, distroRulesVersion);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel out, int flags) {
        out.writeString(mSystemRulesVersion);
        out.writeParcelable(mDistroFormatVersionSupported, 0);
        out.writeByte(mOperationInProgress ? BYTE_TRUE : BYTE_FALSE);
        out.writeByte(mDistroInstalled ? BYTE_TRUE : BYTE_FALSE);
        if (mDistroInstalled) {
            out.writeParcelable(mDistroRulesVersion, 0);
        }
    }

    @Override
    public String toString() {
        return "RulesState{" +
                "systemRulesVersion='" + mSystemRulesVersion + '\'' +
                ", distroFormatVersionSupported='" + mDistroFormatVersionSupported + '\'' +
                ", operationInProgress=" + mOperationInProgress +
                ", distroInstalled=" + mDistroInstalled +
                ", distroRulesVersion='" + mDistroRulesVersion + '\'' +
                '}';
    }
}
