package com.saebm.aria2dl;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public final class DownloadService extends Service {
    public static final String EXTRA_URL="url", EXTRA_PROXY="proxy", EXTRA_ARGUMENTS="arguments";
    private static final String CHANNEL="downloads";
    private final ExecutorService workers = Executors.newCachedThreadPool();
    private final AtomicInteger active = new AtomicInteger();
    private DownloadStore store;

    @Override public void onCreate() { super.onCreate(); store = new DownloadStore(this); createChannel(); }
    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null || intent.getStringExtra(EXTRA_URL) == null) return START_NOT_STICKY;
        active.incrementAndGet();
        startForeground(1, notification("دانلود در حال اجرا است", true));
        String url=intent.getStringExtra(EXTRA_URL), proxy=intent.getStringExtra(EXTRA_PROXY), args=intent.getStringExtra(EXTRA_ARGUMENTS);
        workers.execute(() -> runDownload(url, proxy, args));
        return START_NOT_STICKY;
    }

    private void runDownload(String url, String proxy, String args) {
        String id=UUID.randomUUID().toString();
        File dir=getExternalFilesDir("downloads"); if (dir != null) dir.mkdirs();
        DownloadRecord record=new DownloadRecord(id,url,dir == null ? "" : dir.getAbsolutePath(),"در حال دانلود","");
        store.upsert(record);
        StringBuilder output=new StringBuilder();
        try {
            String executable=new File(getApplicationInfo().nativeLibraryDir,"libaria2c.so").getAbsolutePath();
            List<String> command=CommandBuilder.build(executable,url,proxy,args,dir.getAbsolutePath());
            Process process=new ProcessBuilder(command).redirectErrorStream(true).start();
            try (BufferedReader reader=new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line; while ((line=reader.readLine()) != null) { if (output.length() < 3000) output.append(line).append('\n'); }
            }
            int code=process.waitFor();
            record.status=code == 0 ? "کامل شد" : "ناموفق";
            record.detail=code == 0 ? "" : "کد خروج: "+code+"\n"+output.toString().trim();
        } catch (Exception e) { record.status="ناموفق"; record.detail=e.getClass().getSimpleName()+": "+String.valueOf(e.getMessage()); }
        store.upsert(record);
        NotificationManager nm=getSystemService(NotificationManager.class);
        nm.notify(Math.abs(id.hashCode()), notification(record.status+": "+url, false));
        if (active.decrementAndGet() == 0) {
            if (android.os.Build.VERSION.SDK_INT >= 24) stopForeground(STOP_FOREGROUND_REMOVE);
            else stopForeground(true);
        }
    }

    private Notification notification(String text, boolean ongoing) {
        Intent open=new Intent(this,MainActivity.class);
        PendingIntent pending=PendingIntent.getActivity(this,0,open,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        Notification.Builder b = android.os.Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this,CHANNEL) : new Notification.Builder(this);
        return b.setSmallIcon(android.R.drawable.stat_sys_download).setContentTitle("Aria2DL").setContentText(text).setContentIntent(pending).setOngoing(ongoing).build();
    }
    private void createChannel() { if (android.os.Build.VERSION.SDK_INT>=26) getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel(CHANNEL,"دانلودها",NotificationManager.IMPORTANCE_LOW)); }
    @Override public IBinder onBind(Intent intent) { return null; }
    @Override public void onDestroy() { workers.shutdownNow(); super.onDestroy(); }
}
