package com.saebm.aria2dl;

import static org.junit.Assert.*;
import java.util.List;
import org.junit.Test;

public class CommandBuilderTest {
    @Test public void defaultsAndUrlAreAlwaysPresent() {
        List<String> c=CommandBuilder.build("aria2c","https://example.com/a.zip","","","/tmp/d");
        assertEquals(List.of("aria2c","-x","16","-s","16","-k","1M","-c","--dir=/tmp/d","https://example.com/a.zip"),c);
    }
    @Test public void proxyAndQuotedArgumentsArePreserved() {
        List<String> c=CommandBuilder.build("aria2c","http://example.com/a","socks5://127.0.0.1:1080","--header \"X A: one two\" --check-certificate=false","/d");
        assertTrue(c.contains("--all-proxy=socks5://127.0.0.1:1080")); assertTrue(c.contains("X A: one two"));
    }
    @Test public void rejectsInvalidWebUrl() { assertThrows(IllegalArgumentException.class,()->CommandBuilder.build("a","file:///x","","","/d")); }
    @Test public void rejectsInvalidProxy() { assertThrows(IllegalArgumentException.class,()->CommandBuilder.build("a","https://example.com","socks5://host","","/d")); }
    @Test public void rejectsUnclosedQuote() { assertThrows(IllegalArgumentException.class,()->CommandBuilder.parseArguments("--header \"x")); }
    @Test public void resumePreservesOptionsAndPinsOutputFilename() {
        DownloadRecord record=new DownloadRecord("same","https://example.com/a","socks5://127.0.0.1:1080","--header 'X: y'","/owned","saved.bin",DownloadRecord.FAILED,"","");
        List<String> c=CommandBuilder.build("aria2c",record);
        assertTrue(c.contains("-c")); assertTrue(c.contains("--out=saved.bin"));
        assertTrue(c.contains("--dir=/owned")); assertTrue(c.contains("--all-proxy=socks5://127.0.0.1:1080"));
        assertEquals("https://example.com/a",c.get(c.size()-1));
    }
}
