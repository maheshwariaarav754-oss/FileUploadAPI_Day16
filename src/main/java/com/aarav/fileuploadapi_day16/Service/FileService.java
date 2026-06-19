package com.aarav.fileuploadapi_day16.Service;

import com.aarav.fileuploadapi_day16.Entity.FileMetadata;
import com.aarav.fileuploadapi_day16.Exception.FileNotFoundException;
import com.aarav.fileuploadapi_day16.Exception.FileSizeExceededException;
import com.aarav.fileuploadapi_day16.Exception.InvalidFileTypeException;
import com.aarav.fileuploadapi_day16.Repository.FileMetadataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.Set;

@Service
public class FileService {

    private static final String UPLOAD_DIR = "uploads";

    private static final Set<String> ALLOWED_TYPES =
            Set.of("jpg", "jpeg", "png", "pdf", "docx");

    @Autowired
    private FileMetadataRepository repository;

    public FileMetadata uploadFile(MultipartFile file) throws IOException {

        if (file.isEmpty()) {
            throw new FileNotFoundException("File is empty");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new FileSizeExceededException("Maximum file size is 5MB");
        }

        String fileName = file.getOriginalFilename();

        String extension = "";

        if (fileName != null && fileName.contains(".")) {
            extension = fileName.substring(
                    fileName.lastIndexOf('.') + 1
            ).toLowerCase();
        }

        if (!ALLOWED_TYPES.contains(extension)) {
            throw new InvalidFileTypeException(
                    "Only JPG, JPEG, PNG, PDF and DOCX files are allowed"
            );
        }

        Path uploadPath = Paths.get(UPLOAD_DIR);

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        Path filePath = uploadPath.resolve(fileName);

        Files.copy(
                file.getInputStream(),
                filePath,
                StandardCopyOption.REPLACE_EXISTING
        );

        FileMetadata metadata = new FileMetadata();

        metadata.setFileName(fileName);
        metadata.setFileType(extension);
        metadata.setFilePath(filePath.toString());
        metadata.setUploadTime(LocalDateTime.now());

        return repository.save(metadata);
    }

    public Path downloadFile(String fileName) {

        FileMetadata metadata = repository
                .findByFileName(fileName)
                .orElseThrow(() ->
                        new FileNotFoundException("File not found"));

        return Paths.get(metadata.getFilePath());
    }

    public void deleteFile(String fileName) throws IOException {

        FileMetadata metadata = repository
                .findByFileName(fileName)
                .orElseThrow(() ->
                        new FileNotFoundException("File not found"));

        Files.deleteIfExists(Paths.get(metadata.getFilePath()));

        repository.delete(metadata);
    }
}