package com.HackSih.HealthBot.repository;

import com.HackSih.HealthBot.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message, Long> {
   
}
