package com.kadin.servermonitor.service;

import com.kadin.servermonitor.model.*;
import com.kadin.servermonitor.repository.CheckLogRepository;
import com.kadin.servermonitor.repository.ServerRepository;
import com.kadin.servermonitor.notifier.Notifier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.*;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class HealthCheckService {

    private final ServerRepository serverRepository;
    private final CheckLogRepository checkLogRepository;
    private final List<Notifier> notifiers;

    /** Executa o check de um servidor e atualiza status, log e alertas. */
    public void check(Server server) {
        long start = System.currentTimeMillis();
        boolean ok;
        String message;

        if (server.getType() == CheckType.HTTP) {
            CheckResult r = checkHttp(server);
            ok = r.ok();
            message = r.message();
        } else {
            CheckResult r = checkTcp(server);
            ok = r.ok();
            message = r.message();
        }

        long elapsed = System.currentTimeMillis() - start;
        ServerStatus newStatus = ok ? ServerStatus.UP : ServerStatus.DOWN;
        ServerStatus previousStatus = server.getStatus();

        server.setStatus(newStatus);
        server.setLastCheck(LocalDateTime.now());
        server.setLastResponseTimeMs(ok ? elapsed : null);

        if (ok) {
            if (previousStatus == ServerStatus.DOWN) {
                notifyAll(server, "RECUPERADO: " + server.getName() + " voltou ao ar.");
            }
            server.setConsecutiveFailures(0);
        } else {
            int failures = server.getConsecutiveFailures() + 1;
            server.setConsecutiveFailures(failures);
            if (failures == server.getFailureThreshold()) {
                notifyAll(server, "ALERTA: " + server.getName()
                        + " está fora do ar (" + message + ").");
            }
        }

        serverRepository.save(server);

        checkLogRepository.save(CheckLog.builder()
                .serverId(server.getId())
                .status(newStatus)
                .responseTimeMs(ok ? elapsed : null)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build());
    }

    private CheckResult checkHttp(Server server) {
        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofMillis(server.getTimeoutMs()))
                    .build();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(server.getTarget()))
                    .timeout(Duration.ofMillis(server.getTimeoutMs()))
                    .GET()
                    .build();
            HttpResponse<Void> response =
                    client.send(request, HttpResponse.BodyHandlers.discarding());
            int code = response.statusCode();
            boolean ok = code >= 200 && code < 400;
            return new CheckResult(ok, "HTTP " + code);
        } catch (Exception e) {
            return new CheckResult(false, e.getClass().getSimpleName());
        }
    }

    private CheckResult checkTcp(Server server) {
        String[] parts = server.getTarget().split(":");
        String host = parts[0];
        int port = parts.length > 1 ? Integer.parseInt(parts[1]) : 80;
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), server.getTimeoutMs());
            return new CheckResult(true, "TCP conectado");
        } catch (IOException e) {
            return new CheckResult(false, e.getClass().getSimpleName());
        }
    }

    private void notifyAll(Server server, String text) {
        log.info(text);
        notifiers.forEach(n -> {
            try {
                n.notify(server, text);
            } catch (Exception e) {
                log.warn("Falha ao notificar via {}: {}",
                        n.getClass().getSimpleName(), e.getMessage());
            }
        });
    }

    private record CheckResult(boolean ok, String message) {}
}
