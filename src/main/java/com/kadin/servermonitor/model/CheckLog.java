package com.kadin.servermonitor.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "check_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CheckLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long serverId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ServerStatus status;

    private Long responseTimeMs;

    private String message;

    @Column(nullable = false)
    private LocalDateTime timestamp;
}
