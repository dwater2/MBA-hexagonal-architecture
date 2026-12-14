package br.com.fullcycle.application.event;

import br.com.fullcycle.application.repository.InMemoryEventRepository;
import br.com.fullcycle.domain.event.Event;
import br.com.fullcycle.domain.partner.Partner;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.UUID;

class GetEventByIdUseCaseTest {

    @Test
    void shouldGetEventWithStatus() {
        final var partner = Partner.newPartner("Disney", "45.123.123/0001-12", "disney@gmail.com");
        final var eventRepository = new InMemoryEventRepository();
        final var event = eventRepository.create(
                Event.newEvent("Disney on Ice", "2021-01-01", 100, partner)
        );

        final var output = new GetEventByIdUseCase(eventRepository)
                .execute(new GetEventByIdUseCase.Input(event.eventId().value()))
                .orElseThrow();

        Assertions.assertEquals(event.eventId().value(), output.id());
        Assertions.assertEquals("Disney on Ice", output.name());
        Assertions.assertEquals("2021-01-01", output.date());
        Assertions.assertEquals(100, output.totalSpots());
        Assertions.assertEquals("ACTIVE", output.status());
    }

    @Test
    void shouldReturnEmptyForUnknownEvent() {
        final var output = new GetEventByIdUseCase(new InMemoryEventRepository())
                .execute(new GetEventByIdUseCase.Input(UUID.randomUUID().toString()));

        Assertions.assertTrue(output.isEmpty());
    }
}
