package com.example.demo.user;

import com.example.demo.model.User;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface UserRepository extends JpaRepository<User, Long> {

    // SELECT ... FOR UPDATE: user er row lock kore. Ek user er jonno ek sathe
    // duita "loan dao" request ashle ekta wait kore, tai duita ACTIVE loan hoy na.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.id = :id")
    Optional<User> findByIdForUpdate(Long id);

    // Ei email e age user ase kina. IgnoreCase: Rahim@x.com ar rahim@x.com ek-i dhori.
    boolean existsByEmailIgnoreCase(String email);

    // Update er somoy: ei email e "onno" kono user ase kina (nijeke bade)
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
