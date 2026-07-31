package org.app.itassetmanagementsystem.exception.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiErrorResponse {

    /**
     * Time when the error occurred.
     */
    private LocalDateTime timestamp;

    /**
     * HTTP status code (e.g. 404, 400, 500).
     */
    private int status;

    /**
     * HTTP error name (e.g. NOT_FOUND, BAD_REQUEST).
     */
    private String error;

    /**
     * Human-readable error message.
     */
    private String message;

    /**
     * API endpoint where the error occurred.
     */
    private String path;

    /**
     * Validation errors.
     * Key   -> Field Name
     * Value -> Validation Message
     *
     * This field will remain null for non-validation exceptions.
     */
    private Map<String, String> errors;

}