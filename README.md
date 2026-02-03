# Missa Perto API

Backend completo do projeto **Missa Perto** com busca 100% gratuita via OpenStreetMap (Nominatim + Overpass). Sem Google APIs.

## Stack
- Java 21 + Spring Boot 3.x (Maven)
- Spring Web, Validation, Security, Data JPA
- PostgreSQL 15 (Docker Compose)
- Flyway (migrations)
- JWT (access token)
- Cache local: Caffeine
- Testes: JUnit 5 + Spring Boot Test + Testcontainers (PostgreSQL)
- Observabilidade: Spring Boot Actuator (`/actuator/health`)

## Como subir
```bash
docker compose up --build
```

A API sobe em `http://localhost:8080` e o health check em `http://localhost:8080/actuator/health`.

## Variáveis de ambiente
| Variável | Padrão | Descrição |
| --- | --- | --- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/missa_perto` | URL do Postgres |
| `DB_USER` | `postgres` | Usuário do Postgres |
| `DB_PASSWORD` | `postgres` | Senha do Postgres |
| `JWT_SECRET` | `change-me-please-change-me-please-change-me` | Segredo do JWT (mín. 32 chars) |
| `JWT_EXPIRATION_SECONDS` | `3600` | Expiração do token |
| `OSM_NOMINATIM_URL` | `https://nominatim.openstreetmap.org` | Base URL do Nominatim |
| `OSM_OVERPASS_URL` | `https://overpass-api.de` | Base URL do Overpass |
| `OSM_USER_AGENT` | `MissaPerto/1.0 (contact: contato@example.com)` | User-Agent obrigatório para OSM |
| `OSM_TIMEOUT_MS` | `5000` | Timeout HTTP |
| `OSM_RETRY_MAX` | `2` | Tentativas de retry leve |
| `ADMIN_EMAIL` | `admin@missaperto.local` | Email do admin seed |
| `ADMIN_INITIAL_PASSWORD` | vazio | Se definido, cria admin na subida |

## Testes
```bash
mvn test
```

## Fluxo OSM (não persiste automaticamente)
- **Busca por cidade/UF**: Nominatim -> bounding box -> Overpass.
- **Busca por proximidade**: Overpass com `around`.
- **Persistência**: somente via `claim` (cadastro/reivindicação).

## Endpoints
### Públicos
- `GET /osm/parishes/search?city=Gama&state=DF`
- `GET /osm/parishes/nearby?lat=-15.99&lng=-48.06&radius=5000`
- `GET /parishes?city=Gama&state=DF&page=0&size=20`
- `GET /parishes/{id}`
- `GET /parishes/{id}/schedules`

### Auth
- `POST /auth/register`
- `POST /auth/login`

### Paróquia (auth)
- `POST /parishes/claim`
- `PUT /parishes/{id}`
- `POST /parishes/{id}/schedules`
- `PUT /schedules/{scheduleId}`
- `DELETE /schedules/{scheduleId}`
- `GET /audit/schedules?parishId=...`

### Admin
- `PATCH /parishes/{id}/archive`
- `PATCH /parishes/{id}/assign-owner`

## Exemplos de cURL
### Register
```bash
curl -X POST http://localhost:8080/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"email":"parish@example.com","password":"secret123"}'
```

### Login
```bash
curl -X POST http://localhost:8080/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"parish@example.com","password":"secret123"}'
```

### Buscar candidatos por cidade
```bash
curl "http://localhost:8080/osm/parishes/search?city=Gama&state=DF"
```

### Buscar por proximidade
```bash
curl "http://localhost:8080/osm/parishes/nearby?lat=-15.99&lng=-48.06&radius=5000"
```

### Claim de paróquia
```bash
curl -X POST http://localhost:8080/parishes/claim \
  -H "Authorization: Bearer <TOKEN>" \
  -H 'Content-Type: application/json' \
  -d '{
    "osmType":"node",
    "osmId":123456789,
    "name":"Paróquia São José",
    "city":"Gama",
    "state":"DF",
    "addressLine":"Rua X, 123",
    "lat":-15.99,
    "lng":-48.06,
    "phone":"+55 61 99999-9999",
    "website":"https://paroquia.example.com"
  }'
```

### Criar horário
```bash
curl -X POST http://localhost:8080/parishes/<PARISH_ID>/schedules \
  -H "Authorization: Bearer <TOKEN>" \
  -H 'Content-Type: application/json' \
  -d '{
    "type":"MASS",
    "weekday":0,
    "startTime":"09:00",
    "note":"Missa principal"
  }'
```

### Atualizar horário
```bash
curl -X PUT http://localhost:8080/schedules/<SCHEDULE_ID> \
  -H "Authorization: Bearer <TOKEN>" \
  -H 'Content-Type: application/json' \
  -d '{
    "type":"CONFESSION",
    "weekday":5,
    "startTime":"18:00",
    "endTime":"19:00",
    "note":"Confissões"
  }'
```

### Soft delete horário
```bash
curl -X DELETE http://localhost:8080/schedules/<SCHEDULE_ID> \
  -H "Authorization: Bearer <TOKEN>"
```

## Regras importantes
- `state` deve ser UF (2 letras).
- `weekday` 0-6 **ou** `date` (exclusivo).
- `endTime` >= `startTime` quando presente.
- Duplicidade de horários idênticos é bloqueada por serviço.
- Apenas `ADMIN` e `PARISH_ADMIN` dono podem alterar paróquia/horários.

## Observações
- Caches: `search` (24h) e `nearby` (1h).
- Candidatos OSM **não** são persistidos automaticamente.
- Admin seed: defina `ADMIN_INITIAL_PASSWORD` para criar o admin na inicialização.
