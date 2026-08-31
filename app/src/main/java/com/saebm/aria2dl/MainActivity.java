package com.saebm.aria2dl;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import java.util.ArrayList;

public final class MainActivity extends Activity {
    private final ArrayList<DownloadRecord> records = new ArrayList<>();
    private ArrayAdapter<DownloadRecord> adapter;
    private DownloadStore store;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        store = new DownloadStore(this);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, records);
        ((ListView) findViewById(R.id.list)).setAdapter(adapter);
        findViewById(R.id.start).setOnClickListener(v -> startDownload());
        link(R.id.repo, "https://github.com/sae13/aria2dl");
        link(R.id.email, "mailto:saeb@00989133917225.ir");
        link(R.id.telegram, "https://t.me/saeb_m");
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7);
        }
    }

    @Override protected void onResume() { super.onResume(); refresh(); }

    private void startDownload() {
        EditText url = findViewById(R.id.url), proxy = findViewById(R.id.proxy), extra = findViewById(R.id.extra);
        try {
            CommandBuilder.build("aria2c", url.getText().toString(), proxy.getText().toString(), extra.getText().toString(), getExternalFilesDir("downloads").getAbsolutePath());
            url.setError(null); proxy.setError(null); extra.setError(null);
            Intent intent = new Intent(this, DownloadService.class)
                    .putExtra(DownloadService.EXTRA_URL, url.getText().toString().trim())
                    .putExtra(DownloadService.EXTRA_PROXY, proxy.getText().toString().trim())
                    .putExtra(DownloadService.EXTRA_ARGUMENTS, extra.getText().toString());
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent); else startService(intent);
            url.setText("");
            refresh();
        } catch (IllegalArgumentException e) {
            String message = e.getMessage();
            if (message != null && message.contains("پراکسی")) proxy.setError(message);
            else if (message != null && message.contains("نقلقول")) extra.setError(message);
            else url.setError(message);
        }
    }

    private void refresh() { records.clear(); records.addAll(store.load()); if (adapter != null) adapter.notifyDataSetChanged(); }
    private void link(int id, String uri) { ((TextView)findViewById(id)).setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(uri)))); }
}
