package com.pokercircle.domain;

import java.time.LocalDateTime;

public abstract class Session {
    private int id;
    private Integer usrId; // nullable, mutually exclusive with grpId
    private Integer grpId; // nullable, mutually exclusive with usrId
    private SessionType sessionType;
    private String sessionStakes;
    private String sessionLocation;     // nullable
    private LocalDateTime sessionStartedAt;
    private LocalDateTime sessionEndedAt;   // nullable — null means session is still in progress
    private int buyInCents;
    private int cashOutCents;
    private String notes;               // nullable
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public Session(int id, Integer usrId, Integer grpId, SessionType sessionType, String sessionStakes, String sessionLocation, LocalDateTime sessionStartedAt, LocalDateTime sessionEndedAt, int buyInCents, int cashOutCents, String notes, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.usrId = usrId;
        this.grpId = grpId;
        this.sessionType = sessionType;
        this.sessionStakes = sessionStakes;
        this.sessionLocation = sessionLocation;
        this.sessionStartedAt = sessionStartedAt;
        this.sessionEndedAt = sessionEndedAt;
        this.buyInCents = buyInCents;
        this.cashOutCents = cashOutCents;
        this.notes = notes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }


    public int getId() {
        return id;
    }
    public Integer getUsrId() {
        return usrId;
    }
    public Integer getGrpId() {
        return grpId;
    }
    public void setId(int id) {
        this.id = id;
    }
    public void setUsrId(Integer usrId) {
        this.usrId = usrId;
    }
    public void setGrpId(Integer grpId) {
        this.grpId = grpId;
    }
    public SessionType getSessionType() {
        return sessionType;
    }
    public void setSessionType(SessionType sessionType) {
        this.sessionType = sessionType;
    }
    public String getSessionStakes() {
        return sessionStakes;
    }
    public void setSessionStakes(String sessionStakes) {
        this.sessionStakes = sessionStakes;
    }
    public String getSessionLocation() {
        return sessionLocation;
    }
    public void setSessionLocation(String sessionLocation) {
        this.sessionLocation = sessionLocation;
    }
    public LocalDateTime getSessionStartedAt() {
        return sessionStartedAt;
    }
    public void setSessionStartedAt(LocalDateTime sessionStartedAt) {
        this.sessionStartedAt = sessionStartedAt;
    }
    public LocalDateTime getSessionEndedAt() {
        return sessionEndedAt;
    }
    public void setSessionEndedAt(LocalDateTime sessionEndedAt) {
        this.sessionEndedAt = sessionEndedAt;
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
    public String getNotes() {
        return notes;
    }
    public void setNotes(String notes) {
        this.notes = notes;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    @Override
    public String toString() {
        return "Session [id=" + id + ", usrId=" + usrId + ", grpId=" + grpId + ", sessionType=" + sessionType + ", sessionStakes=" + sessionStakes
                + ", sessionLocation=" + sessionLocation + ", sessionStartedAt=" + sessionStartedAt
                + ", sessionEndedAt=" + sessionEndedAt + ", buyInCents=" + buyInCents + ", cashOutCents=" + cashOutCents + ", notes=" + notes + ", createdAt=" + createdAt
                + ", updatedAt=" + updatedAt + "]";
    }
}
