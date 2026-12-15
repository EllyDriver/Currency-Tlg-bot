package com.skillbox.cryptobot.service;

import com.skillbox.cryptobot.client.BinanceClient;
import com.skillbox.cryptobot.exception.ObtainingPriceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicReference;

@Service
@Slf4j
@RequiredArgsConstructor
public class CryptoCurrencyService {
    private final AtomicReference<Double> price = new AtomicReference<>();
    private final BinanceClient client;

    public double getBitcoinPrice() {
        try {
            if (price.get() == null) {
                refreshBitcoinPrice();
            }
            return price.get();
        } catch (ObtainingPriceException e) {
            log.error(e.getMessage());
            throw new ObtainingPriceException(e.getMessage());
        }
    }

    public void refreshBitcoinPrice() {
        price.set(client.getBitcoinPrice());
    }
}
