package com.kira.smartalarm;

import android.content.Context;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.SecureRandom;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class Leaderboard {
    static final String BASE = "https://smart-alarm-leaderboard.smartalarm-kira.workers.dev";

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public static class ApiException extends Exception {
        int code;

        ApiException(int i) {
            super("http " + i);
            this.code = i;
        }
    }

    static String deviceId(Context context) {
        String string = Store.p(context).getString("lb_device", null);
        if (string == null) {
            char[] charArray = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789".toCharArray();
            SecureRandom secureRandom = new SecureRandom();
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 24; i++) {
                sb.append(charArray[secureRandom.nextInt(charArray.length)]);
            }
            String sb2 = sb.toString();
            Store.p(context).edit().putString("lb_device", sb2).commit();
            return sb2;
        }
        return string;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String token(Context context) {
        return Store.p(context).getString("lb_token", null);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String nick(Context context) {
        return Store.p(context).getString("lb_nick", null);
    }

    static String req(String str, String str2, String str3) throws Exception {
        InputStream inputStream;
        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(BASE + str2).openConnection();
        httpURLConnection.setConnectTimeout(8000);
        httpURLConnection.setReadTimeout(8000);
        httpURLConnection.setRequestMethod(str);
        httpURLConnection.setRequestProperty("Accept", "application/json");
        if (str3 != null) {
            httpURLConnection.setDoOutput(true);
            httpURLConnection.setRequestProperty("Content-Type", "application/json");
            OutputStream outputStream = httpURLConnection.getOutputStream();
            outputStream.write(str3.getBytes("UTF-8"));
            outputStream.close();
        }
        int responseCode = httpURLConnection.getResponseCode();
        try {
            inputStream = responseCode < 400 ? httpURLConnection.getInputStream() : httpURLConnection.getErrorStream();
        } catch (Exception e) {
            inputStream = null;
        }
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bArr = new byte[4096];
        while (inputStream != null) {
            int read = inputStream.read(bArr);
            if (read <= 0) {
                break;
            }
            byteArrayOutputStream.write(bArr, 0, read);
        }
        if (inputStream != null) {
            inputStream.close();
        }
        httpURLConnection.disconnect();
        if (responseCode >= 400) {
            throw new ApiException(responseCode);
        }
        return new String(byteArrayOutputStream.toByteArray(), "UTF-8");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void register(Context context, String str) throws Exception {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("device_id", deviceId(context));
        jSONObject.put("nickname", str);
        Store.p(context).edit().putString("lb_token", new JSONObject(req("POST", "/register", jSONObject.toString())).getString("token")).putString("lb_nick", str).commit();
    }

    static boolean submit(Context context, long j) {
        String str = token(context);
        if (str == null) {
            return false;
        }
        try {
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("device_id", deviceId(context));
            jSONObject.put("token", str);
            jSONObject.put("solve_ms", j);
            req("POST", "/submit", jSONObject.toString());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void submitAsync(Context context, final long j) {
        if (token(context) == null) {
            return;
        }
        final Context applicationContext = context.getApplicationContext();
        new Thread(new Runnable() { // from class: com.kira.smartalarm.Leaderboard.1
            @Override // java.lang.Runnable
            public void run() {
                if (Leaderboard.submit(applicationContext, j)) {
                    return;
                }
                Store.p(applicationContext).edit().putLong("lb_retry", j).commit();
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void retryOnce(Context context) {
        final long j = Store.p(context).getLong("lb_retry", 0L);
        if (j == 0 || token(context) == null) {
            return;
        }
        Store.p(context).edit().remove("lb_retry").commit();
        final Context applicationContext = context.getApplicationContext();
        new Thread(new Runnable() { // from class: com.kira.smartalarm.Leaderboard.2
            @Override // java.lang.Runnable
            public void run() {
                Leaderboard.submit(applicationContext, j);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static JSONObject top(Context context, String str) throws Exception {
        return new JSONObject(req("GET", "/top?view=" + str, null));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static JSONObject roomGet(long j) throws Exception {
        return new JSONObject(req("GET", "/room?since=" + j + "&limit=100", null));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void roomSend(Context context, String str) throws Exception {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("device_id", deviceId(context));
        jSONObject.put("token", token(context));
        jSONObject.put("body", str);
        req("POST", "/room", jSONObject.toString());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean report(Context context, long j) {
        String str = token(context);
        if (str == null) {
            return false;
        }
        try {
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("device_id", deviceId(context));
            jSONObject.put("token", str);
            jSONObject.put("message_id", j);
            req("POST", "/report", jSONObject.toString());
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
