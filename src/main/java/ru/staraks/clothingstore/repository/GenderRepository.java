package ru.staraks.clothingstore.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.staraks.clothingstore.entity.Gender;

@Repository
public interface GenderRepository extends JpaRepository<Gender, Long> {
}