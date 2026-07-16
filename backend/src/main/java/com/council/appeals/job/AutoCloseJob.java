package com.council.appeals.job;

import com.council.appeals.intranet.entity.AppealStatus;
import com.council.appeals.intranet.entity.IntranetAppeal;
import com.council.appeals.intranet.repo.IntranetAppealRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Runs on the "autoclose.cron" schedule (daily in production; every
 * 1 minute for demo purposes, see README).
 *
 * Scans intranet_db for appeals with status = AWAITING_CUSTOMER whose
 * respondedAt is older than the reply window (default 7 days,
 * "autoclose.reply-window-days"), and closes them.
 *
 * Only AWAITING_CUSTOMER rows are ever touched - OPEN appeals (nobody
 * has replied yet, so the clock hasn't started) and already-CLOSED
 * appeals are never selected by the query, so this job cannot
 * accidentally close the wrong appeal or re-close one that's already
 * closed.
 */
@Component
public class AutoCloseJob {

    private static final Logger log = LoggerFactory.getLogger(AutoCloseJob.class);
    private static final String CLOSE_REASON = "auto-closed: no customer reply";

    private final IntranetAppealRepository intranetAppealRepository;
    private final int replyWindowDays;

    public AutoCloseJob(IntranetAppealRepository intranetAppealRepository,
                         @Value("${autoclose.reply-window-days}") int replyWindowDays) {
        this.intranetAppealRepository = intranetAppealRepository;
        this.replyWindowDays = replyWindowDays;
    }

    @Scheduled(cron = "${autoclose.cron}")
    public void autoCloseStaleAppeals() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(replyWindowDays);
        List<IntranetAppeal> candidates =
                intranetAppealRepository.findByStatusAndRespondedAtBefore(AppealStatus.AWAITING_CUSTOMER, cutoff);

        for (IntranetAppeal appeal : candidates) {
            appeal.setStatus(AppealStatus.CLOSED);
            appeal.setClosedAt(LocalDateTime.now());
            appeal.setCloseReason(CLOSE_REASON);
            appeal.setLastUpdated(LocalDateTime.now());
            intranetAppealRepository.save(appeal);
            log.info("AutoCloseJob: closed appeal id={} ('{}'), respondedAt={} is older than {} day(s)",
                    appeal.getId(), appeal.getSubject(), appeal.getRespondedAt(), replyWindowDays);
        }

        if (candidates.isEmpty()) {
            log.info("AutoCloseJob: no appeals to close");
        } else {
            log.info("AutoCloseJob: finished, closed {} appeal(s)", candidates.size());
        }
    }
}
