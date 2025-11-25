package com.streaming.KatMusic.model;

/**
 * Enum que define los roles de usuario en KatMusic.
 * 
 * Roles disponibles:
 * - USER: Usuario gratuito con funcionalidades limitadas (máx 3 playlists)
 * - PREMIUM: Usuario con suscripción activa, sin limitaciones
 * - ARTIST: Artista verificado que puede subir y gestionar su música
 * - ADMIN: Administrador con acceso total al sistema
 */
public enum Role {
    /**
     * Usuario gratuito (plan Free)
     * - Máximo 3 playlists
     * - Calidad de audio estándar (128kbps)
     * - Con anuncios
     */
    USER,

    /**
     * Usuario premium (plan Premium)
     * - Playlists ilimitadas
     * - Calidad de audio alta (320kbps)
     * - Sin anuncios
     * - Descargas permitidas
     */
    PREMIUM,

    /**
     * Artista verificado
     * - Todos los beneficios de PREMIUM
     * - Puede subir música
     * - Acceso a estadísticas
     * - Gestión de perfil de artista
     */
    ARTIST,

    /**
     * Administrador del sistema
     * - Acceso total
     * - Gestión de usuarios
     * - Gestión de contenido
     * - Configuración del sistema
     */
    ADMIN;

    /**
     * Retorna el nombre del rol con el prefijo ROLE_ requerido por Spring Security.
     * 
     * @return String con formato "ROLE_NOMBRE"
     */
    public String getAuthority() {
        return "ROLE_" + this.name();
    }
}
