package com.kadin.servermonitor.service;

import com.kadin.servermonitor.dto.ServerRequest;
import com.kadin.servermonitor.model.Server;
import com.kadin.servermonitor.model.ServerStatus;
import com.kadin.servermonitor.repository.ServerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServerService {

    private final ServerRepository serverRepository;

    public List<Server> findAll() {
        return serverRepository.findAll();
    }

    public Server findById(Long id) {
        return serverRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Servidor nao encontrado: " + id));
    }

    public Server create(ServerRequest req) {
        Server server = Server.builder()
                .name(req.name())
                .target(req.target())
                .type(req.type())
                .intervalSeconds(req.intervalSeconds())
                .timeoutMs(req.timeoutMs())
                .failureThreshold(req.failureThreshold())
                .status(ServerStatus.UNKNOWN)
                .consecutiveFailures(0)
                .enabled(true)
                .build();
        return serverRepository.save(server);
    }

    public Server update(Long id, ServerRequest req) {
        Server server = findById(id);
        server.setName(req.name());
        server.setTarget(req.target());
        server.setType(req.type());
        server.setIntervalSeconds(req.intervalSeconds());
        server.setTimeoutMs(req.timeoutMs());
        server.setFailureThreshold(req.failureThreshold());
        return serverRepository.save(server);
    }

    public void delete(Long id) {
        serverRepository.deleteById(id);
    }

    public Server toggle(Long id, boolean enabled) {
        Server server = findById(id);
        server.setEnabled(enabled);
        return serverRepository.save(server);
    }
}
