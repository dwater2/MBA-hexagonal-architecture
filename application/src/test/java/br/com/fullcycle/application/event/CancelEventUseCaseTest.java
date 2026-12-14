package br.com.fullcycle.application.event;

import br.com.fullcycle.application.repository.InMemoryEventRepository;
import br.com.fullcycle.application.repository.InMemoryPartnerRepository;
import br.com.fullcycle.domain.event.Event;
import br.com.fullcycle.domain.event.EventStatus;
import br.com.fullcycle.domain.exceptions.ValidationException;
import br.com.fullcycle.domain.partner.Partner;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.UUID;

class CancelEventUseCaseTest {

    @Test
    void shouldCancelEvent() {
        final var partnerRepository = new InMemoryPartnerRepository();
        final var partner = partnerRepository.create(
                Partner.newPartner("Disney", "45.123.123/0001-12", "disney@gmail.com")
        );
        final var eventRepository = new InMemoryEventRepository();
        final var event = eventRepository.create(
                Event.newEvent("Disney on Ice", "2021-01-01", 100, partner)
        );

        final var output = new CancelEventUseCase(eventRepository)
                .execute(new CancelEventUseCase.Input(event.eventId().value()));

        Assertions.assertEquals(event.eventId().value(), output.id());
        Assertions.assertEquals("CANCELLED", output.status());
        Assertions.assertEquals(EventStatus.CANCELLED,
                eventRepository.eventOfId(event.eventId()).orElseThrow().status());
    }

    @Test
    void shouldRejectUnknownEvent() {
        final var useCase = new CancelEventUseCase(new InMemoryEventRepository());

        final var error = Assertions.assertThrows(
                ValidationException.class,
                () -> useCase.execute(new CancelEventUseCase.Input(UUID.randomUUID().toString()))
        );

        Assertions.assertEquals("Event not found", error.getMessage());
    }

    @Test
    void shouldRejectAlreadyCancelledEvent() {
        final var partner = Partner.newPartner("Disney", "45.123.123/0001-12", "disney@gmail.com");
        final var eventRepository = new InMemoryEventRepository();
        final var event = eventRepository.create(
                Event.newEvent("Disney on Ice", "2021-01-01", 100, partner)
        );
        event.cancel();
        eventRepository.update(event);
        final var useCase = new CancelEventUseCase(eventRepository);

        final var error = Assertions.assertThrows(
                ValidationException.class,
                () -> useCase.execute(new CancelEventUseCase.Input(event.eventId().value()))
        );

        Assertions.assertEquals("Event already cancelled", error.getMessage());
    }
}
