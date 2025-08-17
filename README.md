# Microservicios - Sistema de Análisis Ambiental

## 📋 Descripción del Proyecto

Este es un sistema de microservicios desarrollado en Spring Boot para el análisis de datos ambientales. El sistema está compuesto por varios microservicios que trabajan de manera distribuida para recopilar, analizar y notificar información ambiental.

## 🏗️ Arquitectura del Sistema

El proyecto está estructurado como un sistema de microservicios con los siguientes componentes:

### Microservicios

1. **🔍 ms-eureka-server** - Servidor de descubrimiento de servicios (Eureka)
2. **🌱 ms-EnvironmentalAnalyzer** - Analizador de datos ambientales
3. **📧 ms-notificaciones** - Servicio de notificaciones
4. **📊 ms-SensorDataCollector** - Recolector de datos de sensores
5. **🔄 sincronizacion** - Servicio de sincronización
6. **🌐 api-gateway** - Gateway de APIs

### Infraestructura

- **Spring Cloud Gateway** - Para el enrutamiento de APIs
- **Netflix Eureka** - Para el descubrimiento de servicios
- **CockroachDB** - Base de datos distribuida
- **Docker & Docker Compose** - Para la containerización

## 🚀 Tecnologías Utilizadas

- **Java** - Lenguaje de programación principal
- **Spring Boot** - Framework de desarrollo
- **Spring Cloud** - Para microservicios
- **Maven** - Gestión de dependencias
- **CockroachDB** - Base de datos distribuida
- **Docker** - Containerización
- **Docker Compose** - Orquestación de contenedores

## 📁 Estructura del Proyecto

```
microservicios/
├── api-gateway/                 # API Gateway
├── ms-eureka-server/           # Servidor Eureka
├── ms-EnvironmentalAnalyzer/   # Analizador ambiental
├── ms-notificaciones/          # Servicio de notificaciones
├── ms-SensorDataCollector/     # Recolector de datos de sensores
├── sincronizacion/             # Servicio de sincronización
├── docker-compose.yml          # Configuración de Docker Compose
├── pom.xml                     # POM principal del proyecto
└── README.md                   # Este archivo
```

## 🛠️ Instalación y Configuración

### Prerrequisitos

- Java 17 o superior
- Maven 3.6+
- Docker y Docker Compose
- Git

### Instalación

1. **Clonar el repositorio**
   ```bash
   git clone <repository-url>
   cd microservicios
   ```

2. **Compilar el proyecto**
   ```bash
   mvn clean install
   ```

3. **Iniciar la base de datos CockroachDB**
   ```bash
   docker-compose up -d
   ```

4. **Ejecutar los microservicios**
   
   Opción A: Ejecutar individualmente
   ```bash
   # Eureka Server (puerto 8761)
   cd ms-eureka-server
   mvn spring-boot:run
   
   # API Gateway (puerto 8080)
   cd api-gateway
   mvn spring-boot:run
   
   # Otros servicios...
   ```
   
   Opción B: Usar Docker Compose (recomendado)
   ```bash
   docker-compose up --build
   ```

## 🔧 Configuración de Base de Datos

### Conectar a CockroachDB

Una vez que CockroachDB esté ejecutándose, puedes conectarte usando:

```bash
docker exec -it crdb-node1 ./cockroach sql --insecure
```

### URLs de Acceso

- **Eureka Server**: http://localhost:8761
- **API Gateway**: http://localhost:8080
- **CockroachDB Admin UI**: http://localhost:8080 (puerto de admin de CockroachDB)

## 📝 Uso del Sistema

### Endpoints Principales

```http
# A través del API Gateway
GET /api/sensors/data          # Obtener datos de sensores
GET /api/analysis/environmental # Obtener análisis ambiental
POST /api/notifications/send   # Enviar notificaciones
```

### Flujo de Datos

1. **Recolección**: `ms-SensorDataCollector` recopila datos de sensores
2. **Análisis**: `ms-EnvironmentalAnalyzer` procesa y analiza los datos
3. **Sincronización**: `sincronizacion` coordina entre servicios
4. **Notificación**: `ms-notificaciones` envía alertas cuando sea necesario

## 🐳 Docker

### Servicios en Docker Compose

El proyecto incluye configuración para:
- 3 nodos de CockroachDB en cluster
- Todos los microservicios
- Red interna para comunicación entre servicios

### Comandos Útiles

```bash
# Iniciar todos los servicios
docker-compose up -d

# Ver logs de un servicio específico
docker-compose logs -f ms-eureka-server

# Detener todos los servicios
docker-compose down

# Reconstruir y iniciar
docker-compose up --build
```

## 🧪 Testing

```bash
# Ejecutar tests de todos los módulos
mvn test

# Ejecutar tests de un módulo específico
cd ms-EnvironmentalAnalyzer
mvn test
```

## 🔍 Monitoreo y Salud

### Health Checks

Cada microservicio expone endpoints de salud:

```http
GET /actuator/health
GET /actuator/info
```

### Eureka Dashboard

Monitorea el estado de todos los servicios registrados en:
http://localhost:8761

## 🤝 Contribución

1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

## 📄 Licencia

Este proyecto está bajo la Licencia MIT - ver el archivo [LICENSE](LICENSE) para más detalles.

## 📞 Contacto

- **Autor**: [Tu Nombre]
- **Email**: [tu.email@ejemplo.com]
- **Proyecto**: [Link del repositorio]

## 📋 Notas de Desarrollo

### Comandos CockroachDB

```bash
# Conectar a la base de datos
docker exec -it crdb-node1 ./cockroach sql --insecure

# Ver estado del cluster
docker exec -it crdb-node1 ./cockroach node status --insecure
```

### Variables de Entorno

El sistema utiliza las siguientes variables de entorno:

- `EUREKA_SERVER_URL`: URL del servidor Eureka
- `DATABASE_URL`: URL de conexión a CockroachDB
- `API_GATEWAY_PORT`: Puerto del API Gateway

---

⭐ **¡No olvides dar una estrella al proyecto si te fue útil!**
