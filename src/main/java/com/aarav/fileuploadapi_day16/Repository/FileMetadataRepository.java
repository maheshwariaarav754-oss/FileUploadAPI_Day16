package com.aarav.fileuploadapi_day16.Repository;

import com.aarav.fileuploadapi_day16.Entity.FileMetadata;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FileMetadataRepository
        extends JpaRepository<FileMetadata, Long> {

    Optional<FileMetadata> findByFileName(String fileName);

    void deleteByFileName(String fileName);
}