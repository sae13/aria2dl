package com.saebm.aria2dl;

import android.content.Context;
import org.json.JSONArray;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.io.ByteArrayOutputStream;
import java.util.List;

public final class DownloadStore {
    private final File file;
    public DownloadStore(Context context) { file = new File(context.getFilesDir(), "downloads.json"); }
    public synchronized List<DownloadRecord> load() {
        List<DownloadRecord> out = new ArrayList<>(); if (!file.exists()) return out;
        try (InputStream in = new FileInputStream(file); ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096]; int count;
            while ((count = in.read(buffer)) != -1) bytes.write(buffer, 0, count);
            JSONArray a = new JSONArray(new String(bytes.toByteArray(), StandardCharsets.UTF_8));
            for(int i=0;i<a.length();i++) out.add(DownloadRecord.from(a.getJSONObject(i)));
        } catch(Exception ignored) {}
        return out;
    }
    public synchronized void upsert(DownloadRecord record) {
        List<DownloadRecord> all=load(); boolean found=false; for(int i=0;i<all.size();i++) if(all.get(i).id.equals(record.id)){all.set(i,record);found=true;break;} if(!found)all.add(0,record); save(all);
    }
    private void save(List<DownloadRecord> all) {
        try { JSONArray a=new JSONArray(); for(DownloadRecord r:all)a.put(r.json()); File tmp=new File(file.getParentFile(),file.getName()+".tmp"); try(OutputStream out=new FileOutputStream(tmp)){out.write(a.toString().getBytes(StandardCharsets.UTF_8));out.flush();} if(!tmp.renameTo(file)) throw new IOException("rename"); } catch(Exception ignored) {}
    }
}
