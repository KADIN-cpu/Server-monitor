package com.kadin.servermonitor.repository;

import com.kadin.servermonitor.model.Server;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServerRepository extends JpaRepository<Server, Long> {
    List<Server> findByEnabledTrue();
}
