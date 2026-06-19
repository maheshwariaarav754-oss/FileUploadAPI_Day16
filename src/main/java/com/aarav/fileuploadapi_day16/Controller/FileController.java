package com.aarav.fileuploadapi_day16.Controller;

import com.aarav.fileuploadapi_day16.dto.FileResponse;
import com.aarav.fileuploadapi_day16.Entity.FileMetadata;
import com.aarav.fileuploadapi_day16.Service.FileService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;

@RestController
@RequestMapping("/api/files")
public class FileController {

    @Autowired
    private FileService fileService;

    @PostMapping("/upload")
    public ResponseEntity<FileResponse> uploadFile(
            @RequestParam("file") MultipartFile file)
            throws IOException {

        FileMetadata metadata =
                fileService.uploadFile(file);

        return ResponseEntity.ok(
                new FileResponse(
                        "File uploaded successfully",
                        metadata.getFileName()
                )
        );
    }

    @GetMapping("/download/{fileName}")
    public ResponseEntity<Resource> downloadFile(
            @PathVariable String fileName) {

        Path path = fileService.downloadFile(fileName);

        Resource resource = new PathResource(path);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(fileName)
                                .build()
                                .toString()
                )
                .contentType(
                        MediaType.APPLICATION_OCTET_STREAM
                )
                .body(resource);
    }

    @DeleteMapping("/{fileName}")
    public ResponseEntity<String> deleteFile(
            @PathVariable String fileName)
            throws IOException {

        fileService.deleteFile(fileName);

        return ResponseEntity.ok(
                "File deleted successfully"
        );
    }
}