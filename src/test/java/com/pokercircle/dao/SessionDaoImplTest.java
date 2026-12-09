package com.pokercircle.dao;

import com.pokercircle.domain.CashSession;
import com.pokercircle.domain.Group;
import com.pokercircle.domain.Session;
import com.pokercircle.domain.SessionType;
import com.pokercircle.domain.TournamentSession;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SessionDaoImplTest {

    private SessionDao dao;
    private GroupDaoImpl groupDao;

    private Group testGroup;
    private Session createdCashPersonal;
    private Session createdTournamentPersonal;
    private Session createdCashGroup;

    // Seed user from doc/pokercircle.sql — assumed to always exist
    private static final int SEED_USR_ID = 1;

    @BeforeEach
    void setUp() throws DaoException {
        dao = new SessionDaoImpl();
        groupDao = new GroupDaoImpl();

        // group-owned sessions need a real grp_id (FK), so create a throwaway group
        testGroup = new Group("Session Test Group", SEED_USR_ID, "temp group for SessionDaoImplTest", "POKER-SESTEST");
        groupDao.create(testGroup);

        LocalDateTime start = LocalDateTime.of(2026, 1, 1, 19, 0);
        LocalDateTime end = LocalDateTime.of(2026, 1, 1, 23, 0);

        createdCashPersonal = new CashSession(
            0, SEED_USR_ID, null, "$1/$2", "Home Game", start, end,
            10000, 15000, "personal cash test", start, start
        );
        dao.create(createdCashPersonal);

        createdTournamentPersonal = new TournamentSession(
            0, SEED_USR_ID, null, "$50 buy-in", "Casino", start, end,
            "personal tourney test", start, start,
            5000, 2, 0, 20, 3
        );
        dao.create(createdTournamentPersonal);

        createdCashGroup = new CashSession(
            0, null, testGroup.getId(), "$2/$5", "House Game", start, end,
            20000, 18000, "group cash test", start, start
        );
        dao.create(createdCashGroup);
    }

    @AfterEach
    void tearDown() throws DaoException {
        dao.delete(createdCashPersonal.getId());
        dao.delete(createdTournamentPersonal.getId());
        dao.delete(createdCashGroup.getId());
        groupDao.delete(testGroup.getId());
    }

    // --TEST CASES--

    @Test
    void testCreateAndReadCashSession() throws DaoException {
        assertTrue(createdCashPersonal.getId() > 0, "Created cash session should have an ID");

        Session read = dao.read(createdCashPersonal.getId());
        assertNotNull(read, "Session should be readable after creation");
        assertInstanceOf(CashSession.class, read, "Session should be read back as a CashSession");

        CashSession cash = (CashSession) read;
        assertEquals(SEED_USR_ID, cash.getUsrId(), "usrId should match");
        assertNull(cash.getGrpId(), "grpId should be null for a personal session");
        assertEquals(SessionType.CASH, cash.getSessionType(), "sessionType should be CASH");
        assertEquals("$1/$2", cash.getSessionStakes(), "Stakes should match");
        assertEquals("Home Game", cash.getSessionLocation(), "Location should match");
        assertEquals(10000, cash.getBuyInCents(), "Buy-in should match");
        assertEquals(15000, cash.getCashOutCents(), "Cash-out should match");
        assertEquals("personal cash test", cash.getNotes(), "Notes should match");
    }

    @Test
    void testCreateAndReadTournamentSession() throws DaoException {
        assertTrue(createdTournamentPersonal.getId() > 0, "Created tournament session should have an ID");

        Session read = dao.read(createdTournamentPersonal.getId());
        assertNotNull(read, "Session should be readable after creation");
        assertInstanceOf(TournamentSession.class, read, "Session should be read back as a TournamentSession");

        TournamentSession tourney = (TournamentSession) read;
        assertEquals(SEED_USR_ID, tourney.getUsrId(), "usrId should match");
        assertNull(tourney.getGrpId(), "grpId should be null for a personal session");
        assertEquals(SessionType.TOURNAMENT, tourney.getSessionType(), "sessionType should be TOURNAMENT");
        assertEquals(5000, tourney.getBuyInCents(), "Buy-in should match");
        assertEquals(0, tourney.getCashOutCents(), "Cash-out should match");
        assertEquals(2, tourney.getRebuyCounts(), "Rebuy count should match");
        assertEquals(20, tourney.getEntrants(), "Entrants should match");
        assertEquals(3, tourney.getRanking(), "Ranking should match");
    }

    @Test
    void testReadByUser() throws DaoException {
        List<Session> sessions = dao.readByUser(SEED_USR_ID);
        List<Integer> ids = sessions.stream().map(Session::getId).toList();

        assertTrue(ids.contains(createdCashPersonal.getId()), "readByUser should include the personal cash session");
        assertTrue(ids.contains(createdTournamentPersonal.getId()), "readByUser should include the personal tournament session");
        assertFalse(ids.contains(createdCashGroup.getId()), "readByUser should not include group-owned sessions");
    }

    @Test
    void testReadByGroup() throws DaoException {
        List<Session> sessions = dao.readByGroup(testGroup.getId());

        assertEquals(1, sessions.size(), "Only the one group session should be returned for this group");
        Session groupSession = sessions.get(0);
        assertEquals(createdCashGroup.getId(), groupSession.getId(), "Returned session should be the group session");
        assertEquals(testGroup.getId(), groupSession.getGrpId(), "grpId should match");
        assertNull(groupSession.getUsrId(), "usrId should be null for a group session");
    }

    @Test
    void testUpdateSession() throws DaoException {
        createdCashPersonal.setSessionStakes("$2/$5");
        createdCashPersonal.setCashOutCents(20000);

        int updateResult = dao.update(createdCashPersonal);
        assertEquals(1, updateResult, "Update should return 1 for success");

        Session updated = dao.read(createdCashPersonal.getId());
        assertEquals("$2/$5", updated.getSessionStakes(), "Stakes should be updated");
        assertEquals(20000, updated.getCashOutCents(), "Cash-out should be updated");
    }

    @Test
    void testDeleteSession() throws DaoException {
        int deleteResult = dao.delete(createdTournamentPersonal.getId());
        assertEquals(1, deleteResult, "Delete should return 1 for success");

        Session deleted = dao.read(createdTournamentPersonal.getId());
        assertNull(deleted, "Deleted session should be null when read");

        int deleteAgainResult = dao.delete(createdTournamentPersonal.getId());
        assertEquals(0, deleteAgainResult, "Deleting an already-deleted session should return 0");
    }

    @Test
    void testReadAllContainsCreatedSessions() throws DaoException {
        List<Session> sessions = dao.readAll();
        List<Integer> ids = sessions.stream().map(Session::getId).toList();

        assertTrue(ids.contains(createdCashPersonal.getId()), "readAll should include the personal cash session");
        assertTrue(ids.contains(createdTournamentPersonal.getId()), "readAll should include the personal tournament session");
        assertTrue(ids.contains(createdCashGroup.getId()), "readAll should include the group session");
    }
}
