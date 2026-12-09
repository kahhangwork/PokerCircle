package com.pokercircle.dao;

import com.pokercircle.dao.GroupDao;
import com.pokercircle.dao.GroupDaoStub;
import com.pokercircle.domain.Group;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GroupDaoImplTest {

    private GroupDao dao;
    private Group createdGroup1, createdGroup2;

    @BeforeEach
    void setUp() throws DaoException {
        dao = new GroupDaoImpl();
        createdGroup1 = new Group("Game 1", 1, "Game 1", "POKER-12345");
        createdGroup2 = new Group("Game 2", 2, "Game 2", "POKER-67890");
        dao.create(createdGroup1);
        dao.create(createdGroup2);
    }

    @AfterEach
    void tearDown() throws DaoException {
        dao.delete(createdGroup1.getId());
        dao.delete(createdGroup2.getId());
    }


    // --TEST CASES--
    @Test
    void testCreateAndReadGroup() throws DaoException {
        // Check that the group is created successfully
        assertNotNull(createdGroup1.getId(), "Created group should have an ID");
        assertNotNull(createdGroup2.getId(), "Created group should have an ID");

        // Read the group back
        Group readGroup = dao.read(createdGroup1.getId());
        assertEquals("Game 1", readGroup.getName(), "Group name should match");
        assertEquals(1, readGroup.getCreatedBy(), "CreatedBy should match");
        assertEquals("Game 1", readGroup.getDescription(), "Group description should match");
        assertEquals("POKER-12345", readGroup.getPrivateCode(), "Group private code should match");

        }

    @Test
    void testReadAllGroups() throws DaoException {
        List<Group> groups = dao.readAll();
        assertEquals(2, groups.size(), "There should be 2 groups in the list");
        assertNotNull(groups.get(0).getId(), "First group should have an ID");
        assertNotNull(groups.get(1).getId(), "Second group should have an ID");
        assertEquals("Game 1", groups.get(0).getName(), "First group name should match");
        assertEquals("Game 2", groups.get(1).getName(), "Second group name should match");
        assertEquals(1, groups.get(0).getCreatedBy(), "First group createdBy should match");
        assertEquals(2, groups.get(1).getCreatedBy(), "Second group createdBy should match");
        assertEquals("Game 1", groups.get(0).getDescription(), "First group description should match");
        assertEquals("Game 2", groups.get(1).getDescription(), "Second group description should match");
        assertEquals("POKER-12345", groups.get(0).getPrivateCode(), "First group private code should match");
        assertEquals("POKER-67890", groups.get(1).getPrivateCode(), "Second group private code should match");  
    } 

    @Test
    void testUpdateGroup() throws DaoException {
        createdGroup1.setName("Updated Game 1");
        int updateResult = dao.update(createdGroup1);
        assertEquals(1, updateResult, "Update should return 1 for success");
        Group updatedGroup = dao.read(createdGroup1.getId());
        assertEquals("Updated Game 1", updatedGroup.getName(), "Group name should be updated");
        assertEquals(1, updatedGroup.getCreatedBy(), "CreatedBy should match");
        assertEquals("Game 1", updatedGroup.getDescription(), "Group description should match");
        assertEquals("POKER-12345", updatedGroup.getPrivateCode(), "Group private code should match");
    }

    @Test
    void deleteGroup() throws DaoException {
        int deleteResult = dao.delete(createdGroup2.getId());
        assertEquals (1, deleteResult, "Delete should return 1 for success");
        Group deletedGroup = dao.read(createdGroup2.getId());
        assertNull(deletedGroup, "Deleted group should be null when read");
        List<Group> groups = dao.readAll();
        assertEquals(1, groups.size(), "There should be 1 group left after deletion");
        int deleteNullGroupResult = dao.delete(3);
        assertEquals(0, deleteNullGroupResult, "Delete should return 0 for non-existent group");
    }
}