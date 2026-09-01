package com.saebm.aria2dl;

import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import org.junit.Test;

public class DownloadSessionsTest {
    @Test public void aRecordCanOnlyBeReservedOnce() {
        DownloadSessions sessions=new DownloadSessions();

        assertTrue(sessions.reserve("same"));
        assertFalse(sessions.reserve("same"));
        assertTrue(sessions.isActive("same"));
        assertTrue(sessions.claim("same"));
        assertFalse(sessions.claim("same"));
    }

    @Test public void cancellationPreventsALateWorkerFromStarting() {
        DownloadSessions sessions=new DownloadSessions();
        assertTrue(sessions.reserve("same"));

        sessions.cancel("same");

        assertTrue(sessions.isActive("same"));
        assertTrue(sessions.isCancelled("same"));
        assertFalse(sessions.claim("same"));
        assertFalse(sessions.register("same",null));
        sessions.finish("same");
        assertFalse(sessions.isActive("same"));
        assertFalse(sessions.isCancelled("same"));
    }

    @Test public void cancellationAndCompletionCannotCross() {
        DownloadSessions sessions=new DownloadSessions();
        assertTrue(sessions.reserve("same"));
        assertTrue(sessions.claim("same"));
        final boolean[] persisted={false};

        sessions.cancel("same");
        assertFalse(sessions.runUnlessCancelled("same",()->persisted[0]=true));

        assertFalse(persisted[0]);
    }

    @Test public void cancellationTerminatesARegisteredProcess() {
        DownloadSessions sessions=new DownloadSessions();
        TestProcess process=new TestProcess();
        assertTrue(sessions.reserve("same"));
        assertTrue(sessions.claim("same"));
        assertTrue(sessions.register("same",process));

        sessions.cancel("same");

        assertFalse(process.isAlive());
        assertEquals(1,process.destroyCalls);
    }

    private static final class TestProcess extends Process {
        private boolean alive=true; int destroyCalls;
        @Override public OutputStream getOutputStream(){return new ByteArrayOutputStream();}
        @Override public InputStream getInputStream(){return new ByteArrayInputStream(new byte[0]);}
        @Override public InputStream getErrorStream(){return new ByteArrayInputStream(new byte[0]);}
        @Override public int waitFor(){alive=false;return 0;}
        @Override public int exitValue(){if(alive)throw new IllegalThreadStateException();return 0;}
        @Override public void destroy(){destroyCalls++;alive=false;}
        @Override public boolean isAlive(){return alive;}
    }
}
