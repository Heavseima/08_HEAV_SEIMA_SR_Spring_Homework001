package org.example.ticket_system.controller;

import org.example.ticket_system.model.entity.ApiResponse;
import org.example.ticket_system.model.entity.Ticket;
import org.example.ticket_system.model.request.BulkTicketUpdateRequest;
import org.example.ticket_system.model.request.TicketRequest;
import org.example.ticket_system.utility.enums.RespondMessage;
import org.example.ticket_system.utility.enums.RespondStatus;
import org.example.ticket_system.utility.enums.TicketStatus;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/v1/tickets")
public class TicketController {
    private final AtomicLong ATOMIC_LONG = new AtomicLong(4);
    private final List<Ticket> tickets = new ArrayList<>(List.of(
            new Ticket(1L, "Franklin", LocalDate.of(2026, 3, 10), "Phnom Penh", "Siem Reap", 25L, true, TicketStatus.BOOKED, "A1"),
            new Ticket(2L, "Kim Jong Un", LocalDate.of(2026, 3, 9), "Phnom Penh", "Battambang", 30L, true, TicketStatus.BOOKED, "A2"),
            new Ticket(3L, "Bruce Lee", LocalDate.of(2026, 2, 15), "Siem Reap", "Phnom Penh", 25L, false, TicketStatus.BOOKED, "B1"),
            new Ticket(4L, "Kakashi Hatake", LocalDate.of(2026, 1, 9), "Battambang", "Phnom Penh", 30L, true, TicketStatus.CANCELLED, "B2"),
            new Ticket(5L, "Ben 10", LocalDate.of(2026, 2, 21), "Phnom Penh", "Kampot", 20L, false, TicketStatus.CANCELLED, "C1")
    ));

    // delete
    @DeleteMapping("/{ticket-id}")
    public ResponseEntity<ApiResponse<Void>> deleteById(@PathVariable("ticket-id") long id) {
        Optional<Ticket> temp = tickets.stream().filter(ticket -> ticket.getId() == id).findFirst();
        if (temp.isPresent()) {
            tickets.remove(temp.get());
            return ResponseEntity.ok(new ApiResponse<>(true, RespondMessage.DELETE_SUCCESS.getMessage(), RespondStatus.OK.getMessage(), null, Instant.now()));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse<>(false, RespondMessage.FAIL.getMessage(), RespondStatus.NOT_FOUND.getMessage(), null, Instant.now()));
    }

    // Get all tickets
    @GetMapping("/")
    public ResponseEntity<ApiResponse<List<Ticket>>> getAllTickets() {
        return ResponseEntity.ok(new ApiResponse<List<Ticket>>(true, RespondMessage.GET_SUCCESS.getMessage(), RespondStatus.OK.getMessage(), tickets, Instant.now()));
    }

    // Get ticket by id
    @GetMapping("/{ticket-id}")
    public ResponseEntity<ApiResponse<Ticket>> getTicketsById(@PathVariable("ticket-id") long id) {
        Optional<Ticket> temp = tickets.stream().filter(ticket -> ticket.getId() == id).findFirst();
        return temp.map(ticket -> ResponseEntity.ok(new ApiResponse<>(true, RespondMessage.GET_SUCCESS.getMessage(), RespondStatus.OK.getMessage(), ticket, Instant.now()))).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse<>(false, RespondMessage.FAIL.getMessage(), RespondStatus.NOT_FOUND.getMessage(), null, Instant.now())));
    }

    // search tickets by name
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Ticket>>> getAllTicketsByName(@RequestParam String name) {
        List<Ticket> temp = tickets.stream().filter(ticket -> ticket.getPassengerName().equalsIgnoreCase(name)).toList();
        if (!temp.isEmpty()) {
            return ResponseEntity.ok(new ApiResponse<>(true, RespondMessage.GET_SUCCESS.getMessage(), RespondStatus.OK.getMessage(), temp, Instant.now()));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse<>(false, RespondMessage.FAIL.getMessage(), RespondStatus.NOT_FOUND.getMessage(), null, Instant.now()));
    }

    // filter tickets by status and travel date
    @GetMapping("/filter")
    public ResponseEntity<ApiResponse<List<Ticket>>> getAllTicketsFiltered(@RequestParam TicketStatus status, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<Ticket> temp = tickets.stream().filter(ticket -> ticket.getTicketStatus().equals(status) && ticket.getTravelDate().equals(date)).toList();
        if (!temp.isEmpty()) {
            return ResponseEntity.ok(new ApiResponse<>(true, RespondMessage.GET_SUCCESS.getMessage(), RespondStatus.OK.getMessage(), temp, Instant.now()));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse<>(false, RespondMessage.FAIL.getMessage(), RespondStatus.NOT_FOUND.getMessage(), null, Instant.now()));
    }

    // create a new ticket
    @PostMapping
    public ResponseEntity<ApiResponse<Ticket>> addNewTicket(@RequestBody TicketRequest ticket) {

        Ticket newTicket = new Ticket(
                ATOMIC_LONG.getAndIncrement(),
                ticket.getPassengerName(),
                ticket.getTravelDate(),
                ticket.getSourceStation(),
                ticket.getDestinationStation(),
                ticket.getPrice(),
                ticket.getPaymentStatus(),
                ticket.getTicketStatus(),
                ticket.getSeatNumber()
        );

        tickets.add(newTicket);

        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, RespondMessage.POST_SUCCESS.getMessage(), RespondStatus.CREATED.getMessage(), newTicket, Instant.now()));
    }

    // update ticket
    @PutMapping("/{ticket-id}")
    public ResponseEntity<ApiResponse<Ticket>> updateTicket(@PathVariable("ticket-id") long id, @RequestBody TicketRequest ticketRequest) {
        Optional<Ticket> temp = tickets.stream().filter(t -> t.getId() == id).findFirst();
        if (temp.isPresent()) {

            Ticket ticket = temp.get();

            ticket.setPassengerName(ticketRequest.getPassengerName());
            ticket.setTravelDate(ticketRequest.getTravelDate());
            ticket.setSourceStation(ticketRequest.getSourceStation());
            ticket.setDestinationStation(ticketRequest.getDestinationStation());
            ticket.setPrice(ticketRequest.getPrice());
            ticket.setPaymentStatus(ticketRequest.getPaymentStatus());
            ticket.setTicketStatus(ticketRequest.getTicketStatus());
            ticket.setSeatNumber(ticketRequest.getSeatNumber());

            return ResponseEntity.ok(new ApiResponse<>(true, RespondMessage.PUT_SUCCESS.getMessage(), RespondStatus.OK.getMessage(), ticket, Instant.now()));
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse<>(false, RespondMessage.FAIL.getMessage(), RespondStatus.NOT_FOUND.getMessage(), null, Instant.now()));
    }

    @PostMapping("/bulk")
    public ResponseEntity<ApiResponse<List<Ticket>>> addNewTickets(@RequestBody List<TicketRequest> ticketRequestList) {
        List<Ticket> newTickets = new ArrayList<>();
        ticketRequestList.forEach(ticketRequest -> {
            Ticket ticket = new Ticket(
                    ATOMIC_LONG.getAndIncrement(),
                    ticketRequest.getPassengerName(),
                    ticketRequest.getTravelDate(),
                    ticketRequest.getSourceStation(),
                    ticketRequest.getDestinationStation(),
                    ticketRequest.getPrice(),
                    ticketRequest.getPaymentStatus(),
                    ticketRequest.getTicketStatus(),
                    ticketRequest.getSeatNumber()
            );

            tickets.add(ticket);
            newTickets.add(ticket);
        });
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, RespondMessage.POST_SUCCESS.getMessage(), RespondStatus.CREATED.getMessage(), newTickets, Instant.now()));
    }

    @PutMapping("/bulk")
    public ResponseEntity<ApiResponse<Void>> updatePaymentStatus(@RequestBody BulkTicketUpdateRequest btu) {
        btu.getArrayId().forEach(ticketId -> tickets.stream().filter(t-> t.getId().equals(ticketId)).findFirst().ifPresent(ticket -> ticket.setPaymentStatus(btu.isPaymentStatus())));
        return ResponseEntity.ok(new ApiResponse<>(true, RespondMessage.PUT_SUCCESS.getMessage(), RespondStatus.OK.getMessage(), null, Instant.now()));
    }
}
