package com.saebm.aria2dl;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

public final class CommandBuilder {
    public static final String ERROR_URL="invalid_url", ERROR_PROXY="invalid_proxy", ERROR_ARGUMENTS="invalid_arguments";
    private CommandBuilder() {}

    public static List<String> build(String executable, String url, String proxy, String extra, String outputDir) {
        validateWebUrl(url, ERROR_URL);
        if (proxy != null && !proxy.trim().isEmpty()) validateProxy(proxy.trim());
        List<String> command = new ArrayList<>();
        command.add(executable);
        command.add("-x"); command.add("16"); command.add("-s"); command.add("16");
        command.add("-k"); command.add("1M"); command.add("-c");
        command.add("--dir=" + outputDir);
        if (proxy != null && !proxy.trim().isEmpty()) command.add("--all-proxy=" + proxy.trim());
        command.addAll(parseArguments(extra == null ? "" : extra));
        command.add(url.trim());
        return command;
    }

    public static List<String> build(String executable, DownloadRecord record) {
        List<String> command=build(executable,record.url,record.proxy,record.arguments,record.outputDirectory);
        if (!record.outputFilename.isEmpty()) command.add(command.size()-1,"--out="+record.outputFilename);
        return command;
    }

    public static void validateWebUrl(String value, String message) {
        try {
            if (value == null || value.trim().isEmpty()) throw new Exception();
            URI uri = URI.create(value.trim());
            if (!("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme())) || uri.getHost() == null) throw new Exception();
        } catch (Exception e) { throw new IllegalArgumentException(message); }
    }

    private static void validateProxy(String proxy) {
        try {
            URI uri = URI.create(proxy);
            String s = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase();
            if (!(s.equals("http") || s.equals("https") || s.equals("socks4") || s.equals("socks5")) || uri.getHost() == null || uri.getPort() < 1) throw new Exception();
        } catch (Exception e) { throw new IllegalArgumentException(ERROR_PROXY); }
    }

    public static List<String> parseArguments(String input) {
        List<String> out = new ArrayList<>(); StringBuilder current = new StringBuilder();
        boolean single = false, dbl = false, escaped = false, started = false;
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (escaped) { current.append(c); escaped = false; started = true; }
            else if (c == '\\' && !single) { escaped = true; started = true; }
            else if (c == '\'' && !dbl) { single = !single; started = true; }
            else if (c == '"' && !single) { dbl = !dbl; started = true; }
            else if (Character.isWhitespace(c) && !single && !dbl) {
                if (started) { out.add(current.toString()); current.setLength(0); started = false; }
            } else { current.append(c); started = true; }
        }
        if (escaped || single || dbl) throw new IllegalArgumentException(ERROR_ARGUMENTS);
        if (started) out.add(current.toString());
        return out;
    }
}
