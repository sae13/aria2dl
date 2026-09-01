package com.saebm.aria2dl;

import android.app.*;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public final class DownloadService extends Service {
    public static final String EXTRA_URL="url", EXTRA_PROXY="proxy", EXTRA_ARGUMENTS="arguments", EXTRA_RECORD_ID="recordId";
    private static final String CHANNEL="downloads";
    private final ExecutorService workers=Executors.newCachedThreadPool(); private final AtomicInteger active=new AtomicInteger();
    private final DownloadSessions sessions=DownloadSessions.shared();
    private DownloadStore store; private Context localized;
    @Override public void onCreate(){super.onCreate();localized=LocaleManager.wrap(this);store=new DownloadStore(this);createChannel();}
    @Override public int onStartCommand(Intent intent,int flags,int startId){
        if(intent==null)return START_NOT_STICKY;
        DownloadRecord record=null; String id=intent.getStringExtra(EXTRA_RECORD_ID); if(id!=null)record=store.find(id);
        if(record==null){
            String url=intent.getStringExtra(EXTRA_URL); if(url==null)return START_NOT_STICKY;
            File dir=getExternalFilesDir("downloads"); if(dir==null)return START_NOT_STICKY; dir.mkdirs();
            String name=DownloadRecord.inferFilename(url); if(name.isEmpty())name="download-"+System.currentTimeMillis();
            record=new DownloadRecord(UUID.randomUUID().toString(),url,intent.getStringExtra(EXTRA_PROXY),intent.getStringExtra(EXTRA_ARGUMENTS),dir.getAbsolutePath(),name,DownloadRecord.RUNNING,"","");
        }
        if(!sessions.reserve(record.id))return START_NOT_STICKY;
        try { CommandBuilder.build("aria2c",record); }
        catch(Exception e){sessions.finish(record.id);return START_NOT_STICKY;}
        DownloadRecord previous=new DownloadRecord(record.id,record.url,record.proxy,record.arguments,record.outputDirectory,record.outputFilename,record.status,record.detail,record.finalFilePath);
        record.status=DownloadRecord.RUNNING; record.detail="";
        if(!store.upsert(record)){sessions.finish(record.id);return START_NOT_STICKY;}
        active.incrementAndGet();
        try { startForeground(1,notification(localized.getString(R.string.notification_running),true));
            DownloadRecord selected=record; workers.execute(()->runDownload(selected));
        } catch(Exception e) { active.decrementAndGet(); store.upsert(previous); sessions.finish(record.id); return START_NOT_STICKY; }
        return START_NOT_STICKY;
    }
    private void runDownload(DownloadRecord record){
        StringBuilder output=new StringBuilder(); Process process=null;
        try{
            if(!sessions.claim(record.id))return;
            String executable=new File(getApplicationInfo().nativeLibraryDir,"libaria2c.so").getAbsolutePath();
            List<String> command=CommandBuilder.build(executable,record);
            process=new ProcessBuilder(command).redirectErrorStream(true).start();
            if(!sessions.register(record.id,process)){process.destroy();return;}
            try(BufferedReader reader=new BufferedReader(new InputStreamReader(process.getInputStream(),StandardCharsets.UTF_8))){String line;while((line=reader.readLine())!=null)if(output.length()<3000)output.append(line).append('\n');}
            int code=process.waitFor(); record.status=code==0?DownloadRecord.COMPLETED:DownloadRecord.FAILED;
            record.detail=code==0?"":localized.getString(R.string.exit_code,code)+"\n"+output.toString().trim();
            if(code==0)record.finalFilePath=new File(record.outputDirectory,record.outputFilename).getAbsolutePath();
        }catch(Exception e){record.status=DownloadRecord.FAILED;record.detail=e.getClass().getSimpleName()+": "+String.valueOf(e.getMessage());}
        finally{
            sessions.unregister(record.id);
            sessions.runUnlessCancelled(record.id,()->{
                store.upsert(record); getSystemService(NotificationManager.class).notify(Math.abs(record.id.hashCode()),notification(statusText(record)+": "+record.url,false));
            });
            sessions.finish(record.id);
            if(active.decrementAndGet()==0){if(android.os.Build.VERSION.SDK_INT>=24)stopForeground(STOP_FOREGROUND_REMOVE);else stopForeground(true);}
        }
    }
    private String statusText(DownloadRecord r){return localized.getString(DownloadRecord.COMPLETED.equals(r.status)?R.string.status_completed:DownloadRecord.RUNNING.equals(r.status)?R.string.status_running:R.string.status_failed);}
    private Notification notification(String text,boolean ongoing){Intent open=new Intent(this,HistoryActivity.class);PendingIntent p=PendingIntent.getActivity(this,0,open,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);Notification.Builder b=android.os.Build.VERSION.SDK_INT>=26?new Notification.Builder(this,CHANNEL):new Notification.Builder(this);return b.setSmallIcon(android.R.drawable.stat_sys_download).setContentTitle(localized.getString(R.string.app_name)).setContentText(text).setContentIntent(p).setOngoing(ongoing).build();}
    private void createChannel(){if(android.os.Build.VERSION.SDK_INT>=26)getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel(CHANNEL,localized.getString(R.string.downloads_channel),NotificationManager.IMPORTANCE_LOW));}
    @Override public IBinder onBind(Intent intent){return null;} @Override public void onDestroy(){workers.shutdownNow();super.onDestroy();}
    public static boolean isActive(String id){return DownloadSessions.shared().isActive(id);}
    public static boolean cancel(String id){return DownloadSessions.shared().cancel(id);}
}
