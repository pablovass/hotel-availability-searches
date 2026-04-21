# Hotel Availability Searches - Microservicio de Búsquedas

## Descripción
Microservicio desarrollado con **Spring Boot 3.5.x + Java 21**, diseñado bajo los principios de **Arquitectura Hexagonal (Ports & Adapters)** y **Clean Architecture**. El sistema gestiona búsquedas de disponibilidad hotelera mediante un flujo asíncrono y basado en **Kafka** e **Hilos Virtuales**.


---

## Estructura del Proyecto
```bash
src/main/java/com/pablovallejos/hotel/searches/
├── domain/
│   ├── model/Search.java               # Entidad de Dominio (Validación de invariantes)
│   ├── port/out/                       # Puertos de Salida (RepositoryPort, PublisherPort)
│   └── exception/                      # Excepciones de Negocio (Custom)
├── application/
│   ├── mapper/                         # Mapeo de Aplicación 
│   ├── port/in/command/                # RegisterSearchCommand (Patrón Command)
│   ├── port/in/                        # Puertos de Entrada (SearchUseCase, etc.)
│   └── service/                        # Servicios de Aplicación (POJOs puros, sin Spring)
└── infrastructure/
    ├── adapter/in/web/                 # Controlador REST + Swagger en Español
    ├── adapter/in/kafka/               # Consumidor asíncrono con Hilos Virtuales
    ├── adapter/out/kafka/              # Publicador de eventos desacoplado
    ├── adapter/out/persistence/        # Adaptador JPA + H2 nativo
    ├── adapter/common/event/           # Contratos de Mensajería (DTOs de Kafka)
    ├── mapper/                         # Mapeo de Infraestructura 
    └── config/                         # Configuración central (Service Registry, Kafka, Hilos)
```

---

## Requisitos
Solo necesitas **Docker** y **Docker Compose**. La compilación y el empaquetado ocurren automáticamente **dentro del contenedor** mediante un *Multi-stage Build*, garantizando que no necesites JDK o Maven instalados en tu máquina host.

### ⚠️ Importante: Puertos y Conflictos
Antes de levantar el proyecto, asegúrate de tener libres los siguientes puertos:
- **8080**: Aplicación
- **9092 / 19092**: Kafka (Broker)

> **Nota:** Si tienes un servicio de Kafka corriendo de forma nativa en tu PC, deberás detenerlo antes de ejecutar o quitar la configuracion de kafka del archivo docker-compose.yml `docker compose` para evitar conflictos de puertos.

---

## Ejecución (Plug & Play)

```bash
# Levantar el entorno completo (App + Kafka KRaft)
docker compose up --build
```

### Acceso a Herramientas
- **Swagger UI (Documentación)**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **H2 Console (Base de Datos)**: [http://localhost:8080/h2-console](http://localhost:8080/h2-console) (JDBC URL: `jdbc:h2:mem:searchesdb`, User: `sa`)

---

## Endpoints de la API

### 1. Registrar Búsqueda
- **Endpoint**: `POST /api/v1/search`
- **Descripción**: Valida la petición, genera un ID único y publica el evento en Kafka de forma transparente.
- **Cuerpo (JSON)**:
  ```json
  {
    "hotelId": "1234aBc",
    "checkIn": "29/12/2023",
    "checkOut": "31/12/2023",
    "ages": [30, 29, 1, 3]
  }
  ```

### 2. Consultar Estadísticas
- **Endpoint**: `GET /api/v1/count?searchId={id}`
- **Descripción**: Recupera los detalles de la búsqueda y cuenta cuántas se han realizado con **idénticos parámetros y orden de edades**.
- **Ejemplo**: `GET /api/v1/count?searchId=a1b2c3d4-0001-0001-0001-000000000001`

---

## Gestión de Fechas
El sistema utiliza el formato técnico **dd/MM/yyyy** para la comunicación externa (API/Kafka) y **ISO-8601** (`LocalDate`) para el procesamiento interno y persistencia. Las transformaciones están centralizadas en Mappers de MapStruct para evitar código *boilerplate*.

---

## Ejecución de Tests
```bash
# Correr tests unitarios y de integración dentro de un contenedor.
docker run --rm -v $(pwd):/app -w /app eclipse-temurin:21-jdk-alpine ./mvnw test
```

---
