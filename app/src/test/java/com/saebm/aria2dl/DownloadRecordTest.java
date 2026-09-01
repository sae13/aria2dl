package com.saebm.aria2dl;

import static org.junit.Assert.*;

import java.io.File;
import org.junit.Test;

public class DownloadRecordTest {
    @Test public void legacyRecordInfersFilenameAndCapabilitiesFromDisk() {
        DownloadRecord record = DownloadRecord.fromLegacy("old", "https://example.com/files/archive.zip", "/owned", "کامل شد", "");

        assertEquals("archive.zip", record.outputFilename);
        assertTrue(record.canOpen(new File("/owned/archive.zip"), true));
        assertFalse(record.canResume(new File("/owned/archive.zip"), true));
        assertFalse(record.canOpen(new File("/owned/archive.zip"), false));
        assertTrue(record.canResume(new File("/owned/archive.zip"), false));
    }

    @Test public void runningRecordCannotBeResumedConcurrently() {
        DownloadRecord record = new DownloadRecord("active", "https://example.com/a.bin", "", "", "/owned", "a.bin", DownloadRecord.RUNNING, "", "");

        assertFalse(record.canResume(new File("/owned/a.bin"), false));
    }

    @Test public void legacyDynamicUrlUsesTheOnlyExistingDownloadedFile() throws Exception {
        File directory = java.nio.file.Files.createTempDirectory("legacy-download").toFile();
        File downloaded = new File(directory, "server-name.bin");
        assertTrue(downloaded.createNewFile());

        DownloadRecord record = DownloadRecord.fromLegacy("old", "https://example.com/download?id=1", directory.getPath(), "کامل شد", "");

        assertEquals("server-name.bin", record.outputFilename);
        assertEquals(downloaded.getCanonicalFile(), record.outputFile().getCanonicalFile());
    }

    @Test public void staleRunningRecordCanResumeWhenNoSessionIsActive() {
        DownloadRecord record = new DownloadRecord("stale", "https://example.com/a.bin", "", "", "/owned", "a.bin", DownloadRecord.RUNNING, "", "");

        assertTrue(record.canResume(new File("/owned/a.bin"), false, false));
        assertFalse(record.canResume(new File("/owned/a.bin"), false, true));
    }
}
