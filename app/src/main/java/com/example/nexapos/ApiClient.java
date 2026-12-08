package com.example.nexapos;

import android.app.Activity;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Talks to the PHP API. The request runs on a background thread and the result
 * is handed back to the Activity on the UI thread through a Callback.
 */
public final class ApiClient {
    private ApiClient() { }

    public interface Callback {
        void onSuccess(String body);
    }

    public static void get(Activity activity, String file, Callback callback) {
        run(activity, file, null, callback, true);
    }

    /** Same as get(), but shows no Toast when the server cannot be reached. */
    public static void getQuiet(Activity activity, String file, Callback callback) {
        run(activity, file, null, callback, false);
    }

    public static void post(Activity activity, String file, Map<String, String> params, Callback callback) {
        run(activity, file, params, callback, true);
    }

    /** True when the POST reply is {"success":true,...}. */
    public static boolean isSuccess(String body) {
        try { return new JSONObject(body).optBoolean("success", false); }
        catch (Exception exception) { return false; }
    }

    /** The "message" text of a POST reply. */
    public static String messageOf(Activity activity, String body) {
        try { return new JSONObject(body).optString("message", activity.getString(R.string.error_bad_response)); }
        catch (Exception exception) { return activity.getString(R.string.error_bad_response); }
    }

    private static void run(final Activity activity, String file, final Map<String, String> params,
                            final Callback callback, final boolean showError) {
        final String address = activity.getString(R.string.api_base_url) + file;
        new Thread(() -> {
            String result = null;
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(address).openConnection();
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(8000);
                if (params != null) {
                    byte[] body = encode(params).getBytes(StandardCharsets.UTF_8);
                    connection.setRequestMethod("POST");
                    connection.setDoOutput(true);
                    connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                    connection.setFixedLengthStreamingMode(body.length);
                    try (OutputStream out = connection.getOutputStream()) { out.write(body); }
                }
                int code = connection.getResponseCode();
                InputStream in = code >= 400 ? connection.getErrorStream() : connection.getInputStream();
                if (in == null) { throw new IOException("No response body"); }
                ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                byte[] chunk = new byte[4096];
                int read;
                while ((read = in.read(chunk)) != -1) { buffer.write(chunk, 0, read); }
                in.close();
                result = buffer.toString("UTF-8");
            } catch (Exception exception) {
                result = null;  // Server unreachable or broken; handled below.
            } finally {
                if (connection != null) { connection.disconnect(); }
            }
            final String text = result;
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) { return; }
                if (text == null) {
                    if (showError) {
                        Toast.makeText(activity, R.string.error_server, Toast.LENGTH_SHORT).show();
                    }
                    return;
                }
                callback.onSuccess(text);
            });
        }).start();
    }

    private static String encode(Map<String, String> params) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (sb.length() > 0) { sb.append('&'); }
            sb.append(URLEncoder.encode(entry.getKey(), "UTF-8"))
              .append('=')
              .append(URLEncoder.encode(entry.getValue(), "UTF-8"));
        }
        return sb.toString();
    }
}
