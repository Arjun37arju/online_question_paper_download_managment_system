package com.online_question_paper.online_question_paper_download_system.config;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@ControllerAdvice
public class FriendlyErrorHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> handle(DataIntegrityViolationException ex) {
        String cause = String.valueOf(ex.getMostSpecificCause().getMessage());
        String message = cause.contains("Duplicate entry")
                ? "This value is already used. Enter a different code, mobile number or email."
                : "This action could not be completed. Please check the details.";
        String html = "<h2>" + message + "</h2><a href='javascript:history.back()'>Go back</a>";
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .contentType(MediaType.TEXT_HTML).body(html);
    }
}
