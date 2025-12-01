# ⚡ GUÍA RÁPIDA DE INICIO

## 🚀 En 5 Minutos

### Paso 1: Abrir Terminal
```bash
cd c:\Users\Christian\Desktop\Microservicios
```

### Paso 2: Compilar
```bash
mvn clean install
```
*(Esto descarga todas las dependencias, toma 2-3 minutos la primera vez)*

### Paso 3: Iniciar Base de Datos
**Opción A - XAMPP:**
1. Abre XAMPP Control Panel
2. Click "Start" en MySQL y Apache

**Opción B - Línea de Comandos:**
```bash
mysql -u root -p
CREATE DATABASE pasteleria_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
EXIT;
```

### Paso 4: Ejecutar la Aplicación
```bash
mvn spring-boot:run
```

### Paso 5: Verificar que Funciona
Abre Postman/Insomnia o cURL:
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "Test123456",
    "nombre": "Test User"
  }'
```

✅ **¡Listo! Backend corriendo en http://localhost:8080/api**

---

## 📁 Archivos Importantes

| Archivo | Descripción |
|---------|------------|
| `pom.xml` | Dependencias del proyecto |
| `src/main/resources/application.properties` | Configuración MySQL y servidor |
| `README.md` | Documentación completa |
| `PRUEBAS.md` | Ejemplos de endpoints |
| `CONFIGURACION.md` | Setup detallado |
| `datos-ejemplo.sql` | Datos de prueba |

---

## 🔑 Credenciales por Defecto

Si cargaste `datos-ejemplo.sql`:

**Admin:**
- Email: `admin@pasteleria.com`
- Password: `password123`

**Usuario:**
- Email: `cliente@example.com`
- Password: `password123`

---

## 📚 Estructura Básica

```
Usuarios
├── Admin - Gestiona productos, pedidos, descuentos
└── Cliente - Compra, ve pedidos

Productos
├── Tortas Cuadradas
├── Tortas Circulares
├── Postres Individuales
└── ...8 categorías más

Pedidos
├── Crear nuevo
├── Ver mis pedidos
└── Cancelar

Descuentos
├── DUOC2024 (10%)
├── NAVIDAD2024 (15%)
└── BIENVENIDA (5%)
```

---

## 🆘 Errores Comunes

| Error | Solución |
|-------|----------|
| `Connection refused` | Inicia MySQL (XAMPP o línea de comandos) |
| `Port 8080 already in use` | Cambia puerto: `server.port=8081` en properties |
| `Duplicate entry for email` | El email ya existe, usa otro |
| `Access denied for user` | Verifica credenciales MySQL en properties |

---

## 💡 Comandos Útiles

```bash
# Compilar sin ejecutar
mvn clean install

# Ejecutar la app
mvn spring-boot:run

# Ver solo errores
mvn clean install -q

# Crear JAR ejecutable
mvn clean package
java -jar target/Microservicios-0.0.1-SNAPSHOT.jar

# Limpiar
mvn clean
```

---

## 🔌 Conectar Frontend

Configurar CORS en el frontend:

```javascript
// fetch ejemplo
fetch('http://localhost:8080/api/auth/login', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json'
  },
  credentials: 'include', // importante para sesiones
  body: JSON.stringify({
    email: 'admin@pasteleria.com',
    password: 'password123'
  })
})
.then(res => res.json())
.then(data => console.log(data))
```

---

## 📊 Endpoints Rápidos

```
POST   http://localhost:8080/api/auth/register
POST   http://localhost:8080/api/auth/login
GET    http://localhost:8080/api/productos
POST   http://localhost:8080/api/pedidos
GET    http://localhost:8080/api/admin/usuarios
```

---

## 🎯 Next Steps

1. ✅ Backend corriendo
2. ⬜ Conectar con frontend
3. ⬜ Probar login/registro
4. ⬜ Crear productos
5. ⬜ Hacer pedidos
6. ⬜ Desplegar a servidor

---

## 📖 Documentación Completa

- `README.md` - Guía completa
- `PRUEBAS.md` - Todos los endpoints con ejemplos
- `CONFIGURACION.md` - Setup detallado
- `CHECKLIST_PRODUCCION.md` - Antes de ir a producción

---

**¡Listo para empezar! 🚀**

¿Preguntas? Revisa los archivos markdown incluidos.
