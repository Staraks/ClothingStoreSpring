package ru.staraks.clothingstore.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.staraks.clothingstore.entity.User;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);  // Для регистрации/логина
    List<User> findByRole(String role);  // По ролям (CLIENT, ADMIN)
}