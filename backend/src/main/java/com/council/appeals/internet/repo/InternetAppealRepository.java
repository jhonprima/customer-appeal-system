package com.council.appeals.internet.repo;

import com.council.appeals.internet.entity.InternetAppeal;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InternetAppealRepository extends JpaRepository<InternetAppeal, Long> {
}
