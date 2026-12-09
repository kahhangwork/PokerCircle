package com.pokercircle.service;

import java.util.List;
import com.pokercircle.domain.Session;
import com.pokercircle.domain.CashSession;
import com.pokercircle.dao.DaoException;
import com.pokercircle.dao.SessionDao;
import com.pokercircle.dao.SessionDaoImpl;

public class PersonalSessionService {
    private SessionDao sessionDao;

    // CONSTRUCTORS
    public PersonalSessionService() {
        this.sessionDao = new SessionDaoImpl();
    }

    // CRUD Services
    public Session createSession(Session session) {
        try {
            return sessionDao.create(session);
        } catch (DaoException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public Session getSession(Integer id) {
        try {
            return sessionDao.read(id);
        } catch (DaoException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public List<Session> getAllSessions() {
        try {
            return sessionDao.readAll();
        } catch (DaoException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public List<Session> getSessionsByUser(Integer userId) {
        try {
            return sessionDao.readByUser(userId);
        } catch (DaoException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public boolean updateSession(Session session) {
        try {
            return sessionDao.update(session) > 0;
        } catch (DaoException ex) {
            ex.printStackTrace();
        }
        return false;
    }

    public boolean deleteSession(Integer id) {
        try {
            return sessionDao.delete(id) > 0;
        } catch (DaoException ex) {
            ex.printStackTrace();
        }
        return false;
    }

    // Analytics Methods
    public int getNetResult(CashSession session) {
        // Assuming CashSession has methods to get cash out and buy-in cents
        int cashOut = session.getCashOutCents();
        int buyIn = session.getBuyInCents();
        return cashOut - buyIn;
    }

    public int getTotalNetResult (Integer userId) {
        List<Session> sessions = getSessionsByUser(userId);
        int total = 0;
        for (Session session : sessions) {
            if (session instanceof CashSession) {
                total += getNetResult((CashSession) session);
            }
        }
        return total;
    }

    public double getWinRate(Integer userId) {
        List<Session> sessions = getSessionsByUser(userId);
        int sessionCount = 0;
        int wins = 0;
        for (Session session : sessions) {
            sessionCount++;
            if (session instanceof CashSession && getNetResult((CashSession) session) > 0) {
                wins++;
            }
        }
        return (double) wins / sessionCount * 100;
    }

    public double getAverageSessionLengthMinutes(Integer userId) {
        List <Session> sessions = getSessionsByUser(userId);
        long totalMinutes = 0;
        int sessionCount = 0;
        for (Session session : sessions) {
            sessionCount++;
            long minutes = java.time.Duration.between(session.getSessionStartedAt(), session.getSessionEndedAt()).toMinutes();
            totalMinutes = totalMinutes + minutes;
        }
        return (double) totalMinutes / sessionCount;
    }

    public double getHourlyRateCents(Integer userId) {
        List <Session> sessions = getSessionsByUser(userId);
        int totalNetResult = getTotalNetResult(userId);

        long totalMinutes = 0;
        for (Session session : sessions) {
            long minutes = java.time.Duration.between(session.getSessionStartedAt(), session.getSessionEndedAt()).toMinutes();
            totalMinutes = totalMinutes + minutes;
        }

        double totalHours = totalMinutes / 60.0;

        return (double) totalNetResult / totalHours;
    }


}
