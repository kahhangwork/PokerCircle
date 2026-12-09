package com.pokercircle.dao;

import com.pokercircle.domain.Session;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// In-memory stub implementation of SessionDao for testing purposes
public class SessionDaoStub implements SessionDao {
    private Map<Integer, Session> ds = new HashMap<>();
    private int nextId;

    public SessionDaoStub() {
        ds = new HashMap<>();
        nextId = 1;
    }

    @Override
    public Session create(Session session) throws DaoException {
        session.setId(nextId++);
        ds.put(session.getId(), session);
        return session;
    }

    @Override
    public Session read(Integer id) throws DaoException {
        return ds.get(id);
    }

    @Override
    public List<Session> readAll() throws DaoException {
        return new ArrayList<>(ds.values());
    }

    @Override
    public int update(Session session) throws DaoException {
        if (ds.containsKey(session.getId())) {
            ds.put(session.getId(), session);
            return 1; // success
        }
        return 0; // failure
    }

    @Override
    public int delete(Integer id) throws DaoException {
        if (ds.containsKey(id)) {
            ds.remove(id);
            return 1; // success
        }
        return 0; // failure
    }

    @Override
    public List<Session> readByGroup(Integer groupId) throws DaoException {
        List<Session> result = new ArrayList<>();
        for (Session session : ds.values()) {
            if (groupId != null && groupId.equals(session.getGrpId())) {
                result.add(session);
            }
        }
        return result;
    }

    @Override
    public List<Session> readByUser(Integer userId) throws DaoException {
        List<Session> result = new ArrayList<>();
        for (Session session : ds.values()) {
            if (userId != null && userId.equals(session.getUsrId())) {
                result.add(session);
            }
        }
        return result;
    }
}
