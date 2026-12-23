package com.smartbank.smartbank.repository;

import com.smartbank.smartbank.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByFullNameAndIdNot(String fullName, Long id);

    @Query("""
    SELECT u
    FROM User u
    WHERE u.role = 'CUSTOMER'
    AND (
        LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
    )
    ORDER BY u.createdAt DESC
    """)
    Page<User> searchCustomers(
            @Param("keyword") String keyword,
            Pageable pageable
    );
}
