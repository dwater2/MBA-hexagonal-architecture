package br.com.fullcycle.infrastructure.rest.presenters;

import br.com.fullcycle.application.Presenter;
import br.com.fullcycle.application.event.GetEventByIdUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component("privateGetEvent")
public class GetEventByIdResponseEntity
        implements Presenter<Optional<GetEventByIdUseCase.Output>, Object> {

    @Override
    public ResponseEntity<?> present(final Optional<GetEventByIdUseCase.Output> output) {
        return output.map(ResponseEntity::ok)
                .orElseGet(ResponseEntity.notFound()::build);
    }

    @Override
    public ResponseEntity<?> present(final Throwable error) {
        return ResponseEntity.notFound().build();
    }
}
