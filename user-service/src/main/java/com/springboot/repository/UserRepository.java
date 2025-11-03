package com.springboot.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.springboot.model.User;

@Repository

public interface UserRepository extends JpaRepository<User, String> {
    public Optional<User> findUserByEmail(String email);

    @Query(
    """
       SELECT u
       FROM User u
       WHERE u.id != ?2 AND u.email = ?1         
    """)
    public Optional<User> findUserByEmailExcludingOne(String email, String id);
}
