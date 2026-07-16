package com.council.appeals.controller;

import com.council.appeals.internet.entity.InternetAppeal;
import com.council.appeals.internet.repo.InternetAppealRepository;
import com.council.appeals.intranet.dto.AppealDtos.NewAppealRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Public-facing submission endpoint. This is the ONLY endpoint that writes
 * to internet_db. Staff never see the appeal here - it shows up on the
 * intranet only after SyncJob copies it across (up to 5 minutes later,
 * by design - see FUNCTIONAL.md / TECHNICAL.md).
 */
@RestController
public class AppealSubmissionController {

    private final InternetAppealRepository internetAppealRepository;

    public AppealSubmissionController(InternetAppealRepository internetAppealRepository) {
        this.internetAppealRepository = internetAppealRepository;
    }

    @PostMapping("/appeals")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> submit(@Valid @RequestBody NewAppealRequest request) {
        InternetAppeal appeal = new InternetAppeal(
                request.customerName(),
                request.subject(),
                request.message(),
                LocalDateTime.now()
        );
        appeal = internetAppealRepository.save(appeal);
        return Map.of(
                "id", appeal.getId(),
                "message", "Appeal received. Staff will pick it up shortly."
        );
    }
}
