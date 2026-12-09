package com.pokercircle.service;

import java.util.List;
import com.pokercircle.dao.DaoException;
import com.pokercircle.dao.SessionDao;
import com.pokercircle.dao.SessionDaoImpl;
import com.pokercircle.domain.Session;

public class GroupSessionService {
    private SessionDao groupSessionDao;
    private GroupSessionTxnService groupSessionTxnService;

    // CONSTRUCTORS
    public GroupSessionService() {
        this.groupSessionDao = new SessionDaoImpl();
        this.groupSessionTxnService = new GroupSessionTxnService();
    }
    
    // CRUD Services
    public Session createSession(Session session) {
        try {
            return groupSessionDao.create(session);
        } catch (DaoException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public Session getSession(Integer id) {
        try {
            return groupSessionDao.read(id);
        } catch (DaoException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public List<Session> getAllSessions() {
        try {
            return groupSessionDao.readAll();
        } catch (DaoException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public List<Session> getAllSessionsByGroup(Integer grpId) {
        try {
            return groupSessionDao.readByGroup(grpId);
        } catch (DaoException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public boolean updateSession(Session session) {
        try {
            return groupSessionDao.update(session) > 0;
        } catch (DaoException ex) {
            ex.printStackTrace();
        }
        return false;
    }

    public boolean deleteSession(Integer id) {
        try {
            return groupSessionDao.delete(id) > 0;
        } catch (DaoException ex) {
            ex.printStackTrace();
        }
        return false;
    }


    // Logic Services
    public boolean validateSession(Integer sessionId) {
        int netTotal = groupSessionTxnService.getNetTotal(sessionId);
        if (netTotal != 0) {
            System.out.println("Validation failed: session does not sum to zero. Net total: " + netTotal);
            return false;
        }
        return true;
    }
}
