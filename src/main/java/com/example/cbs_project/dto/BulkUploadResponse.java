package com.example.cbs_project.dto;

import java.util.List;

public class BulkUploadResponse {
    private String message;
    private int processedRecords;
    private int successfulRecords;
    private List<String> errors;
    
    public BulkUploadResponse() {}
    
    public BulkUploadResponse(String message, int processedRecords, int successfulRecords, List<String> errors) {
        this.message = message;
        this.processedRecords = processedRecords;
        this.successfulRecords = successfulRecords;
        this.errors = errors;
    }
    
    // Getters and Setters
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public int getProcessedRecords() { return processedRecords; }
    public void setProcessedRecords(int processedRecords) { this.processedRecords = processedRecords; }
    
    public int getSuccessfulRecords() { return successfulRecords; }
    public void setSuccessfulRecords(int successfulRecords) { this.successfulRecords = successfulRecords; }
    
    public List<String> getErrors() { return errors; }
    public void setErrors(List<String> errors) { this.errors = errors; }
}