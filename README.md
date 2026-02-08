# API Personas con AWS Cognito 🚀

API REST para gestión de personas con autenticación OAuth2 usando AWS Cognito.

## 📋 Características

- ✅ Autenticación OAuth2 con AWS Cognito
- ✅ Validación de tokens JWT
- ✅ CRUD de personas con PostgreSQL (AWS RDS)
- ✅ Arquitectura limpia (por capas)
- ✅ Manejo global de excepciones
- ✅ Logging configurado
- ✅ Health checks
- ✅ Pruebas unitarias completas (23+ tests)
- ✅ Documentación completa

## 🛠️ Tecnologías

- **Java 21**
- **Spring Boot 4.0.2**
- **Spring Security OAuth2**
- **AWS Cognito**
- **PostgreSQL** (AWS RDS)
- **Thymeleaf**
- **JUnit 5 + Mockito**

## 🚀 Inicio Rápido

### 1. Clonar y compilar

```powershell
cd C:\Users\ronald.leal_pragma\Documents\api-personas
.\mvnw.cmd clean package
```

### 2. Configurar AWS Cognito

Edita `src/main/resources/application.properties`:
- Añade tu `client-secret` de Cognito
- Verifica `client-id`, `user-pool-id` y `domain`

### 3. Iniciar servidor

```powershell
.\mvnw.cmd spring-boot:run
```

El servidor iniciará en: http://localhost:8081

### 4. Probar

**Opción A: Web Login (OAuth2 Flow)**
1. Abre: http://localhost:8081/
2. Click "Log in"
3. Autentícate en Cognito

**Opción B: API con JWT Token**
1. Obtén token: `.\get-cognito-token.ps1`
2. Usa token en API:
```powershell
curl -H "Authorization: Bearer $env:JWT_TOKEN" http://localhost:8081/api/auth/token-info
```

## 📚 Documentación

| Documento | Descripción |
|-----------|-------------|
| **[API_ENDPOINTS.md](API_ENDPOINTS.md)** | Lista completa de endpoints y ejemplos |
| **[COGNITO_JWT_TESTING_GUIDE.md](COGNITO_JWT_TESTING_GUIDE.md)** | Guía detallada para obtener y usar tokens JWT |
| **[PRUEBAS_UNITARIAS.md](PRUEBAS_UNITARIAS.md)** | Documentación de tests de PersonaController |
| **[RESUMEN_PRUEBAS.md](RESUMEN_PRUEBAS.md)** | Resumen de todas las pruebas (28 tests) |
| **[get-cognito-token.ps1](get-cognito-token.ps1)** | Script PowerShell para obtener tokens |

## 🔐 Endpoints Principales

### Públicos (sin autenticación)
- `GET /` - Página principal con login
- `GET /health` - Health check

### Protegidos (requieren JWT)
- `GET /api/auth/token-info` - Info del token
- `GET /api/auth/protected` - Endpoint protegido de ejemplo
- `POST /personas` - Crear persona
- `GET /personas/id/{id}` - Consultar por ID
- `GET /personas/identificacion/{numero}` - Consultar por número

Ver **[API_ENDPOINTS.md](API_ENDPOINTS.md)** para detalles completos.

## 🧪 Ejecutar Tests

```powershell
# Todos los tests
.\mvnw.cmd test

# Tests específicos
.\mvnw.cmd test -Dtest=PersonaControllerTest
.\mvnw.cmd test -Dtest=GlobalExceptionHandlerTest
```

**Resultados:**
- ✅ 28 tests ejecutados
- ✅ 0 fallos
- ✅ BUILD SUCCESS

## 🏗️ Estructura del Proyecto

```
api-personas/
├── src/main/java/org/pragma/apipersonas/
│   ├── config/                     # Configuración (Security, Cognito)
│   │   ├── CognitoLogoutHandler.java
│   │   └── SecurityConfiguration.java
│   ├── domain/
│   │   ├── model/                  # Entidades
│   │   └── service/                # Interfaces de servicio
│   ├── infrastructure/
│   │   └── repository/             # Implementación de repositorios
│   └── web/
│       ├── controller/             # Controladores REST
│       └── exception/              # Manejo global de excepciones
├── src/main/resources/
│   ├── application.properties      # Configuración de la app
│   ├── schema.sql                  # Script DDL de BD
│   └── templates/
│       └── index.html              # Página de login (Thymeleaf)
├── src/test/java/                  # Tests unitarios
├── pom.xml                         # Dependencias Maven
└── *.md                            # Documentación
```

## ⚙️ Configuración

### AWS Cognito

Configurado en `application.properties`:

```properties
# Client credentials
spring.security.oauth2.client.registration.cognito.client-id=2p5jhgpd77fq3pakk5s3qrhq5
spring.security.oauth2.client.registration.cognito.client-secret=<SECRET>

# User Pool
spring.security.oauth2.client.provider.cognito.issuer-uri=https://cognito-idp.us-east-1.amazonaws.com/us-east-1_6egNKf1ti

# Hosted UI domain
app.security.cognito.domain=https://us-east-16egnkf1ti.auth.us-east-1.amazoncognito.com
```

### Base de Datos (PostgreSQL RDS)

```properties
spring.datasource.url=jdbc:postgresql://api-persona-db.c8h8gaw666uc.us-east-1.rds.amazonaws.com:5432/postgres
spring.datasource.username=admin_personas
spring.datasource.password=18566621
spring.jpa.properties.hibernate.default_schema=personas_schema
```

## 🔑 Obtener Token JWT

### Método 1: Script PowerShell (Recomendado)

```powershell
.\get-cognito-token.ps1
```

El script:
1. Solicita credenciales
2. Autentica con Cognito
3. Guarda tokens en `cognito-tokens.json`
4. Establece variable `$env:JWT_TOKEN`
5. Opcionalmente prueba el API

### Método 2: AWS CLI

```bash
aws cognito-idp admin-initiate-auth \
  --user-pool-id us-east-1_6egNKf1ti \
  --client-id 2p5jhgpd77fq3pakk5s3qrhq5 \
  --auth-flow ADMIN_NO_SRP_AUTH \
  --auth-parameters USERNAME=testuser,PASSWORD=YourPass123! \
  --region us-east-1
```

Ver **[COGNITO_JWT_TESTING_GUIDE.md](COGNITO_JWT_TESTING_GUIDE.md)** para más métodos.

## 📊 Ejemplo Completo

```powershell
# 1. Obtener token
.\get-cognito-token.ps1
# Username: testuser
# Password: ****

# 2. Variable establecida automáticamente
# $env:JWT_TOKEN = "eyJraWQiOi..."

# 3. Crear persona
curl -X POST `
  -H "Authorization: Bearer $env:JWT_TOKEN" `
  -H "Content-Type: application/json" `
  -d '{\"numeroIdentificacion\":\"123456789\",\"nombre\":\"Juan Pérez\",\"email\":\"juan@example.com\"}' `
  http://localhost:8081/personas

# 4. Consultar persona
curl -H "Authorization: Bearer $env:JWT_TOKEN" `
  http://localhost:8081/personas/identificacion/123456789

# Response:
# {
#   "id": 1,
#   "numeroIdentificacion": "123456789",
#   "nombre": "Juan Pérez",
#   "email": "juan@example.com"
# }
```

## 🛡️ Seguridad

- ✅ Todos los endpoints de API requieren autenticación JWT
- ✅ Tokens validados contra AWS Cognito
- ✅ CSRF deshabilitado para APIs REST (habilitado para web)
- ✅ Sesiones stateless para APIs
- ✅ Logout personalizado para Cognito
- ✅ Client secret protegido (usar AWS Secrets Manager en producción)

## 🐛 Troubleshooting

### Error: "Invalid client secret"
→ Verifica `client-secret` en `application.properties`

### Error: "401 Unauthorized"
→ Token expirado o inválido. Obtén uno nuevo: `.\get-cognito-token.ps1`

### Error: "Connection refused"
→ Servidor no está corriendo. Ejecuta: `.\mvnw.cmd spring-boot:run`

### Error: "Invalid redirect_uri"
→ Añade `http://localhost:8081/login/oauth2/code/cognito` en Cognito App Client Callback URLs

Ver más en **[COGNITO_JWT_TESTING_GUIDE.md](COGNITO_JWT_TESTING_GUIDE.md)** sección Troubleshooting.

## 📦 Despliegue

### Opción 1: Local (JAR)

```powershell
# Build JAR
.\mvnw.cmd clean package

# Ejecutar
java -jar target/api-personas-0.0.1-SNAPSHOT.jar
```

### Opción 2: Docker Local

```powershell
# Build imagen
docker build -t api-personas .

# Ejecutar contenedor
docker run -p 8081:8081 api-personas
```

### Opción 3: AWS ECS (Producción) ⭐

#### Deploy Rápido

```powershell
# 1. Build y push a ECR (automatizado)
.\deploy-to-ecr.ps1

# 2. Seguir guía de ECS
# Ver: GUIA_DESPLIEGUE_ECS.md
```

#### Servicios AWS Requeridos

- ✅ **ECR** - Registro de imágenes Docker
- ✅ **ECS Fargate** - Contenedores serverless
- ✅ **Application Load Balancer** - Balanceo de carga
- ✅ **Secrets Manager** - Gestión de secretos
- ✅ **CloudWatch** - Logs y monitoreo
- 🔜 **API Gateway** - (Opcional) Gateway HTTP

#### Arquitectura de Producción

```
Internet → ALB → ECS Fargate (2+ tasks) → RDS + Cognito
```

Ver documentación completa: **[GUIA_DESPLIEGUE_ECS.md](GUIA_DESPLIEGUE_ECS.md)**

## 👥 Contribuir

1. Crea usuario de prueba en Cognito
2. Ejecuta tests: `.\mvnw.cmd test`
3. Agrega tus cambios
4. Valida que los tests pasen

## 📄 Licencia

Este proyecto es privado - © 2026 Pragma

## 📞 Soporte

- Ver documentación en carpeta raíz (*.md)
- Revisar logs: `logging.level.org.pragma.apipersonas=info`
- Validar tokens en: https://jwt.io

---

## 🎯 Próximos Pasos

- [ ] Configurar Docker y desplegar en ECS
- [ ] Configurar API Gateway
- [ ] Añadir Application Load Balancer
- [ ] Implementar CI/CD
- [ ] Agregar métricas con CloudWatch
- [ ] Implementar rate limiting
- [ ] Añadir validación de audience (aud) en JWT

---

**¿Listo para empezar?**

```powershell
.\mvnw.cmd spring-boot:run
```

Luego abre: http://localhost:8081/ 🚀
