package edu.cpp.reellog.fishing;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
interface AccountRepository extends JpaRepository<UserAccount,Long> {
 Optional<UserAccount> findByUsername(String username);
 boolean existsByUsername(String username);
}
