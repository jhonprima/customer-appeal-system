package com.council.appeals.job;

import com.council.appeals.internet.entity.InternetAppeal;
import com.council.appeals.internet.repo.InternetAppealRepository;
import com.council.appeals.intranet.entity.AppealStatus;
import com.council.appeals.intranet.entity.IntranetAppeal;
import com.council.appeals.intranet.repo.IntranetAppealRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * Runs on the "sync.cron" schedule (every 5 minutes in production,
 * see application.yml - shortened for demo, see README).
 *
 * Reads internet_db for appeals whose id is not yet present in
 * intranet_db, and copies them across with status = OPEN.
 *
 * Idempotency: the "not yet present" check (a set-difference on ids)
 * means running the job twice in a row - or twice concurrently on the
 * same data - never creates a duplicate row, because the second run
 * simply finds nothing new to copy. IntranetAppeal.id is not
 * auto-generated; it is explicitly set to the InternetAppeal's id,
 * which is what makes this check well-defined.
 */
@Component
public class SyncJob {

    private static final Logger log = LoggerFactory.getLogger(SyncJob.class);

    private final InternetAppealRepository internetAppealRepository;
    private final IntranetAppealRepository intranetAppealRepository;

    public SyncJob(InternetAppealRepository internetAppealRepository,
                    IntranetAppealRepository intranetAppealRepository) {
        this.internetAppealRepository = internetAppealRepository;
        this.intranetAppealRepository = intranetAppealRepository;
    }

    @Scheduled(cron = "${sync.cron}")
    public void syncNewAppeals() {
        List<InternetAppeal> allInternet = internetAppealRepository.findAll();
        Set<Long> existingIntranetIds = intranetAppealRepository.findAll().stream()
                .map(IntranetAppeal::getId)
                .collect(java.util.stream.Collectors.toSet());

        int copied = 0;
        for (InternetAppeal source : allInternet) {
            if (existingIntranetIds.contains(source.getId())) {
                continue; // already synced - this is what makes the job idempotent
            }
            IntranetAppeal copy = new IntranetAppeal();
            copy.setId(source.getId());
            copy.setCustomerName(source.getCustomerName());
            copy.setSubject(source.getSubject());
            copy.setMessage(source.getMessage());
            copy.setSubmittedAt(source.getSubmittedAt());
            copy.setStatus(AppealStatus.OPEN);
            copy.setLastUpdated(LocalDateTime.now());
            intranetAppealRepository.save(copy);
            copied++;
            log.info("SyncJob: copied appeal id={} ('{}') from internet_db to intranet_db as OPEN",
                    source.getId(), source.getSubject());
        }

        if (copied == 0) {
            log.info("SyncJob: no new appeals to copy");
        } else {
            log.info("SyncJob: finished, copied {} appeal(s)", copied);
        }
    }
}
