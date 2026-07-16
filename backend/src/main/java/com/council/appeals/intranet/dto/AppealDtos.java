package com.council.appeals.intranet.dto;

import com.council.appeals.intranet.entity.AppealStatus;
import com.council.appeals.intranet.entity.IntranetAppeal;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public class AppealDtos {

    /** Row shown in the staff appeal list. */
    public record AppealSummary(
            Long id,
            String customerName,
            String subject,
            AppealStatus status,
            LocalDateTime lastUpdated
    ) {
        public static AppealSummary from(IntranetAppeal a) {
            return new AppealSummary(a.getId(), a.getCustomerName(), a.getSubject(), a.getStatus(), a.getLastUpdated());
        }
    }

    /** Full detail view for a single appeal. */
    public record AppealDetail(
            Long id,
            String customerName,
            String subject,
            String message,
            LocalDateTime submittedAt,
            AppealStatus status,
            String officerResponse,
            LocalDateTime respondedAt,
            LocalDateTime closedAt,
            String closeReason
    ) {
        public static AppealDetail from(IntranetAppeal a) {
            return new AppealDetail(a.getId(), a.getCustomerName(), a.getSubject(), a.getMessage(),
                    a.getSubmittedAt(), a.getStatus(), a.getOfficerResponse(), a.getRespondedAt(),
                    a.getClosedAt(), a.getCloseReason());
        }
    }

    /** Body of POST /appeals (public submission). */
    public record NewAppealRequest(
            @NotBlank String customerName,
            @NotBlank String subject,
            @NotBlank String message
    ) {}

    /** Body of POST /api/appeals/{id}/respond. */
    public record RespondRequest(
            @NotBlank String response
    ) {}
}
