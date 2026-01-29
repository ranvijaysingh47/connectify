package com.connectifyapp.connectifyapp_backend.service;

import com.connectifyapp.connectifyapp_backend.exception.BusinessException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.*;

public class FileStorageServiceTest {

    @TempDir
    Path tmpDir;

    @AfterEach
    void cleanup() throws Exception {
        // TempDir is cleaned automatically
    }

    @Test
    void storeLoadDeleteFile_flow() throws Exception {
        FileStorageService svc = new FileStorageService(tmpDir.toAbsolutePath());
        ReflectionTestUtils.setField(svc, "maxFileSize", 10_000_000L);

        MockMultipartFile file = new MockMultipartFile("file", "greeting.mp3", "audio/mpeg", "hello".getBytes());
        String stored = svc.storeFile(file, "audio");
        assertThat(stored).startsWith("audio/");

        // load bytes
        byte[] loaded = svc.loadFile(stored);
        assertThat(new String(loaded)).isEqualTo("hello");

        assertThat(svc.fileExists(stored)).isTrue();
        assertThat(svc.getFileUrl(stored)).isEqualTo("/api/files/" + stored);
        assertThat(svc.getFileSize(stored)).isEqualTo(file.getSize());

        svc.deleteFile(stored);
        assertThat(svc.fileExists(stored)).isFalse();
    }

    @Test
    void storeFile_rejects_largeFile() {
        FileStorageService svc = new FileStorageService(tmpDir.toAbsolutePath());
        ReflectionTestUtils.setField(svc, "maxFileSize", 1L);

        MockMultipartFile file = new MockMultipartFile("file", "big.mp3", "audio/mpeg", "ab".getBytes());
        assertThatThrownBy(() -> svc.storeFile(file, "audio"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("File size exceeds");
    }
}
