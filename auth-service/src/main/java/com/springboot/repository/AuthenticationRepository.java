package com.springboot.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.springboot.model.UserAuth;

@Repository

public interface AuthenticationRepository extends JpaRepository<UserAuth, String> {
    public Optional<UserAuth> findUserByEmail(String email);
    public List<UserAuth> findAllByRole(Integer role);
}
