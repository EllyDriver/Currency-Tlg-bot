package com.skillbox.cryptobot.bot.command;

import com.skillbox.cryptobot.service.SubscriberService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.extensions.bots.commandbot.commands.IBotCommand;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.bots.AbsSender;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Обработка команды подписки на курс валюты
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class SubscribeCommand implements IBotCommand {

    private final GetPriceCommand getPriceCommand;
    private final SubscriberService service;

    private static final Pattern PRICE_PATTERN =
            Pattern.compile("^\\d+(\\.\\d{1,8})?$");

    @Override
    public String getCommandIdentifier() {
        return "subscribe";
    }

    @Override
    public String getDescription() {
        return "Sets notifications for subscriber on specific bitcoin price";
    }

    @Override
    public void processMessage(AbsSender absSender, Message message, String[] arguments) {
        getPriceCommand.processMessage(absSender, message, arguments);
        BigDecimal price = parsePrice(String.join(" ", arguments));
        SendMessage answer = new SendMessage();
        answer.setChatId(message.getChatId());
        if (price != null) {
            service.setNewPrice(message.getFrom().getId(), price);
            answer.setText("New subscription for bitcoin price %s has been set successfully!"
                    .formatted(price));
        } else {
            answer.setText("Incorrect price format! Example: /subscribe 43200,12345");
        }
        try {
            absSender.execute(answer);
        } catch (TelegramApiException e) {
            log.error("Error occurred in /subscribe command", e);
        }
    }

    private BigDecimal parsePrice(String bitcoinPrice) {
        if (bitcoinPrice == null) {
            return null;
        }
        String normalized = bitcoinPrice.trim()
                .replace(" ", "")
                .replace(',', '.');
        if (PRICE_PATTERN.matcher(normalized).matches()) {
            return new BigDecimal(normalized);
        } else {
            log.error("Error occurred while parsing bitcoin price: {}", bitcoinPrice);
            return null;
        }
    }
}