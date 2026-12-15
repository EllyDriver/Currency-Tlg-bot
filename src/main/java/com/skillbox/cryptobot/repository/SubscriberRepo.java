package com.skillbox.cryptobot.repository;

import com.skillbox.cryptobot.entity.Subscriber;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SubscriberRepo extends JpaRepository<Subscriber, UUID> {
    Optional<Subscriber> findByTlgId(Long tlgId);
    List<Subscriber> findAllByPriceGreaterThan(BigDecimal price);
}
