package uz.olmossoft.posterbot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.olmossoft.posterbot.domain.AppUser;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, String> {
    Optional<AppUser> findByTelegramId(Long telegramId);

    boolean existsByTelegramId(Long telegramId);
}
