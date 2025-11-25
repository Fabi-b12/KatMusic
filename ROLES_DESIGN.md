# Sistema de Roles y Permisos - KatMusic

## 📋 Índice
1. [Visión General](#visión-general)
2. [Definición de Roles](#definición-de-roles)
3. [Arquitectura Técnica](#arquitectura-técnica)
4. [Implementación Detallada](#implementación-detallada)
5. [Flujos de Negocio](#flujos-de-negocio)
6. [Ejemplos de Uso](#ejemplos-de-uso)
7. [Seguridad y Validación](#seguridad-y-validación)

---

## Visión General

KatMusic implementa un sistema de roles basado en **Role-Based Access Control (RBAC)** que permite gestionar permisos de usuarios según su tipo de suscripción y función en la plataforma.

### Objetivos del Sistema
- ✅ Diferenciar usuarios gratuitos de premium
- ✅ Proteger funcionalidades exclusivas
- ✅ Facilitar la monetización (upgrade a Premium)
- ✅ Permitir gestión administrativa
- ✅ Habilitar funcionalidades para artistas

---

## Definición de Roles

### 1. USER (Usuario Gratuito) 🆓

**Descripción**: Rol por defecto para todos los nuevos registros. Acceso básico a la plataforma.

**Permisos**:
| Funcionalidad | Permitido | Limitación |
|---------------|-----------|------------|
| Escuchar música | ✅ Sí | Con anuncios, calidad estándar |
| Crear playlists | ✅ Sí | **Máximo 3 playlists** |
| Seguir artistas | ✅ Sí | Ilimitado |
| Ver historial | ✅ Sí | Últimos 30 días |
| Descargar música | ❌ No | Requiere Premium |
| Saltar canciones | ⚠️ Limitado | 6 saltos por hora |
| Calidad de audio | 128 kbps | Estándar |

**Rutas Permitidas**:
```
/                    (Inicio)
/music               (Catálogo de música)
/playlist            (Gestión de playlists - limitado)
/history             (Historial - limitado)
/artist/follow       (Seguir artistas)
/perfil              (Ver perfil)
```

---

### 2. PREMIUM (Usuario de Pago) 💎

**Descripción**: Usuario con suscripción activa. Acceso completo a funcionalidades de consumo.

**Permisos**:
| Funcionalidad | Permitido | Limitación |
|---------------|-----------|------------|
| Todo lo de USER | ✅ Sí | Sin limitaciones |
| Escuchar sin anuncios | ✅ Sí | - |
| Crear playlists | ✅ Sí | **Ilimitado** |
| Descargar música | ✅ Sí | Para escuchar offline |
| Saltar canciones | ✅ Sí | Ilimitado |
| Calidad de audio | 320 kbps | Alta calidad |
| Contenido exclusivo | ✅ Sí | Lanzamientos anticipados |
| Historial completo | ✅ Sí | Sin límite de tiempo |

**Rutas Adicionales**:
```
/download/**         (Descargar música)
/premium/**          (Contenido exclusivo)
/playlist/unlimited  (Playlists ilimitadas)
```

**Cómo se obtiene**: 
- Pago de suscripción mensual/anual vía Stripe
- Actualización automática del campo `plan = "Premium"`
- Sincronización automática con `role = PREMIUM`

---

### 3. ARTIST (Artista Verificado) 🎤

**Descripción**: Creadores de contenido verificados que pueden subir y gestionar su música.

**Permisos**:
| Funcionalidad | Permitido | Limitación |
|---------------|-----------|------------|
| Todo lo de PREMIUM | ✅ Sí | - |
| Subir música | ✅ Sí | Propia música |
| Gestionar álbumes | ✅ Sí | Propios álbumes |
| Ver estadísticas | ✅ Sí | De sus canciones |
| Gestionar perfil artista | ✅ Sí | Biografía, fotos, etc. |
| Moderar comentarios | ✅ Sí | En su contenido |
| Ver ingresos | ✅ Sí | Por reproducciones |

**Rutas Adicionales**:
```
/artist/dashboard    (Panel de artista)
/artist/upload       (Subir música)
/artist/albums       (Gestionar álbumes)
/artist/stats        (Estadísticas)
/artist/profile      (Perfil público)
```

**Cómo se obtiene**:
- Solicitud de verificación
- Aprobación manual por ADMIN
- Actualización manual: `role = ARTIST`

---

### 4. ADMIN (Administrador) 👑

**Descripción**: Gestores de la plataforma con acceso total al sistema.

**Permisos**:
| Funcionalidad | Permitido | Limitación |
|---------------|-----------|------------|
| Todo lo anterior | ✅ Sí | - |
| Gestionar usuarios | ✅ Sí | Crear, editar, eliminar |
| Gestionar música | ✅ Sí | Todo el catálogo |
| Gestionar artistas | ✅ Sí | Verificar, suspender |
| Ver estadísticas globales | ✅ Sí | Toda la plataforma |
| Moderar contenido | ✅ Sí | Eliminar contenido inapropiado |
| Gestionar pagos | ✅ Sí | Ver transacciones |
| Configurar sistema | ✅ Sí | Parámetros globales |

**Rutas Exclusivas**:
```
/admin/**            (Panel completo de administración)
/admin/users         (Gestión de usuarios)
/admin/music         (Gestión de catálogo)
/admin/artists       (Gestión de artistas)
/admin/stats         (Estadísticas globales)
/admin/payments      (Gestión de pagos)
/admin/settings      (Configuración)
```

**Cómo se obtiene**:
- Asignación manual en base de datos
- Solo para personal autorizado

---

## Arquitectura Técnica

### Modelo de Datos

```java
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long user_id;
    
    private String username;
    private String email;
    private String password; // BCrypt
    
    // Campo existente - mantener para compatibilidad
    @Column(nullable = false)
    private String plan = "Free"; // "Free" o "Premium"
    
    // Nuevo campo para autorización
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.USER;
    
    // Relaciones...
}
```

### Enum de Roles

```java
package com.streaming.KatMusic.model;

public enum Role {
    USER,      // Plan Free - Acceso básico
    PREMIUM,   // Plan Premium - Sin limitaciones de consumo
    ARTIST,    // Artista verificado - Puede subir contenido
    ADMIN;     // Administrador - Acceso total
    
    // Método helper para Spring Security
    public String getAuthority() {
        return "ROLE_" + this.name();
    }
}
```

### Integración con Spring Security

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Rutas públicas
                .requestMatchers("/", "/logueo", "/register", "/planes", 
                                "/css/**", "/js/**", "/images/**", "/video/**")
                .permitAll()
                
                // Rutas para usuarios autenticados (cualquier rol)
                .requestMatchers("/music/**", "/playlist/**", "/history/**")
                .authenticated()
                
                // Rutas para PREMIUM o superior
                .requestMatchers("/download/**", "/premium/**")
                .hasAnyRole("PREMIUM", "ARTIST", "ADMIN")
                
                // Rutas para ARTIST o ADMIN
                .requestMatchers("/artist/**", "/upload/**")
                .hasAnyRole("ARTIST", "ADMIN")
                
                // Rutas solo para ADMIN
                .requestMatchers("/admin/**")
                .hasRole("ADMIN")
                
                .anyRequest().authenticated()
            )
            .formLogin(/* ... */)
            .logout(/* ... */);
            
        return http.build();
    }
}
```

### CustomUserDetailsService

```java
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    
    private final UserRepo userRepo;
    
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepo.findByEmail(email)
            .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        
        return org.springframework.security.core.userdetails.User
            .withUsername(user.getEmail())
            .password(user.getPassword())
            .roles(user.getRole().name()) // ← Asigna el rol dinámicamente
            .build();
    }
}
```

---

## Implementación Detallada

### 1. Sincronización Plan ↔ Role

Cuando un usuario actualiza su plan (ej: compra Premium), el rol se sincroniza automáticamente:

```java
@Service
public class UserService {
    
    public void updateUserPlan(Long userId, String newPlan) {
        User user = userRepo.findById(userId)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        user.setPlan(newPlan);
        
        // Sincronizar rol según plan
        if ("Premium".equals(newPlan)) {
            user.setRole(Role.PREMIUM);
        } else {
            user.setRole(Role.USER);
        }
        
        userRepo.save(user);
    }
}
```

### 2. Validación en Controladores

```java
@Controller
@RequestMapping("/playlist")
public class PlaylistController {
    
    @PostMapping
    public String createPlaylist(@ModelAttribute Playlist playlist,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 RedirectAttributes redirectAttributes) {
        
        User user = userService.getUserByEmail(userDetails.getUsername());
        
        // Validar límite para usuarios FREE
        if (user.getRole() == Role.USER) {
            long playlistCount = playlistService.countByUser(user.getUser_id());
            if (playlistCount >= 3) {
                redirectAttributes.addFlashAttribute("error", 
                    "Usuarios Free solo pueden crear 3 playlists. Actualiza a Premium para más.");
                return "redirect:/planes";
            }
        }
        
        // PREMIUM, ARTIST, ADMIN: sin límite
        playlistService.createPlaylist(playlist, user.getUser_id());
        return "redirect:/playlist";
    }
}
```

### 3. Restricciones en Vistas (Thymeleaf)

```html
<!-- Mostrar número de playlists restantes para FREE -->
<div th:if="${user.role.name() == 'USER'}" class="alert alert-warning">
    <i class="fas fa-info-circle"></i>
    Has creado <span th:text="${playlistCount}">0</span> de 3 playlists.
    <a href="/planes" class="alert-link">Actualiza a Premium</a> para playlists ilimitadas.
</div>

<!-- Botón de descarga solo para PREMIUM+ -->
<button th:if="${#authorization.expression('hasAnyRole(''PREMIUM'', ''ARTIST'', ''ADMIN'')')}"
        class="btn btn-success"
        th:attr="data-music-id=${music.id}">
    <i class="fas fa-download"></i> Descargar
</button>

<!-- Mensaje para usuarios FREE -->
<div th:if="${#authorization.expression('hasRole(''USER'')')}" 
     class="text-muted">
    <i class="fas fa-lock"></i> 
    Actualiza a Premium para descargar
</div>

<!-- Panel de administración (solo ADMIN) -->
<li th:if="${#authorization.expression('hasRole(''ADMIN'')')}" 
    class="nav-item">
    <a class="nav-link" href="/admin">
        <i class="fas fa-cog"></i> Admin Panel
    </a>
</li>

<!-- Panel de artista (ARTIST o ADMIN) -->
<li th:if="${#authorization.expression('hasAnyRole(''ARTIST'', ''ADMIN'')')}" 
    class="nav-item">
    <a class="nav-link" href="/artist/dashboard">
        <i class="fas fa-music"></i> Mi Música
    </a>
</li>
```

### 4. Anotaciones en Métodos

```java
@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')") // ← Protege toda la clase
public class AdminController {
    
    @GetMapping("/users")
    public String listUsers(Model model) {
        // Solo accesible por ADMIN
        model.addAttribute("users", userService.getAllUsers());
        return "admin/users";
    }
    
    @PostMapping("/users/{id}/promote")
    @PreAuthorize("hasRole('ADMIN')") // ← Protección adicional
    public String promoteToArtist(@PathVariable Long id) {
        userService.updateRole(id, Role.ARTIST);
        return "redirect:/admin/users";
    }
}
```

---

## Flujos de Negocio

### Flujo 1: Registro de Usuario

```
1. Usuario completa formulario de registro
   ↓
2. UserService.createUser()
   - plan = "Free" (por defecto)
   - role = Role.USER (por defecto)
   - password = BCrypt.encode(password)
   ↓
3. Usuario guardado en BD
   ↓
4. Redirección a /logueo
   ↓
5. Usuario inicia sesión con rol USER
```

### Flujo 2: Upgrade a Premium

```
1. Usuario FREE hace clic en "Actualizar a Premium"
   ↓
2. Redirección a /payment/checkout
   ↓
3. Usuario completa pago en Stripe
   ↓
4. Webhook de Stripe notifica pago exitoso
   ↓
5. PaymentService.handleSuccessfulPayment()
   - user.setPlan("Premium")
   - user.setRole(Role.PREMIUM)
   - userRepo.save(user)
   ↓
6. Usuario ahora tiene permisos PREMIUM
   - Playlists ilimitadas
   - Descargas habilitadas
   - Sin anuncios
```

### Flujo 3: Verificación de Artista

```
1. Usuario PREMIUM solicita verificación como artista
   ↓
2. Formulario de solicitud con:
   - Nombre artístico
   - Biografía
   - Enlaces a redes sociales
   - Muestra de música
   ↓
3. Solicitud enviada a ADMIN
   ↓
4. ADMIN revisa solicitud en /admin/artist-requests
   ↓
5. Si aprueba:
   - user.setRole(Role.ARTIST)
   - Notificación al usuario
   ↓
6. Usuario ahora puede:
   - Subir música
   - Ver estadísticas
   - Gestionar perfil de artista
```

### Flujo 4: Validación de Límite de Playlists

```
Usuario FREE intenta crear 4ta playlist:
   ↓
PlaylistController.createPlaylist()
   ↓
if (user.getRole() == Role.USER) {
    long count = playlistService.countByUser(user);
    if (count >= 3) {
        ❌ Error: "Límite alcanzado"
        → Redirección a /planes
    }
}
   ↓
Usuario ve mensaje:
"Actualiza a Premium para playlists ilimitadas"
```

---

## Ejemplos de Uso

### Ejemplo 1: Proteger Descarga de Música

```java
@Controller
@RequestMapping("/download")
public class DownloadController {
    
    @GetMapping("/{musicId}")
    @PreAuthorize("hasAnyRole('PREMIUM', 'ARTIST', 'ADMIN')")
    public ResponseEntity<Resource> downloadMusic(@PathVariable Long musicId,
                                                   @AuthenticationPrincipal UserDetails userDetails) {
        
        // Solo usuarios PREMIUM+ pueden llegar aquí
        Music music = musicService.findById(musicId)
            .orElseThrow(() -> new RuntimeException("Música no encontrada"));
        
        Resource file = musicService.getAudioFile(music);
        
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, 
                   "attachment; filename=\"" + music.getTitle() + ".mp3\"")
            .body(file);
    }
}
```

### Ejemplo 2: Mostrar Contenido Según Rol

```html
<!-- En music_list.html -->
<div class="card" th:each="music : ${musicList}">
    <h5 th:text="${music.title}">Título</h5>
    
    <!-- Botón de reproducción (todos) -->
    <button class="btn btn-primary play-btn">
        <i class="fas fa-play"></i> Reproducir
    </button>
    
    <!-- Botón de descarga (solo PREMIUM+) -->
    <a th:if="${#authorization.expression('hasAnyRole(''PREMIUM'', ''ARTIST'', ''ADMIN'')')}"
       th:href="@{/download/{id}(id=${music.id})}"
       class="btn btn-success">
        <i class="fas fa-download"></i> Descargar
    </a>
    
    <!-- Mensaje para FREE -->
    <small th:if="${#authorization.expression('hasRole(''USER'')')}"
           class="text-muted">
        <i class="fas fa-lock"></i> Premium requerido para descargar
    </small>
    
    <!-- Botón de edición (solo ARTIST propietario o ADMIN) -->
    <a th:if="${#authorization.expression('hasRole(''ADMIN'')') or 
               (music.artist.user.email == #authentication.name and 
                #authorization.expression('hasRole(''ARTIST'')')}"
       th:href="@{/artist/music/edit/{id}(id=${music.id})}"
       class="btn btn-warning">
        <i class="fas fa-edit"></i> Editar
    </a>
</div>
```

### Ejemplo 3: API REST con Roles

```java
@RestController
@RequestMapping("/api/v1/playlists")
public class PlaylistRestController {
    
    // Cualquier usuario autenticado
    @GetMapping
    public ResponseEntity<List<PlaylistDTO>> getUserPlaylists(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        User user = userService.getUserByEmail(userDetails.getUsername());
        List<Playlist> playlists = playlistService.getPlaylistsByUser(user.getUser_id());
        
        return ResponseEntity.ok(playlistMapper.toDTO(playlists));
    }
    
    // Solo PREMIUM+
    @PostMapping
    @PreAuthorize("hasAnyRole('PREMIUM', 'ARTIST', 'ADMIN')")
    public ResponseEntity<PlaylistDTO> createPlaylist(
            @RequestBody @Valid PlaylistDTO playlistDTO,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        // Usuarios PREMIUM pueden crear sin límite
        User user = userService.getUserByEmail(userDetails.getUsername());
        Playlist created = playlistService.createPlaylist(playlistDTO, user.getUser_id());
        
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(playlistMapper.toDTO(created));
    }
}
```

---

## Seguridad y Validación

### 1. Prevención de Escalada de Privilegios

```java
@Service
public class UserService {
    
    public void updateUserRole(Long userId, Role newRole, User currentUser) {
        // Solo ADMIN puede cambiar roles
        if (currentUser.getRole() != Role.ADMIN) {
            throw new ForbiddenException("No tienes permisos para cambiar roles");
        }
        
        User targetUser = userRepo.findById(userId)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        // No permitir que un ADMIN se degrade a sí mismo
        if (targetUser.getUser_id().equals(currentUser.getUser_id()) && 
            newRole != Role.ADMIN) {
            throw new IllegalArgumentException("No puedes degradar tu propio rol");
        }
        
        targetUser.setRole(newRole);
        userRepo.save(targetUser);
    }
}
```

### 2. Validación en Capa de Servicio

```java
@Service
public class PlaylistService {
    
    public Playlist createPlaylist(Playlist playlist, Long userId) {
        User user = userRepo.findById(userId)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        // Validar límite para FREE
        if (user.getRole() == Role.USER) {
            long count = playlistRepo.countByUser(user);
            if (count >= 3) {
                throw new PlaylistLimitExceededException(
                    "Usuarios Free solo pueden crear 3 playlists. " +
                    "Actualiza a Premium en /planes"
                );
            }
        }
        
        // Crear playlist
        playlist.setUser(user);
        return playlistRepo.save(playlist);
    }
}
```

### 3. Auditoría de Acciones

```java
@Aspect
@Component
public class SecurityAuditAspect {
    
    @Autowired
    private AuditLogRepository auditLogRepo;
    
    @AfterReturning("@annotation(org.springframework.security.access.prepost.PreAuthorize)")
    public void logSecureAccess(JoinPoint joinPoint) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        AuditLog log = new AuditLog();
        log.setUsername(auth.getName());
        log.setAction(joinPoint.getSignature().getName());
        log.setTimestamp(LocalDateTime.now());
        log.setRole(auth.getAuthorities().toString());
        
        auditLogRepo.save(log);
    }
}
```

---

## Migración de Datos Existentes

Si ya tienes usuarios en la base de datos, ejecuta este script SQL:

```sql
-- Agregar columna de rol
ALTER TABLE users ADD COLUMN role VARCHAR(20) DEFAULT 'USER';

-- Sincronizar roles según plan existente
UPDATE users 
SET role = CASE 
    WHEN plan = 'Premium' THEN 'PREMIUM'
    ELSE 'USER'
END;

-- Asignar rol ADMIN manualmente a administradores
UPDATE users 
SET role = 'ADMIN' 
WHERE email IN ('admin@katmusic.com', 'fabriciourrutia4@gmail.com');

-- Hacer columna NOT NULL
ALTER TABLE users ALTER COLUMN role SET NOT NULL;
```

---

## Checklist de Implementación

- [ ] Crear enum `Role` en `model/Role.java`
- [ ] Agregar campo `role` a `User.java`
- [ ] Actualizar `CustomUserDetailsService` para incluir roles
- [ ] Configurar `SecurityConfig` con autorización por roles
- [ ] Agregar validaciones en servicios (límite de playlists, etc.)
- [ ] Actualizar vistas Thymeleaf con `th:if` según roles
- [ ] Crear controlador `/admin` para gestión
- [ ] Migrar datos existentes con script SQL
- [ ] Probar cada rol exhaustivamente
- [ ] Documentar permisos en README

---

## Conclusión

Este sistema de roles proporciona:

✅ **Seguridad**: Control granular de acceso  
✅ **Monetización**: Incentiva upgrade a Premium  
✅ **Escalabilidad**: Fácil agregar nuevos roles  
✅ **UX**: Funcionalidades visibles según permisos  
✅ **Administración**: Panel completo para gestión  

**Próximo paso**: Implementar el código según este diseño.
