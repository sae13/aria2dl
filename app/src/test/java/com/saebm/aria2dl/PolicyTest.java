package com.saebm.aria2dl;

import static org.junit.Assert.*;
import java.io.File;
import java.nio.file.Files;
import org.junit.Test;

public class PolicyTest {
    @Test public void unknownLocaleFallsBackToEnglish() {
        assertEquals("en", LocaleManager.normalize(null));
        assertEquals("en", LocaleManager.normalize("de"));
        assertEquals("fa", LocaleManager.normalize("fa"));
    }

    @Test public void deletionRejectsFilesOutsideOwnedDirectory() throws Exception {
        File root=Files.createTempDirectory("owned").toFile();
        File output=new File(root,"a.bin"); assertTrue(output.createNewFile());
        File outside=File.createTempFile("outside",".bin");
        DownloadRecord owned=new DownloadRecord("1","https://x/a.bin","","",root.getPath(),"a.bin",DownloadRecord.FAILED,"",output.getPath());
        DownloadRecord escaped=new DownloadRecord("2","https://x/b.bin","","",root.getPath(),"b.bin",DownloadRecord.FAILED,"",outside.getPath());
        assertTrue(OwnedFilePolicy.delete(owned,root)); assertFalse(output.exists());
        assertFalse(OwnedFilePolicy.delete(escaped,root)); assertTrue(outside.exists());
    }

    @Test public void failedControlDeletionKeepsTheDownloadedFile() throws Exception {
        File root=Files.createTempDirectory("owned-control").toFile();
        File output=new File(root,"a.bin"); assertTrue(output.createNewFile());
        File control=new File(root,"a.bin.aria2"); assertTrue(control.mkdir());
        assertTrue(new File(control,"busy").createNewFile());
        DownloadRecord record=new DownloadRecord("1","https://x/a.bin","","",root.getPath(),"a.bin",DownloadRecord.FAILED,"",output.getPath());

        assertFalse(OwnedFilePolicy.delete(record,root));
        assertTrue(output.exists());
    }
}
