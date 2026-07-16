package com.council.appeals.intranet.entity;

/**
 * OPEN              -> synced from internet_db, nobody has replied yet.
 * AWAITING_CUSTOMER -> an officer has responded, waiting on the customer.
 * CLOSED            -> either auto-closed (7 days silence) or otherwise
 *                       finalised.
 */
public enum AppealStatus {
    OPEN,
    AWAITING_CUSTOMER,
    CLOSED
}
