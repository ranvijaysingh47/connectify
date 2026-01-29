package com.connectifyapp.connectifyapp_backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.file.*;
import java.util.Base64;
import java.util.Map;

@RestController
@RequestMapping("/files")
@CrossOrigin(origins = "*")
public class FileUploadController {

    private static final String UPLOAD_DIR = "uploads/images";

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> upload(@RequestParam("file") MultipartFile file,
                                                      HttpServletRequest request) throws IOException {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "No file provided"));
        }

        // ensure upload dir exists
        Path uploadPath = Paths.get(UPLOAD_DIR).toAbsolutePath();
        Files.createDirectories(uploadPath);

        // build safe filename
        String original = Paths.get(file.getOriginalFilename()).getFileName().toString();
        String ext = "";
        int i = original.lastIndexOf('.');
        if (i >= 0) ext = original.substring(i);
        String base = i >= 0 ? original.substring(0, i) : original;
        String safeName = base.replaceAll("[^a-zA-Z0-9\\-_.]", "_");
        String filename = safeName + "-" + System.currentTimeMillis() + ext;

        // save file to disk (optional; we also return base64)
        Path target = uploadPath.resolve(filename);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        // prepare base64 data-url
        byte[] bytes = file.getBytes();
        String mime = file.getContentType();
        if (mime == null) mime = "application/octet-stream";
        String b64 = Base64.getEncoder().encodeToString(bytes);
        String dataUrl = "data:" + mime + ";base64," + b64;

        String filePath = "/uploads/images/" + filename;

        return ResponseEntity.ok(Map.of(
                "dataUrl", dataUrl,
                "filePath", filePath
        ));
    }

    // optional: return base64 for an existing saved file (if needed)
    @GetMapping("/base64/{filename:.+}")
    public ResponseEntity<Map<String, String>> base64(@PathVariable String filename) throws IOException {
        Path p = Paths.get(UPLOAD_DIR).resolve(filename).toAbsolutePath();
        if (!Files.exists(p) || Files.isDirectory(p)) {
            return ResponseEntity.notFound().build();
        }
        byte[] bytes = Files.readAllBytes(p);
        String mime = Files.probeContentType(p);
        if (mime == null) mime = "application/octet-stream";
        String b64 = Base64.getEncoder().encodeToString(bytes);
        String dataUrl = "data:" + mime + ";base64," + b64;
        return ResponseEntity.ok(Map.of("dataUrl", dataUrl));
    }
}