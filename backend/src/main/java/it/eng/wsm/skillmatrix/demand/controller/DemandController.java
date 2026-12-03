package it.eng.wsm.skillmatrix.demand.controller;

import it.eng.wsm.skillmatrix.demand.dto.DemandRequest;
import it.eng.wsm.skillmatrix.demand.dto.DemandResponse;
import it.eng.wsm.skillmatrix.demand.service.DemandService;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/demands")
@PreAuthorize("hasAnyRole('ADMIN', 'PMO')")
@RequiredArgsConstructor
public class DemandController {
    private final DemandService service;

    @GetMapping
    public ResponseEntity<Page<DemandResponse>> list(Pageable pageable) {
        return ResponseEntity.ok(service.list(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DemandResponse> get(@PathVariable UUID id) {
        return ResponseEntity.ok(service.get(id));
    }

    @PostMapping
    public ResponseEntity<DemandResponse> create(@Valid @RequestBody DemandRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }
}
