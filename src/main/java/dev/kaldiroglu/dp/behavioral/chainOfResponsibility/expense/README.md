# Chain of Responsibility — who approves an expense

*Claude Opus 5.5 (claude-opus-5-5) — Created on 2026-10-09*

For further enquiry please contact Akin Kaldiroglu at akin@kaldiroglu.dev

The main worked example of the Chain of Responsibility deck. A company's expense rule:
every expense is approved by someone with enough authority, and never by the person who
spent it. Elif leads the team (up to 1,000), Burak manages (10,000), Cem directs (50,000),
and Deniz is the CFO (200,000).

## Three attempts — `problem`

| Stage | Class | What it gets right | What it costs |
|---|---|---|---|
| one | `oneMethod.ApprovalService` | Correct | Every name, limit and rule in one method |
| two | `approverChain`: `TeamLead`, `Manager`, `Director`, `Cfo` | Each rule is with its approver | Each approver creates the next one by class; the order is fixed in code |
| three | `limitTable.LimitTable` | No names in code; a level is one more row | It chooses by amount alone |

**Where stage three fails.** Burak spends 5,000 on a conference, and the table sends it to
Burak, who approves his own expense. Cem's 30,000 goes to Cem. Stages one and two send them
to Cem and Deniz.

**Repairing stage three in the table.** `skippingTable.SkippingLimitTable` moves to the next higher limit
when the approver it finds is the submitter. Its answers are right, but one method
still decides for every approver: the approvers are only names, so a rule for one of them
puts that name back in the method. The loop walks the rows in order of limit, as a chain
walks its links, but no approver decides anything.

Each stage has its own package under `problem`, with a `Main` that prints only what its slide
shows: `oneMethod.Main`, `approverChain.Main`, `limitTable.Main` and `skippingTable.Main`.
`limitTable.Main` marks the two expenses approved by the person who spent them.
`common.SampleExpenses` holds the six expenses, and `common.Expense` is the expense they share.

## The pattern — `solution`

| Class | Role | What it does |
|---|---|---|
| `ExpenseHandler` | Handler | Knows the next link; asks itself first, then passes the expense on |
| `Approver` | ConcreteHandler | Approves if the amount is within its limit and the expense is not its own |
| `AuditLog` | ConcreteHandler | Records every expense and always passes it on |
| `SixExpensesMain` | Client | Runs six expenses through every design and through the chain |
| `AuditLogMain` | Client | Sends the six expenses into the chain and prints how many the audit log saw: 6 |
| `SampleChain` | — | The six claims, and the chain: the audit log, then the four approvers |

An expense of 500,000 reaches the end of the chain, and the answer is "no one may approve
it".

## A variation — `list`

The same chain, kept as a list instead of a `next` field in each handler. `ApprovalChain`
holds the handlers in order, and its `handle` loop asks each one in turn. `Link` has one
method, `tryToHandle`, and no handler has a field for another handler.

| Class | Role | What it does |
|---|---|---|
| `Link` | Handler | Answers by its own rule, or returns `null` to let the next one try |
| `Approver`, `AuditLog` | ConcreteHandler | The same rules as in `solution` |
| `ApprovalChain` | — | Keeps the handlers in a list, and passes the expense along it |
| `ListChainMain` | Client | Sends the six expenses through the list; the answers are the same as the chain's |

Each handler still decides by its own rule. That is the difference from
`problem.skippingTable.SkippingLimitTable`, whose loop walks names and makes every decision itself.

## Diagrams

`uml/` holds the class diagrams of the problem and the solution, and a sequence diagram of
Burak's 5,000 for a conference in the solution: the audit log records it, Elif's limit is
too low, Burak is the submitter, and Cem approves it. `Expense (List) - Class Diagram`
shows the variation.

## Run it with

```bash
cd ~/"Development/Java/Idea/Design Patterns/Design Patterns with Java"
mvn -o -q compile

# the three attempts, one stage at a time
java -cp target/classes dev.kaldiroglu.dp.behavioral.chainOfResponsibility.expense.problem.oneMethod.Main
java -cp target/classes dev.kaldiroglu.dp.behavioral.chainOfResponsibility.expense.problem.approverChain.Main
java -cp target/classes dev.kaldiroglu.dp.behavioral.chainOfResponsibility.expense.problem.limitTable.Main
java -cp target/classes dev.kaldiroglu.dp.behavioral.chainOfResponsibility.expense.problem.skippingTable.Main

# the pattern
java -cp target/classes dev.kaldiroglu.dp.behavioral.chainOfResponsibility.expense.solution.SixExpensesMain
java -cp target/classes dev.kaldiroglu.dp.behavioral.chainOfResponsibility.expense.solution.AuditLogMain

# the variation: the chain kept as a list
java -cp target/classes dev.kaldiroglu.dp.behavioral.chainOfResponsibility.expense.list.ListChainMain

# the tests of this example
mvn -o -q test -Dtest='dev.kaldiroglu.dp.behavioral.chainOfResponsibility.expense.**'
```
