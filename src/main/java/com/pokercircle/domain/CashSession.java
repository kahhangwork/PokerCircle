package com.pokercircle.domain;

import java.time.LocalDateTime;

public class CashSession extends Session {


    // constructor chaining
    public CashSession(String sessionStakes, String sessionLocation, LocalDateTime sessionStartedAt, LocalDateTime sessionEndedAt, String notes, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this(0, null, null, sessionStakes, sessionLocation, sessionStartedAt, sessionEndedAt, 0, 0, notes, createdAt, updatedAt);
    }

    // overload constructor
    public CashSession(int id, Integer usrId, Integer grpId, String sessionStakes, String sessionLocation, LocalDateTime sessionStartedAt, LocalDateTime sessionEndedAt, int buyInCents, int cashOutCents, String notes, LocalDateTime createdAt, LocalDateTime updatedAt) {
        super(id, usrId, grpId, SessionType.CASH, sessionStakes, sessionLocation, sessionStartedAt, sessionEndedAt, buyInCents, cashOutCents, notes, createdAt, updatedAt);
    }

    @Override
    public String toString() {
        return "CashSession " + super.toString();
    }    
}
