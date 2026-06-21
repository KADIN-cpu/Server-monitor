package com.kadin.servermonitor.config;

import com.kadin.servermonitor.model.CheckType;
import com.kadin.servermonitor.model.Server;
import com.kadin.servermonitor.model.ServerStatus;
import com.kadin.servermonitor.repository.ServerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Popula alguns servidores de exemplo na primeira execucao. */
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final ServerRepository serverRepository;

    @Override
    public void run(String... args) {
        if (serverRepository.count() > 0) {
            return;
        }
        serverRepository.save(Server.builder()
                .name("Google DNS (TCP)")
                .target("8.8.8.8:53")
                .type(CheckType.TCP)
                .intervalSeconds(30)
                .timeoutMs(2000)
                .failureThreshold(3)
                .status(ServerStatus.UNKNOWN)
                .consecutiveFailures(0)
                .enabled(true)
                .build());

        serverRepository.save(Server.builder()
                .name("GitHub (HTTP)")
                .target("https://github.com")
                .type(CheckType.HTTP)
                .intervalSeconds(60)
                .timeoutMs(5000)
                .failureThreshold(2)
                .status(ServerStatus.UNKNOWN)
                .consecutiveFailures(0)
                .enabled(true)
                .build());
    }
}
