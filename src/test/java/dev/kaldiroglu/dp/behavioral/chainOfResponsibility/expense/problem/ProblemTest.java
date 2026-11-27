package dev.kaldiroglu.dp.behavioral.chainOfResponsibility.expense.problem;

import dev.kaldiroglu.dp.behavioral.chainOfResponsibility.expense.problem.approverChain.TeamLead;
import dev.kaldiroglu.dp.behavioral.chainOfResponsibility.expense.problem.common.Expense;
import dev.kaldiroglu.dp.behavioral.chainOfResponsibility.expense.problem.limitTable.LimitTable;
import dev.kaldiroglu.dp.behavioral.chainOfResponsibility.expense.problem.oneMethod.ApprovalService;
import dev.kaldiroglu.dp.behavioral.chainOfResponsibility.expense.problem.skippingTable.SkippingLimitTable;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static dev.kaldiroglu.dp.behavioral.chainOfResponsibility.Printed.by;
import static dev.kaldiroglu.dp.behavioral.chainOfResponsibility.Printed.codeOf;
import static dev.kaldiroglu.dp.behavioral.chainOfResponsibility.Printed.countOf;
import static org.junit.jupiter.api.Assertions.*;

/**
 * The three attempts of Part 1, on the six expenses the slides use. Elif leads the team
 * (1,000), Burak manages (10,000), Cem directs (50,000), Deniz is the CFO (200,000).
 */
class ProblemTest {

    private static final String SOURCE = "chainOfResponsibility/expense/problem/";

    /** The six expenses of the runnable classes, in their order. */
    static final List<Expense> SIX = List.of(
            new Expense("Emre", 800, "books"),
            new Expense("Emre", 5_000, "a laptop"),
            new Expense("Burak", 5_000, "a conference"),
            new Expense("Emre", 30_000, "a server"),
            new Expense("Cem", 30_000, "a training course"),
            new Expense("Emre", 500_000, "a new office"));

    /** What the rule says for the six expenses: never your own, never above your limit. */
    static final List<String> THE_RULE_SAYS = List.of(
            "approved by Elif",
            "approved by Burak",
            "approved by Cem",
            "approved by Cem",
            "approved by Deniz",
            "no one may approve it");

    private static LimitTable table() {
        return new LimitTable()
                .add("Elif", 1_000).add("Burak", 10_000).add("Cem", 50_000).add("Deniz", 200_000);
    }

    @Test
    @DisplayName("stage one keeps the rule for all six expenses")
    void stageOneIsCorrect() {
        ApprovalService service = new ApprovalService();
        assertEquals(THE_RULE_SAYS, SIX.stream().map(service::approve).toList());
    }

    @Test
    @DisplayName("stage one writes every approver's name in one method")
    void stageOneNamesEveryone() {
        String code = codeOf(SOURCE + "oneMethod/ApprovalService.java");
        for (String name : List.of("Elif", "Burak", "Cem", "Deniz")) {
            assertEquals(2, countOf(code, name), name + " is in the condition and in the answer");
        }
    }

    @Test
    @DisplayName("stage one repeats the own-expense rule in every one of its four branches")
    void stageOneRepeatsTheRuleInEveryBranch() {
        String code = codeOf(SOURCE + "oneMethod/ApprovalService.java");
        assertEquals(4, countOf(code, "return \"approved by "), "four branches");
        assertEquals(4, countOf(code, "!submitter.equals("), "the rule in each branch");
    }

    @Test
    @DisplayName("stage two keeps the rule for all six expenses")
    void stageTwoIsCorrect() {
        TeamLead lead = new TeamLead();
        assertEquals(THE_RULE_SAYS, SIX.stream().map(lead::approve).toList());
    }

    @Test
    @DisplayName("stage two copies the own-expense rule into each of its four classes")
    void stageTwoCopiesTheRuleIntoEveryClass() {
        for (String cls : List.of("TeamLead", "Manager", "Director", "Cfo")) {
            assertEquals(1, countOf(codeOf(SOURCE + "approverChain/" + cls + ".java"), "!expense.submitter().equals("), cls);
        }
    }

    @Test
    @DisplayName("in stage two each approver creates the next one by class, so the order is fixed in code")
    void stageTwoFixesTheOrder() {
        assertEquals(1, countOf(codeOf(SOURCE + "approverChain/TeamLead.java"), "new Manager()"));
        assertEquals(1, countOf(codeOf(SOURCE + "approverChain/Manager.java"), "new Director()"));
        assertEquals(1, countOf(codeOf(SOURCE + "approverChain/Director.java"), "new Cfo()"));
        assertEquals(0, countOf(codeOf(SOURCE + "approverChain/Cfo.java"), "new "));
    }

    @Test
    @DisplayName("stage three has no names in its code: the names are rows added at startup")
    void stageThreeHasNoNames() {
        String code = codeOf(SOURCE + "limitTable/LimitTable.java");
        for (String name : List.of("Elif", "Burak", "Cem", "Deniz")) {
            assertEquals(0, countOf(code, name), name);
        }
    }

    @Test
    @DisplayName("stage three chooses by amount alone: Burak approves his own 5,000 and Cem his own 30,000")
    void stageThreeBreaksTheRule() {
        LimitTable table = table();
        assertEquals(List.of(
                        "approved by Elif",
                        "approved by Burak",
                        "approved by Burak",      // Burak's own conference
                        "approved by Cem",
                        "approved by Cem",        // Cem's own training course
                        "no one may approve it"),
                SIX.stream().map(table::approve).toList());
    }

    @Test
    @DisplayName("5,000 is within the manager's limit of 10,000, and the manager is Burak")
    void buraksConference() {
        Expense conference = new Expense("Burak", 5_000, "a conference");
        assertEquals("approved by Burak", table().approve(conference));
        assertEquals("approved by Cem", new ApprovalService().approve(conference));
        assertEquals("approved by Cem", new TeamLead().approve(conference));
    }

    @Test
    @DisplayName("exactly two of the six expenses are approved by the person who spent the money in stage three")
    void twoPeopleApprovedTheirOwn() {
        LimitTable table = table();
        long own = SIX.stream()
                .filter(e -> table.approve(e).equals("approved by " + e.submitter()))
                .count();
        assertEquals(2, own);
    }

    @Test
    @DisplayName("stage one's Main prints stage one's answer for each of the six expenses")
    void stageOneMainOutput() {
        assertEquals(List.of(
                "Emre, 800, books", "  stage one:   approved by Elif",
                "Emre, 5000, a laptop", "  stage one:   approved by Burak",
                "Burak, 5000, a conference", "  stage one:   approved by Cem",
                "Emre, 30000, a server", "  stage one:   approved by Cem",
                "Cem, 30000, a training course", "  stage one:   approved by Deniz",
                "Emre, 500000, a new office", "  stage one:   no one may approve it"),
                by(() -> dev.kaldiroglu.dp.behavioral.chainOfResponsibility.expense.problem.oneMethod.Main.main(new String[0])));
    }

    @Test
    @DisplayName("stage two's Main prints stage two's answer for each of the six expenses")
    void stageTwoMainOutput() {
        assertEquals(List.of(
                "Emre, 800, books", "  stage two:   approved by Elif",
                "Emre, 5000, a laptop", "  stage two:   approved by Burak",
                "Burak, 5000, a conference", "  stage two:   approved by Cem",
                "Emre, 30000, a server", "  stage two:   approved by Cem",
                "Cem, 30000, a training course", "  stage two:   approved by Deniz",
                "Emre, 500000, a new office", "  stage two:   no one may approve it"),
                by(() -> dev.kaldiroglu.dp.behavioral.chainOfResponsibility.expense.problem.approverChain.Main.main(new String[0])));
    }

    @Test
    @DisplayName("in stage three the limits decide the order, not the order of the add calls")
    void stageThreeOrderComesFromTheLimits() {
        LimitTable reversed = new LimitTable()
                .add("Deniz", 200_000).add("Cem", 50_000).add("Burak", 10_000).add("Elif", 1_000);
        LimitTable table = table();
        assertEquals(SIX.stream().map(table::approve).toList(),
                SIX.stream().map(reversed::approve).toList());
    }

    @Test
    @DisplayName("stage three's Main marks the two expenses approved by the person who spent them")
    void stageThreeMainOutput() {
        assertEquals(List.of(
                "Emre, 800, books", "  stage three: approved by Elif",
                "Emre, 5000, a laptop", "  stage three: approved by Burak",
                "Burak, 5000, a conference", "  stage three: approved by Burak  <- his own expense",
                "Emre, 30000, a server", "  stage three: approved by Cem",
                "Cem, 30000, a training course", "  stage three: approved by Cem  <- his own expense",
                "Emre, 500000, a new office", "  stage three: no one may approve it"),
                by(() -> dev.kaldiroglu.dp.behavioral.chainOfResponsibility.expense.problem.limitTable.Main.main(new String[0])));
    }

    private static SkippingLimitTable skippingTable() {
        return new SkippingLimitTable()
                .add("Elif", 1_000).add("Burak", 10_000).add("Cem", 50_000).add("Deniz", 200_000);
    }

    @Test
    @DisplayName("the table that skips the submitter keeps the rule for all six expenses")
    void skippingTableIsCorrect() {
        SkippingLimitTable table = skippingTable();
        assertEquals(THE_RULE_SAYS, SIX.stream().map(table::approve).toList());
    }

    @Test
    @DisplayName("Burak's 5,000 goes to Cem and Cem's 30,000 goes to Deniz in the skipping table")
    void skippingTableMovesOn() {
        SkippingLimitTable table = skippingTable();
        assertEquals("approved by Cem", table.approve(new Expense("Burak", 5_000, "a conference")));
        assertEquals("approved by Deniz", table.approve(new Expense("Cem", 30_000, "a training course")));
    }

    @Test
    @DisplayName("the skipping table applies the submitter rule itself, in a loop over the rows")
    void skippingTableHoldsTheRuleInALoop() {
        String code = codeOf(SOURCE + "skippingTable/SkippingLimitTable.java");
        assertEquals(1, countOf(code, "while ("));
        assertEquals(1, countOf(code, "submitter()"));
        assertEquals(1, countOf(code, "higherEntry"));
        for (String name : List.of("Elif", "Burak", "Cem", "Deniz")) {
            assertEquals(0, countOf(code, name), name);
        }
    }

    @Test
    @DisplayName("the skipping table's Main prints the rule's answer for each of the six expenses")
    void skippingTableMainOutput() {
        assertEquals(List.of(
                "Emre, 800, books", "  skipping table: approved by Elif",
                "Emre, 5000, a laptop", "  skipping table: approved by Burak",
                "Burak, 5000, a conference", "  skipping table: approved by Cem",
                "Emre, 30000, a server", "  skipping table: approved by Cem",
                "Cem, 30000, a training course", "  skipping table: approved by Deniz",
                "Emre, 500000, a new office", "  skipping table: no one may approve it"),
                by(() -> dev.kaldiroglu.dp.behavioral.chainOfResponsibility.expense.problem.skippingTable.Main.main(new String[0])));
    }
}
