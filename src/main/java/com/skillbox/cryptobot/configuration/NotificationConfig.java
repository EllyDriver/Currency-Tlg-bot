package com.skillbox.cryptobot.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "telegram.bot.notify.delay")
public record NotificationConfig(
        Long value
) {
}
