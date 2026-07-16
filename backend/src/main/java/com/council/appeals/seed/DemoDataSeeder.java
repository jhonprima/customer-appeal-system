package com.council.appeals.seed;

import com.council.appeals.internet.entity.InternetAppeal;
import com.council.appeals.internet.repo.InternetAppealRepository;
import com.council.appeals.intranet.entity.AppealStatus;
import com.council.appeals.intranet.entity.IntranetAppeal;
import com.council.appeals.intranet.repo.IntranetAppealRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * DEMO ONLY. Seeds both databases directly (bypassing the normal
 * submit -> sync -> respond flow) so the app is interesting to look at
 * immediately on startup, without waiting for real cron intervals.
 *
 * Six appeals, chosen to exercise every state the jobs care about:
 *   1) internet_db only, just submitted        -> SyncJob should pick this up
 *   2) internet_db only, submitted 1h ago       -> SyncJob should pick this up
 *   3) synced, OPEN, no reply yet               -> neither job should touch it
 *   4) synced, AWAITING_CUSTOMER, replied 2d ago  -> too recent, must stay open
 *   5) synced, AWAITING_CUSTOMER, replied 10d ago -> AutoCloseJob should close it
 *   6) synced, already CLOSED (auto-closed earlier) -> must not be touched again
 */
@Component
public class DemoDataSeeder implements ApplicationRunner {

    private final InternetAppealRepository internetAppealRepository;
    private final IntranetAppealRepository intranetAppealRepository;

    public DemoDataSeeder(InternetAppealRepository internetAppealRepository,
                           IntranetAppealRepository intranetAppealRepository) {
        this.internetAppealRepository = internetAppealRepository;
        this.intranetAppealRepository = intranetAppealRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        LocalDateTime now = LocalDateTime.now();

        // 1) not yet synced, just now
        internetAppealRepository.save(new InternetAppeal(
                "Budi Santoso", "Parking fine dispute - wrong plate recorded",
                "The fine references plate B 1234 XY, which is not my car.", now));

        // 2) not yet synced, 1h ago
        internetAppealRepository.save(new InternetAppeal(
                "Siti Aminah", "Late payment penalty appeal",
                "I paid on time but the portal shows a late fee.", now.minusHours(1)));

        // 3) synced, OPEN
        InternetAppeal src3 = internetAppealRepository.save(new InternetAppeal(
                "John Tanaka", "Noise complaint fine appeal",
                "The inspector visited at a time we were not home.", now.minusDays(1)));
        syncOne(src3, AppealStatus.OPEN, null, null, null, now.minusDays(1));

        // 4) synced, AWAITING_CUSTOMER, responded 2 days ago -> must stay open
        InternetAppeal src4 = internetAppealRepository.save(new InternetAppeal(
                "Maria Gonzales", "Waste collection fee dispute",
                "I was charged for a bin size I do not have.", now.minusDays(4)));
        syncOne(src4, AppealStatus.AWAITING_CUSTOMER,
                "We have requested a photo of your current bin. Please reply within 7 days.",
                now.minusDays(2), null, now.minusDays(2));

        // 5) synced, AWAITING_CUSTOMER, responded 10 days ago -> should auto-close on next run
        InternetAppeal src5 = internetAppealRepository.save(new InternetAppeal(
                "Ahmad Fauzi", "Business permit fine appeal",
                "I believe the permit renewal was submitted before the deadline.", now.minusDays(20)));
        syncOne(src5, AppealStatus.AWAITING_CUSTOMER,
                "Please provide your permit renewal receipt within 7 days.",
                now.minusDays(10), null, now.minusDays(10));

        // 6) synced, already CLOSED previously
        InternetAppeal src6 = internetAppealRepository.save(new InternetAppeal(
                "Diana Putri", "Property tax fine appeal",
                "The valuation used seems outdated.", now.minusDays(30)));
        syncOne(src6, AppealStatus.CLOSED,
                "Please send the updated valuation certificate within 7 days.",
                now.minusDays(15), now.minusDays(8), now.minusDays(8));
    }

    private void syncOne(InternetAppeal source, AppealStatus status, String officerResponse,
                          LocalDateTime respondedAt, LocalDateTime closedAt, LocalDateTime lastUpdated) {
        IntranetAppeal copy = new IntranetAppeal();
        copy.setId(source.getId());
        copy.setCustomerName(source.getCustomerName());
        copy.setSubject(source.getSubject());
        copy.setMessage(source.getMessage());
        copy.setSubmittedAt(source.getSubmittedAt());
        copy.setStatus(status);
        copy.setOfficerResponse(officerResponse);
        copy.setRespondedAt(respondedAt);
        copy.setClosedAt(closedAt);
        copy.setCloseReason(status == AppealStatus.CLOSED ? "auto-closed: no customer reply" : null);
        copy.setLastUpdated(lastUpdated);
        intranetAppealRepository.save(copy);
    }
}
