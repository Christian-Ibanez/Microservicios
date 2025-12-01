# Configuración de React con Axios - Pastelería Mil Sabores

## Paso 1: Instalar Axios

```bash
npm install axios
```

## Paso 2: Crear servicio de API

Crea un archivo `src/services/api.js`:

```javascript
import axios from 'axios';

// Crear instancia de axios con la URL base del backend
const api = axios.create({
  baseURL: 'http://localhost:8083/api',
  withCredentials: true, // Importante para enviar cookies de sesión
  headers: {
    'Content-Type': 'application/json'
  }
});

export default api;
```

## Paso 3: Crear servicio de Autenticación

Crea un archivo `src/services/authService.js`:

```javascript
import api from './api';

export const authService = {
  // Registrar nuevo usuario
  registro: async (datos) => {
    try {
      const response = await api.post('/auth/registro', {
        email: datos.email,
        password: datos.password,
        nombre: datos.nombre,
        apellido: datos.apellido
      });
      return response.data;
    } catch (error) {
      throw error.response?.data || error.message;
    }
  },

  // Login
  login: async (email, password) => {
    try {
      const response = await api.post('/auth/login', {
        email,
        password
      });
      return response.data;
    } catch (error) {
      throw error.response?.data || error.message;
    }
  },

  // Verificar sesión
  verify: async () => {
    try {
      const response = await api.get('/auth/verify');
      return response.data;
    } catch (error) {
      return null;
    }
  },

  // Logout
  logout: async () => {
    try {
      await api.post('/auth/logout');
    } catch (error) {
      console.error('Error al cerrar sesión:', error);
    }
  }
};
```

## Paso 4: Crear servicio de Productos

Crea un archivo `src/services/productService.js`:

```javascript
import api from './api';

export const productService = {
  // Obtener todos los productos
  getAll: async (page = 0, size = 10) => {
    try {
      const response = await api.get('/productos', {
        params: { page, size }
      });
      return response.data;
    } catch (error) {
      throw error.response?.data || error.message;
    }
  },

  // Obtener producto por ID
  getById: async (id) => {
    try {
      const response = await api.get(`/productos/detalle/${id}`);
      return response.data;
    } catch (error) {
      throw error.response?.data || error.message;
    }
  },

  // Obtener categorías
  getCategories: async () => {
    try {
      const response = await api.get('/productos/categorias');
      return response.data;
    } catch (error) {
      throw error.response?.data || error.message;
    }
  },

  // Buscar productos
  search: async (query) => {
    try {
      const response = await api.get('/productos/buscar', {
        params: { query }
      });
      return response.data;
    } catch (error) {
      throw error.response?.data || error.message;
    }
  },

  // Crear producto (solo admin)
  create: async (datos) => {
    try {
      const response = await api.post('/productos', datos);
      return response.data;
    } catch (error) {
      throw error.response?.data || error.message;
    }
  },

  // Actualizar producto (solo admin)
  update: async (id, datos) => {
    try {
      const response = await api.put(`/productos/${id}`, datos);
      return response.data;
    } catch (error) {
      throw error.response?.data || error.message;
    }
  },

  // Eliminar producto (solo admin)
  delete: async (id) => {
    try {
      await api.delete(`/productos/${id}`);
    } catch (error) {
      throw error.response?.data || error.message;
    }
  }
};
```

## Paso 5: Crear servicio de Pedidos

Crea un archivo `src/services/orderService.js`:

```javascript
import api from './api';

export const orderService = {
  // Crear pedido
  create: async (items) => {
    try {
      const response = await api.post('/pedidos', {
        items: items
      });
      return response.data;
    } catch (error) {
      throw error.response?.data || error.message;
    }
  },

  // Obtener pedidos del usuario
  getMy: async (page = 0, size = 10) => {
    try {
      const response = await api.get('/pedidos/mis-pedidos', {
        params: { page, size }
      });
      return response.data;
    } catch (error) {
      throw error.response?.data || error.message;
    }
  },

  // Obtener detalles de un pedido
  getById: async (id) => {
    try {
      const response = await api.get(`/pedidos/${id}`);
      return response.data;
    } catch (error) {
      throw error.response?.data || error.message;
    }
  },

  // Cancelar pedido
  cancel: async (id) => {
    try {
      const response = await api.post(`/pedidos/${id}/cancelar`);
      return response.data;
    } catch (error) {
      throw error.response?.data || error.message;
    }
  }
};
```

## Paso 6: Ejemplo de uso en un componente

```javascript
import React, { useState } from 'react';
import { authService } from '../services/authService';

function RegistroComponent() {
  const [formData, setFormData] = useState({
    nombre: '',
    apellido: '',
    email: '',
    password: ''
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      const result = await authService.registro(formData);
      console.log('Registro exitoso:', result);
      // Redirigir o mostrar mensaje de éxito
      alert('¡Registro exitoso! Ya puedes iniciar sesión');
    } catch (err) {
      console.error('Error:', err);
      setError(err.mensaje || 'Error al registrarse');
    } finally {
      setLoading(false);
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      <div>
        <label>Nombre:</label>
        <input 
          type="text" 
          name="nombre" 
          value={formData.nombre}
          onChange={handleChange}
          required 
        />
      </div>
      <div>
        <label>Apellido:</label>
        <input 
          type="text" 
          name="apellido" 
          value={formData.apellido}
          onChange={handleChange}
          required 
        />
      </div>
      <div>
        <label>Email:</label>
        <input 
          type="email" 
          name="email" 
          value={formData.email}
          onChange={handleChange}
          required 
        />
      </div>
      <div>
        <label>Contraseña:</label>
        <input 
          type="password" 
          name="password" 
          value={formData.password}
          onChange={handleChange}
          required 
        />
      </div>
      {error && <p style={{ color: 'red' }}>{error}</p>}
      <button type="submit" disabled={loading}>
        {loading ? 'Registrando...' : 'Registrarse'}
      </button>
    </form>
  );
}

export default RegistroComponent;
```

## Paso 7: Configurar CORS en el Backend

Ya está configurado en `CorsConfig.java`, pero si necesitas ajustar:

```java
// El CORS ya permite localhost:3000 (puerto por defecto de React)
// Si tu React corre en otro puerto, actualiza CorsConfig.java
```

## URLs del Backend

- **Backend URL:** `http://localhost:8083/api`
- **React URL (por defecto):** `http://localhost:3000`

## Endpoints principales

### Autenticación
- `POST /api/auth/registro` - Registrar usuario
- `POST /api/auth/login` - Iniciar sesión
- `GET /api/auth/verify` - Verificar sesión activa
- `POST /api/auth/logout` - Cerrar sesión

### Productos
- `GET /api/productos` - Listar productos (con paginación)
- `GET /api/productos/{id}/detalle` - Detalle de producto
- `GET /api/productos/categorias` - Obtener categorías
- `GET /api/productos/buscar?query=...` - Buscar productos

### Pedidos
- `POST /api/pedidos` - Crear pedido
- `GET /api/pedidos/mis-pedidos` - Mis pedidos
- `GET /api/pedidos/{id}` - Detalle del pedido
- `POST /api/pedidos/{id}/cancelar` - Cancelar pedido

## Solución: Usuario no aparece en localhost

El problema es que el registro no estaba permitido sin autenticación. Ya actualicé el `SecurityConfig.java` para permitir:
- ✅ `/api/auth/registro` - SIN autenticación
- ✅ `/api/auth/login` - SIN autenticación
- ✅ `/api/productos` - SIN autenticación (para ver productos públicamente)

**Próximos pasos:**
1. Recompila el backend: `mvn clean package -DskipTests`
2. Inicia el backend nuevamente
3. Usa los servicios de Axios en tu proyecto React
4. El usuario se registrará directamente en la base de datos
