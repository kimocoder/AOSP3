/*
 * Copyright 2017 The Android Open Source Project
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
 * limitations under the License
 */

package android.telephony.data;

import android.annotation.SystemApi;
import android.app.Service;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.IBinder.DeathRecipient;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.telephony.RadioNetworkConstants;
import android.telephony.Rlog;
import android.telephony.SubscriptionManager;
import android.util.SparseArray;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Base class of data service. Services that extend DataServiceBase must register the service in
 * their AndroidManifest to be detected by the framework. They must be protected by the permission
 * "android.permission.BIND_DATA_SERVICE". The data service definition in the manifest must follow
 * the following format:
 * ...
 * <service android:name=".xxxDataService"
 *     android:permission="android.permission.BIND_DATA_SERVICE" >
 *     <intent-filter>
 *         <action android:name="android.telephony.data.DataService" />
 *     </intent-filter>
 * </service>
 * @hide
 */
@SystemApi
public abstract class DataServiceBase extends Service {

    public static final String DATA_SERVICE_INTERFACE = "android.telephony.data.DataService";
    public static final String DATA_SERVICE_EXTRA_SLOT_ID = "slot_id";

    private final String mTag;

    private final int DATA_SERVICE_INTERNAL_REQUEST_INITIALIZE_SERVICE          = 1;
    private final int DATA_SERVICE_BINDER_DIED                                  = 2;
    private final int DATA_SERVICE_REQUEST_SETUP_DATA_CALL                      = 3;
    private final int DATA_SERVICE_REQUEST_DEACTIVATE_DATA_CALL                 = 4;
    private final int DATA_SERVICE_REQUEST_SET_INITIAL_ATTACH_APN               = 5;
    private final int DATA_SERVICE_REQUEST_SET_DATA_PROFILE                     = 6;
    private final int DATA_SERVICE_REQUEST_GET_DATA_CALL_LIST                   = 7;
    private final int DATA_SERVICE_REQUEST_REGISTER_DATA_CALL_LIST_CHANGED      = 8;
    private final int DATA_SERVICE_REQUEST_UNREGISTER_DATA_CALL_LIST_CHANGED    = 9;
    private final int DATA_SERVICE_INDICATION_DATA_CALL_LIST_CHANGED            = 10;

    private final String DATA_SERVICE_PARAM_SLOT_ID = "slot_id";
    private final String DATA_SERVICE_PARAM_CALLBACK = "callback";

    private final String SETUP_DATA_CALL_PARAM_ACCESS_NETWORK = "access_network";
    private final String SETUP_DATA_CALL_PARAM_DATA_PROFILE = "data_profile";
    private final String SETUP_DATA_CALL_PARAM_IS_ROAMING = "is_roaming";
    private final String SETUP_DATA_CALL_PARAM_ALLOW_ROAMING = "allow_roaming";
    private final String SETUP_DATA_CALL_PARAM_IS_HANDOVER = "is_handover";

    private final String DEACTIVATE_DATA_CALL_PARAM_CALL_ID = "call_id";
    private final String DEACTIVATE_DATA_CALL_PARAM_REASON_SHUTDOWN = "reason_shutdown";
    private final String DEACTIVATE_DATA_CALL_PARAM_IS_HANDOVER = "is_handover";

    private final String SET_INITIAL_ATTACH_APN_PARAM_DATA_PROFILE = "data_profile";
    private final String SET_INITIAL_ATTACH_APN_PARAM_IS_ROAMING = "is_roaming";

    private final String SET_DATA_PROFILE_PARAM_DATA_PROFILES = "data_profiles";
    private final String SET_DATA_PROFILE_PARAM_IS_ROAMING = "is_roaming";

    private final String DATA_CALL_LIST_CHANGED_INDICATION_DATA_CALL_LIST = "data_call_list";

    private final HandlerThread mHandlerThread;

    private final DataServiceHandler mHandler;

    private final Map<IBinder, DeathRecipient> mDeathRecipients = new HashMap<>();

    private final SparseArray<DataServiceImpl> mServiceMap = new SparseArray<>();

    private final SparseArray<IDataServiceWrapper> mBinderMap = new SparseArray<>();

    /**
     * The abstract class of the actual data service implementation. The data service provider
     * must extend this class to support data connection. Note that each instance of data service
     * is associated with one physical SIM slot.
     */
    public abstract class DataServiceImpl {

        private final String mTag;

        private final int mSlotId;

        private boolean mDied = false;

        private final List<IDataServiceCallback> mDataCallListChangedCallbacks = new ArrayList<>();

        public DataServiceImpl(String tag, int slotId) {
            mSlotId = slotId;
            mTag = tag + "-" + slotId;
        }

        /**
         * @return SIM slot id the data service associated with.
         */
        protected int getSlotId() { return mSlotId; }

        /**
         * Setup a data connection. The data service provider must implement this method to support
         * establishing a packet data connection. When completed or error, the service must invoke
         * the provided callback to notify the platform.
         *
         * @param accessNetwork Access network that the data call will be established on. Should be
         *                      one of {@link RadioNetworkConstants.AccessNetworks}.
         *
         * @param dataProfile Data profile used for data call setup. See {@link DataProfile}
         * @param isRoaming True if the device is data roaming.
         * @param allowRoaming True if data roaming is allowed by the user.
         * @param isHandover True if the request is for IWLAN handover.
         * @param callback The result callback for this request.
         */
        protected abstract void setupDataCall(int accessNetwork, DataProfile dataProfile,
                                              boolean isRoaming, boolean allowRoaming,
                                              boolean isHandover, DataServiceCallback callback);

        /**
         * Deactivate a data connection. The data service provider must implement this method to
         * support data connection tear down. When completed or error, the service must invoke the
         * provided callback to notify the platform.
         *
         * @param cid Call id returned in the callback of {@link DataServiceImpl#setupDataCall(int,
         * DataProfile, boolean, boolean, boolean, DataServiceCallback)}
         * @param reasonRadioShutDown True if the deactivate request reason is device shut down.
         * @param isHandover True if the request is for IWLAN handover.
         * @param callback The result callback for this request.
         */
        protected abstract void deactivateDataCall(int cid, boolean reasonRadioShutDown,
                                                   boolean isHandover,
                                                   DataServiceCallback callback);

        /**
         * Set an APN to initial attach network.
         *
         * @param dataProfile Data profile used for data call setup. See {@link DataProfile}
         * @param isRoaming True if the device is data roaming.
         * @param callback The result callback for this request.
         */
        protected void setInitialAttachApn(DataProfile dataProfile, boolean isRoaming,
                                           DataServiceCallback callback) {
            // no-op
        }

        /**
         * Send current carrier's data profiles to the data service.
         *
         * @param dps A list of data profiles.
         * @param isRoaming True if the device is data roaming.
         * @param callback The result callback for this request.
         */
        protected void setDataProfile(ArrayList<DataProfile> dps, boolean isRoaming,
                                      DataServiceCallback callback) {
            // no-op
        }

        /**
         * Get the active data call list
         *
         * @param callback The result callback for this request.
         */
        protected abstract void getDataCallList(DataServiceCallback callback);

        private void registerForDataCallListChanged(IDataServiceCallback callback) {
            synchronized (mDataCallListChangedCallbacks) {
                mDataCallListChangedCallbacks.add(callback);
            }
        }

        private void unregisterForDataCallListChanged(IDataServiceCallback callback) {
            synchronized (mDataCallListChangedCallbacks) {
                mDataCallListChangedCallbacks.remove(callback);
            }
        }

        /**
         * Notify the current data call list changed. Data service must invoke this method whenever
         * there is any data call status changed.
         *
         * @param dataCallList List of the current active data call.
         */
        protected final void notifyDataCallListChanged(List<DataCallResponse> dataCallList) {
            for (IDataServiceCallback callback : mDataCallListChangedCallbacks) {
                Message msg = mHandler.obtainMessage(
                        DATA_SERVICE_INDICATION_DATA_CALL_LIST_CHANGED);
                Bundle params = msg.getData();
                params.putBinder(DATA_SERVICE_PARAM_CALLBACK, callback.asBinder());
                params.putParcelableArrayList(DATA_CALL_LIST_CHANGED_INDICATION_DATA_CALL_LIST,
                        new ArrayList<>(dataCallList));
                msg.sendToTarget();
            }
        }

        /**
         * Called when the instance of data service is died (e.g. got unbind or binder died).
         */
        protected void onDied() {
            mDied = true;
            mDataCallListChangedCallbacks.clear();
        }

        protected final void log(String s) {
            Rlog.d(mTag, s);
        }

        protected final void loge(String s) {
            Rlog.e(mTag, s);
        }
    }

    private class DataServiceHandler extends Handler {

        DataServiceHandler(Looper looper) {
            super(looper);
        }

        @Override
        public void handleMessage(Message message) {
            Bundle params = message.getData();
            DataServiceCallback exposedCallback;
            final IDataServiceCallback callback = (IDataServiceCallback) params.getBinder(
                    DATA_SERVICE_PARAM_CALLBACK);;
            final int slotId = params.getInt(DATA_SERVICE_PARAM_SLOT_ID);
            DataServiceImpl service;
            synchronized (mServiceMap) {
                service = mServiceMap.get(slotId);
            }

            switch (message.what) {
                case DATA_SERVICE_INTERNAL_REQUEST_INITIALIZE_SERVICE:
                    service = createDataService(message.arg1);
                    if (service != null) {
                        mServiceMap.put(slotId, service);
                    }
                    break;
                case DATA_SERVICE_BINDER_DIED:
                    if (!service.mDied) {
                        service.onDied();
                    }
                    break;
                case DATA_SERVICE_REQUEST_SETUP_DATA_CALL:
                    if (service == null) break;
                    exposedCallback = new DataServiceCallback() {
                        @Override
                        public void onSetupDataCallComplete(int result, DataCallResponse response) {
                            try {
                                log("onSetupDataCallComplete. result=" + result);
                                if (callback != null ) {
                                    callback.onSetupDataCallComplete(result, response);
                                }
                            } catch (RemoteException e) {
                                loge("Failed to call onSetupDataCallComplete. " + e);
                            }
                            unlinkToDeath(callback);
                        }
                    };

                    service.setupDataCall(
                            params.getInt(SETUP_DATA_CALL_PARAM_ACCESS_NETWORK),
                            params.getParcelable(SETUP_DATA_CALL_PARAM_DATA_PROFILE),
                            params.getBoolean(SETUP_DATA_CALL_PARAM_IS_ROAMING),
                            params.getBoolean(SETUP_DATA_CALL_PARAM_ALLOW_ROAMING),
                            params.getBoolean(SETUP_DATA_CALL_PARAM_IS_HANDOVER),
                            exposedCallback);
                    break;
                case DATA_SERVICE_REQUEST_DEACTIVATE_DATA_CALL:
                    if (service == null) break;
                    exposedCallback = new DataServiceCallback() {
                        @Override
                        public void onDeactivateDataCallComplete(int result) {
                            try {
                                log("onDeactivateDataCallComplete. result=" + result);
                                if (callback != null ) {
                                    callback.onDeactivateDataCallComplete(result);
                                }
                            } catch (RemoteException e) {
                                loge("Failed to call onDeactivateDataCallComplete. " + e);
                            }
                            unlinkToDeath(callback);
                        }
                    };

                    service.deactivateDataCall(
                            params.getInt(DEACTIVATE_DATA_CALL_PARAM_CALL_ID),
                            params.getBoolean(DEACTIVATE_DATA_CALL_PARAM_REASON_SHUTDOWN),
                            params.getBoolean(DEACTIVATE_DATA_CALL_PARAM_IS_HANDOVER),
                            exposedCallback);
                    break;
                case DATA_SERVICE_REQUEST_SET_INITIAL_ATTACH_APN:
                    if (service == null) break;
                    exposedCallback = new DataServiceCallback() {
                        @Override
                        public void onSetInitialAttachApnComplete(int result) {
                            try {
                                log("onSetInitialAttachApnComplete. result=" + result);
                                if (callback != null ) {
                                    callback.onSetInitialAttachApnComplete(result);
                                }
                            } catch (RemoteException e) {
                                loge("Failed to call onSetInitialAttachApnComplete. " + e);
                            }
                            unlinkToDeath(callback);
                        }
                    };

                    service.setInitialAttachApn(
                            params.getParcelable(SET_INITIAL_ATTACH_APN_PARAM_DATA_PROFILE),
                            params.getBoolean(SET_INITIAL_ATTACH_APN_PARAM_IS_ROAMING),
                            exposedCallback);
                    break;
                case DATA_SERVICE_REQUEST_SET_DATA_PROFILE:
                    if (service == null) break;
                    exposedCallback = new DataServiceCallback() {
                        @Override
                        public void onSetDataProfileComplete(int result) {
                            try {
                                log("onSetDataProfileComplete. result=" + result);
                                if (callback != null ) {
                                    callback.onSetDataProfileComplete(result);
                                }
                            } catch (RemoteException e) {
                                loge("Failed to call onSetDataProfileComplete. " + e);
                            }
                            unlinkToDeath(callback);
                        }
                    };

                    service.setDataProfile(
                            params.getParcelableArrayList(SET_DATA_PROFILE_PARAM_DATA_PROFILES),
                            params.getBoolean(SET_DATA_PROFILE_PARAM_IS_ROAMING),
                            exposedCallback);
                    break;
                case DATA_SERVICE_REQUEST_GET_DATA_CALL_LIST:
                    if (service == null) break;
                    exposedCallback = new DataServiceCallback() {
                        @Override
                        public void onGetDataCallListComplete(int result,
                                                              List<DataCallResponse> dataCallList) {
                            try {
                                log("onGetDataCallListComplete. result=" + result);
                                if (callback != null ) {
                                    callback.onGetDataCallListComplete(result, dataCallList);
                                }
                            } catch (RemoteException e) {
                                loge("Failed to call onGetDataCallListComplete. " + e);
                            }
                            unlinkToDeath(callback);
                        }
                    };

                    service.getDataCallList(exposedCallback);
                    break;
                case DATA_SERVICE_REQUEST_REGISTER_DATA_CALL_LIST_CHANGED:
                    if (service == null) break;
                    exposedCallback = new DataServiceCallback() {
                        @Override
                        public void onDataCallListChanged(List<DataCallResponse> dataCallList) {
                            try {
                                log("onDataCallListChanged");
                                if (callback != null ) {
                                    callback.onDataCallListChanged(dataCallList);
                                }
                            } catch (RemoteException e) {
                                loge("Failed to call onDataCallListChanged. " + e);
                            }
                        }
                    };
                    service.registerForDataCallListChanged(callback/*exposedCallback*/);
                    break;
                case DATA_SERVICE_REQUEST_UNREGISTER_DATA_CALL_LIST_CHANGED:
                    if (service == null) break;
                    service.unregisterForDataCallListChanged(callback);
                    unlinkToDeath(callback);
                    break;
                case DATA_SERVICE_INDICATION_DATA_CALL_LIST_CHANGED:
                    if (service == null) break;
                    ArrayList<DataCallResponse> dcList = params.getParcelableArrayList(
                            DATA_CALL_LIST_CHANGED_INDICATION_DATA_CALL_LIST);
                    try {
                        callback.onDataCallListChanged(dcList);
                    } catch (RemoteException e) {
                        loge("Failed to call onDataCallListChanged. " + e);
                    }
                    break;
            }
        }
    }

    protected DataServiceBase(String tag) {
        mTag = tag;

        mHandlerThread = new HandlerThread(mTag);
        mHandlerThread.start();

        mHandler = new DataServiceHandler(mHandlerThread.getLooper());
        log("Data service created");
    }

    /**
     * Create the actual implementation of data service object {@link DataServiceImpl}.
     *
     * @param slotId SIM slot id the data service associated with.
     * @return Data service object
     */
    protected abstract DataServiceImpl createDataService(int slotId);

    @Override
    public IBinder onBind(Intent intent) {
        int slotId = intent.getIntExtra(
                DATA_SERVICE_EXTRA_SLOT_ID, SubscriptionManager.INVALID_SIM_SLOT_INDEX);

        if (!SubscriptionManager.isValidSlotIndex(slotId)) {
            loge("Invalid slot id " + slotId);
            return null;
        }

        log("onBind: slot id=" + slotId);

        IDataServiceWrapper binder = mBinderMap.get(slotId);
        if (binder == null) {
            Message msg = mHandler.obtainMessage(DATA_SERVICE_INTERNAL_REQUEST_INITIALIZE_SERVICE);
            msg.arg1 = slotId;
            msg.sendToTarget();

            binder = new IDataServiceWrapper(slotId);
            mBinderMap.put(slotId, binder);
        }

        return binder;
    }

    @Override
    public boolean onUnbind (Intent intent) {
        int slotId = intent.getIntExtra(DATA_SERVICE_EXTRA_SLOT_ID,
                SubscriptionManager.INVALID_SIM_SLOT_INDEX);
        if (mBinderMap.get(slotId) != null) {
            DataServiceImpl service;
            synchronized (mServiceMap) {
                service = mServiceMap.get(slotId);
            }
            if (service != null) {
                service.onDied();
            }
            mBinderMap.remove(slotId);
        }

        // If all clients unbinds, quit the handler thread
        if (mBinderMap.size() == 0) {
            mHandlerThread.quit();
        }

        return false;
    }

    private void unlinkToDeath(IDataServiceCallback callback) {
        if (callback == null) return;
        DeathRecipient deathRecipient = mDeathRecipients.remove(callback.asBinder());
        if (deathRecipient != null) {
            callback.asBinder().unlinkToDeath(deathRecipient, 0);
        }
    }

    /**
     * A wrapper around IDataService that forwards calls to implementations of
     * {@link DataServiceBase}.
     */
    private class IDataServiceWrapper extends IDataService.Stub {

        private final int mSlotId;

        IDataServiceWrapper(int slotId) {
            mSlotId = slotId;
        }

        private void linkToDeath(IDataServiceCallback callback) {
            if (callback != null) {
                DeathRecipient deathRecipient = () -> {
                    mDeathRecipients.remove(callback.asBinder());
                    Message msg = mHandler.obtainMessage(DATA_SERVICE_BINDER_DIED);
                    msg.getData().putInt(DATA_SERVICE_PARAM_SLOT_ID, mSlotId);
                    msg.sendToTarget();
                };
                try {
                    callback.asBinder().linkToDeath(deathRecipient, 0);
                    mDeathRecipients.put(callback.asBinder(), deathRecipient);
                } catch (RemoteException e) {
                    loge("Can't link to death. " + e);
                }
            }
        }

        @Override
        public void setupDataCall(int accessNetwork, DataProfile dataProfile,
                                  boolean isRoaming, boolean allowRoaming, boolean isHandover,
                                  IDataServiceCallback callback) {
            linkToDeath(callback);

            Message msg = mHandler.obtainMessage(DATA_SERVICE_REQUEST_SETUP_DATA_CALL);
            Bundle params = msg.getData();
            params.putInt(DATA_SERVICE_PARAM_SLOT_ID, mSlotId);
            params.putInt(SETUP_DATA_CALL_PARAM_ACCESS_NETWORK, accessNetwork);
            params.putParcelable(SETUP_DATA_CALL_PARAM_DATA_PROFILE, dataProfile);
            params.putBoolean(SETUP_DATA_CALL_PARAM_IS_ROAMING, isRoaming);
            params.putBoolean(SETUP_DATA_CALL_PARAM_ALLOW_ROAMING, allowRoaming);
            params.putBoolean(SETUP_DATA_CALL_PARAM_IS_HANDOVER, isHandover);
            params.putBinder(DATA_SERVICE_PARAM_CALLBACK, callback.asBinder());

            msg.sendToTarget();
        }

        @Override
        public void deactivateDataCall(int cid, boolean reasonRadioShutDown, boolean isHandover,
                                       IDataServiceCallback callback) {
            linkToDeath(callback);

            Message msg = mHandler.obtainMessage(DATA_SERVICE_REQUEST_DEACTIVATE_DATA_CALL);
            Bundle params = msg.getData();
            params.putInt(DATA_SERVICE_PARAM_SLOT_ID, mSlotId);
            params.putInt(DEACTIVATE_DATA_CALL_PARAM_CALL_ID, cid);
            params.putBoolean(DEACTIVATE_DATA_CALL_PARAM_REASON_SHUTDOWN, reasonRadioShutDown);
            params.putBoolean(DEACTIVATE_DATA_CALL_PARAM_IS_HANDOVER, isHandover);
            params.putBinder(DATA_SERVICE_PARAM_CALLBACK, callback.asBinder());

            msg.sendToTarget();
        }

        @Override
        public void setInitialAttachApn(DataProfile dataProfile, boolean isRoaming,
                                        IDataServiceCallback callback) {
            linkToDeath(callback);

            Message msg = mHandler.obtainMessage(DATA_SERVICE_REQUEST_SET_INITIAL_ATTACH_APN);
            Bundle params = msg.getData();
            params.putInt(DATA_SERVICE_PARAM_SLOT_ID, mSlotId);
            params.putParcelable(SET_INITIAL_ATTACH_APN_PARAM_DATA_PROFILE, dataProfile);
            params.putBoolean(SET_INITIAL_ATTACH_APN_PARAM_IS_ROAMING, isRoaming);
            params.putBinder(DATA_SERVICE_PARAM_CALLBACK, callback.asBinder());

            msg.sendToTarget();
        }

        @Override
        public void setDataProfile(List<DataProfile> dps, boolean isRoaming,
                                   IDataServiceCallback callback) {
            linkToDeath(callback);

            Message msg = mHandler.obtainMessage(DATA_SERVICE_REQUEST_SET_DATA_PROFILE);
            Bundle params = msg.getData();
            params.putInt(DATA_SERVICE_PARAM_SLOT_ID, mSlotId);
            params.putParcelableArrayList(SET_DATA_PROFILE_PARAM_DATA_PROFILES,
                    new ArrayList<>(dps));
            params.putBoolean(SET_DATA_PROFILE_PARAM_IS_ROAMING, isRoaming);
            params.putBinder(DATA_SERVICE_PARAM_CALLBACK, callback.asBinder());

            msg.sendToTarget();
        }

        @Override
        public void getDataCallList(IDataServiceCallback callback) {
            linkToDeath(callback);

            Message msg = mHandler.obtainMessage(DATA_SERVICE_REQUEST_GET_DATA_CALL_LIST);
            Bundle params = msg.getData();
            params.putInt(DATA_SERVICE_PARAM_SLOT_ID, mSlotId);
            params.putBinder(DATA_SERVICE_PARAM_CALLBACK, callback.asBinder());

            msg.sendToTarget();
        }

        @Override
        public void registerForDataCallListChanged(IDataServiceCallback callback) {
            linkToDeath(callback);

            Message msg = mHandler.obtainMessage(
                    DATA_SERVICE_REQUEST_REGISTER_DATA_CALL_LIST_CHANGED);
            Bundle params = msg.getData();
            params.putInt(DATA_SERVICE_PARAM_SLOT_ID, mSlotId);
            params.putBinder(DATA_SERVICE_PARAM_CALLBACK, callback.asBinder());

            msg.sendToTarget();
        }

        @Override
        public void unregisterForDataCallListChanged(IDataServiceCallback callback) {
            if (callback == null) {
                loge("Callback is null");
                return;
            }

            Message msg = mHandler.obtainMessage(
                    DATA_SERVICE_REQUEST_UNREGISTER_DATA_CALL_LIST_CHANGED);
            Bundle params = msg.getData();
            params.putInt(DATA_SERVICE_PARAM_SLOT_ID, mSlotId);
            params.putBinder(DATA_SERVICE_PARAM_CALLBACK, callback.asBinder());

            msg.sendToTarget();
        }
    }

    protected final void log(String s) {
        Rlog.d(mTag, s);
    }

    protected final void loge(String s) {
        Rlog.e(mTag, s);
    }
}
