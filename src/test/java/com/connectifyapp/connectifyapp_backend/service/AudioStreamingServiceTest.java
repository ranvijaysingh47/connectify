package com.connectifyapp.connectifyapp_backend.service;

import com.connectifyapp.connectifyapp_backend.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.Resource;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.*;

public class AudioStreamingServiceTest {

    @Test
    void streamAudio_returnsResource_and_setsContentLength() throws Exception {
        Path temp = Files.createTempDirectory("audio-stream-test");
        Path audioDir = temp.resolve("audio");
        Files.createDirectories(audioDir);
        String fileName = "sample.mp3";
        byte[] content = "abcdef".getBytes();
        Path file = audioDir.resolve(fileName);
        Files.write(file, content);

        AudioStreamingService svc = new AudioStreamingService();
        ReflectionTestUtils.setField(svc, "fileStorageLocation", temp);

        var resp = svc.streamAudio(fileName, null);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(resp.getHeaders().getContentLength()).isEqualTo(content.length);

        Resource body = resp.getBody();
        assertThat(body).isNotNull();
        assertThat(body.contentLength()).isEqualTo(content.length);
    }

    @Test
    void streamAudio_missingFile_throws() {
        AudioStreamingService svc = new AudioStreamingService();
        ReflectionTestUtils.setField(svc, "fileStorageLocation", Path.of(".").toAbsolutePath());

        assertThatThrownBy(() -> svc.streamAudio("no-such-file.mp3", null))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
