package org.example.ticket_system.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@AllArgsConstructor
@NoArgsConstructor
@Data
public class BulkTicketUpdateRequest {
    private List<Long> arrayId;
    private boolean paymentStatus;
}
