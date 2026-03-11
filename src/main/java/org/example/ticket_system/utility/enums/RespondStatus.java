package org.example.ticket_system.utility.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RespondStatus {
    OK("200 OK"),
    NOT_FOUND("404 NOT_FOUND"),
    CREATED("201 CREATED");
    private final String message;
}

