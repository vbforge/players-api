package com.vbforge.playersapi.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorDetails {

    private LocalDateTime timestamp;
    private String message;
    private String path;
    private String errorCode;
    /** field -> message, only present for validation errors */
    private Map<String, String> fieldErrors;

    public ErrorDetails(LocalDateTime timestamp, String message, String path, String errorCode) {
        this(timestamp, message, path, errorCode, null);
    }

}
