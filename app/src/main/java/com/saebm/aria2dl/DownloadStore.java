package com.saebm.aria2dl;

import android.content.Context;
import android.util.AtomicFile;
import org.json.JSONArray;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class DownloadStore {
    private static final Object LOCK=new Object();
    private final AtomicFile file;
    public DownloadStore(Context context) { file = new AtomicFile(new File(context.getFilesDir(), "downloads.json")); }
    public List<DownloadRecord> load() { synchronized(LOCK) { return loadLocked(); } }
    private List<DownloadRecord> loadLocked() {
        List<DownloadRecord> out=new ArrayList<>(); if (!file.getBaseFile().exists()) return out;
        try(InputStream in=file.openRead(); ByteArrayOutputStream bytes=new ByteArrayOutputStream()) {
            byte[] buffer=new byte[4096]; int count; while((count=in.read(buffer))!=-1) bytes.write(buffer,0,count);
            JSONArray a=new JSONArray(new String(bytes.toByteArray(),StandardCharsets.UTF_8));
            for(int i=0;i<a.length();i++) out.add(DownloadRecord.from(a.getJSONObject(i)));
        } catch(Exception ignored) {}
        return out;
    }
    public DownloadRecord find(String id) { synchronized(LOCK) { for(DownloadRecord r:loadLocked()) if(r.id.equals(id)) return r; return null; } }
    public boolean upsert(DownloadRecord record) { synchronized(LOCK) {
        List<DownloadRecord> all=loadLocked(); boolean found=false;
        for(int i=0;i<all.size();i++) if(all.get(i).id.equals(record.id)){all.set(i,record);found=true;break;}
        if(!found) all.add(0,record); return saveLocked(all);
    } }
    public boolean delete(String id) { synchronized(LOCK) {
        List<DownloadRecord> all=loadLocked(); boolean changed=false;
        for(int i=all.size()-1;i>=0;i--) if(all.get(i).id.equals(id)){all.remove(i);changed=true;}
        return changed && saveLocked(all);
    } }
    private boolean saveLocked(List<DownloadRecord> all) {
        FileOutputStream out=null;
        try { JSONArray a=new JSONArray(); for(DownloadRecord r:all)a.put(r.json());
            out=file.startWrite(); out.write(a.toString().getBytes(StandardCharsets.UTF_8)); out.flush(); file.finishWrite(out); return true;
        } catch(Exception ignored) { if(out!=null)file.failWrite(out); return false; }
    }
}
