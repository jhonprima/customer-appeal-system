package com.council.appeals.intranet.repo;

import com.council.appeals.intranet.entity.AppealStatus;
import com.council.appeals.intranet.entity.IntranetAppeal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface IntranetAppealRepository extends JpaRepository<IntranetAppeal, Long> {

    /** Used by AutoCloseJob to find candidates for closing. */
    List<IntranetAppeal> findByStatusAndRespondedAtBefore(AppealStatus status, LocalDateTime cutoff);
}
