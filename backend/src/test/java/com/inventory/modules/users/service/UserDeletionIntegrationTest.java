package com.inventory.modules.users.service;

import com.inventory.modules.movements.entity.MovementType;
import com.inventory.modules.movements.entity.StockMovement;
import com.inventory.modules.movements.repository.StockMovementRepository;
import com.inventory.modules.users.entity.Role;
import com.inventory.modules.users.entity.User;
import com.inventory.modules.users.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserDeletionIntegrationTest {

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StockMovementRepository movementRepository;

    @Test
    void deletingUserPreservesMovementHistory() {
        Role role = Role.builder().name("INVENTORY_USER").build();
        entityManager.persist(role);
        User user = User.builder()
                .fullName("TEST USER")
                .username("TESTUSER")
                .email("test@example.com")
                .password("encodedPassword")
                .active(true)
                .role(role)
                .build();
        entityManager.persist(user);
        StockMovement movement = StockMovement.builder()
                .code("MOV-0001")
                .movementType(MovementType.IN)
                .reason("Test movement")
                .user(user)
                .build();
        entityManager.persist(movement);
        entityManager.flush();

        entityManager.clear();
        User managedUser = userRepository.findById(user.getId()).orElseThrow();
        userRepository.delete(managedUser);
        entityManager.flush();

        StockMovement savedMovement = movementRepository.findByIdWithDetails(movement.getId()).orElseThrow();
        assertThat(savedMovement.getUser()).isNull();
    }
}
