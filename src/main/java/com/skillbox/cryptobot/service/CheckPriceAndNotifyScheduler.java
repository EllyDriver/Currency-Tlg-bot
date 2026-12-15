package com.skillbox.cryptobot.service;

import com.skillbox.cryptobot.bot.CryptoBot;
import com.skillbox.cryptobot.configuration.NotificationConfig;
import com.skillbox.cryptobot.exception.ObtainingPriceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class CheckPriceAndNotifyScheduler {

    private final CryptoCurrencyService cryptoService;
    private final SubscriberService subscriberService;
    private final NotificationConfig notificationConfig;
    private final CryptoBot bot;

    @Scheduled(fixedRateString = "${binance.update.delay.value}", timeUnit = TimeUnit.MINUTES)
    public void checkPriceAndNotify() {
        try {
            cryptoService.refreshBitcoinPrice();
            BigDecimal targetPrice = BigDecimal.valueOf(cryptoService.getBitcoinPrice());
            OffsetDateTime now = OffsetDateTime.now();
            subscriberService.getSubscribersByPrice(targetPrice)
                    .stream()
                    .filter(subscriber -> {
                        if (subscriber.getLastNotifiedAt() == null) {
                            return true;
                        } else {
                            return !subscriber.getLastNotifiedAt().isAfter(
                                    now.minus(notificationConfig.value(), ChronoUnit.MINUTES));
                        }
                    })
                    .forEach(subscriber -> {
                        try {
                            bot.sendMessage(subscriber.getTlgId(),
                                    "It's time to buy, bitcoin price is " + targetPrice);
                            subscriberService.saveNotificationTime(subscriber.getTlgId(), now);
                        } catch (Exception e) {
                            log.error("Unable to send message to subscriber " + subscriber.getTlgId(), e);
                        }
                    });
        } catch (ObtainingPriceException e) {
            log.error(e.getMessage());
        }
    }
}
