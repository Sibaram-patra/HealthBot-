package com.HackSih.HealthBot.repository;

import com.HackSih.HealthBot.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
   User findByPhoneNumber(String phoneNumber);
}
