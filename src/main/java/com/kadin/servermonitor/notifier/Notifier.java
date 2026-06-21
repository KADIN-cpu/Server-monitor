package com.kadin.servermonitor.notifier;

import com.kadin.servermonitor.model.Server;

public interface Notifier {
    void notify(Server server, String message);
}
