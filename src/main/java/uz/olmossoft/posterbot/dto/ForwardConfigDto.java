package uz.olmossoft.posterbot.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import uz.olmossoft.posterbot.domain.ForwardConfig;
import uz.olmossoft.posterbot.domain.ForwardConfig.PatternType;
import lombok.Getter;
import lombok.Setter;

public class ForwardConfigDto {
    @Getter
    @Setter
    public static class Request {
        @NotBlank(message = "sourceChannel bo'sh bo'lmasin")
        private String sourceChannel;

        @NotBlank(message = "targetChannel bo'sh bo'lmasin")
        private String targetChannel;

        @Min(0)
        @Max(500)
        private double markupPercent = 20.0;

        @NotNull
        private PatternType patternType;

        // patternType = CUSTOM bo'lsa, shu majburiy
        private String customPattern;

        private String headerText;
        private String footerText;
    }

    @Getter
    @Setter
    @Builder
    public static class Response {
        private String id;
        private String sourceChannel;
        private String targetChannel;
        private double markupPercent;
        private PatternType patternType;
        private String customPattern;
        private String headerText;
        private String footerText;
        private boolean isActive;
        private Long lastProcessedMessageId;

        public static Response from(ForwardConfig c) {
            return Response.builder()
                    .id(c.getId())
                    .sourceChannel(c.getSourceChannel())
                    .targetChannel(c.getTargetChannel())
                    .markupPercent(c.getMarkupPercent())
                    .patternType(c.getPatternType())
                    .customPattern(c.getCustomPattern())
                    .headerText(c.getHeaderText())
                    .footerText(c.getFooterText())
                    .isActive(c.isActive())
                    .lastProcessedMessageId(c.getLastProcessedMessageId())
                    .build();
        }
    }
}


