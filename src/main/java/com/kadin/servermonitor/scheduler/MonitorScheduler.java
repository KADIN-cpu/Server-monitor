package com.kadin.servermonitor.scheduler;

import com.kadin.servermonitor.model.Server;
import com.kadin.servermonitor.repository.ServerRepository;
import com.kadin.servermonitor.service.HealthCheckService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Roda a cada 5 segundos e dispara o check de cada servidor cujo
 * intervalo configurado ja venceu desde a ultima verificacao.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class MonitorScheduler {

    private final ServerRepository serverRepository;
    private final HealthCheckService healthCheckService;

    @Scheduled(fixedDelay = 5000)
    public void runChecks() {
        List<Server> servers = serverRepository.findByEnabledTrue();
        LocalDateTime now = LocalDateTime.now();
        for (Server server : servers) {
            if (isDue(server, now)) {
                try {
                    healthCheckService.check(server);
                } catch (Exception e) {
                    log.error("Erro ao verificar {}: {}", server.getName(), e.getMessage());
                }
            }
        }
    }

    private boolean isDue(Server server, LocalDateTime now) {
        if (server.getLastCheck() == null) {
            return true;
        }
        long elapsed = ChronoUnit.SECONDS.between(server.getLastCheck(), now);
        return elapsed >= server.getIntervalSeconds();
    }
}
