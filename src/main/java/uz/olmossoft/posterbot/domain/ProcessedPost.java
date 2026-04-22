package uz.olmossoft.posterbot.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "processed_posts",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"telegram_message_id", "source_channel"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProcessedPost extends BaseEntity {

    @Column(name = "telegram_message_id", nullable = false)
    private Long telegramMessageId;

    @Column(name = "source_channel", nullable = false)
    private String sourceChannel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "config_id")
    private ForwardConfig config;

    // Parsing muvaffaqiyatli bo'ldimi?
    @Builder.Default
    private boolean parsed = true;

    @CreationTimestamp
    private LocalDateTime processedAt;
}

