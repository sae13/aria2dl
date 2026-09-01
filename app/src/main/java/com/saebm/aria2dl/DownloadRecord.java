package com.saebm.aria2dl;

import org.json.JSONException;
import org.json.JSONObject;
import java.io.File;
import java.net.URI;

public final class DownloadRecord {
    public static final String RUNNING="running", COMPLETED="completed", FAILED="failed";
    public final String id, url, proxy, arguments, outputDirectory, outputFilename;
    public String status, detail, finalFilePath;

    public DownloadRecord(String id, String url, String proxy, String arguments, String outputDirectory,
                          String outputFilename, String status, String detail, String finalFilePath) {
        this.id=id; this.url=url; this.proxy=empty(proxy); this.arguments=empty(arguments);
        this.outputDirectory=empty(outputDirectory); this.outputFilename=empty(outputFilename);
        this.status=normalizeStatus(status); this.detail=empty(detail); this.finalFilePath=empty(finalFilePath);
    }

    /** Compatibility constructor for records created by version 1. */
    public DownloadRecord(String id, String url, String outputPath, String status, String detail) {
        this(id,url,"","",outputPath,legacyFilename(outputPath,url),status,detail,
                legacyFinalPath(outputPath,url,status));
    }

    JSONObject json() throws JSONException {
        return new JSONObject().put("version",2).put("id",id).put("url",url).put("proxy",proxy)
                .put("arguments",arguments).put("outputDirectory",outputDirectory)
                .put("outputFilename",outputFilename).put("finalFilePath",finalFilePath)
                .put("status",status).put("detail",detail);
    }

    static DownloadRecord from(JSONObject o) {
        String url=o.optString("url","");
        String dir=o.optString("outputDirectory",o.optString("outputPath",""));
        String storedName=o.optString("outputFilename","");
        String name=storedName.isEmpty()?legacyFilename(dir,url):storedName;
        String status=normalizeStatus(o.optString("status",FAILED));
        String finalPath=o.optString("finalFilePath","");
        if (finalPath.isEmpty() && COMPLETED.equals(status)) finalPath=legacyFinalPath(dir,url,status);
        return new DownloadRecord(o.optString("id",""),url,o.optString("proxy",""),o.optString("arguments",""),dir,name,status,o.optString("detail",""),finalPath);
    }

    static DownloadRecord fromLegacy(String id, String url, String outputPath, String status, String detail) {
        return new DownloadRecord(id,url,outputPath,status,detail);
    }
    public File outputFile() { return finalFilePath.isEmpty() ? new File(outputDirectory,outputFilename) : new File(finalFilePath); }
    public boolean canOpen(File file, boolean exists) { return COMPLETED.equals(status) && exists && isSameFile(file,outputFile()); }
    public boolean canResume(File file, boolean exists) { return canResume(file,exists,RUNNING.equals(status)); }
    public boolean canResume(File file, boolean exists, boolean active) { return !active && !canOpen(file,exists); }

    private static String legacyFilename(String outputPath, String url) {
        File discovered=findLegacyOutput(outputPath,url);
        return discovered == null ? inferFilename(url) : discovered.getName();
    }
    private static String legacyFinalPath(String outputPath, String url, String status) {
        if (!isComplete(status)) return "";
        File discovered=findLegacyOutput(outputPath,url);
        return discovered == null ? "" : discovered.getAbsolutePath();
    }
    private static File findLegacyOutput(String outputPath, String url) {
        if (empty(outputPath).isEmpty()) return null;
        File directory=new File(outputPath);
        String inferred=inferFilename(url);
        File expected=inferred.isEmpty()?null:new File(directory,inferred);
        if (expected != null && expected.isFile()) return expected;
        File[] candidates=directory.listFiles(file -> file.isFile() && !file.getName().endsWith(".aria2"));
        if (candidates != null && candidates.length == 1) return candidates[0];
        return expected;
    }

    static String inferFilename(String url) {
        try {
            String path=URI.create(empty(url).trim()).getPath();
            if (path != null) { String name=new File(path).getName(); if (!name.isEmpty()) return name; }
        } catch (Exception ignored) {}
        return "";
    }
    static String normalizeStatus(String status) {
        if (isComplete(status)) return COMPLETED;
        if (RUNNING.equals(status) || "در حال دانلود".equals(status)) return RUNNING;
        return FAILED;
    }
    private static boolean isComplete(String status) { return COMPLETED.equals(status) || "کامل شد".equals(status); }
    private static String empty(String value) { return value == null ? "" : value; }
    private static boolean isSameFile(File a, File b) { try { return a.getCanonicalFile().equals(b.getCanonicalFile()); } catch(Exception e) { return false; } }
}
