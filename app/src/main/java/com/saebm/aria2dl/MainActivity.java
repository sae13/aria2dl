package com.saebm.aria2dl;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.*;
import android.view.View;
import android.widget.*;

public final class MainActivity extends Activity {
    @Override protected void attachBaseContext(Context base){super.attachBaseContext(LocaleManager.wrap(base));}
    @Override protected void onCreate(Bundle state){super.onCreate(state);setContentView(R.layout.activity_main);
        Spinner language=findViewById(R.id.language); ArrayAdapter<CharSequence> languages=ArrayAdapter.createFromResource(this,R.array.languages,android.R.layout.simple_spinner_item);languages.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);language.setAdapter(languages);language.setSelection("fa".equals(LocaleManager.get(this))?1:0);
        language.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){boolean initial=true;public void onNothingSelected(AdapterView<?> p){}public void onItemSelected(AdapterView<?> p,View v,int pos,long id){String selected=pos==1?"fa":"en";if(initial){initial=false;return;}if(!selected.equals(LocaleManager.get(MainActivity.this))){LocaleManager.set(MainActivity.this,selected);recreate();}}});
        findViewById(R.id.start).setOnClickListener(v->startDownload()); findViewById(R.id.history).setOnClickListener(v->startActivity(new Intent(this,HistoryActivity.class)));
        link(R.id.repo,"https://github.com/sae13/aria2dl");link(R.id.email,"mailto:saeb@00989133917225.ir");link(R.id.telegram,"https://t.me/saeb_m");
        if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},7);
    }
    private void startDownload(){EditText url=findViewById(R.id.url),proxy=findViewById(R.id.proxy),extra=findViewById(R.id.extra);try{FileDir.check(this);CommandBuilder.build("aria2c",url.getText().toString(),proxy.getText().toString(),extra.getText().toString(),getExternalFilesDir("downloads").getAbsolutePath());Intent i=new Intent(this,DownloadService.class).putExtra(DownloadService.EXTRA_URL,url.getText().toString().trim()).putExtra(DownloadService.EXTRA_PROXY,proxy.getText().toString().trim()).putExtra(DownloadService.EXTRA_ARGUMENTS,extra.getText().toString());if(Build.VERSION.SDK_INT>=26)startForegroundService(i);else startService(i);url.setText("");Toast.makeText(this,R.string.download_started,Toast.LENGTH_SHORT).show();}catch(IllegalArgumentException e){if(CommandBuilder.ERROR_PROXY.equals(e.getMessage()))proxy.setError(getString(R.string.invalid_proxy));else if(CommandBuilder.ERROR_ARGUMENTS.equals(e.getMessage()))extra.setError(getString(R.string.invalid_arguments));else url.setError(getString(R.string.invalid_url));}catch(Exception e){Toast.makeText(this,R.string.start_failed,Toast.LENGTH_LONG).show();}}
    private void link(int id,String uri){findViewById(id).setOnClickListener(v->startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(uri))));}
    private static final class FileDir{static void check(Activity a){if(a.getExternalFilesDir("downloads")==null)throw new IllegalStateException();}}
}
