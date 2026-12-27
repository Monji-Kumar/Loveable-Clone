package com.monji.loveable.repository.user;

import com.monji.loveable.entity.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    User findByEmail(String email);

    User findByPhoneNumber(String phone);

    boolean existsByIdAndTokenVersion(long id, Long tokenVersion);
}
