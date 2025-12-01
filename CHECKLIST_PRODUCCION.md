# 📋 CHECKLIST PRE-PRODUCCIÓN

## 🎯 Antes de Desplegar

### 1. Pruebas Básicas ✅
- [ ] Compilar el proyecto sin errores: `mvn clean install`
- [ ] La aplicación inicia correctamente: `mvn spring-boot:run`
- [ ] La base de datos se crea automáticamente
- [ ] Todos los endpoints responden

### 2. Pruebas de Funcionalidad
- [ ] Registro de usuario funciona
- [ ] Login y logout funcionan
- [ ] Crear producto funciona
- [ ] Crear pedido funciona
- [ ] Aplicar descuento funciona
- [ ] Cambiar estado de pedido funciona
- [ ] Admin puede crear usuarios y cambiar roles

### 3. Configuración de Seguridad
- [ ] Las contraseñas están encriptadas con BCrypt
- [ ] CORS está habilitado para el frontend
- [ ] Sessions tienen expiración configurada
- [ ] No hay credenciales en el código (properties externalizadas)

### 4. Configuración de Base de Datos
- [ ] MySQL está corriendo
- [ ] Base de datos `pasteleria_db` existe
- [ ] Credenciales MySQL en `application.properties` son correctas
- [ ] `spring.jpa.hibernate.ddl-auto=update` está configurado

### 5. Validación de Datos
- [ ] Campos requeridos están validados
- [ ] Emails son validados correctamente
- [ ] Contraseñas tienen longitud mínima
- [ ] Códigos de descuento se validan
- [ ] Stock no puede ser negativo

### 6. Manejo de Errores
- [ ] Respuestas de error están bien formateadas
- [ ] Códigos HTTP son correctos (400, 401, 403, 404, 500)
- [ ] Mensajes de error son claros
- [ ] No hay stack traces en respuestas de usuario

### 7. Optimización
- [ ] Lazy loading en relaciones JPA (verificar N+1 queries)
- [ ] Índices en base de datos (email, código, etc.)
- [ ] Paginación implementada en listados
- [ ] Caché si es necesario

### 8. Documentación
- [ ] README.md está completo
- [ ] CONFIGURACION.md describe la setup
- [ ] PRUEBAS.md tiene ejemplos de todos los endpoints
- [ ] Código tiene comentarios donde es necesario

### 9. Logs
- [ ] Logging está configurado en `application.properties`
- [ ] Nivel de log es INFO en producción
- [ ] Se registran errores importantes

### 10. Performance
- [ ] Tiempo de respuesta < 1 segundo
- [ ] Base de datos tiene índices apropiados
- [ ] Queries son eficientes

---

## 📦 Deployment

### Local (Desarrollo)
```bash
1. mvn clean install
2. mvn spring-boot:run
3. Acceder a http://localhost:8080/api
```

### Servidor (Producción)
```bash
1. Compilar: mvn clean package
2. Ejecutar: java -jar target/Microservicios-0.0.1-SNAPSHOT.jar
3. Usar reverse proxy (Nginx/Apache)
4. Configurar SSL/TLS
```

### Docker (Opcional)
```dockerfile
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY target/Microservicios-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
```

---

## 🔒 Seguridad

- [ ] Cambiar contraseña default de MySQL
- [ ] No usar `ddl-auto=create` en producción (usar `validate`)
- [ ] Configurar HTTPS/SSL
- [ ] Usar variables de entorno para credenciales sensibles
- [ ] Rate limiting en endpoints de login
- [ ] Validación CSRF si es necesario

---

## 🚨 Problemas Comunes

### Puerto 8080 ocupado
```bash
# Cambiar en application.properties
server.port=8081
```

### "Access denied for user 'root'@'localhost'"
```properties
# Verificar credenciales en application.properties
spring.datasource.username=root
spring.datasource.password=
```

### "Could not open connection to the host, port"
```bash
# Verificar que MySQL esté corriendo
# En XAMPP: Start MySQL
```

### "Duplicate entry" en email
```sql
-- Verificar que no existan registros duplicados
SELECT * FROM usuarios WHERE email = 'duplicado@example.com';
DELETE FROM usuarios WHERE id = 'xxx';
```

---

## 📊 Monitoreo

### Endpoints para Monitoreo
```
GET /admin/estadisticas/ventas
GET /admin/estadisticas/pedidos-por-estado
```

### Logs a Revisar
```bash
# Ver logs en tiempo real
tail -f application.log

# Buscar errores
grep ERROR application.log
```

---

## 📈 Escalabilidad Futura

- [ ] Implementar caché (Redis)
- [ ] Microservicios separados por dominio
- [ ] Message Queue (RabbitMQ, Kafka)
- [ ] Búsqueda avanzada (Elasticsearch)
- [ ] Storage externo para imágenes (AWS S3)
- [ ] Base de datos replicada

---

## ✅ Checklist Final Antes de Go Live

- [ ] Código compilado sin errores
- [ ] Todos los tests pasan
- [ ] Base de datos configurada
- [ ] CORS configurado correctamente
- [ ] Sesiones funcionan
- [ ] Descuentos calculan correctamente
- [ ] Stock se actualiza correctamente
- [ ] Permiso de admin funciona
- [ ] Documentación está actualizada
- [ ] Datos de ejemplo cargados (opcional)

---

## 🎉 ¡Listo para Producción!

Una vez completado este checklist, el backend está listo para:
- ✅ Conectarse con el frontend
- ✅ Recibir peticiones reales
- ✅ Procesar órdenes de compra
- ✅ Gestionar usuarios y productos

---

**Última actualización:** 30 de noviembre de 2024
**Estado:** ✅ Código 100% Funcional
