package com.kadin.servermonitor.notifier;

import com.kadin.servermonitor.model.Server;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

/**
 * Envia alertas para um chat do Telegram via Bot API.
 * Requer um bot criado no @BotFather (token) e o chat ID de destino.
 * Ativo apenas quando token e chatId estao configurados.
 */
@Component
@Slf4j
public class TelegramNotifier implements Notifier {

    @Value("${monitor.telegram.token:}")
    private String token;

    @Value("${monitor.telegram.chat-id:}")
    private String chatId;

    @Override
    public void notify(Server server, String message) {
        if (token == null || token.isBlank() || chatId == null || chatId.isBlank()) {
            return;
        }
        try {
            String text = URLEncoder.encode(message, StandardCharsets.UTF_8);
            String url = "https://api.telegram.org/bot" + token
                    + "/sendMessage?chat_id=" + chatId + "&text=" + text;

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();
            client.send(request, HttpResponse.BodyHandlers.discarding());
            log.info("Alerta enviado por Telegram para chat {}", chatId);
        } catch (Exception e) {
            log.warn("Falha ao enviar mensagem Telegram: {}", e.getMessage());
        }
    }
}
