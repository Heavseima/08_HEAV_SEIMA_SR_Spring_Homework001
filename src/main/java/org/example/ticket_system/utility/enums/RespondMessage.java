package org.example.ticket_system.utility.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RespondMessage {
    GET_SUCCESS("Tickets retrieved successfully"),
    DELETE_SUCCESS("Ticket deleted successfully"),
    POST_SUCCESS("Ticket created successfully"),
    PUT_SUCCESS("Ticket updated successfully"),
    FAIL("Ticket not found");

    private final String message;
}
