package com.streaming.KatMusic.service;

import java.util.List;
import org.springframework.stereotype.Service;

import com.streaming.KatMusic.model.Role;
import com.streaming.KatMusic.model.User;
import com.streaming.KatMusic.repository.UserRepo;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepo userRepo;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    public User CreateUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("El usuario no puede ser nulo");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepo.save(user);
    }

    public User getUserById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El ID del usuario no puede ser nulo");
        }
        return userRepo.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
    }

    public List<User> getAllUsers() {
        return userRepo.findAll();
    }

    public User getUserByEmail(String email) {
        return userRepo.findByEmail(email).orElse(null);
    }

    public User updateUser(Long id, User userDetails) {
        User user = getUserById(id);
        user.setUsername(userDetails.getUsername());
        user.setEmail(userDetails.getEmail());
        user.setPassword(userDetails.getPassword());
        user.setPlan(userDetails.getPlan());
        return userRepo.save(user);
    }

    public void deleteUser(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El ID del usuario no puede ser nulo");
        }
        User user = getUserById(id);
        if (user != null) {
            userRepo.delete(user);
        }
    }

    public User UpdateUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("El usuario no puede ser nulo");
        }
        return userRepo.save(user);
    }

    public boolean passwordUpdate(Long id, String newPassword) {
        if (id == null) {
            throw new IllegalArgumentException("El ID del usuario no puede ser nulo");
        }
        User user = userRepo.findById(id).orElse(null);
        if (user != null) {
            user.setPassword(newPassword);
            userRepo.save(user);
            return true;
        }
        return false;
    }

    /**
     * Actualiza el plan de un usuario y sincroniza su rol automáticamente.
     * Si el plan es "Premium", el rol se actualiza a PREMIUM.
     * Si el plan es "Free", el rol se actualiza a USER.
     * 
     * @param userId  ID del usuario
     * @param newPlan Nuevo plan ("Free" o "Premium")
     * @return true si se actualizó correctamente
     */
    public boolean updateUserPlan(Long userId, String newPlan) {
        if (userId == null) {
            throw new IllegalArgumentException("El ID del usuario no puede ser nulo");
        }
        User user = userRepo.findById(userId).orElse(null);
        if (user != null) {
            user.setPlan(newPlan);

            if ("Premium".equals(newPlan)) {
                user.setRole(Role.PREMIUM);
            } else {
                user.setRole(Role.USER);
            }

            userRepo.save(user);
            return true;
        }
        return false;
    }

    /**
     * Actualiza el rol de un usuario (solo para administradores).
     * 
     * @param userId  ID del usuario a actualizar
     * @param newRole Nuevo rol
     * @return Usuario actualizado
     */
    public User updateUserRole(Long userId, Role newRole) {
        if (userId == null) {
            throw new IllegalArgumentException("El ID del usuario no puede ser nulo");
        }
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        user.setRole(newRole);
        return userRepo.save(user);
    }
}
