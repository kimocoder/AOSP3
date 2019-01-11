package com.android.androidontap;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.AndroidOnTapManager;
import android.os.UserHandle;

public class BootCompletedReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();

        android.util.Log.d("SSSS", action);

        Intent startServiceIntent = new Intent(context, AndroidOnTapInstallationService.class);
        startServiceIntent.setAction(AndroidOnTapManager.ACTION_NOTIFY_IF_IN_USE);
        context.startServiceAsUser(startServiceIntent, UserHandle.SYSTEM);
    }
}
