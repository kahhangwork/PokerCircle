package com.pokercircle.service;

import com.pokercircle.domain.GroupSessionTxn;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CalculateSettlementTest {

    private GroupSessionTxnService service;

    // Helper methods to create transactions without needing a database.
    // null is used for the member ID that doesn't apply:
    //   BUY_IN  → fromMemberId is null (money comes from "the house"), toMemberId is the player
    //   CASH_OUT → fromMemberId is the player, toMemberId is null (money goes to "the house")
    private GroupSessionTxn buyIn(int memberId, int amountCents) {
        return new GroupSessionTxn(1, null, memberId, "BUY_IN", amountCents, null, null);
    }

    private GroupSessionTxn cashOut(int memberId, int amountCents) {
        return new GroupSessionTxn(1, memberId, null, "CASH_OUT", amountCents, null, null);
    }

    @BeforeEach
    void setUp() {
        // Pass null DAO since we're testing the calculateSettlement(List) method directly
        // which doesn't use the DAO
        service = new GroupSessionTxnService(null);
    }


    // --- TEST CASES ---

    /**
     * Simplest case: one winner and one loser.
     *
     * Member 1: buys in $10, cashes out $20 → net +$10 (winner)
     * Member 2: buys in $20, cashes out $10 → net -$10 (loser)
     *
     * Expected: Member 2 pays Member 1 exactly $10 (1000 cents).
     */
    @Test
    void oneWinnerOneLosers_producesOneSettlement() {
        List<GroupSessionTxn> txns = List.of(
            buyIn(1, 1000),
            cashOut(1, 2000),
            buyIn(2, 2000),
            cashOut(2, 1000)
        );

        List<String> result = service.calculateSettlement(txns);

        assertEquals(1, result.size());
        assertTrue(result.contains("Member 2 pays Member 1 1000 cents"));
    }

    /**
     * One loser splits payment across two winners.
     *
     * Member 1: buys in $10, cashes out $15 → net +$5 (winner)
     * Member 2: buys in $10, cashes out $15 → net +$5 (winner)
     * Member 3: buys in $20, cashes out $10 → net -$10 (loser, must pay both winners)
     *
     * Expected: Member 3 pays each winner $5. Two settlements total.
     */
    @Test
    void oneLosers_paysTwoWinners() {
        List<GroupSessionTxn> txns = List.of(
            buyIn(1, 1000),
            cashOut(1, 1500),
            buyIn(2, 1000),
            cashOut(2, 1500),
            buyIn(3, 2000),
            cashOut(3, 1000)
        );

        List<String> result = service.calculateSettlement(txns);

        assertEquals(2, result.size());
        assertTrue(result.contains("Member 3 pays Member 1 500 cents"));
        assertTrue(result.contains("Member 3 pays Member 2 500 cents"));
    }

    /**
     * Two losers both owe the same winner.
     *
     * Member 1: buys in $10, cashes out $30 → net +$20 (big winner)
     * Member 2: buys in $20, cashes out $10 → net -$10 (loser)
     * Member 3: buys in $20, cashes out $10 → net -$10 (loser)
     *
     * Expected: Member 2 pays Member 1 $10, Member 3 pays Member 1 $10.
     */
    @Test
    void twoLosers_payOneWinner() {
        List<GroupSessionTxn> txns = List.of(
            buyIn(1, 1000),
            cashOut(1, 3000),
            buyIn(2, 2000),
            cashOut(2, 1000),
            buyIn(3, 2000),
            cashOut(3, 1000)
        );

        List<String> result = service.calculateSettlement(txns);

        assertEquals(2, result.size());
        assertTrue(result.contains("Member 2 pays Member 1 1000 cents"));
        assertTrue(result.contains("Member 3 pays Member 1 1000 cents"));
    }

    /**
     * Everyone breaks even — no settlements needed.
     *
     * Member 1: buys in $10, cashes out $10 → net $0
     * Member 2: buys in $20, cashes out $20 → net $0
     *
     * Expected: empty list.
     */
    @Test
    void everyoneBreaksEven_noSettlements() {
        List<GroupSessionTxn> txns = List.of(
            buyIn(1, 1000),
            cashOut(1, 1000),
            buyIn(2, 2000),
            cashOut(2, 2000)
        );

        List<String> result = service.calculateSettlement(txns);

        assertTrue(result.isEmpty());
    }

    /**
     * No transactions at all — no settlements needed.
     *
     * Expected: empty list, no crash.
     */
    @Test
    void noTransactions_returnsEmptyList() {
        List<String> result = service.calculateSettlement(List.of());

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
