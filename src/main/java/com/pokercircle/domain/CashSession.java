package com.pokercircle.domain;

import java.time.LocalDateTime;

public class CashSession extends Session {
    private int buyInCents;
    private int cashOutCents;

    // constructor chaining
    public CashSession(String sessionStakes, String sessionLocation, LocalDateTime sessionStartedAt, LocalDateTime sessionEndedAt, String notes, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this(0, null, null, sessionStakes, sessionLocation, sessionStartedAt, sessionEndedAt, notes, createdAt, updatedAt, 0, 0);
    }

    // overload constructor
    public CashSession(int id, Integer usrId, Integer grpId, String sessionStakes, String sessionLocation, LocalDateTime sessionStartedAt, LocalDateTime sessionEndedAt, String notes, LocalDateTime createdAt, LocalDateTime updatedAt, int buyInCents, int cashOutCents) {
        super(id, usrId, grpId, SessionType.CASH, sessionStakes, sessionLocation, sessionStartedAt, sessionEndedAt, notes, createdAt, updatedAt);
        this.buyInCents = buyInCents;
        this.cashOutCents = cashOutCents;
    }

    public int getBuyInCents() {
        return buyInCents;
    }

    public void setBuyInCents(int buyInCents) {
        this.buyInCents = buyInCents;
    }

    public int getCashOutCents() {
        return cashOutCents;
    }

    public void setCashOutCents(int cashOutCents) {
        this.cashOutCents = cashOutCents;
    }

    @Override
    public String toString() {
        return "CashSession [buyInCents=" + buyInCents + ", cashOutCents=" + cashOutCents + "]";
    }    
}
