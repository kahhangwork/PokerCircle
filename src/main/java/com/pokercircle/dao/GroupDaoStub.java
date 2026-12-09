package com.pokercircle.dao;
import javax.sql.DataSource;

import com.pokercircle.domain.Group;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

// In-memory stub implementation of GroupDao for testing purposes
public class GroupDaoStub implements GroupDao {
    private Map<Integer, Group> ds = new HashMap<>();
    private int nextId;

    public GroupDaoStub() {
        ds = new HashMap<>();
        nextId = 1;
    }
    
    @Override
    public Group create(Group group) throws DaoException {
        group.setId(nextId++);
        ds.put(group.getId(), group);
        return group;
    }

    @Override
    public Group read(Integer id) throws DaoException {
        return ds.get(id);
    }


    @Override
    public List<Group> readAll() throws DaoException {
        return new ArrayList<>(ds.values());
    }

    @Override
    public int update(Group group) throws DaoException {
        if (ds.containsKey(group.getId())) {
            ds.put(group.getId(), group);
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
}
