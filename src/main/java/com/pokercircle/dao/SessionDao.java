package com.pokercircle.dao;
import javax.sql.DataSource;

import com.pokercircle.domain.Session;
import com.pokercircle.domain.CashSession;
import com.pokercircle.domain.TournamentSession;
import com.pokercircle.domain.SessionType;

import java.util.List;
import java.util.ArrayList;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;

public class SessionDao implements Dao<Integer, Session> {
    // VARIABLES
    private DataSource datasource;

    // METHODS
    public SessionDao() {
        this.datasource = DataSourceFactory.instance().getDataSource();
    }



    @Override
    public Session create(Session session) throws DaoException {
        // DB already handles timestamps, so we don't need to set them here
        String query = "INSERT INTO session(usr_id, grp_id, session_type, session_stakes, session_location, session_started_at, session_ended_at, notes, buy_in_cents, cash_out_cents, rebuy_count, entrants, ranking) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = datasource.getConnection();
             PreparedStatement stat = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stat.setObject(1, session.getUsrId());
            stat.setObject(2, session.getGrpId());
            stat.setString(3, session.getSessionType().toString());
            stat.setString(4, session.getSessionStakes());
            stat.setString(5, session.getSessionLocation());
            stat.setTimestamp(6, Timestamp.valueOf(session.getSessionStartedAt()));
            stat.setObject(7, session.getSessionEndedAt() != null ? Timestamp.valueOf(session.getSessionEndedAt()) : null);
            stat.setString(8, session.getNotes());
            if (session instanceof CashSession) {
                stat.setObject(9, ((CashSession) session).getBuyInCents());
                stat.setObject(10, ((CashSession) session).getCashOutCents());
            } else if (session instanceof TournamentSession) {
                stat.setObject(9, ((TournamentSession) session).getBuyInCents());
                stat.setObject(10, ((TournamentSession) session).getCashOutCents());
            }
            stat.setObject(11, session instanceof TournamentSession ? ((TournamentSession) session).getRebuyCounts() : null);
            stat.setObject(12, session instanceof TournamentSession ? ((TournamentSession) session).getEntrants() : null);
            stat.setObject(13, session instanceof TournamentSession ? ((TournamentSession) session).getRanking() : null);
            stat.executeUpdate();

            ResultSet generatedKeys = stat.getGeneratedKeys();
            if (generatedKeys.next())
                session.setId(generatedKeys.getInt(1));

        } catch (SQLException ex) {
            throw new DaoException("Error creating group session", ex);
        }

        return session;
    }



    @Override
    public Session read(Integer id) throws DaoException {
        String query = """
            SELECT id, usr_id,grp_id, session_type, session_stakes, session_location,
                   session_started_at, session_ended_at, notes, buy_in_cents, cash_out_cents, 
                   rebuy_count, entrants, ranking, created_at, updated_at
            FROM session
            WHERE id = ?
                """;

        try (Connection conn = datasource.getConnection();
             PreparedStatement stat = conn.prepareStatement(query)) {
            stat.setInt(1, id);
            ResultSet rs = stat.executeQuery();

            Session session = null;

            if (rs.next()) {
                SessionType sessionType = SessionType.valueOf(rs.getString("session_type").toUpperCase());
                if (sessionType == SessionType.CASH) {
                    Timestamp endedAt = rs.getTimestamp("session_ended_at");
                    session = new CashSession(
                        rs.getInt("id"),
                        (Integer) rs.getObject("usr_id"),
                        (Integer) rs.getObject("grp_id"),
                        rs.getString("session_stakes"),
                        rs.getString("session_location"),
                        rs.getTimestamp("session_started_at").toLocalDateTime(),
                        endedAt != null ? endedAt.toLocalDateTime() : null,
                        rs.getString("notes"),
                        rs.getTimestamp("created_at").toLocalDateTime(),
                        rs.getTimestamp("updated_at").toLocalDateTime(),
                        rs.getInt("buy_in_cents"),
                        rs.getInt("cash_out_cents")
                    );
                } else if (sessionType == SessionType.TOURNAMENT) {
                    Timestamp endedAt = rs.getTimestamp("session_ended_at");
                    session = new TournamentSession(
                        rs.getInt("id"),
                        (Integer) rs.getObject("usr_id"),
                        (Integer) rs.getObject("grp_id"),
                        rs.getString("session_stakes"),
                        rs.getString("session_location"),
                        rs.getTimestamp("session_started_at").toLocalDateTime(),
                        endedAt != null ? endedAt.toLocalDateTime() : null,
                        rs.getString("notes"),
                        rs.getTimestamp("created_at").toLocalDateTime(),
                        rs.getTimestamp("updated_at").toLocalDateTime(),
                        rs.getInt("buy_in_cents"),
                        rs.getInt("rebuy_count"),
                        rs.getInt("cash_out_cents"),
                        rs.getInt("entrants"),
                        rs.getInt("ranking")
                        );
                    }
            }
            return session;
        } catch (SQLException ex) {
            throw new DaoException("Error reading group session with ID: " + id, ex);
        }
    }


    @Override
    public List<Session> readAll() throws DaoException {
        List<Session> sessions = new ArrayList<>();
        String query = """
                SELECT *
                FROM session
                """;

        try (Connection conn = datasource.getConnection();
             Statement stat = conn.createStatement();
             ResultSet rs = stat.executeQuery(query)) {

            while (rs.next()) {
                Timestamp endedAt = rs.getTimestamp("session_ended_at");
                SessionType sessionType = SessionType.valueOf(rs.getString("session_type").toUpperCase());
                if (sessionType == SessionType.CASH) {
                    sessions.add(new CashSession(
                        rs.getInt("id"),
                        (Integer) rs.getObject("usr_id"),
                        (Integer) rs.getObject("grp_id"),
                        rs.getString("session_stakes"),
                        rs.getString("session_location"),
                        rs.getTimestamp("session_started_at").toLocalDateTime(),
                        endedAt != null ? endedAt.toLocalDateTime() : null,
                        rs.getString("notes"),
                        rs.getTimestamp("created_at").toLocalDateTime(),
                        rs.getTimestamp("updated_at").toLocalDateTime(),
                        rs.getInt("buy_in_cents"),
                        rs.getInt("cash_out_cents")
                    ));
                } else if (sessionType == SessionType.TOURNAMENT) {
                    sessions.add(new TournamentSession(
                        rs.getInt("id"),
                        (Integer) rs.getObject("usr_id"),
                        (Integer) rs.getObject("grp_id"),
                        rs.getString("session_stakes"),
                        rs.getString("session_location"),
                        rs.getTimestamp("session_started_at").toLocalDateTime(),
                        endedAt != null ? endedAt.toLocalDateTime() : null,
                        rs.getString("notes"),
                        rs.getTimestamp("created_at").toLocalDateTime(),
                        rs.getTimestamp("updated_at").toLocalDateTime(),
                        rs.getInt("buy_in_cents"),
                        rs.getInt("rebuy_count"),
                        rs.getInt("cash_out_cents"),
                        rs.getInt("entrants"),
                        rs.getInt("ranking")
                    ));
                }
            }
        } catch (SQLException ex) {
            throw new DaoException("Error reading all group sessions", ex);
        }
        return sessions;
    }



    @Override
    public int update(Session session) throws DaoException {
        // DB already handles updated_at timestamp, so we don't need to set it here
        String query = """
            UPDATE session
            SET usr_id = ?,grp_id = ?, session_type = ?, session_stakes = ?, session_location = ?,
                session_started_at = ?, session_ended_at = ?, notes = ?, buy_in_cents = ?, 
                cash_out_cents = ?, rebuy_count = ?, entrants = ?, ranking = ?, 
                updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """;

        try (Connection conn = datasource.getConnection();
             PreparedStatement stat = conn.prepareStatement(query)) {
                stat.setObject(1, session.getUsrId());
                stat.setObject(2, session.getGrpId());
                stat.setString(3, session.getSessionType().toString());
                stat.setString(4, session.getSessionStakes());
                stat.setString(5, session.getSessionLocation());
                stat.setTimestamp(6, Timestamp.valueOf(session.getSessionStartedAt()));
                stat.setObject(7, session.getSessionEndedAt() != null ? Timestamp.valueOf(session.getSessionEndedAt()) : null);
                stat.setString(8, session.getNotes());
                if (session instanceof CashSession) {
                    stat.setObject(9, ((CashSession) session).getBuyInCents());
                    stat.setObject(10, ((CashSession) session).getCashOutCents());
                    stat.setObject(11, null);
                    stat.setObject(12, null);
                    stat.setObject(13, null);
                } else if (session instanceof TournamentSession) {
                    stat.setObject(9, ((TournamentSession) session).getBuyInCents());
                    stat.setObject(10, ((TournamentSession) session).getCashOutCents());
                    stat.setObject(11, ((TournamentSession) session).getRebuyCounts());
                    stat.setObject(12, ((TournamentSession) session).getEntrants());
                    stat.setObject(13, ((TournamentSession) session).getRanking());
                }
                stat.setInt(14, session.getId());

            return stat.executeUpdate();
        } catch (SQLException ex) {
            throw new DaoException("Error updating group session with ID: " + session.getId(), ex);
        }
    }


    public List<Session> readByGroup(Integer groupId) throws DaoException {
        List<Session> sessions = new ArrayList<>();
        String query = """
                SELECT *
                FROM session
                WHERE grp_id = ?
                """;

        try (Connection conn = datasource.getConnection();
             PreparedStatement stat = conn.prepareStatement(query)) {
            stat.setInt(1, groupId);
            ResultSet rs = stat.executeQuery();

            while (rs.next()) {
                Timestamp endedAt = rs.getTimestamp("session_ended_at");
                SessionType sessionType = SessionType.valueOf(rs.getString("session_type").toUpperCase());
                if (sessionType == SessionType.CASH) {
                    sessions.add(new CashSession(
                        rs.getInt("id"),
                        (Integer) rs.getObject("usr_id"),
                        (Integer) rs.getObject("grp_id"),
                        rs.getString("session_stakes"),
                        rs.getString("session_location"),
                        rs.getTimestamp("session_started_at").toLocalDateTime(),
                        endedAt != null ? endedAt.toLocalDateTime() : null,
                        rs.getString("notes"),
                        rs.getTimestamp("created_at").toLocalDateTime(),
                        rs.getTimestamp("updated_at").toLocalDateTime(),
                        rs.getInt("buy_in_cents"),
                        rs.getInt("cash_out_cents")
                    ));
                } else if (sessionType == SessionType.TOURNAMENT) {
                    sessions.add(new TournamentSession(
                        rs.getInt("id"),
                        (Integer) rs.getObject("usr_id"),
                        (Integer) rs.getObject("grp_id"),
                        rs.getString("session_stakes"),
                        rs.getString("session_location"),
                        rs.getTimestamp("session_started_at").toLocalDateTime(),
                        endedAt != null ? endedAt.toLocalDateTime() : null,
                        rs.getString("notes"),
                        rs.getTimestamp("created_at").toLocalDateTime(),
                        rs.getTimestamp("updated_at").toLocalDateTime(),
                        rs.getInt("buy_in_cents"),
                        rs.getInt("rebuy_count"),
                        rs.getInt("cash_out_cents"),
                        rs.getInt("entrants"),
                        rs.getInt("ranking")
                    ));
                }
            }
        } catch (SQLException ex) {
            throw new DaoException("Error reading all sessions", ex);
        }
        return sessions;
    }



        public List<Session> readByUser(Integer userId) throws DaoException {
        List<Session> sessions = new ArrayList<>();
        String query = """
                SELECT *
                FROM session
                WHERE usr_id = ?
                """;

        try (Connection conn = datasource.getConnection();
             PreparedStatement stat = conn.prepareStatement(query)) {
            stat.setInt(1, userId);
            ResultSet rs = stat.executeQuery();

            while (rs.next()) {
                Timestamp endedAt = rs.getTimestamp("session_ended_at");
                SessionType sessionType = SessionType.valueOf(rs.getString("session_type").toUpperCase());
                if (sessionType == SessionType.CASH) {
                    sessions.add(new CashSession(
                        rs.getInt("id"),
                        (Integer) rs.getObject("usr_id"),
                        (Integer) rs.getObject("grp_id"),
                        rs.getString("session_stakes"),
                        rs.getString("session_location"),
                        rs.getTimestamp("session_started_at").toLocalDateTime(),
                        endedAt != null ? endedAt.toLocalDateTime() : null,
                        rs.getString("notes"),
                        rs.getTimestamp("created_at").toLocalDateTime(),
                        rs.getTimestamp("updated_at").toLocalDateTime(),
                        rs.getInt("buy_in_cents"),
                        rs.getInt("cash_out_cents")
                    ));
                } else if (sessionType == SessionType.TOURNAMENT) {
                    sessions.add(new TournamentSession(
                        rs.getInt("id"),
                        (Integer) rs.getObject("usr_id"),
                        (Integer) rs.getObject("grp_id"),
                        rs.getString("session_stakes"),
                        rs.getString("session_location"),
                        rs.getTimestamp("session_started_at").toLocalDateTime(),
                        endedAt != null ? endedAt.toLocalDateTime() : null,
                        rs.getString("notes"),
                        rs.getTimestamp("created_at").toLocalDateTime(),
                        rs.getTimestamp("updated_at").toLocalDateTime(),
                        rs.getInt("buy_in_cents"),
                        rs.getInt("rebuy_count"),
                        rs.getInt("cash_out_cents"),
                        rs.getInt("entrants"),
                        rs.getInt("ranking")
                    ));
                }
            }
        } catch (SQLException ex) {
            throw new DaoException("Error reading sessions for user: " + userId, ex);
        }
        return sessions;
    }


    @Override
    public int delete(Integer id) throws DaoException {
        String query = "DELETE FROM session WHERE id = ?";

        try (Connection conn = datasource.getConnection();
             PreparedStatement stat = conn.prepareStatement(query)) {
            stat.setInt(1, id);

            return stat.executeUpdate();
        } catch (SQLException ex) {
            throw new DaoException("Error deleting session with ID: " + id, ex);
        }
    }
}
