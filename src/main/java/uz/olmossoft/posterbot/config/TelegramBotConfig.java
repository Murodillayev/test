package uz.olmossoft.posterbot.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
import uz.olmossoft.posterbot.PosterBot;

@Configuration
class TelegramBotConfig {

    @Value("${telegram.bot.token}")
    private String botToken;

    @Value("${telegram.bot.username}")
    private String botUsername;

    @Bean
    public OkHttpTelegramClient telegramClient() {
        return new OkHttpTelegramClient(botToken);
    }

    @Bean
    public SpringLongPollingBot longPollingBot(PosterBot bot) {
        return new SpringLongPollingBot() {
            @Override
            public String getBotToken() {
                return botToken;
            }
            @Override
            public LongPollingUpdateConsumer getUpdatesConsumer() {
                return bot;
            }
        };
    }
}
