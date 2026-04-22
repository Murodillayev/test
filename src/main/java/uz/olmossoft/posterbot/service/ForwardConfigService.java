package uz.olmossoft.posterbot.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.olmossoft.posterbot.domain.AppUser;
import uz.olmossoft.posterbot.domain.ForwardConfig;
import uz.olmossoft.posterbot.dto.ForwardConfigDto;
import uz.olmossoft.posterbot.repository.AppUserRepository;
import uz.olmossoft.posterbot.repository.ForwardConfigRepository;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ForwardConfigService {

    private static final int FREE_PLAN_MAX_CONFIGS = 2;

    private final ForwardConfigRepository configRepo;
    private final AppUserRepository userRepo;

    @Transactional(readOnly = true)
    public List<ForwardConfigDto.Response> getUserConfigs(Long telegramId) {
        return configRepo.findAllByOwner_TelegramId(telegramId)
                .stream()
                .map(ForwardConfigDto.Response::from)
                .toList();
    }

    @Transactional
    public ForwardConfigDto.Response create(Long telegramId, ForwardConfigDto.Request req) {
        AppUser owner = userRepo.findByTelegramId(telegramId)
                .orElseThrow(() -> new RuntimeException("Foydalanuvchi topilmadi"));

        // Free plan limit tekshirish
        if (owner.getPlanType() == AppUser.PlanType.FREE) {
            long count = configRepo.countByOwner_Id(owner.getId());
            if (count >= FREE_PLAN_MAX_CONFIGS) {
                throw new RuntimeException(
                        "Free plan uchun maksimal " + FREE_PLAN_MAX_CONFIGS + " ta config yaratish mumkin. PRO ga o'ting!"
                );
            }
        }

        // CUSTOM pattern validatsiya
        if (req.getPatternType() == ForwardConfig.PatternType.CUSTOM
                && (req.getCustomPattern() == null || req.getCustomPattern().isBlank())) {
            throw new RuntimeException("CUSTOM patternType uchun customPattern majburiy");
        }

        ForwardConfig config = ForwardConfig.builder()
                .owner(owner)
                .sourceChannel(normalizeChannel(req.getSourceChannel()))
                .targetChannel(normalizeChannel(req.getTargetChannel()))
                .markupPercent(req.getMarkupPercent())
                .patternType(req.getPatternType())
                .customPattern(req.getCustomPattern())
                .headerText(req.getHeaderText())
                .footerText(req.getFooterText())
                .isActive(false)   // yangi config default inactive
                .build();

        ForwardConfig saved = configRepo.save(config);
        log.info("Config yaratildi: id={}, user={}, {} → {}",
                saved.getId(), telegramId, saved.getSourceChannel(), saved.getTargetChannel());

        return ForwardConfigDto.Response.from(saved);
    }

    @Transactional
    public ForwardConfigDto.Response update(Long telegramId, String configId, ForwardConfigDto.Request req) {
        ForwardConfig config = getOwnedConfig(telegramId, configId);

        config.setSourceChannel(normalizeChannel(req.getSourceChannel()));
        config.setTargetChannel(normalizeChannel(req.getTargetChannel()));
        config.setMarkupPercent(req.getMarkupPercent());
        config.setPatternType(req.getPatternType());
        config.setCustomPattern(req.getCustomPattern());
        config.setHeaderText(req.getHeaderText());
        config.setFooterText(req.getFooterText());

        return ForwardConfigDto.Response.from(configRepo.save(config));
    }

    @Transactional
    public void toggleActive(Long telegramId, String configId, boolean active) {
        ForwardConfig config = getOwnedConfig(telegramId, configId);
        config.setActive(active);
        configRepo.save(config);
        log.info("Config {} → {} qilindi: id={}", active ? "ACTIVE" : "INACTIVE", active, configId);
    }

    @Transactional
    public void delete(Long telegramId, String configId) {
        ForwardConfig config = getOwnedConfig(telegramId, configId);
        configRepo.delete(config);
        log.info("Config o'chirildi: id={}", configId);
    }

    private ForwardConfig getOwnedConfig(Long telegramId, String configId) {
        ForwardConfig config = configRepo.findById(configId)
                .orElseThrow(() -> new RuntimeException("Config topilmadi"));

        if (!config.getOwner().getTelegramId().equals(telegramId)) {
            throw new RuntimeException("Bu config sizga tegishli emas");
        }
        return config;
    }

    /** "@kanal" yoki "kanal" → "@kanal" */
    private String normalizeChannel(String channel) {
        if (channel == null) return null;
        channel = channel.trim();
        if (!channel.startsWith("@") && !channel.startsWith("-100")) {
            channel = "@" + channel;
        }
        return channel;
    }
}