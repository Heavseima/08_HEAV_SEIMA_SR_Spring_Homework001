package org.example.ticket_system.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.ticket_system.utility.enums.RespondMessage;
import org.example.ticket_system.utility.enums.RespondStatus;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> {
    private Boolean success;
    private String message;
    private String status;
    private T payload;
    private Instant timestamp;
}
