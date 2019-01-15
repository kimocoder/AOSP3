package com.android.liveimage.picker;

import android.os.AsyncTask;
import android.util.Log;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Arrays;

import javax.net.ssl.HttpsURLConnection;


public class DownloadAsyncTask extends AsyncTask<String, Long, Integer> {

    private static final String TAG = "DownloadAsyncTask";

    private static final int READ_BUFFER_SIZE = 64 * 1024;
    private static final String GSI_LIST_URL = "https://storage.googleapis.com/treble-gsi/gsi.html";

    interface DownloadListener {
        void onDownloadToStringResult(Integer result, String downloadedString);
    }

    private DownloadListener mListener;

    private HttpsURLConnection mHttpsConnection;
    private InputStream mStream;

    // String
    private StringBuilder mStringBuilder;


    DownloadAsyncTask(DownloadListener listener) {
        mListener = listener;
    }

    @Override
    protected Integer doInBackground(String... strings) {
        Log.d(TAG, "doInBackground()");

        try {

            URL url = new URL(GSI_LIST_URL);

            mHttpsConnection = (HttpsURLConnection) url.openConnection();

            mHttpsConnection.setReadTimeout(3000);
            mHttpsConnection.setConnectTimeout(3000);
            mHttpsConnection.setRequestMethod("GET");
            mHttpsConnection.setDoInput(true);
            mHttpsConnection.connect();

            int responseCode = mHttpsConnection.getResponseCode();
            if (mHttpsConnection.getResponseCode() != HttpsURLConnection.HTTP_OK) {
                throw new IOException("HTTP error code: " + responseCode);
            }

            mStream = mHttpsConnection.getInputStream();
            mStream = new BufferedInputStream(mStream);

            byte[] bytes = new byte[READ_BUFFER_SIZE];
            int numBytesRead;


            mStringBuilder = new StringBuilder();

            while ((numBytesRead = mStream.read(bytes, 0, READ_BUFFER_SIZE)) != -1) {
                mStringBuilder.append(new String(Arrays.copyOf(bytes, numBytesRead)));
            }
            return 0;

        } catch (Exception e) {
            e.printStackTrace();
            return -1;

        } finally {
            try {
                if (mStream != null) {
                    mStream.close();
                    mStream = null;
                }
            } catch (IOException e) {
                // ignore
            }

            if (mHttpsConnection != null) {
                mHttpsConnection.disconnect();
                mHttpsConnection = null;
            }
        }
    }

    @Override
    protected void onPostExecute(Integer s) {
        Log.d(TAG, "onPostExecute(): " + s);
        mListener.onDownloadToStringResult(s, mStringBuilder.toString());
    }
}
