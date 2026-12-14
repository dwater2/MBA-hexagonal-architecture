package br.com.fullcycle.infrastructure.application;

import br.com.fullcycle.IntegrationTest;
import br.com.fullcycle.domain.customer.CustomerId;
import br.com.fullcycle.domain.event.EventCancelled;
import br.com.fullcycle.domain.event.EventId;
import br.com.fullcycle.domain.event.ticket.Ticket;
import br.com.fullcycle.domain.event.ticket.TicketRepository;
import br.com.fullcycle.domain.event.ticket.TicketStatus;
import br.com.fullcycle.infrastructure.gateways.ConsumerQueueGateway;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

@AutoConfigureMockMvc
class EventCancellationQueueIT extends IntegrationTest {

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private ConsumerQueueGateway consumerQueueGateway;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        ticketRepository.deleteAll();
    }

    @Test
    void shouldCancelPersistedTicketsWhenEventCancelledIsPublishedToQueue() throws Exception {
        final var eventId = EventId.unique();
        ticketRepository.create(Ticket.newTicket(CustomerId.unique(), eventId));
        ticketRepository.create(Ticket.newTicket(CustomerId.unique(), eventId));

        final var event = new EventCancelled(eventId);
        consumerQueueGateway.publish(objectMapper.writeValueAsString(event));

        final var deadline = System.currentTimeMillis() + 5_000;
        while (System.currentTimeMillis() < deadline
                && ticketRepository.ticketsByEventId(eventId).stream()
                .anyMatch(ticket -> TicketStatus.CANCELLED != ticket.status())) {
            Thread.sleep(50);
        }

        final var tickets = ticketRepository.ticketsByEventId(eventId);
        Assertions.assertEquals(2, tickets.size());
        Assertions.assertTrue(tickets.stream()
                .allMatch(ticket -> TicketStatus.CANCELLED == ticket.status()));

        consumerQueueGateway.publish(objectMapper.writeValueAsString(event));
        Thread.sleep(100);
        Assertions.assertTrue(ticketRepository.ticketsByEventId(eventId).stream()
                .allMatch(ticket -> TicketStatus.CANCELLED == ticket.status()));
    }
}
