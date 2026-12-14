package br.com.fullcycle.application.ticket;

import br.com.fullcycle.application.repository.InMemoryTicketRepository;
import br.com.fullcycle.domain.customer.CustomerId;
import br.com.fullcycle.domain.event.EventId;
import br.com.fullcycle.domain.event.ticket.Ticket;
import br.com.fullcycle.domain.event.ticket.TicketStatus;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class CancelEventTicketsUseCaseTest {

    @Test
    void shouldCancelAllTicketsForEventAndBeIdempotent() {
        final var eventId = EventId.unique();
        final var otherEventId = EventId.unique();
        final var repository = new InMemoryTicketRepository();
        repository.create(Ticket.newTicket(CustomerId.unique(), eventId));
        repository.create(Ticket.newTicket(CustomerId.unique(), eventId));
        repository.create(Ticket.newTicket(CustomerId.unique(), otherEventId));

        final var useCase = new CancelEventTicketsUseCase(repository);
        useCase.execute(new CancelEventTicketsUseCase.Input(eventId.value()));
        useCase.execute(new CancelEventTicketsUseCase.Input(eventId.value()));

        Assertions.assertEquals(2, repository.ticketsByEventId(eventId).size());
        Assertions.assertTrue(repository.ticketsByEventId(eventId).stream()
                .allMatch(ticket -> TicketStatus.CANCELLED == ticket.status()));
        Assertions.assertEquals(TicketStatus.PENDING,
                repository.ticketsByEventId(otherEventId).get(0).status());
    }
}
