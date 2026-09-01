package com.saebm.aria2dl;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class DownloadSessions {
    private static final DownloadSessions SHARED=new DownloadSessions();
    private final Set<String> reserved=new HashSet<>(), claimed=new HashSet<>(), cancelled=new HashSet<>();
    private final Map<String,Process> processes=new HashMap<>();

    public static DownloadSessions shared() { return SHARED; }
    public synchronized boolean reserve(String id) {
        if (id == null || id.isEmpty() || reserved.contains(id)) return false;
        cancelled.remove(id); reserved.add(id); return true;
    }
    public synchronized boolean claim(String id) {
        return reserved.contains(id) && !cancelled.contains(id) && claimed.add(id);
    }
    public synchronized boolean register(String id, Process process) {
        if (!claimed.contains(id) || cancelled.contains(id)) return false;
        if (process != null) processes.put(id,process);
        return true;
    }
    public synchronized boolean isActive(String id) { return reserved.contains(id); }
    public synchronized boolean isCancelled(String id) { return cancelled.contains(id); }
    public synchronized boolean runUnlessCancelled(String id, Runnable action) {
        if (cancelled.contains(id)) return false;
        action.run(); return true;
    }
    public synchronized boolean cancel(String id) {
        boolean known=reserved.contains(id);
        claimed.remove(id); cancelled.add(id);
        Process process=processes.remove(id);
        if (process != null) process.destroy();
        return known;
    }
    public synchronized void unregister(String id) { processes.remove(id); }
    public synchronized void finish(String id) {
        reserved.remove(id); claimed.remove(id); processes.remove(id); cancelled.remove(id);
    }
}
