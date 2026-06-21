package com.kadin.servermonitor.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "servers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Server {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    /** URL do health check (ex.: http://192.168.14.207:3005/health) ou host:porta para TCP. */
    @Column(nullable = false)
    private String target;

    /** HTTP ou TCP. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CheckType type;

    /** Intervalo de verificação em segundos. */
    @Column(nullable = false)
    private int intervalSeconds;

    /** Timeout da requisição em milissegundos. */
    @Column(nullable = false)
    private int timeoutMs;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ServerStatus status;

    private LocalDateTime lastCheck;

    private Long lastResponseTimeMs;

    /** Quantas falhas seguidas até disparar alerta. */
    @Column(nullable = false)
    private int failureThreshold;

    @Column(nullable = false)
    private int consecutiveFailures;

    private boolean enabled;
}
