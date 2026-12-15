package com.skillbox.cryptobot.service;

import com.skillbox.cryptobot.entity.Subscriber;
import com.skillbox.cryptobot.repository.SubscriberRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubscriberService {
    private final SubscriberRepo repository;

    @Transactional
    public void saveNew(Long tlgId) {
        Subscriber subscriber = repository.findByTlgId(tlgId).orElse(null);
        if (subscriber != null) {
            log.info(">>>>>>>> Subscriber with id {} already exists", tlgId);
            return;
        }
        log.info(">>>>>>>> Saving subscriber: {}", tlgId);
        Subscriber newSubscriber = new Subscriber();
        newSubscriber.setTlgId(tlgId);
        newSubscriber.setCreatedAt(OffsetDateTime.now());
        repository.save(newSubscriber);

        Subscriber addedSubscriber = repository.findByTlgId(tlgId)
                .orElseThrow(() -> new RuntimeException("Subscriber with id " + tlgId + " not found"));
        log.info(">>>>>>>> Saved new subscriber: {}, {}, {}, {}",
                addedSubscriber.getId(), addedSubscriber.getTlgId(),
                addedSubscriber.getPrice(), addedSubscriber.getCreatedAt());
    }

    @Transactional
    public BigDecimal setNewPrice(Long tlgId, BigDecimal price) {
        Subscriber subscriber = repository.findByTlgId(tlgId)
                .orElseThrow(() -> new RuntimeException("Subscriber with id " + tlgId + " not found"));
        subscriber.setPrice(price);
        repository.save(subscriber);
        log.info(">>>>>>>> Set price for subscriber: {}, {}", subscriber.getTlgId(),
                subscriber.getPrice());
        return subscriber.getPrice();
    }

    @Transactional(readOnly = true)
    public BigDecimal getSubscription(Long tlgId) {
        Subscriber subscriber = repository.findByTlgId(tlgId)
                .orElseThrow(() -> new RuntimeException("Subscriber with id " + tlgId + " not found"));
        log.info(">>>>>>>> Get subscriber's price: {}", subscriber.getPrice());
        return subscriber.getPrice();
    }

    @Transactional
    public Boolean deleteSubscription(Long tlgId) {
        // returns TRUE if subscription was deleted, FALSE if subscription didn't exist
        Subscriber subscriber = repository.findByTlgId(tlgId)
                .orElseThrow(() -> new RuntimeException("Subscriber with id " + tlgId + " not found"));
        log.info(">>>>>>>> Delete subscriber's price: {}", subscriber.getPrice());
        if (subscriber.getPrice() == null) {
            return false;
        }
        subscriber.setPrice(null);
        repository.save(subscriber);
        return true;
    }

    @Transactional(readOnly = true)
    public List<Subscriber> getSubscribersByPrice(BigDecimal price) {
        log.info(">>>>>>>> Get all subscribers with price greater than: {}", price);
        return repository.findAllByPriceGreaterThan(price);
    }

    @Transactional
    public void saveNotificationTime(Long tlgId, OffsetDateTime time) {
        Subscriber subscriber = repository.findByTlgId(tlgId)
                .orElseThrow(() -> new RuntimeException("Subscriber with id " + tlgId + " not found"));
        log.info(">>>>>>>> Save 'last notified at' for subscriber ", subscriber.getTlgId());
        subscriber.setLastNotifiedAt(time);
        repository.save(subscriber);
    }
}
