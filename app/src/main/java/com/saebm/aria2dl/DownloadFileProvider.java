package com.saebm.aria2dl;

import android.content.*;
import android.content.res.AssetFileDescriptor;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.File;
import java.io.FileNotFoundException;

public final class DownloadFileProvider extends ContentProvider {
    static Uri uriFor(Context context, File file) throws Exception {
        File root=context.getExternalFilesDir("downloads").getCanonicalFile(), target=file.getCanonicalFile();
        if(!target.getPath().startsWith(root.getPath()+File.separator))throw new SecurityException("outside downloads");
        String relative=target.getPath().substring(root.getPath().length()+1);
        return new Uri.Builder().scheme("content").authority(context.getPackageName()+".files").appendPath(relative).build();
    }
    private File resolve(Uri uri) throws FileNotFoundException {try{File root=getContext().getExternalFilesDir("downloads").getCanonicalFile();String segment=uri.getLastPathSegment();File file=new File(root,segment==null?"":segment).getCanonicalFile();if(!file.getPath().startsWith(root.getPath()+File.separator)||!file.isFile())throw new FileNotFoundException();return file;}catch(Exception e){throw new FileNotFoundException();}}
    @Override public boolean onCreate(){return true;}
    @Override public String getType(Uri uri){return "application/octet-stream";}
    @Override public Cursor query(Uri uri,String[] projection,String selection,String[] args,String sort){File f;try{f=resolve(uri);}catch(Exception e){return null;}MatrixCursor c=new MatrixCursor(new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE});c.addRow(new Object[]{f.getName(),f.length()});return c;}
    @Override public ParcelFileDescriptor openFile(Uri uri,String mode)throws FileNotFoundException{if(!"r".equals(mode))throw new SecurityException("read only");return ParcelFileDescriptor.open(resolve(uri),ParcelFileDescriptor.MODE_READ_ONLY);}
    @Override public AssetFileDescriptor openAssetFile(Uri uri,String mode)throws FileNotFoundException{return new AssetFileDescriptor(openFile(uri,mode),0,AssetFileDescriptor.UNKNOWN_LENGTH);}
    @Override public Uri insert(Uri uri,ContentValues values){throw new UnsupportedOperationException();}
    @Override public int delete(Uri uri,String selection,String[] args){throw new UnsupportedOperationException();}
    @Override public int update(Uri uri,ContentValues values,String selection,String[] args){throw new UnsupportedOperationException();}
}
