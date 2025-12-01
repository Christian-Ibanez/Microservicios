# Guía de Integración React + TypeScript + Backend

## ✅ Archivos ya actualizados

He actualizado tus archivos de servicios en:
`C:\Users\Christian\Desktop\Pasteleriiaa\NewPasteleria-main\PasteleriaReact\src\services\`

### Cambios realizados:

1. **api.ts** - Actualizado para usar sesiones HTTP (no JWT)
   - URL base: `http://localhost:8083/api`
   - `withCredentials: true` para enviar cookies
   - Interceptor de respuesta para manejar 401

2. **authService.ts** - Actualizado con endpoints correctos
   - Cambié `/auth/register` → `/auth/registro` ✅
   - Cambié `/auth/login` (mantiene sesión, no token) ✅
   - Cambié método `verifyToken()` → `verify()`
   - Agreguñé método `getCurrentUser()`
   - Todos usan `ApiResponse<T>` con estructura `{exito, mensaje, datos}`

## 🚀 Cómo usar en tus componentes

### Ejemplo 1: Componente de Registro

```typescript
import React, { useState } from 'react';
import { authService } from '../services/authService';

export const Registro: React.FC = () => {
  const [formData, setFormData] = useState({
    nombre: '',
    apellido: '',
    email: '',
    password: ''
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      const result = await authService.registro(formData);
      if (result.exito) {
        alert('¡Registro exitoso! Ahora inicia sesión');
        // Redirigir a login
        // navigate('/login');
      } else {
        setError(result.mensaje);
      }
    } catch (err: any) {
      setError(err.response?.data?.mensaje || 'Error al registrarse');
    } finally {
      setLoading(false);
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      <input 
        name="nombre"
        placeholder="Nombre"
        value={formData.nombre}
        onChange={(e) => setFormData({...formData, nombre: e.target.value})}
        required
      />
      <input 
        name="apellido"
        placeholder="Apellido"
        value={formData.apellido}
        onChange={(e) => setFormData({...formData, apellido: e.target.value})}
        required
      />
      <input 
        type="email"
        name="email"
        placeholder="Email"
        value={formData.email}
        onChange={(e) => setFormData({...formData, email: e.target.value})}
        required
      />
      <input 
        type="password"
        name="password"
        placeholder="Contraseña"
        value={formData.password}
        onChange={(e) => setFormData({...formData, password: e.target.value})}
        required
      />
      {error && <p style={{color: 'red'}}>{error}</p>}
      <button type="submit" disabled={loading}>
        {loading ? 'Registrando...' : 'Registrarse'}
      </button>
    </form>
  );
};
```

### Ejemplo 2: Componente de Login

```typescript
import React, { useState } from 'react';
import { authService } from '../services/authService';

export const Login: React.FC = () => {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      const result = await authService.login({ email, password });
      if (result.exito) {
        // El usuario está guardado en localStorage
        console.log('Usuario autenticado:', result.datos);
        // Redirigir al dashboard
        // navigate('/dashboard');
      } else {
        setError(result.mensaje);
      }
    } catch (err: any) {
      setError('Email o contraseña incorrectos');
    } finally {
      setLoading(false);
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      <input 
        type="email"
        placeholder="Email"
        value={email}
        onChange={(e) => setEmail(e.target.value)}
        required
      />
      <input 
        type="password"
        placeholder="Contraseña"
        value={password}
        onChange={(e) => setPassword(e.target.value)}
        required
      />
      {error && <p style={{color: 'red'}}>{error}</p>}
      <button type="submit" disabled={loading}>
        {loading ? 'Iniciando sesión...' : 'Iniciar sesión'}
      </button>
    </form>
  );
};
```

### Ejemplo 3: Verificar sesión activa

```typescript
import React, { useEffect, useState } from 'react';
import { authService } from '../services/authService';

export const Dashboard: React.FC = () => {
  const [user, setUser] = useState<any>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const checkAuth = async () => {
      // Opción 1: Verificar desde localStorage
      const currentUser = authService.getCurrentUser();
      
      // Opción 2: Verificar con el backend
      if (!currentUser) {
        const result = await authService.verify();
        if (result?.exito && result?.datos) {
          setUser(result.datos);
        }
      } else {
        setUser(currentUser);
      }
      
      setLoading(false);
    };

    checkAuth();
  }, []);

  if (loading) return <div>Cargando...</div>;
  if (!user) return <div>No autenticado</div>;

  return (
    <div>
      <h1>Bienvenido {user.nombre}</h1>
      <p>Email: {user.email}</p>
      <p>Rol: {user.rol}</p>
      <button onClick={() => authService.logout()}>
        Cerrar sesión
      </button>
    </div>
  );
};
```

## 📋 Estructura esperada en responses

Todos los endpoints devuelven:
```typescript
{
  "exito": true/false,
  "mensaje": "Mensaje descriptivo",
  "datos": { /* objeto con los datos */ }
}
```

### Ejemplo de respuesta de registro:
```json
{
  "exito": true,
  "mensaje": "Usuario registrado exitosamente",
  "datos": {
    "id": 1,
    "email": "test@pasteleria.com",
    "nombre": "Test",
    "apellido": "User",
    "rol": "USER"
  }
}
```

## 🔗 Endpoints disponibles

### Autenticación
- `POST /auth/registro` - Registrar usuario (SIN autenticación)
- `POST /auth/login` - Iniciar sesión (SIN autenticación)
- `GET /auth/verify` - Verificar sesión activa
- `POST /auth/logout` - Cerrar sesión

### Usuarios
- `GET /usuarios/perfil` - Obtener perfil
- `PUT /usuarios/perfil` - Actualizar perfil
- `POST /usuarios/cambiar-password` - Cambiar contraseña
- `POST /usuarios/direcciones` - Agregar dirección
- `GET /usuarios/direcciones` - Listar direcciones
- `DELETE /usuarios/direcciones/{id}` - Eliminar dirección

### Productos
- `GET /productos?page=0&size=10` - Listar productos (SIN autenticación)
- `GET /productos/detalle/{id}` - Detalle producto (SIN autenticación)
- `GET /productos/categorias` - Listar categorías (SIN autenticación)
- `GET /productos/buscar?query=...` - Buscar productos (SIN autenticación)

### Pedidos
- `POST /pedidos` - Crear pedido
- `GET /pedidos/mis-pedidos?page=0&size=10` - Mis pedidos
- `GET /pedidos/{id}` - Detalle del pedido
- `POST /pedidos/{id}/cancelar` - Cancelar pedido

## 🔐 Importante: Autenticación basada en Sesiones

A diferencia de JWT:
- ✅ El backend mantiene la sesión del usuario
- ✅ Las cookies se envían automáticamente (por `withCredentials: true`)
- ✅ No necesitas guardar un token
- ✅ El logout elimina la sesión del servidor

## ⚠️ Solución: Usuario no aparece después del registro

Si después de registrarte el usuario no aparece en la base de datos:

1. **Verifica que el backend está ejecutándose:**
   ```
   http://localhost:8083/api/productos
   ```
   Debe devolver una lista de productos

2. **Prueba el registro desde Postman o cURL:**
   ```bash
   curl -X POST http://localhost:8083/api/auth/registro \
     -H "Content-Type: application/json" \
     -d '{
       "email":"test@pasteleria.com",
       "password":"Test123!",
       "nombre":"Test",
       "apellido":"User"
     }'
   ```

3. **Si aún no funciona:**
   - Verifica que XAMPP + MySQL está corriendo
   - Verifica que la base de datos `pasteleria_db` existe
   - Revisa los logs del backend para errores

## 📦 Dependencias necesarias

```json
{
  "dependencies": {
    "axios": "^1.6.0 or higher",
    "react": "^18.0.0 or higher",
    "react-dom": "^18.0.0 or higher"
  }
}
```

¡Todo está listo! 🎉 Ahora deberías poder registrarte y que el usuario aparezca en la base de datos.
