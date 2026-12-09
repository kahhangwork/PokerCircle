package com.pokercircle.dao;

import com.pokercircle.domain.Session;

import java.util.List;

public interface SessionDao extends Dao<Integer, Session> {
    List<Session> readByGroup(Integer groupId) throws DaoException;
    List<Session> readByUser(Integer userId) throws DaoException;
}
