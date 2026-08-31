package com.saebm.aria2dl;

import org.json.JSONException;
import org.json.JSONObject;

public final class DownloadRecord {
    public final String id, url, outputPath; public String status, detail;
    public DownloadRecord(String id, String url, String outputPath, String status, String detail) { this.id=id; this.url=url; this.outputPath=outputPath; this.status=status; this.detail=detail; }
    JSONObject json() throws JSONException { return new JSONObject().put("id",id).put("url",url).put("outputPath",outputPath).put("status",status).put("detail",detail); }
    static DownloadRecord from(JSONObject o) { return new DownloadRecord(o.optString("id"),o.optString("url"),o.optString("outputPath"),o.optString("status"),o.optString("detail")); }
    @Override public String toString() { return status + " — " + url + "\n" + outputPath + (detail.isEmpty()?"":"\n"+detail); }
}
