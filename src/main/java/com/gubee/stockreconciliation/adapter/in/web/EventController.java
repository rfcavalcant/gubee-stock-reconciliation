package com.gubee.stockreconciliation.adapter.in.web;

import com.gubee.stockreconciliation.adapter.in.web.dto.EventRequest;
import com.gubee.stockreconciliation.adapter.in.web.dto.EventResponse;
import com.gubee.stockreconciliation.adapter.in.web.mapper.EventRequestMapper;
import com.gubee.stockreconciliation.domain.model.ProcessEventResult;
import com.gubee.stockreconciliation.domain.port.in.ProcessEventUseCase;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/events")
public class EventController {

    private static final Logger log = LoggerFactory.getLogger(EventController.class);

    private final ProcessEventUseCase processEventUseCase;
    private final EventRequestMapper eventRequestMapper;

    public EventController(ProcessEventUseCase processEventUseCase, EventRequestMapper eventRequestMapper) {
        this.processEventUseCase = processEventUseCase;
        this.eventRequestMapper = eventRequestMapper;
    }

    @PostMapping
    public ResponseEntity<EventResponse> process(@Valid @RequestBody EventRequest request) {
        ProcessEventResult result = processEventUseCase.process(eventRequestMapper.toDomain(request));
        log.info("event_processed eventId={} type={} accountId={} sku={} status={} message={}",
                request.eventId(), request.type(), request.accountId(), request.sku(), result.status(), result.message());
        return ResponseEntity.ok(new EventResponse(result.status(), result.message()));
    }
}
