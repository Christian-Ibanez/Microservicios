# Backend Pastelería Mil Sabores - Guía de Configuración

## Descripción
Backend de microservicios para sistema de e-commerce de Pastelería Mil Sabores, desarrollado con Spring Boot, MySQL y sesiones basadas en HttpSession.

## Requisitos Previos
- Java 17 o superior
- Maven 3.8+
- MySQL 8.0+ (XAMPP)
- Git (opcional)

## Configuración Inicial

### 1. Base de Datos MySQL

**Con XAMPP:**
1. Abre XAMPP y inicia el servidor MySQL
2. Abre phpMyAdmin (http://localhost/phpmyadmin)
3. Crea una nueva base de datos:
   ```sql
   CREATE DATABASE pasteleria_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

**Con línea de comandos:**
```bash
mysql -u root -p
CREATE DATABASE pasteleria_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. Configuración de Propiedades

El archivo `src/main/resources/application.properties` ya está configurado para:
- **URL**: jdbc:mysql://localhost:3306/pasteleria_db
- **Usuario**: root
- **Contraseña**: (vacía - por defecto en XAMPP)
- **Puerto**: 8080

**Si necesitas cambiar las credenciales de MySQL**, edita el archivo:
```properties
spring.datasource.username=tu_usuario
spring.datasource.password=tu_contraseña
```

### 3. Compilar el Proyecto

En la raíz del proyecto, ejecuta:

```bash
mvn clean install
```

Esto descargará todas las dependencias necesarias.

### 4. Ejecutar la Aplicación

**Opción 1: Con Maven**
```bash
mvn spring-boot:run
```

**Opción 2: Con IDE (IntelliJ, Eclipse, VS Code)**
- Abre `MicroserviciosApplication.java`
- Click derecho → Run

**Opción 3: Ejecutable JAR**
```bash
java -jar target/Microservicios-0.0.1-SNAPSHOT.jar
```

La aplicación estará disponible en: `http://localhost:8080/api`

## Estructura del Proyecto

```
src/main/java/com/Pasteleria/Microservicios/
├── controller/           # Controladores REST
│   ├── AuthController.java
│   ├── UsuarioController.java
│   ├── ProductoController.java
│   ├── PedidoController.java
│   ├── DescuentoController.java
│   └── AdminController.java
├── service/             # Lógica de negocio
│   ├── UsuarioService.java
│   ├── ProductoService.java
│   ├── PedidoService.java
│   ├── DescuentoService.java
│   └── DireccionService.java
├── entity/              # Modelos de datos (JPA)
│   ├── Usuario.java
│   ├── Producto.java
│   ├── Pedido.java
│   ├── DetallePedido.java
│   ├── DireccionEntrega.java
│   └── DescuentoCodigo.java
├── repository/          # Interfaces de acceso a datos
│   ├── UsuarioRepository.java
│   ├── ProductoRepository.java
│   ├── PedidoRepository.java
│   └── ...
├── dto/                 # Data Transfer Objects
│   ├── request/         # Request DTOs
│   └── response/        # Response DTOs
└── config/              # Configuraciones
    ├── SecurityConfig.java
    └── CorsConfig.java
```

## Autenticación

El sistema usa **sesiones basadas en HttpSession** (sin JWT):

### Flujo de Autenticación:
1. Usuario hace POST a `/auth/login` con email y contraseña
2. Servidor verifica credenciales y crea sesión
3. Token = Session ID (enviado automáticamente en cookies)
4. Cada petición posterior incluye el Session ID

### Headers Requeridos:
- Para endpoints protegidos, la sesión debe estar activa
- CORS está habilitado para aceptar peticiones del frontend

## Endpoints Principales

### Autenticación
- `POST /auth/register` - Registrar usuario
- `POST /auth/login` - Iniciar sesión
- `POST /auth/logout` - Cerrar sesión
- `GET /auth/verify` - Verificar token

### Usuarios
- `GET /usuarios/perfil` - Obtener perfil
- `PUT /usuarios/perfil` - Actualizar perfil
- `POST /usuarios/cambiar-password` - Cambiar contraseña
- `POST /usuarios/direcciones` - Agregar dirección
- `GET /usuarios/direcciones` - Listar direcciones

### Productos
- `GET /productos` - Listar productos
- `GET /productos/{id}` - Obtener producto
- `GET /productos/categorias` - Listar categorías
- `POST /productos` - Crear producto (Admin)
- `PUT /productos/{id}` - Actualizar producto (Admin)
- `DELETE /productos/{id}` - Eliminar producto (Admin)

### Pedidos
- `POST /pedidos` - Crear pedido
- `GET /pedidos` - Listar pedidos del usuario
- `GET /pedidos/{id}` - Obtener pedido
- `POST /pedidos/{id}/cancelar` - Cancelar pedido
- `PATCH /pedidos/{id}/estado` - Actualizar estado (Admin)

### Descuentos
- `POST /descuentos/aplicar` - Aplicar código de descuento
- `GET /descuentos/validar/{codigo}` - Validar código

### Admin
- `GET /admin/usuarios` - Listar usuarios
- `GET /admin/usuarios/{email}` - Obtener usuario
- `PUT /admin/usuarios/{email}` - Actualizar usuario
- `PATCH /admin/usuarios/{email}/rol` - Cambiar rol
- `GET /admin/pedidos` - Listar todos los pedidos
- `GET /admin/descuentos` - Listar descuentos
- `POST /admin/descuentos` - Crear descuento
- `GET /admin/estadisticas/ventas` - Estadísticas de ventas
- `GET /admin/estadisticas/pedidos-por-estado` - Pedidos por estado

## Roles y Permisos

- **USER**: Acceso a perfil, pedidos y carrito personal
- **ADMIN**: Acceso completo a administración

## Características Implementadas

✅ **Autenticación sin JWT** (Sesiones)
✅ **CRUD Usuarios**
✅ **CRUD Productos**
✅ **CRUD Pedidos**
✅ **Sistema de Descuentos**
✅ **Manejo de Stock**
✅ **Roles y Permisos**
✅ **Direcciones de Entrega**
✅ **Estadísticas (Admin)**
✅ **CORS habilitado**
✅ **Validación de datos**

## Contraseñas Encriptadas

Las contraseñas se encriptan usando BCrypt en la aplicación. Las contraseñas nunca se almacenan en texto plano.

## Base de Datos

La base de datos se crea automáticamente con `spring.jpa.hibernate.ddl-auto=update`.

**Tablas creadas:**
- `usuarios` - Información de usuarios
- `productos` - Catálogo de productos
- `pedidos` - Órdenes de compra
- `detalles_pedido` - Items de cada pedido
- `direcciones_entrega` - Direcciones de entrega de usuarios
- `descuentos_codigo` - Códigos promocionales

## Notas Importantes

1. **Sin JWT**: El sistema usa sesiones HTTP, no JWT. La autenticación se mantiene en el servidor.
2. **CORS Habilitado**: Permite peticiones desde cualquier origen.
3. **Stock Automático**: Al crear un pedido, el stock se reduce automáticamente.
4. **Cancelación de Pedidos**: Al cancelar, se restaura el stock.
5. **Descuentos**: Se aplican solo si el código es válido y está activo.

## Troubleshooting

### Error: "Connection refused" a MySQL
- Verifica que MySQL esté corriendo (XAMPP Control Panel)
- Verifica que la base de datos `pasteleria_db` exista

### Error: "Port 8080 already in use"
- Cambia el puerto en `application.properties`:
  ```properties
  server.port=8081
  ```

### Error: "BadRequest" en login
- Verifica que el email y contraseña sean válidos
- Las contraseñas son sensibles a mayúsculas/minúsculas

## Próximos Pasos

1. Implementar carga de imágenes de productos
2. Agregar integración con pasarela de pago
3. Implementar notificaciones por email
4. Agregar búsqueda avanzada

## Contacto

Para preguntas o reportes de bugs, contacta con el equipo de desarrollo.
