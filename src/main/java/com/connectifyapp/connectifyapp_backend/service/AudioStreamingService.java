package com.connectifyapp.connectifyapp_backend.service;

import com.connectifyapp.connectifyapp_backend.exception.BusinessException;
import com.connectifyapp.connectifyapp_backend.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRange;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class AudioStreamingService {

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private Path fileStorageLocation;

    public ResponseEntity<Resource> streamAudio(String fileName, String rangeHeader) {
        try {
            Path filePath = fileStorageLocation.resolve("audio").resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists()) {
                throw new ResourceNotFoundException("Audio file not found: " + fileName);
            }

            long fileLength = resource.contentLength();
            HttpRange range = parseRangeHeader(rangeHeader, fileLength);

            return buildAudioResponse(resource, fileLength, range, fileName);
        } catch (Exception e) {
            throw new BusinessException("Error streaming audio file: " + e.getMessage());
        }
    }

    private HttpRange parseRangeHeader(String rangeHeader, long fileLength) {
        if (rangeHeader == null || !rangeHeader.startsWith("bytes=")) {
            return null;
        }

        try {
            String rangeValue = rangeHeader.substring(6);
            String[] ranges = rangeValue.split("-");

            long start = Long.parseLong(ranges[0]);
            long end = fileLength - 1;

            if (ranges.length > 1 && !ranges[1].isEmpty()) {
                end = Long.parseLong(ranges[1]);
            }

            return HttpRange.createByteRange(start, end);
        } catch (Exception e) {
            return null;
        }
    }

    private ResponseEntity<Resource> buildAudioResponse(Resource resource, long fileLength,
                                                        HttpRange range, String fileName) throws IOException {
        HttpHeaders headers = new HttpHeaders();
        String contentType = Files.probeContentType(Paths.get(fileName));
        if (contentType == null) {
            contentType = "audio/mpeg";
        }

        headers.add("Content-Type", contentType);
        headers.add("Accept-Ranges", "bytes");
        headers.add("Cache-Control", "no-cache");

        if (range != null) {
            long start = range.getRangeStart(0);
            long end = range.getRangeEnd(0);
            long contentLength = end - start + 1;

            headers.add("Content-Length", String.valueOf(contentLength));
            headers.add("Content-Range", "bytes " + start + "-" + end + "/" + fileLength);

            return ResponseEntity.status(206)
                    .headers(headers)
                    .body(new ByteRangeResource(resource, start, end));
        } else {
            headers.add("Content-Length", String.valueOf(fileLength));
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(resource);
        }
    }

    public ResponseEntity<?> getAudioMetadata(String fileName) {
        try {
            Path filePath = fileStorageLocation.resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists()) {
                throw new ResourceNotFoundException("Audio file not found: " + fileName);
            }

            long fileSize = resource.contentLength();
            String contentType = Files.probeContentType(filePath);
            String duration = estimateAudioDuration(fileSize, contentType);

            return ResponseEntity.ok()
                    .body(new AudioMetadata(fileName, fileSize, contentType, duration));
        } catch (Exception e) {
            throw new BusinessException("Error getting audio metadata: " + e.getMessage());
        }
    }

    private String estimateAudioDuration(long fileSize, String contentType) {
        double minutes = fileSize / (1024.0 * 1024.0);
        int totalSeconds = (int) (minutes * 60);

        int minutesPart = totalSeconds / 60;
        int secondsPart = totalSeconds % 60;

        return String.format("%02d:%02d", minutesPart, secondsPart);
    }

    public static class AudioMetadata {
        private String fileName;
        private long fileSize;
        private String contentType;
        private String estimatedDuration;

        public AudioMetadata(String fileName, long fileSize, String contentType, String estimatedDuration) {
            this.fileName = fileName;
            this.fileSize = fileSize;
            this.contentType = contentType;
            this.estimatedDuration = estimatedDuration;
        }

        public String getFileName() { return fileName; }
        public void setFileName(String fileName) { this.fileName = fileName; }
        public long getFileSize() { return fileSize; }
        public void setFileSize(long fileSize) { this.fileSize = fileSize; }
        public String getContentType() { return contentType; }
        public void setContentType(String contentType) { this.contentType = contentType; }
        public String getEstimatedDuration() { return estimatedDuration; }
        public void setEstimatedDuration(String estimatedDuration) { this.estimatedDuration = estimatedDuration; }
    }
}

