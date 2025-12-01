# Guía de Pruebas - API Pastelería Mil Sabores

## Base URL
```
http://localhost:8080/api
```

## Herramientas Recomendadas
- Postman
- Insomnia
- cURL
- Thunder Client (VS Code)

---

## 1. AUTENTICACIÓN

### 1.1 Registro de Usuario
```
POST /auth/register
Content-Type: application/json

{
  "email": "nuevo@example.com",
  "password": "MiPassword123",
  "nombre": "Pedro López",
  "telefono": "912345678",
  "direccion": "Calle Nueva 789"
}
```

**Respuesta esperada (201):**
```json
{
  "success": true,
  "message": "Usuario registrado exitosamente",
  "data": {
    "id": "uuid-aqui",
    "email": "nuevo@example.com",
    "nombre": "Pedro López",
    "rol": "USER"
  }
}
```

### 1.2 Login
```
POST /auth/login
Content-Type: application/json

{
  "email": "admin@pasteleria.com",
  "password": "password123"
}
```

**Respuesta esperada (200):**
```json
{
  "success": true,
  "message": "Login exitoso",
  "data": {
    "success": true,
    "token": "session-id-aqui",
    "usuario": {
      "id": "USER-001",
      "email": "admin@pasteleria.com",
      "nombre": "Administrador",
      "rol": "ADMIN"
    }
  }
}
```

### 1.3 Verificar Token
```
GET /auth/verify
```

**Header necesario:**
```
Cookie: JSESSIONID=session-id-aqui
```

---

## 2. PRODUCTOS

### 2.1 Listar Productos
```
GET /productos
```

**Con parámetros opcionales:**
```
GET /productos?categoria=Tortas Cuadradas&page=1&limit=10
GET /productos?busqueda=chocolate&page=1&limit=10
```

### 2.2 Obtener Producto por ID
```
GET /productos/{id}
```

### 2.3 Listar Categorías
```
GET /productos/categorias
```

### 2.4 Crear Producto (Admin)
```
POST /productos
Content-Type: application/json
Cookie: JSESSIONID=session-id-aqui

{
  "nombre": "Torta Nueva",
  "descripcion": "Descripción de la torta",
  "precio": 50000,
  "categoria": "Tortas Especiales",
  "stock": 15,
  "esPersonalizable": true,
  "imagen": "nueva.jpg"
}
```

### 2.5 Actualizar Producto (Admin)
```
PUT /productos/{id}
Content-Type: application/json
Cookie: JSESSIONID=session-id-aqui

{
  "nombre": "Torta Actualizada",
  "precio": 52000,
  "stock": 20
}
```

### 2.6 Actualizar Stock (Admin)
```
PATCH /productos/{id}/stock
Content-Type: application/json
Cookie: JSESSIONID=session-id-aqui

{
  "nuevoStock": 25
}
```

### 2.7 Eliminar Producto (Admin)
```
DELETE /productos/{id}
Cookie: JSESSIONID=session-id-aqui
```

---

## 3. USUARIOS

### 3.1 Obtener Perfil
```
GET /usuarios/perfil
Cookie: JSESSIONID=session-id-aqui
```

### 3.2 Actualizar Perfil
```
PUT /usuarios/perfil
Content-Type: application/json
Cookie: JSESSIONID=session-id-aqui

{
  "nombre": "Juan Pérez Actualizado",
  "telefono": "912345678",
  "direccion": "Nueva Dirección 789",
  "fechaNacimiento": "1990-05-15"
}
```

### 3.3 Cambiar Contraseña
```
POST /usuarios/cambiar-password
Content-Type: application/json
Cookie: JSESSIONID=session-id-aqui

{
  "passwordActual": "password123",
  "passwordNueva": "NuevaPassword456"
}
```

### 3.4 Agregar Dirección
```
POST /usuarios/direcciones
Content-Type: application/json
Cookie: JSESSIONID=session-id-aqui

{
  "direccion": "Calle Terciaria 999, Depto 5"
}
```

### 3.5 Listar Direcciones
```
GET /usuarios/direcciones
Cookie: JSESSIONID=session-id-aqui
```

---

## 4. PEDIDOS

### 4.1 Crear Pedido
```
POST /pedidos
Content-Type: application/json
Cookie: JSESSIONID=session-id-aqui

{
  "productos": [
    {
      "productoId": "PROD-TC001",
      "cantidad": 2,
      "personalizacion": "Feliz Cumpleaños, María"
    },
    {
      "productoId": "PROD-PI001",
      "cantidad": 3,
      "personalizacion": null
    }
  ],
  "direccionEnvio": "Calle Principal 123",
  "metodoPago": "tarjeta",
  "tarjetaUltimos4": "4567",
  "codigoDescuento": "DUOC2024"
}
```

### 4.2 Obtener Pedido
```
GET /pedidos/{id}
Cookie: JSESSIONID=session-id-aqui
```

### 4.3 Listar Pedidos del Usuario
```
GET /pedidos
GET /pedidos?estado=pendiente&page=1&limit=10
Cookie: JSESSIONID=session-id-aqui
```

### 4.4 Actualizar Estado (Admin)
```
PATCH /pedidos/{id}/estado
Content-Type: application/json
Cookie: JSESSIONID=session-id-aqui

{
  "estado": "preparacion"
}
```

Estados válidos: `pendiente`, `preparacion`, `enviado`, `entregado`

### 4.5 Cancelar Pedido
```
POST /pedidos/{id}/cancelar
Cookie: JSESSIONID=session-id-aqui
```

---

## 5. DESCUENTOS

### 5.1 Aplicar Código de Descuento
```
POST /descuentos/aplicar
Content-Type: application/json
Cookie: JSESSIONID=session-id-aqui

{
  "codigoDescuento": "DUOC2024",
  "montoOriginal": 90000
}
```

### 5.2 Validar Código de Descuento
```
GET /descuentos/validar/DUOC2024
```

---

## 6. ADMINISTRACIÓN (Admin)

### 6.1 Listar Usuarios
```
GET /admin/usuarios
GET /admin/usuarios?busqueda=juan&page=1&limit=10
Cookie: JSESSIONID=session-id-aqui
```

### 6.2 Obtener Usuario por Email
```
GET /admin/usuarios/cliente@example.com
Cookie: JSESSIONID=session-id-aqui
```

### 6.3 Actualizar Usuario (Admin)
```
PUT /admin/usuarios/cliente@example.com
Content-Type: application/json
Cookie: JSESSIONID=session-id-aqui

{
  "nombre": "Juan García",
  "descuentoEspecial": 15,
  "esDuoc": true,
  "rol": "user"
}
```

### 6.4 Cambiar Rol de Usuario (Admin)
```
PATCH /admin/usuarios/cliente@example.com/rol
Content-Type: application/json
Cookie: JSESSIONID=session-id-aqui

{
  "rol": "admin"
}
```

Roles válidos: `user`, `admin`

### 6.5 Listar Todos los Pedidos (Admin)
```
GET /admin/pedidos
GET /admin/pedidos?email=cliente@example.com&estado=pendiente&page=1&limit=10
Cookie: JSESSIONID=session-id-aqui
```

### 6.6 Listar Códigos de Descuento (Admin)
```
GET /admin/descuentos
Cookie: JSESSIONID=session-id-aqui
```

### 6.7 Crear Código de Descuento (Admin)
```
POST /admin/descuentos
Content-Type: application/json
Cookie: JSESSIONID=session-id-aqui

{
  "codigo": "NAVIDAD2024",
  "porcentaje": 15,
  "descripcion": "Descuento Navidad 2024",
  "activo": true
}
```

### 6.8 Estadísticas de Ventas (Admin)
```
GET /admin/estadisticas/ventas
Cookie: JSESSIONID=session-id-aqui
```

### 6.9 Pedidos por Estado (Admin)
```
GET /admin/estadisticas/pedidos-por-estado
Cookie: JSESSIONID=session-id-aqui
```

---

## Notas Importantes

1. **Session ID**: Después del login, usar el `JSESSIONID` devuelto como cookie en peticiones posteriores
2. **Permisos Admin**: Solo usuarios con rol ADMIN pueden acceder a endpoints `/admin`
3. **Códigos de Descuento**: Deben estar activos para ser válidos
4. **Stock**: Se reduce automáticamente al crear pedidos
5. **Validación**: Todos los campos requeridos deben ser enviados

## Códigos de Error Comunes

| Código | Significado |
|--------|-------------|
| 200 | OK - Solicitud exitosa |
| 201 | Created - Recurso creado |
| 400 | Bad Request - Datos inválidos |
| 401 | Unauthorized - No autenticado |
| 403 | Forbidden - Sin permisos |
| 404 | Not Found - Recurso no existe |
| 409 | Conflict - El recurso ya existe |
| 500 | Server Error - Error en el servidor |
