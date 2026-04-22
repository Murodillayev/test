package uz.olmossoft.posterbot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import uz.olmossoft.posterbot.domain.ForwardConfig;

import java.util.List;

public interface ForwardConfigRepository extends JpaRepository<ForwardConfig, String> {

    List<ForwardConfig> findAllByIsActiveTrue();

    List<ForwardConfig> findAllByOwner_TelegramId(Long telegramId);

    long countByOwner_Id(String ownerId);

    @Modifying
    @Query("UPDATE ForwardConfig fc SET fc.lastProcessedMessageId = :msgId WHERE fc.id = :configId")
    void updateLastProcessedMessageId(String configId, Long msgId);
}
