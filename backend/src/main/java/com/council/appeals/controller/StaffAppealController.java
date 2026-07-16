package com.council.appeals.controller;

import com.council.appeals.intranet.dto.AppealDtos.*;
import com.council.appeals.intranet.entity.AppealStatus;
import com.council.appeals.intranet.entity.IntranetAppeal;
import com.council.appeals.intranet.repo.IntranetAppealRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * Staff intranet API. Everything here reads/writes intranet_db only -
 * it never touches internet_db directly (that link is SyncJob's job).
 */
@RestController
@RequestMapping("/api/appeals")
public class StaffAppealController {

    private final IntranetAppealRepository intranetAppealRepository;

    public StaffAppealController(IntranetAppealRepository intranetAppealRepository) {
        this.intranetAppealRepository = intranetAppealRepository;
    }

    @GetMapping
    public List<AppealSummary> list() {
        return intranetAppealRepository.findAll().stream()
                .sorted(Comparator.comparing(IntranetAppeal::getLastUpdated).reversed())
                .map(AppealSummary::from)
                .toList();
    }

    @GetMapping("/{id}")
    public AppealDetail get(@PathVariable Long id) {
        return AppealDetail.from(find(id));
    }

    @PostMapping("/{id}/respond")
    public AppealDetail respond(@PathVariable Long id, @Valid @RequestBody RespondRequest request) {
        IntranetAppeal appeal = find(id);
        if (appeal.getStatus() == AppealStatus.CLOSED) {
            throw new ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT, "Appeal is already closed");
        }
        LocalDateTime now = LocalDateTime.now();
        appeal.setOfficerResponse(request.response());
        appeal.setRespondedAt(now);
        appeal.setStatus(AppealStatus.AWAITING_CUSTOMER);
        appeal.setLastUpdated(now);
        return AppealDetail.from(intranetAppealRepository.save(appeal));
    }

    private IntranetAppeal find(Long id) {
        return intranetAppealRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND, "Appeal " + id + " not found"));
    }
}
