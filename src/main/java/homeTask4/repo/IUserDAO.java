package homeTask4.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface IUserDAO extends JpaRepository<User, Long> {
    Optional<User> findByName(String name);
}
