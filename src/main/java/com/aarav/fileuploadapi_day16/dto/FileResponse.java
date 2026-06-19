package com.aarav.fileuploadapi_day16.dto;

public class FileResponse {

    private String message;
    private String fileName;

    public FileResponse() {
    }

    public FileResponse(String message, String fileName) {
        this.message = message;
        this.fileName = fileName;
    }

    public String getMessage() {
        return message;
    }

    public String getFileName() {
        return fileName;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
}