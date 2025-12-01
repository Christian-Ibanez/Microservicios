# 🎂 Backend Pastelería Mil Sabores

Microservicios backend completo para sistema de e-commerce de Pastelería Mil Sabores, desarrollado con **Spring Boot 3.4**, **Maven**, **MySQL** y **sesiones HTTP**.

## ✨ Características

- ✅ **Autenticación sin JWT** - Basada en sesiones HTTP (HttpSession)
- ✅ **CRUD Completo** - Usuarios, Productos, Pedidos, Descuentos
- ✅ **Gestión de Stock** - Actualización automática de inventario
- ✅ **Sistema de Roles** - Admin y Usuario
- ✅ **Códigos de Descuento** - Aplicación de promociones
- ✅ **CORS Habilitado** - Compatible con frontend en otros dominios
- ✅ **Validación de Datos** - DTOs con validaciones Bean Validation
- ✅ **Direcciones Múltiples** - Soporte para varias direcciones de entrega
- ✅ **Estadísticas** - Reportes de ventas y pedidos
- ✅ **Encriptación de Contraseñas** - BCrypt

## 🛠️ Tecnologías

```
- Java 17
- Spring Boot 3.4
- Spring Data JPA
- Spring Security (PasswordEncoder)
- MySQL 8.0+
- Maven 3.8+
- Lombok
- Validation (Jakarta)
```

## 📋 Requisitos Previos

- **Java JDK 17+** → [Descargar](https://www.oracle.com/java/technologies/downloads/)
- **Maven 3.8+** → [Descargar](https://maven.apache.org/download.cgi)
- **MySQL 8.0+** (XAMPP incluye MySQL)
- **XAMPP** (opcional pero recomendado) → [Descargar](https://www.apachefriends.org/)

## 🚀 Instalación Rápida

### 1️⃣ Clonar/Descargar el Proyecto
```bash
cd c:\Users\Christian\Desktop\Microservicios
```

### 2️⃣ Crear Base de Datos MySQL

**Opción A: Con XAMPP**
```bash
1. Abre XAMPP Control Panel
2. Inicia Apache y MySQL
3. Abre http://localhost/phpmyadmin
4. Crea una nueva BD: pasteleria_db
```

**Opción B: Con línea de comandos**
```bash
mysql -u root -p
CREATE DATABASE pasteleria_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
EXIT;
```

### 3️⃣ Compilar el Proyecto
```bash
mvn clean install
```

### 4️⃣ Ejecutar la Aplicación
```bash
mvn spring-boot:run
```

**O desde un IDE:**
- Click derecho en `MicroserviciosApplication.java` → Run

### 5️⃣ Verificar que está funcionando
```
GET http://localhost:8080/api/auth/verify
# Debería devolver error 401 (no autenticado)
```

## 📁 Estructura del Proyecto

```
src/main/java/com/Pasteleria/Microservicios/
├── controller/              # REST API Endpoints
│   ├── AuthController       # Login, registro, verificación
│   ├── UsuarioController    # Perfil, direcciones
│   ├── ProductoController   # Catálogo de productos
│   ├── PedidoController     # Órdenes de compra
│   ├── DescuentoController  # Códigos promocionales
│   └── AdminController      # Administración
├── service/                 # Lógica de negocio
│   ├── UsuarioService
│   ├── ProductoService
│   ├── PedidoService
│   ├── DescuentoService
│   └── DireccionService
├── entity/                  # Modelos JPA
│   ├── Usuario
│   ├── Producto
│   ├── Pedido
│   ├── DetallePedido
│   ├── DireccionEntrega
│   └── DescuentoCodigo
├── repository/              # Data Access Objects
├── dto/
│   ├── request/            # DTOs de entrada
│   └── response/           # DTOs de salida
├── config/                 # Configuraciones
│   ├── SecurityConfig
│   └── CorsConfig
└── MicroserviciosApplication.java
```

## 🔐 Autenticación

El sistema usa **HttpSession** para mantener sesiones de usuario:

### Flujo de Login:
1. POST `/auth/login` con email y contraseña
2. Servidor valida y crea sesión HTTP
3. Devuelve el Session ID
4. Cliente envía Session ID en cookies en peticiones posteriores

### Headers de Sesión:
```
Cookie: JSESSIONID=<session-id>
```

## 📚 Endpoints Principales

### 🔑 Autenticación
```
POST   /auth/register          Registrar usuario
POST   /auth/login             Iniciar sesión
POST   /auth/logout            Cerrar sesión
GET    /auth/verify            Verificar token
```

### 👤 Usuarios
```
GET    /usuarios/perfil        Obtener perfil
PUT    /usuarios/perfil        Actualizar perfil
POST   /usuarios/cambiar-password
GET    /usuarios/direcciones   Listar direcciones
POST   /usuarios/direcciones   Agregar dirección
```

### 🛍️ Productos
```
GET    /productos              Listar (con filtros)
GET    /productos/{id}         Obtener producto
GET    /productos/categorias   Listar categorías
POST   /productos              Crear (Admin)
PUT    /productos/{id}         Actualizar (Admin)
DELETE /productos/{id}         Eliminar (Admin)
PATCH  /productos/{id}/stock   Actualizar stock (Admin)
```

### 📦 Pedidos
```
POST   /pedidos                Crear pedido
GET    /pedidos                Listar pedidos del usuario
GET    /pedidos/{id}           Obtener pedido
POST   /pedidos/{id}/cancelar  Cancelar pedido
PATCH  /pedidos/{id}/estado    Cambiar estado (Admin)
```

### 💰 Descuentos
```
POST   /descuentos/aplicar     Aplicar código
GET    /descuentos/validar/{codigo}  Validar código
```

### ⚙️ Administración
```
GET    /admin/usuarios                 Listar usuarios
GET    /admin/usuarios/{email}         Obtener usuario
PUT    /admin/usuarios/{email}         Actualizar usuario
GET    /admin/pedidos                  Listar todos los pedidos
GET    /admin/descuentos               Listar descuentos
POST   /admin/descuentos               Crear descuento
GET    /admin/estadisticas/ventas      Estadísticas
GET    /admin/estadisticas/pedidos-por-estado
```

## 🧪 Pruebas

### Usar Postman, Insomnia o cURL

Ver archivo `PRUEBAS.md` para ejemplos completos de todas las peticiones.

**Ejemplo rápido:**
```bash
# Registrar usuario
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "Test123456",
    "nombre": "Test User",
    "telefono": "912345678"
  }'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "Test123456"
  }'
```

## 📊 Base de Datos

**Tablas automáticamente creadas:**

| Tabla | Descripción |
|-------|-------------|
| `usuarios` | Información de usuarios |
| `productos` | Catálogo de productos |
| `pedidos` | Órdenes de compra |
| `detalles_pedido` | Items de cada pedido |
| `direcciones_entrega` | Direcciones del usuario |
| `descuentos_codigo` | Códigos promocionales |

**Script SQL de ejemplo:** Ver `datos-ejemplo.sql`

## ⚙️ Configuración

**Archivo: `src/main/resources/application.properties`**

```properties
# Base de datos
spring.datasource.url=jdbc:mysql://localhost:3306/pasteleria_db
spring.datasource.username=root
spring.datasource.password=

# Puerto
server.port=8080
server.servlet.context-path=/api

# Hibernate
spring.jpa.hibernate.ddl-auto=update
```

## 🔒 Roles y Permisos

| Rol | Permisos |
|-----|----------|
| **USER** | Ver perfil, crear/ver pedidos, listar productos |
| **ADMIN** | Acceso completo + gestión de usuarios, productos, estadísticas |

## 🚨 Troubleshooting

### ❌ "Connection refused" a MySQL
```bash
# Verifica que MySQL esté corriendo
# En XAMPP: Start Apache y MySQL
```

### ❌ "Port 8080 already in use"
```properties
# Cambia en application.properties:
server.port=8081
```

### ❌ Error de contraseña
```bash
# Las contraseñas son sensibles a mayúsculas/minúsculas
# Verifica que tengas la base de datos creada
```

## 📝 Documentación

- `CONFIGURACION.md` - Configuración detallada
- `PRUEBAS.md` - Ejemplos de pruebas de endpoints
- `ENDPOINTS_BACKEND.md` - Especificación original de endpoints
- `datos-ejemplo.sql` - Script SQL de datos de prueba

## 🎯 Próximas Mejoras

- [ ] Cargar imágenes de productos
- [ ] Integración con pasarela de pago
- [ ] Notificaciones por email
- [ ] Sistema de reseñas y calificaciones
- [ ] Búsqueda avanzada
- [ ] Implementar JWT (alternativa a sesiones)

## 📞 Soporte

Para preguntas o problemas:
1. Revisa los archivos de documentación
2. Verifica que MySQL esté corriendo
3. Revisa los logs en la consola

## 📄 Licencia

Este proyecto es para uso educativo.

---

**¡Listo para desarrollar! 🚀**
