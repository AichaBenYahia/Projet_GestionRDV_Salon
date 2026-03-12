package tn.salon.gestionrdv.dto;

import java.time.LocalDateTime;

public class ApiError {
    
    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;

    public ApiError(int status, String error, String message, String path) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }

    public LocalDateTime getTimestamp() { return this.timestamp; }
    
    public int getStatus() { return this.status; }

    public String getError() { return this.error; }

    public String getMessage() { return this.message; }

    public String getPath() { return this.path; }
}
