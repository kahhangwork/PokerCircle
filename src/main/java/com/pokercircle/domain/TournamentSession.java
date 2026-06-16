package com.pokercircle.domain;

import java.time.LocalDateTime;

public class TournamentSession extends Session {
    private int buyInCents;
    private int rebuyCounts;
    private int cashOutCents;
    private int entrants;
    private int ranking;

    public TournamentSession(String sessionStakes, String sessionLocation, LocalDateTime sessionStartedAt, LocalDateTime sessionEndedAt, String notes, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this(0, null, null, sessionStakes, sessionLocation, sessionStartedAt, sessionEndedAt, notes, createdAt, updatedAt, 0, 0, 0, 0, 0);
    }


    public TournamentSession(int id, Integer usrId, Integer grpId, String sessionStakes, String sessionLocation,
            LocalDateTime sessionStartedAt, LocalDateTime sessionEndedAt, String notes, LocalDateTime createdAt,
            LocalDateTime updatedAt, int buyInCents, int rebuyCounts, int cashOutCents, int entrants, int ranking) {
        super(id, usrId, grpId, SessionType.TOURNAMENT, sessionStakes, sessionLocation, sessionStartedAt, sessionEndedAt, notes, createdAt,
                updatedAt);                
        this.buyInCents = buyInCents;
        this.rebuyCounts = rebuyCounts;
        this.cashOutCents = cashOutCents;
        this.entrants = entrants;
        this.ranking = ranking;
    }

    public int getBuyInCents() {
        return buyInCents;
    }

    public void setBuyInCents(int buyInCents) {
        this.buyInCents = buyInCents;
    }

    public int getRebuyCounts() {
        return rebuyCounts;
    }

    public void setRebuyCounts(int rebuyCounts) {
        this.rebuyCounts = rebuyCounts;
    }

    public int getCashOutCents() {
        return cashOutCents;
    }

    public void setCashOutCents(int cashOutCents) {
        this.cashOutCents = cashOutCents;
    }

    public int getEntrants() {
        return entrants;
    }

    public void setEntrants(int entrants) {
        this.entrants = entrants;
    }

    public int getRanking() {
        return ranking;
    }

    public void setRanking(int ranking) {
        this.ranking = ranking;
    }

    @Override
    public String toString() {
        return "TournamentSession [buyInCents=" + buyInCents + ", rebuyCounts=" + rebuyCounts + ", cashOutCents=" + cashOutCents
                + ", entrants=" + entrants + ", ranking=" + ranking + "]";
    }
}
