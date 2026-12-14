package br.com.fullcycle.domain.event.ticket;

import br.com.fullcycle.domain.event.EventId;

import java.util.Optional;
import java.util.List;

public interface TicketRepository {

    Optional<Ticket> ticketOfId(TicketId anId);

    Ticket create(Ticket ticket);

    Ticket update(Ticket ticket);

    List<Ticket> ticketsByEventId(EventId eventId);

    void deleteAll();
}
