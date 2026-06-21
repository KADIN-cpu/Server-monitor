package com.kadin.servermonitor.notifier;

import com.kadin.servermonitor.model.Server;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class LogNotifier implements Notifier {
    @Override
    public void notify(Server server, String message) {
        log.warn("[NOTIFY] {}", message);
    }
}
