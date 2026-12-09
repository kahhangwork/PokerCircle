package com.pokercircle.dao;

import com.pokercircle.domain.CashSession;
import com.pokercircle.domain.Session;
import com.pokercircle.domain.TournamentSession;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SessionDaoStubTest {

    private SessionDao dao;
    private Session createdCashPersonal;
    private Session createdTournamentPersonal;
    private Session createdCashGroup;

    private static final int USR_ID = 1;
    private static final int OTHER_USR_ID = 2;
    private static final int GRP_ID = 1;

    @BeforeEach
    void setUp() throws DaoException {
        dao = new SessionDaoStub();

        LocalDateTime start = LocalDateTime.of(2026, 1, 1, 19, 0);
        LocalDateTime end = LocalDateTime.of(2026, 1, 1, 23, 0);

        createdCashPersonal = new CashSession(
            0, USR_ID, null, "$1/$2", "Home Game", start, end,
            10000, 15000, "personal cash test", start, start
        );
        dao.create(createdCashPersonal);

        createdTournamentPersonal = new TournamentSession(
            0, USR_ID, null, "$50 buy-in", "Casino", start, end,
            "personal tourney test", start, start,
            5000, 2, 0, 20, 3
        );
        dao.create(createdTournamentPersonal);

        createdCashGroup = new CashSession(
            0, null, GRP_ID, "$2/$5", "House Game", start, end,
            20000, 18000, "group cash test", start, start
        );
        dao.create(createdCashGroup);
    }


    // --TEST CASES--

    @Test
    void testCreateAndReadCashSession() throws DaoException {
        assertTrue(createdCashPersonal.getId() > 0, "Created cash session should have an ID");

        Session read = dao.read(createdCashPersonal.getId());
        assertNotNull(read, "Session should be readable after creation");
        assertInstanceOf(CashSession.class, read, "Session should be read back as a CashSession");
        assertEquals(USR_ID, read.getUsrId(), "usrId should match");
        assertNull(read.getGrpId(), "grpId should be null for a personal session");
        assertEquals("$1/$2", read.getSessionStakes(), "Stakes should match");
        assertEquals(10000, read.getBuyInCents(), "Buy-in should match");
        assertEquals(15000, read.getCashOutCents(), "Cash-out should match");
    }

    @Test
    void testCreateAndReadTournamentSession() throws DaoException {
        Session read = dao.read(createdTournamentPersonal.getId());
        assertNotNull(read, "Session should be readable after creation");
        assertInstanceOf(TournamentSession.class, read, "Session should be read back as a TournamentSession");

        TournamentSession tourney = (TournamentSession) read; //downcast to TournamentSession for specific assertions
        assertEquals(2, tourney.getRebuyCounts(), "Rebuy count should match");
        assertEquals(20, tourney.getEntrants(), "Entrants should match");
        assertEquals(3, tourney.getRanking(), "Ranking should match");
    }

    @Test
    void testReadAllSessions() throws DaoException {
        List<Session> sessions = dao.readAll();
        assertEquals(3, sessions.size(), "There should be 3 sessions in the stub");
    }

    @Test
    void testReadByUser() throws DaoException {
        List<Session> sessions = dao.readByUser(USR_ID);
        List<Integer> ids = sessions.stream().map(Session::getId).toList();

        assertTrue(ids.contains(createdCashPersonal.getId()), "readByUser should include the personal cash session");
        assertTrue(ids.contains(createdTournamentPersonal.getId()), "readByUser should include the personal tournament session");
        assertFalse(ids.contains(createdCashGroup.getId()), "readByUser should not include group-owned sessions");
    }

    @Test
    void testReadByUser_noMatches_returnsEmptyList() throws DaoException {
        List<Session> sessions = dao.readByUser(OTHER_USR_ID);
        assertTrue(sessions.isEmpty(), "readByUser should return an empty list when the user has no sessions");
    }

    @Test
    void testReadByGroup() throws DaoException {
        List<Session> sessions = dao.readByGroup(GRP_ID);

        assertEquals(1, sessions.size(), "Only the one group session should be returned for this group");
        assertEquals(createdCashGroup.getId(), sessions.get(0).getId(), "Returned session should be the group session");
    }

    @Test
    void testUpdateSession() throws DaoException {
        createdCashPersonal.setSessionStakes("$2/$5");

        int updateResult = dao.update(createdCashPersonal);
        assertEquals(1, updateResult, "Update should return 1 for success");

        Session updated = dao.read(createdCashPersonal.getId());
        assertEquals("$2/$5", updated.getSessionStakes(), "Stakes should be updated");
    }

    @Test
    void testUpdateSession_nonExistent_returnsZero() throws DaoException {
        Session phantom = new CashSession(
            999, USR_ID, null, "$1/$2", "Nowhere",
            LocalDateTime.of(2026, 1, 1, 0, 0), LocalDateTime.of(2026, 1, 1, 1, 0),
            0, 0, null, LocalDateTime.of(2026, 1, 1, 0, 0), LocalDateTime.of(2026, 1, 1, 0, 0)
        );

        int updateResult = dao.update(phantom);
        assertEquals(0, updateResult, "Update on a non-existent session should return 0");
    }

    @Test
    void testDeleteSession() throws DaoException {
        int deleteResult = dao.delete(createdTournamentPersonal.getId());
        assertEquals(1, deleteResult, "Delete should return 1 for success");

        assertNull(dao.read(createdTournamentPersonal.getId()), "Deleted session should be null when read");
        assertEquals(2, dao.readAll().size(), "Only 2 sessions should remain after deletion");

        int deleteAgainResult = dao.delete(createdTournamentPersonal.getId());
        assertEquals(0, deleteAgainResult, "Deleting an already-deleted session should return 0");
    }
}
