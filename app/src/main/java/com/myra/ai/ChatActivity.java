package com.myra.ai;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class ChatActivity extends Activity {
    private LinearLayout list;
    private ScrollView scroll;
    private EditText input;
    private SharedPreferences prefs;
    private JSONArray history = new JSONArray();
    private Handler ui = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("myra", MODE_PRIVATE);
        getWindow().setStatusBarColor(Color.rgb(2, 8, 12));
        getWindow().setNavigationBarColor(Color.rgb(2, 8, 12));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(2, 8, 12));
        root.setFitsSystemWindows(true);

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(14), dp(8), dp(14), dp(8));
        TextView title = new TextView(this);
        title.setText("MYRA CHAT");
        title.setTextSize(20);
        title.setTextColor(Color.rgb(0, 230, 255));
        top.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        Button keyBtn = new Button(this);
        keyBtn.setText("KEY");
        keyBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { askKey(); }
        });
        top.addView(keyBtn);
        root.addView(top);

        scroll = new ScrollView(this);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(12), dp(4), dp(12), dp(4));
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setPadding(dp(10), dp(8), dp(10), dp(8));
        input = new EditText(this);
        input.setHint("Message likho...");
        input.setHintTextColor(Color.GRAY);
        input.setTextColor(Color.WHITE);
        input.setMaxLines(4);
        bottom.addView(input, new LinearLayout.LayoutParams(0, -2, 1f));
        Button send = new Button(this);
        send.setText("SEND");
        send.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { send(); }
        });
        bottom.addView(send);
        root.addView(bottom);

        setContentView(root);
        addBubble("Namaste! Main MYRA hu. Pehle upar KEY dabake apni API key daalo, phir baat karte hain.", false);
    }

    private void askKey() {
        final EditText k = new EditText(this);
        k.setHint("sk-ant-...");
        k.setText(prefs.getString("key", ""));
        new AlertDialog.Builder(this)
            .setTitle("Anthropic API key")
            .setView(k)
            .setPositiveButton("Save", new android.content.DialogInterface.OnClickListener() {
                public void onClick(android.content.DialogInterface d, int w) {
                    prefs.edit().putString("key", k.getText().toString().trim()).apply();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void send() {
        final String text = input.getText().toString().trim();
        if (text.isEmpty()) return;
        final String key = prefs.getString("key", "");
        if (key.isEmpty()) { askKey(); return; }
        input.setText("");
        addBubble(text, true);
        try {
            history.put(new JSONObject().put("role", "user").put("content", text));
        } catch (Exception e) { }
        final TextView wait = addBubble("...", false);
        new Thread(new Runnable() {
            public void run() {
                try {
                    final String reply = callApi(key);
                    history.put(new JSONObject().put("role", "assistant").put("content", reply));
                    ui.post(new Runnable() {
                        public void run() { wait.setText(reply); scrollDown(); }
                    });
                } catch (final Exception e) {
                    history.remove(history.length() - 1);
                    ui.post(new Runnable() {
                        public void run() { wait.setText("Error: " + e.getMessage()); scrollDown(); }
                    });
                }
            }
        }).start();
    }

    private String callApi(String key) throws Exception {
        URL url = new URL("https://api.anthropic.com/v1/messages");
        HttpURLConnection c = (HttpURLConnection) url.openConnection();
        c.setRequestMethod("POST");
        c.setRequestProperty("content-type", "application/json");
        c.setRequestProperty("x-api-key", key);
        c.setRequestProperty("anthropic-version", "2023-06-01");
        c.setDoOutput(true);
        c.setConnectTimeout(20000);
        c.setReadTimeout(60000);
        JSONObject body = new JSONObject();
        body.put("model", "claude-sonnet-5-5");
        body.put("max_tokens", 1024);
        body.put("system", "You are MYRA, a helpful personal AI assistant. Reply in the same language the user writes in (Hindi, Hinglish or English). Keep answers clear and short.");
        body.put("messages", history);
        OutputStream os = c.getOutputStream();
        os.write(body.toString().getBytes("UTF-8"));
        os.close();
        int code = c.getResponseCode();
        InputStream is = code < 400 ? c.getInputStream() : c.getErrorStream();
        BufferedReader r = new BufferedReader(new InputStreamReader(is, "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = r.readLine()) != null) sb.append(line);
        JSONObject j = new JSONObject(sb.toString());
        if (code >= 400) {
            JSONObject err = j.optJSONObject("error");
            throw new Exception(err != null ? err.optString("message") : "HTTP " + code);
        }
        return j.getJSONArray("content").getJSONObject(0).getString("text");
    }

    private TextView addBubble(String t, boolean me) {
        TextView v = new TextView(this);
        v.setText(t);
        v.setTextSize(16);
        v.setTextColor(Color.WHITE);
        v.setPadding(dp(14), dp(10), dp(14), dp(10));
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(dp(16));
        g.setColor(me ? Color.rgb(0, 90, 120) : Color.rgb(12, 22, 30));
        g.setStroke(dp(1), me ? Color.rgb(0, 230, 255) : Color.rgb(60, 80, 90));
        v.setBackground(g);
        v.setTextIsSelectable(true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.setMargins(0, dp(6), 0, dp(6));
        lp.gravity = me ? Gravity.END : Gravity.START;
        v.setLayoutParams(lp);
        list.addView(v);
        scrollDown();
        return v;
    }

    private void scrollDown() {
        scroll.post(new Runnable() {
            public void run() { scroll.fullScroll(View.FOCUS_DOWN); }
        });
    }

    private int dp(int x) {
        return (int) (x * getResources().getDisplayMetrics().density);
    }
                                      }
