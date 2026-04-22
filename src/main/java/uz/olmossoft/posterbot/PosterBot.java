package uz.olmossoft.posterbot;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import uz.olmossoft.posterbot.domain.AppUser;
import uz.olmossoft.posterbot.dto.ForwardConfigDto;
import uz.olmossoft.posterbot.repository.AppUserRepository;
import uz.olmossoft.posterbot.service.ForwardConfigService;

import java.util.List;

/**
 * TelegramBotHandler — foydalanuvchilar bot orqali yuboradigan buyruqlarni qabul qiladi.
 *
 * Buyruqlar:
 *   /start           — botni ishga tushirish, ro'yxatdan o'tish
 *   /list            — o'z configlarini ko'rish
 *   /activate <id>   — configni faollashtirish
 *   /deactivate <id> — configni o'chirish
 *   /delete <id>     — configni o'chirish
 *   /help            — yordam
 *
 * Config yaratish uchun foydalanuvchi Web Dashboard ishlatadi.
 * Yoki botda step-by-step dialog (ConversationService orqali — kengaytirish mumkin).
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class PosterBot implements LongPollingSingleThreadUpdateConsumer {

    private final OkHttpTelegramClient telegramClient;
    private final AppUserRepository userRepo;
    private final ForwardConfigService configService;

    @Override
    public void consume(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            handleMessage(update);
        }
    }

    private void handleMessage(Update update) {
        Long chatId = update.getMessage().getChatId();
        Long userId = update.getMessage().getFrom().getId();
        String text = update.getMessage().getText().trim();

        // Ro'yxatdan o'tish (agar yangi foydalanuvchi bo'lsa)
        ensureUserRegistered(update);

        String response;

        if (text.equals("/start")) {
            response = handleStart(update);
        } else if (text.equals("/list")) {
            response = handleList(userId);
        } else if (text.startsWith("/activate ")) {
            response = handleToggle(userId, text.substring(10).trim(), true);
        } else if (text.startsWith("/deactivate ")) {
            response = handleToggle(userId, text.substring(12).trim(), false);
        } else if (text.startsWith("/delete ")) {
            response = handleDelete(userId, text.substring(8).trim());
        } else if (text.equals("/help")) {
            response = helpText();
        } else {
            response = "Noma'lum buyruq. /help ni bosing.";
        }

        sendMessage(chatId, response);
    }

    private String handleStart(Update update) {
        var from = update.getMessage().getFrom();
        return """
            Salom, <b>%s</b>! 👋
            
            Bu bot Telegram kanallaringizdan postlarni avtomatik ravishda narxga markup qo'shib boshqa kanalga yuboradi.
            
            <b>Buyruqlar:</b>
            /list — configlaringizni ko'rish
            /activate &lt;id&gt; — configni yoqish
            /deactivate &lt;id&gt; — configni o'chirish
            /delete &lt;id&gt; — configni o'chirish
            /help — yordam
            
            Config yaratish uchun <b>Web Dashboard</b>ga kiring.
            """.formatted(from.getFirstName());
    }

    private String handleList(Long userId) {
        List<ForwardConfigDto.Response> configs = configService.getUserConfigs(userId);

        if (configs.isEmpty()) {
            return "Sizda hali config yo'q. Web Dashboard orqali yarating.";
        }

        StringBuilder sb = new StringBuilder("<b>Sizning configlaringiz:</b>\n\n");

        for (ForwardConfigDto.Response c : configs) {
            sb.append(c.isActive() ? "🟢" : "🔴")
                    .append(" <code>").append(c.getId().toString(), 0, 8).append("...</code>\n")
                    .append("  ").append(c.getSourceChannel())
                    .append(" → ").append(c.getTargetChannel()).append("\n")
                    .append("  Markup: +").append(c.getMarkupPercent()).append("%\n")
                    .append("  Pattern: ").append(c.getPatternType()).append("\n\n");
        }

        sb.append("Aktivlashtirish: /activate &lt;id-ning birinchi 8 belgisi&gt;");
        return sb.toString();
    }

    private String handleToggle(Long userId, String shortId, boolean activate) {
        try {
            List<ForwardConfigDto.Response> configs = configService.getUserConfigs(userId);
            ForwardConfigDto.Response match = configs.stream()
                    .filter(c -> c.getId().toString().startsWith(shortId))
                    .findFirst()
                    .orElse(null);

            if (match == null) {
                return "Config topilmadi: " + shortId;
            }

            configService.toggleActive(userId, match.getId(), activate);
            return (activate ? "✅ Config yoqildi" : "⏹ Config o'chirildi") + ": " + match.getSourceChannel();

        } catch (Exception e) {
            return "Xatolik: " + e.getMessage();
        }
    }

    private String handleDelete(Long userId, String shortId) {
        try {
            List<ForwardConfigDto.Response> configs = configService.getUserConfigs(userId);
            ForwardConfigDto.Response match = configs.stream()
                    .filter(c -> c.getId().toString().startsWith(shortId))
                    .findFirst()
                    .orElse(null);

            if (match == null) return "Config topilmadi: " + shortId;

            configService.delete(userId, match.getId());
            return "🗑 Config o'chirildi: " + match.getSourceChannel();

        } catch (Exception e) {
            return "Xatolik: " + e.getMessage();
        }
    }

    private void ensureUserRegistered(Update update) {
        var from = update.getMessage().getFrom();
        if (!userRepo.existsByTelegramId(from.getId())) {
            AppUser newUser = AppUser.builder()
                    .telegramId(from.getId())
                    .username(from.getUserName())
                    .firstName(from.getFirstName())
                    .lastName(from.getLastName())
                    .planType(AppUser.PlanType.FREE)
                    .build();
            userRepo.save(newUser);
            log.info("Yangi foydalanuvchi ro'yxatdan o'tdi: @{} ({})", from.getUserName(), from.getId());
        }
    }

    private void sendMessage(Long chatId, String text) {
        try {
            telegramClient.execute(
                    SendMessage.builder()
                            .chatId(chatId.toString())
                            .text(text)
                            .parseMode("HTML")
                            .build()
            );
        } catch (Exception e) {
            log.error("Xabar yuborishda xatolik: {}", e.getMessage());
        }
    }

    private String helpText() {
        return """
            <b>Buyruqlar:</b>
            
            /start — botni qayta ishga tushirish
            /list — barcha configlaringiz
            /activate &lt;id&gt; — config yoqish
            /deactivate &lt;id&gt; — config o'chirish (lekin saqlanadi)
            /delete &lt;id&gt; — configni butunlay o'chirish
            /help — shu yordam
            
            <b>Config yaratish:</b>
            Web Dashboard orqali config yarating, keyin /list orqali ID sini topib aktivlashtiring.
            """;
    }
}
