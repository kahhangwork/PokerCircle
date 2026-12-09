package com.pokercircle.service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.HashMap;
import com.pokercircle.domain.Group;
import com.pokercircle.dao.GroupDao;
import com.pokercircle.dao.GroupDaoImpl;
import com.pokercircle.dao.GroupDaoStub;
import com.pokercircle.dao.DaoException;
import com.pokercircle.domain.GroupMember;
import com.pokercircle.domain.GroupSessionTxn;
import com.pokercircle.dao.GroupMemberDao;
import com.pokercircle.dao.SessionDao;
import com.pokercircle.dao.SessionDaoImpl;
import com.pokercircle.dao.GroupSessionTxnDao;
import com.pokercircle.domain.Session;

import com.pokercircle.domain.Role;


public class GroupService {
    private GroupDao groupDao;
    private GroupMemberDao groupMemberDao;
    private SessionDao groupSessionDao;
    private GroupSessionTxnDao groupSessionTxnDao;

    // CONSTRUCTORS
    public GroupService() {
        // GroupDao: To choose between the actual implementation and the stub implementation for testing, to read configuration files or environment variables to determine which implementation to use.
        // GroupDaoImp groupDaoImp = new GroupDaoImp(); // Use the actual implementation for production
        // this.GroupDao = newGroupDaoImp(); // Use the actual implementation for production
        this.groupDao = new GroupDaoStub(); // Use the stub implementation for testing
        this.groupMemberDao = new GroupMemberDao();
        this.groupSessionDao = new SessionDaoImpl();
        this.groupSessionTxnDao = new GroupSessionTxnDao();
    }


    // CRUD Services
    public Group createGroup(Group group) {
        try {
            group.setPrivateCode("POKER-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase());
            groupDao.create(group);

            // automatically add the creator as member of group with role "ADMIN"
            GroupMember creator = new GroupMember(group.getId(), group.getCreatedBy());
            creator.setRole(Role.ADMIN);
            groupMemberDao.create(creator);

            return group;
        } catch (DaoException ex) {
            ex.printStackTrace();
        }
        return group;

    }

    public Group getGroup(Integer id) {
        try {
            return groupDao.read(id);
        } catch (DaoException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public boolean updateGroup(Group group) {
        try {
            return groupDao.update(group) > 0;
        } catch (DaoException ex) {
            ex.printStackTrace();
        }
        return false;
    }

    public boolean deleteGroup(Integer id) {
        try {
            return groupDao.delete(id) > 0;
        } catch (DaoException ex) {
            ex.printStackTrace();
        }
        return false;
    }


    public boolean isAdmin(int userId, int groupId) {
        try {
            GroupMember member = groupMemberDao.readByGroupAndUser(groupId, userId);
            return member != null && Role.ADMIN.equals(member.getRole());
        } catch (DaoException ex) {
            ex.printStackTrace();
        }
        return false;
    }

    // assign members to group
    public GroupMember assignMemberToGroup(int requestingUserId, Group group, int newUserId) {
        if (!isAdmin(requestingUserId, group.getId())) {
            System.out.println("Only group admin can assign members to a group.");
            return null;
        }

        GroupMember newMember = new GroupMember(group.getId(), newUserId);
        try{
            return groupMemberDao.create(newMember);
        } catch (DaoException ex) {
            ex.printStackTrace();
        }
        return null;
    }


    // Get Leaderboard Method
    public Map<Integer, Integer> getLeaderBoard(Integer groupId) {
        try { 
            List<Session> sessions = groupSessionDao.readByGroup(groupId);
            Map<Integer, Integer> leaderboard = new HashMap<>();

            for (Session session : sessions) {
                List<GroupSessionTxn> txns = groupSessionTxnDao.readBySession(session.getId());
                for (GroupSessionTxn txn : txns) {
                    if (txn.getTxnType().equals("CASH_OUT")) {
                        int memberId = txn.getFromMemberId();
                        if (!leaderboard.containsKey(memberId)) {
                            leaderboard.put(memberId, 0);
                        }
                        leaderboard.put(memberId, leaderboard.get(memberId) + txn.getAmountCents());
                    } 
                    else if (txn.getTxnType().equals("BUY_IN")) {
                        int memberId = txn.getToMemberId();
                        if (!leaderboard.containsKey(memberId)) {
                            leaderboard.put(memberId, 0);
                        }
                        leaderboard.put(memberId, leaderboard.get(memberId) - txn.getAmountCents());
                    }
                    else if (txn.getTxnType().equals("TRANSFER")) {
                        int fromId = txn.getFromMemberId();
                        int toId = txn.getToMemberId();
                        if (!leaderboard.containsKey(fromId)) {
                            leaderboard.put(fromId, 0);
                        }
                        if (!leaderboard.containsKey(toId)) {
                            leaderboard.put(toId, 0);
                        }
                        leaderboard.put(fromId, leaderboard.get(fromId) - txn.getAmountCents());
                        leaderboard.put(toId, leaderboard.get(toId) + txn.getAmountCents());
                    }       
                }
            }
        return leaderboard;
        } catch (DaoException ex) {
            ex.printStackTrace();
        }
    return null;
    }






    
}
