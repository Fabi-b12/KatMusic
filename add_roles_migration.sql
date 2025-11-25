-- Script de migración para agregar el sistema de roles a KatMusic
-- Ejecutar este script DESPUÉS de implementar los cambios en el código

-- 1. Agregar columna de rol a la tabla users
ALTER TABLE users ADD COLUMN IF NOT EXISTS role VARCHAR(20);

-- 2. Establecer valor por defecto para usuarios existentes
-- Sincronizar roles según el plan actual
UPDATE users 
SET role = CASE 
    WHEN plan = 'Premium' THEN 'PREMIUM'
    ELSE 'USER'
END
WHERE role IS NULL;

-- 3. Asignar rol ADMIN manualmente a administradores
-- IMPORTANTE: Reemplaza 'admin@katmusic.com' con el email del administrador real
UPDATE users 
SET role = 'ADMIN' 
WHERE email IN ('admin@katmusic.com');
-- Puedes agregar más emails de administradores aquí

-- 4. Hacer la columna NOT NULL después de establecer valores
ALTER TABLE users ALTER COLUMN role SET NOT NULL;

-- 5. Agregar valor por defecto para nuevos usuarios
ALTER TABLE users ALTER COLUMN role SET DEFAULT 'USER';

-- 6. Verificar los cambios
SELECT 
    user_id,
    username,
    email,
    plan,
    role
FROM users
ORDER BY role, username;

-- 7. Contar usuarios por rol
SELECT 
    role,
    COUNT(*) as total_usuarios
FROM users
GROUP BY role
ORDER BY role;
