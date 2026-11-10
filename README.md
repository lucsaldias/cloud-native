# AssetMania - Cloud Native App

Plataforma full-stack para la gestión y catalogación de recursos de videojuegos (modelos 3D, texturas, VFX, audio y scripts).
Autenticación con Microsoft Entra ID y mensajería asíncrona con RabbitMQ y Kafka.

## Tecnologías

| Capa | Tecnología |
|---|---|
| Frontend | Angular (standalone), `@azure/msal-angular` / `@azure/msal-browser` |
| Backend | Java 21, Spring Boot 4.1, Spring Security (OAuth2 Resource Server), Spring Data JPA |
| Seguridad | Microsoft Entra ID (IDaaS). El backend valida el JWT en cada petición protegida |
| Mensajería | RabbitMQ (cluster de 3 nodos) y Apache Kafka (Zookeeper + 3 brokers) |
| Base de datos | H2 en memoria por defecto; MariaDB u otra BD en la nube mediante variables de entorno |

## Requisitos previos

- Java 21 y Maven (o el `mvnw` incluido)
- Node.js 18+ y Angular CLI
- Docker y Docker Compose
- App Registration en Microsoft Entra (ver `frontend/src/app/auth-config.ts`)

## Cómo ejecutarlo

### 1. Infraestructura (RabbitMQ + Kafka)

```bash
docker compose up -d
```

| Servicio | Acceso |
|---|---|
| RabbitMQ nodo 1 / 2 / 3 (AMQP) | `localhost:5672` / `5673` / `5674` |
| RabbitMQ panel de administración | http://localhost:15672 (usuario `guest`, clave `guest`) |
| Kafka brokers 1 / 2 / 3 | `localhost:9092` / `9093` / `9094` |
| Kafka-UI | http://localhost:8090 |

Verificar el cluster de RabbitMQ: `docker exec rabbitmq1 rabbitmqctl cluster_status`

Opcional, para replicar las colas entre los 3 nodos:
`docker exec rabbitmq1 rabbitmqctl set_policy ha-all ".*" '{"ha-mode":"all"}'`

### 2. Backend

```bash
cd backend
mvn spring-boot:run
```

Inicia en http://localhost:8080. Al arrancar crea los topics `assetmania-events` y `assetmania-events.DLT`.

Base de datos en la nube (sin escribir claves en el repositorio):

```bash
export DB_URL="jdbc:mariadb://<host>:3306/<bd>"
export DB_USER="<usuario>"
export DB_PASSWORD="<clave>"
export DB_DRIVER="org.mariadb.jdbc.Driver"
```

Pruebas: `mvn test`

### 3. Frontend

```bash
cd frontend
npm install
ng serve
```

Disponible en http://localhost:4200.

## Seguridad de la API

| Petición | Acceso |
|---|---|
| `GET /api/recursos/**` | Público (modo invitado) |
| `POST/PUT/DELETE /api/recursos/**` | Requiere JWT de Entra |
| `/api/admin/**` | Requiere JWT de Entra |

El frontend agrega el token (`Authorization: Bearer ...`) automáticamente cuando hay sesión iniciada.

## Mensajería

### RabbitMQ
- Exchange `asset.exchange` → cola `asset.queue` (routing key `asset.routing.key`).
- Mensajes que fallan 3 veces se envían a `asset.dlx` → `asset.dlq` y se registran en el log (`ALERTA DLQ`).
- Productor: `AssetEventPublisher`. Consumidores: `AssetEventConsumer`.

### Kafka
- Topic `assetmania-events` (3 particiones, 2 réplicas). Productor y consumidor en `KafkaManager`.
- Si el consumidor falla (2 reintentos), el mensaje va al topic `assetmania-events.DLT` y se registra en el log (`ALERTA DLT`).
- Crear, modificar o eliminar un asset publica un evento en RabbitMQ **y** en Kafka.

## Administradores (requieren JWT)

### RabbitMQ - `/api/admin/rabbitmq`

| Método | Ruta | Acción |
|---|---|---|
| POST / DELETE | `/queues/{nombre}` | Crear / eliminar cola |
| POST / DELETE | `/exchanges/{nombre}` | Crear / eliminar exchange |
| POST / DELETE | `/bindings?cola=&exchange=&routingKey=` | Crear / eliminar binding |

### Kafka - `/api/admin/kafka`

| Método | Ruta | Acción |
|---|---|---|
| GET | `/topics` | Listar tópicos |
| GET | `/topics/{nombre}` | Detalle (particiones, réplicas, configuración) |
| POST | `/topics/{nombre}?particiones=3&replicas=2` | Crear tópico |
| PUT | `/topics/{nombre}/partitions?total=6` | Aumentar particiones |
| PUT | `/topics/{nombre}/config` | Modificar configuración (body: `{"retention.ms":"86400000"}`) |
| DELETE | `/topics/{nombre}` | Eliminar tópico |