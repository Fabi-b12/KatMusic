# 🐳 Guía de Despliegue con Docker - KatMusic

## 📋 Descripción

Este proyecto incluye dos configuraciones de Docker Compose:

1. **`docker-compose.yml`** - Para **producción** (optimizado, sin hot-reload)
2. **`docker-compose.dev.yml`** - Para **desarrollo** (con hot-reload automático)

---

## 🚀 Comandos de Despliegue

### **Producción** (Recomendado para deploy final)

```bash
# Construir e iniciar todos los servicios
docker-compose up --build

# Iniciar en segundo plano (detached mode)
docker-compose up -d

# Ver logs
docker-compose logs -f

# Detener servicios
docker-compose down
```

### **Desarrollo** (Con hot-reload)

```bash
# Construir e iniciar en modo desarrollo
docker-compose -f docker-compose.dev.yml up --build

# Iniciar en segundo plano
docker-compose -f docker-compose.dev.yml up -d

# Ver logs
docker-compose -f docker-compose.dev.yml logs -f

# Detener servicios
docker-compose -f docker-compose.dev.yml down
```

---

## 🏗️ Arquitectura de Servicios

El proyecto despliega **3 servicios** conectados en una red Docker:

### 1. **PostgreSQL** (`postgres`)
- **Puerto**: `5432`
- **Base de datos**: `KatMusic`
- **Usuario**: `postgres`
- **Contraseña**: `Fabri12%`
- **Health check**: Verifica que la base de datos esté lista

### 2. **Spring Boot App** (`katmusic-app`)
- **Puerto**: `8082`
- **URL**: `http://localhost:8082`
- **Depende de**: PostgreSQL y Node.js
- **Características**:
  - Aplicación principal de KatMusic
  - Autenticación JWT
  - Integración con Spotify API
  - Thymeleaf + Bootstrap frontend

### 3. **Node.js API** (`nodejs`)
- **Puerto**: `3000`
- **URL**: `http://localhost:3000/api`
- **Health check**: `http://localhost:3000/api/health`
- **Características**:
  - API REST para Spotify
  - Endpoints de búsqueda (tracks, artists, albums)
  - Gestión de playlists

---

## 🔥 Hot-Reload en Desarrollo

### **¿Qué es Hot-Reload?**

Cuando usas `docker-compose.dev.yml`, los cambios en tu código se reflejan **automáticamente** sin necesidad de reconstruir la imagen Docker.

### **Cómo funciona:**

#### **Node.js** (con Nodemon)
- ✅ Editas `Node/index.js` → Guardas → **Auto-reinicia en 2-3 segundos**
- ✅ El código local está montado como volumen en el contenedor
- ✅ Nodemon detecta cambios y reinicia el servidor

#### **Spring Boot** (con DevTools)
- ⚠️ **Limitado en Docker**: Spring DevTools funciona mejor fuera de contenedores
- 💡 **Alternativa**: Para cambios en Java, reconstruye solo el servicio:
  ```bash
  docker-compose -f docker-compose.dev.yml up --build katmusic-app
  ```

### **Diferencias clave:**

| Característica | Producción | Desarrollo |
|---------------|-----------|------------|
| Hot-reload | ❌ No | ✅ Sí (Node.js) |
| Volúmenes montados | ❌ No | ✅ Sí |
| SQL logs | ❌ Ocultos | ✅ Visibles |
| Optimización | ✅ Alta | ⚠️ Media |
| Uso | Deploy final | Desarrollo local |

---

## 🔧 Variables de Entorno

Puedes sobrescribir las credenciales de Spotify creando un archivo `.env`:

```env
SPOTIFY_CLIENT_ID=tu_client_id
SPOTIFY_CLIENT_SECRET=tu_client_secret
```

Docker Compose cargará automáticamente estas variables.

---

## 📊 Verificar Estado de Servicios

```bash
# Ver servicios corriendo
docker-compose ps

# Ver logs de un servicio específico
docker-compose logs -f katmusic-app
docker-compose logs -f nodejs
docker-compose logs -f postgres

# Verificar health checks
docker inspect katmusic-postgres | grep -A 10 Health
docker inspect katmusic-nodejs | grep -A 10 Health
```

---

## 🧪 Probar la Aplicación

Una vez desplegado, puedes acceder a:

- **Frontend**: http://localhost:8082
- **Node.js API Health**: http://localhost:3000/api/health
- **PostgreSQL**: `localhost:5432` (con cliente SQL)

### Ejemplo de prueba de API:

```bash
# Health check de Node.js
curl http://localhost:3000/api/health

# Buscar tracks
curl "http://localhost:3000/api/search/tracks?q=Metallica&limit=5"

# Buscar artistas
curl "http://localhost:3000/api/search/artists?q=Queen"
```

---

## 🛠️ Solución de Problemas

### **Error: "port is already allocated"**
```bash
# Detener todos los contenedores
docker-compose down

# Verificar puertos en uso
netstat -ano | findstr :8082
netstat -ano | findstr :3000
netstat -ano | findstr :5432
```

### **Error: "failed to solve: failed to compute cache key"**
- ✅ **Solucionado**: El Dockerfile ahora copia desde `KatMusic/` correctamente

### **Node.js no se conecta a Spotify**
- Verifica las credenciales en `Node/index.js` o variables de entorno
- Revisa los logs: `docker-compose logs -f nodejs`

### **Spring Boot no se conecta a PostgreSQL**
- Espera a que el health check de postgres esté OK
- Verifica logs: `docker-compose logs -f postgres`

---

## 🗑️ Limpiar Todo

```bash
# Detener y eliminar contenedores, redes, volúmenes
docker-compose down -v

# Eliminar imágenes construidas
docker-compose down --rmi all

# Limpiar sistema Docker completo (¡CUIDADO!)
docker system prune -a --volumes
```

---

## 📝 Notas Importantes

1. **No subas `node_modules/` a Git**: Ya está en `.gitignore`
2. **Producción**: Usa `docker-compose.yml` sin modificaciones
3. **Desarrollo**: Usa `docker-compose.dev.yml` para iterar rápido
4. **Credenciales**: Considera usar secretos de Docker en producción real
5. **Hot-reload**: Solo funciona bien para Node.js, para Java es mejor desarrollo local

---

## 🎯 Flujo de Trabajo Recomendado

### **Durante Desarrollo:**
```bash
# 1. Inicia en modo desarrollo
docker-compose -f docker-compose.dev.yml up

# 2. Edita código de Node.js → Auto-reload ✅
# 3. Edita código Java → Reconstruye:
docker-compose -f docker-compose.dev.yml up --build katmusic-app
```

### **Para Deploy:**
```bash
# 1. Prueba en producción localmente
docker-compose up --build

# 2. Si todo funciona, despliega en servidor
# 3. Usa docker-compose.yml en el servidor
```

---

¡Listo! 🎉 Ahora tienes un entorno completo de desarrollo y producción con Docker.
