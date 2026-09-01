package com.saebm.aria2dl;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.webkit.MimeTypeMap;
import android.widget.*;
import java.io.File;
import java.util.*;

public final class HistoryActivity extends Activity {
    private DownloadStore store; private LinearLayout list;
    @Override protected void attachBaseContext(Context base){super.attachBaseContext(LocaleManager.wrap(base));}
    @Override protected void onCreate(Bundle state){super.onCreate(state);setContentView(R.layout.activity_history);store=new DownloadStore(this);list=findViewById(R.id.history_list);findViewById(R.id.back).setOnClickListener(v->finish());}
    @Override protected void onResume(){super.onResume();refresh();}
    private void refresh(){list.removeAllViews();List<DownloadRecord> records=store.load();findViewById(R.id.empty).setVisibility(records.isEmpty()?View.VISIBLE:View.GONE);for(DownloadRecord r:records)add(r);}
    private void add(DownloadRecord r){View row=getLayoutInflater().inflate(R.layout.item_history,list,false);((TextView)row.findViewById(R.id.url)).setText(r.url);File file=r.outputFile();boolean exists=file.isFile(),active=DownloadService.isActive(r.id);((TextView)row.findViewById(R.id.status)).setText(status(r,exists));Button open=row.findViewById(R.id.open),resume=row.findViewById(R.id.resume),delete=row.findViewById(R.id.delete);open.setVisibility(r.canOpen(file,exists)?View.VISIBLE:View.GONE);resume.setVisibility(r.canResume(file,exists,active)?View.VISIBLE:View.GONE);open.setOnClickListener(v->open(r));resume.setOnClickListener(v->resume(r));delete.setOnClickListener(v->confirmDelete(r));list.addView(row);}
    private String status(DownloadRecord r,boolean exists){if(DownloadRecord.COMPLETED.equals(r.status)&&exists)return getString(R.string.status_completed);if(DownloadRecord.RUNNING.equals(r.status))return getString(R.string.status_running);return getString(R.string.status_incomplete);}
    private void resume(DownloadRecord r){try{if(DownloadService.isActive(r.id))throw new IllegalStateException();CommandBuilder.build("aria2c",r);Intent i=new Intent(this,DownloadService.class).putExtra(DownloadService.EXTRA_RECORD_ID,r.id);if(Build.VERSION.SDK_INT>=26)startForegroundService(i);else startService(i);Toast.makeText(this,R.string.resume_started,Toast.LENGTH_SHORT).show();refresh();}catch(Exception e){Toast.makeText(this,R.string.resume_failed,Toast.LENGTH_LONG).show();}}
    private void open(DownloadRecord r){File file=r.outputFile();if(!file.isFile()){Toast.makeText(this,R.string.file_missing,Toast.LENGTH_LONG).show();refresh();return;}try{Uri uri=DownloadFileProvider.uriFor(this,file);String ext=MimeTypeMap.getFileExtensionFromUrl(file.getName());String mime=MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext.toLowerCase(Locale.ROOT));Intent view=new Intent(Intent.ACTION_VIEW).setDataAndType(uri,mime==null?"application/octet-stream":mime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(view,getString(R.string.open_with)));}catch(ActivityNotFoundException e){Toast.makeText(this,R.string.no_app,Toast.LENGTH_LONG).show();}catch(Exception e){Toast.makeText(this,R.string.open_failed,Toast.LENGTH_LONG).show();}}
    private void confirmDelete(DownloadRecord r){new AlertDialog.Builder(this).setMessage(R.string.confirm_delete).setNegativeButton(android.R.string.cancel,null).setPositiveButton(R.string.delete,(d,w)->delete(r)).show();}
    private void delete(DownloadRecord r){File root=getExternalFilesDir("downloads");boolean active=DownloadService.isActive(r.id);if(active)DownloadService.cancel(r.id);if(OwnedFilePolicy.delete(r,root)&&store.delete(r.id)){refresh();}else Toast.makeText(this,R.string.delete_failed,Toast.LENGTH_LONG).show();}
}
