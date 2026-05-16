# FEMEXAJEDREZ - Federación de Ajedrez de México

Sistema de gestión para la Federación de Ajedrez de México con Spring Boot (microservicios) y Vue.js.

## Arquitectura

### Backend (Microservicios Spring Boot)
| Servicio | Puerto | Descripción |
|----------|--------|-------------|
| service-registry | 8761 | Eureka Service Registry |
| config-server | 8888 | Config Server (Git) |
| api-gateway | 8080 | Spring Cloud Gateway + JWT Filter |
| auth-service | 8081 | Autenticación y usuarios (JWT) |
| member-service | 8082 | Afiliados CRUD + PDF credenciales |
| rating-service | 8083 | Rating (XLSX upload + búsqueda combinada) |
| post-service | 8084 | Publicaciones con archivos |
| club-service | 8085 | Asociaciones y clubes |

### Frontend (Vue.js)
| App | Puerto | URL |
|-----|--------|-----|
| public-site | 5173 | http://localhost:5173 |
| admin-panel | 3000 | http://localhost:3000/admin/login |

## Requisitos
- Java 17+
- Maven 3.8+
- Node.js 18+
- MySQL 8.0
- Docker (opcional)

## Inicio Rápido (Desarrollo)

### 1. Base de datos
```bash
# Con Docker
docker compose -f docker-compose.dev.yml up -d

# O manual: ejecutar database/init.sql en MySQL
mysql -u root -p < database/init.sql
```

### 2. Backend
```bash
cd backend

# Iniciar en orden:
cd service-registry && mvn spring-boot:run
cd config-server && mvn spring-boot:run
cd api-gateway && mvn spring-boot:run
cd auth-service && mvn spring-boot:run
cd member-service && mvn spring-boot:run
cd rating-service && mvn spring-boot:run
cd post-service && mvn spring-boot:run
cd club-service && mvn spring-boot:run
```

### 3. Frontend
```bash
# Sitio público
cd frontend/public-site
npm install
npm run dev

# Panel admin
cd frontend/admin-panel
npm install
npm run dev
```

## Pruebas en Postman
Importar `postman/FEMEXAJEDREZ.postman_collection.json` en Postman.

### Flujo de pruebas:
1. **Login** - Obtiene token JWT (admin/admin123)
2. **Asociaciones** - CRUD asociaciones estatales
3. **Clubes** - CRUD clubes por asociación
4. **Afiliados** - Crear, buscar, validar, descargar credencial PDF
5. **Rating** - Subir XLSX (estándar/rápido/blitz), búsqueda combinada, descarga
6. **Publicaciones** - CRUD con archivos (imágenes/PDF)

## Credenciales por Defecto
- Admin: `admin` / `admin123`

## Estructura de Archivos XLSX para Rating
El XLSX debe tener columnas: ID_No, FIDE_No, Name, Sex, Fed, ClubName, Birthday, Rtg_Nat, Rtg_Int, Title, K, Games
