package com.kadin.servermonitor.repository;

import com.kadin.servermonitor.model.CheckLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CheckLogRepository extends JpaRepository<CheckLog, Long> {
    List<CheckLog> findTop50ByServerIdOrderByTimestampDesc(Long serverId);
}
