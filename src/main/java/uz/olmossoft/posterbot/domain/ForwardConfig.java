package uz.olmossoft.posterbot.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "forward_configs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ForwardConfig extends BaseEntity{

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private AppUser owner;

    // Manba kanal — bot shu yerga ADMIN bo'lishi kerak
    @Column(nullable = false)
    private String sourceChannel;   // masalan: @diller_telefon

    // Maqsad kanal — bot shu yerga ham ADMIN bo'lishi kerak
    @Column(nullable = false)
    private String targetChannel;   // masalan: @mening_do_kon

    // Narxga qo'shiladigan foiz (20.0 = 20%)
    @Column(nullable = false)
    @Builder.Default
    private double markupPercent = 20.0;

    // Qaysi regex formatda parse qilish
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PatternType patternType = PatternType.FORMAT_A;

    // Agar CUSTOM tanlansa, shu regex ishlatiladi
    // Named groups bo'lishi shart: (?<model>...) va (?<price>...)
    private String customPattern;

    // Qo'shimcha matn — post boshida yoziladi
    private String headerText;

    // Qo'shimcha matn — post oxirida yoziladi
    private String footerText;

    @Builder.Default
    private boolean isActive = false;

    // Oxirgi tekshirilgan message ID — shu IDdan keyin kelganlarni oladi
    @Builder.Default
    private Long lastProcessedMessageId = 0L;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum PatternType {
        FORMAT_A,  // "MODEL  K*D  NARX"
        FORMAT_B,  // "MODEL - K*D*NARX"
        CUSTOM     // customPattern ishlatiladi
    }
}