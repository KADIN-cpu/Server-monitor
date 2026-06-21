# Server Monitor

Monitor de servidores e serviços em **Java + Spring Boot**. Faz health checks periódicos
(HTTP e TCP), registra histórico, calcula tempo de resposta e dispara alertas
(log, **e-mail** e **Telegram**) quando um alvo cai ou se recupera.

Dashboard web em tempo real com estética dark, API REST completa e banco H2
(ou PostgreSQL) para persistência. Configuração via variáveis de ambiente (`.env`).

## Funcionalidades

- Checks **HTTP** (status 2xx/3xx = online) e **TCP** (conexão na porta).
- Intervalo e timeout configuráveis por servidor.
- **Threshold de falhas**: só alerta após N falhas seguidas (evita falso positivo).
- Alerta de **recuperação** quando o serviço volta ao ar.
- Notificações plugáveis: log, **e-mail (Gmail/SMTP)** e **Telegram**. Adicionar um novo canal é só implementar a interface `Notifier`.
- Histórico das últimas verificações por servidor.
- Dashboard web auto-atualizável (5s) + console H2.
- API REST para CRUD e checks manuais.
- Toda a configuração sensível fica no `.env` (fora do versionamento).

## Stack

- Java 17, Spring Boot 3.3
- Spring Web, Spring Data JPA, Spring Mail, Bean Validation
- H2 (padrão) ou PostgreSQL
- spring-dotenv (carrega o `.env`)
- Lombok
- Frontend: HTML/CSS/JS puro

## Como rodar

```bash
# requer JDK 17+ e Maven
cp .env.example .env      # ajuste as variáveis conforme necessário
mvn spring-boot:run
```

Acesse:

- Dashboard: http://localhost:8080
- API: http://localhost:8080/api/servers
- Console H2: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:file:./data/monitor`)

Dois servidores de exemplo (Google DNS e GitHub) são criados na primeira execução.

## Configuração (`.env`)

Copie `.env.example` para `.env` e preencha. Resumo das variáveis principais:

| Variável | Descrição |
|---|---|
| `SERVER_PORT` | Porta da aplicação (padrão 8080) |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, ... | Conexão com PostgreSQL (opcional; padrão é H2) |
| `MAIL_ENABLED` | `true` para ativar alertas por e-mail |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | Credenciais SMTP (use **senha de app** do Google) |
| `MAIL_FROM`, `MAIL_TO` | Remetente e destinatários (vírgula separa vários) |
| `TELEGRAM_TOKEN` | Token do bot (criado no @BotFather) |
| `TELEGRAM_CHAT_ID` | ID do chat de destino |

### E-mail (Gmail)

1. Ative a verificação em duas etapas na sua Conta Google.
2. Gere uma **Senha de app** em *Conta Google → Segurança → Senhas de app*.
3. Use essa senha de 16 caracteres em `MAIL_PASSWORD` (nunca a senha real).
4. Defina `MAIL_ENABLED=true`.

### Telegram

1. Crie um bot com o [@BotFather](https://t.me/BotFather) e copie o token.
2. Inicie uma conversa com o bot.
3. Descubra seu chat ID acessando `https://api.telegram.org/bot<TOKEN>/getUpdates`.
4. Preencha `TELEGRAM_TOKEN` e `TELEGRAM_CHAT_ID`.

Se as variáveis de um canal não forem preenchidas, esse canal simplesmente fica inativo.

## API

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/servers` | Lista todos os servidores |
| GET | `/api/servers/{id}` | Detalhe de um servidor |
| POST | `/api/servers` | Cadastra um servidor |
| PUT | `/api/servers/{id}` | Atualiza um servidor |
| DELETE | `/api/servers/{id}` | Remove um servidor |
| PATCH | `/api/servers/{id}/toggle?enabled=true` | Ativa/desativa monitoramento |
| POST | `/api/servers/{id}/check` | Força um check imediato |
| GET | `/api/servers/{id}/logs` | Últimas 50 verificações |

### Exemplo de cadastro

```bash
curl -X POST http://localhost:8080/api/servers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Helpdesk Interno",
    "target": "http://192.168.14.207:3005",
    "type": "HTTP",
    "intervalSeconds": 30,
    "timeoutMs": 5000,
    "failureThreshold": 3
  }'
```

Para TCP, use `"type": "TCP"` e `"target": "host:porta"` (ex.: `"192.168.14.6:3306"`).

## Estrutura

```
src/main/java/com/kadin/servermonitor/
├── model/        Server, CheckLog, enums (CheckType, ServerStatus)
├── repository/   Spring Data JPA
├── service/      HealthCheckService (núcleo), ServerService
├── controller/   API REST + tratamento de erros
├── dto/          ServerRequest (validação)
├── notifier/     Notifier + Log, Email e Telegram
├── scheduler/    MonitorScheduler (dispara os checks)
└── config/       DataLoader (dados de exemplo)
```

## Próximos passos (ideias)

- Notificador por webhook genérico (Slack, Mattermost, etc.).
- Gráfico de uptime e latência ao longo do tempo.
- Autenticação no dashboard.
- Export de métricas para Prometheus (`/actuator/prometheus`).

## Licença

MIT
