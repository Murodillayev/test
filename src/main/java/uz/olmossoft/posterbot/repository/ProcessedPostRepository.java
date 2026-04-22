package uz.olmossoft.posterbot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.olmossoft.posterbot.domain.ProcessedPost;

import java.time.LocalDateTime;

public interface ProcessedPostRepository extends JpaRepository<ProcessedPost, String> {

    boolean existsByTelegramMessageIdAndSourceChannel(Long messageId, String sourceChannel);

    // Eski yozuvlarni tozalash uchun (30 kundan eski)
    void deleteByProcessedAtBefore(LocalDateTime before);
}
