-- Script para limpiar todos los usuarios y datos relacionados de la base de datos KatMusic
-- ADVERTENCIA: Este script eliminará TODOS los datos de usuarios, playlists, historial, etc.
-- Ejecutar con precaución

-- Desactivar verificaciones de claves foráneas temporalmente
SET FOREIGN_KEY_CHECKS = 0;

-- Eliminar registros de la tabla intermedia playlist_music
DELETE FROM playlist_music;

-- Eliminar todas las playlists
DELETE FROM playlist;

-- Eliminar todo el historial de reproducción
DELETE FROM history;

-- Eliminar todas las músicas (opcional - solo si quieres limpiar también las canciones)
-- DELETE FROM music;

-- Eliminar todos los usuarios
DELETE FROM user;

-- Reactivar verificaciones de claves foráneas
SET FOREIGN_KEY_CHECKS = 1;

-- Reiniciar los contadores de auto-incremento (opcional)
ALTER TABLE user AUTO_INCREMENT = 1;
ALTER TABLE playlist AUTO_INCREMENT = 1;
ALTER TABLE history AUTO_INCREMENT = 1;
-- ALTER TABLE music AUTO_INCREMENT = 1;  -- Descomentar si también eliminaste las músicas

-- Verificar que las tablas están vacías
SELECT 'Usuarios restantes:' as Info, COUNT(*) as Total FROM user
UNION ALL
SELECT 'Playlists restantes:', COUNT(*) FROM playlist
UNION ALL
SELECT 'Historial restante:', COUNT(*) FROM history;
