package com.kadin.servermonitor.controller;

import com.kadin.servermonitor.dto.ServerRequest;
import com.kadin.servermonitor.model.CheckLog;
import com.kadin.servermonitor.model.Server;
import com.kadin.servermonitor.repository.CheckLogRepository;
import com.kadin.servermonitor.service.HealthCheckService;
import com.kadin.servermonitor.service.ServerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/servers")
@RequiredArgsConstructor
public class ServerController {

    private final ServerService serverService;
    private final HealthCheckService healthCheckService;
    private final CheckLogRepository checkLogRepository;

    @GetMapping
    public List<Server> list() {
        return serverService.findAll();
    }

    @GetMapping("/{id}")
    public Server get(@PathVariable Long id) {
        return serverService.findById(id);
    }

    @PostMapping
    public ResponseEntity<Server> create(@Valid @RequestBody ServerRequest req) {
        return ResponseEntity.ok(serverService.create(req));
    }

    @PutMapping("/{id}")
    public Server update(@PathVariable Long id, @Valid @RequestBody ServerRequest req) {
        return serverService.update(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        serverService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/toggle")
    public Server toggle(@PathVariable Long id, @RequestParam boolean enabled) {
        return serverService.toggle(id, enabled);
    }

    /** Forca um check imediato (util para testar). */
    @PostMapping("/{id}/check")
    public Server checkNow(@PathVariable Long id) {
        Server server = serverService.findById(id);
        healthCheckService.check(server);
        return serverService.findById(id);
    }

    @GetMapping("/{id}/logs")
    public List<CheckLog> logs(@PathVariable Long id) {
        return checkLogRepository.findTop50ByServerIdOrderByTimestampDesc(id);
    }
}
