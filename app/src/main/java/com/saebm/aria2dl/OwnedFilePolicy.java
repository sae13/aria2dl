package com.saebm.aria2dl;

import java.io.File;

public final class OwnedFilePolicy {
    private OwnedFilePolicy() {}
    public static boolean delete(DownloadRecord record, File ownedRoot) {
        if (ownedRoot == null) return false;
        try {
            File root=ownedRoot.getCanonicalFile(), output=record.outputFile().getCanonicalFile();
            if (!inside(output,root)) return false;
            File control=new File(output.getPath()+".aria2").getCanonicalFile();
            if (!inside(control,root)) return false;
            if (!deleteIfPresent(control)) return false;
            return deleteIfPresent(output);
        } catch(Exception e) { return false; }
    }
    private static boolean inside(File file, File root) { return file.getPath().startsWith(root.getPath()+File.separator); }
    private static boolean deleteIfPresent(File file) { return !file.exists() || file.delete(); }
}
