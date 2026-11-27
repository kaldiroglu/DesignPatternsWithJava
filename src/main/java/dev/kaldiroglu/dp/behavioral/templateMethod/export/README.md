# Template Method — exporting a report

*Claude Opus 5.5 (claude-opus-5-5) — Created on 2026-10-08*

For further enquiry please contact Akin Kaldiroglu at akin@kaldiroglu.dev

The main worked example of the Template Method deck. A reporting tool exports the same
report as CSV, HTML or Markdown. Every export must check the user's permission first and
write an audit record last; the auditors depend on it.

## Three attempts — `problem`

| Stage | Classes | What it gets right | What it costs |
|---|---|---|---|
| one | `copies`: `StandaloneCsvExport`, `StandaloneHtmlExport` | Simple | Each format copies the whole algorithm |
| two | `switching`: `SwitchingExporter`, `Format` | The algorithm is written once | Every format is a branch in this one class |
| three | `baseClass`: `ExportSupport`, `CsvExport`, `MarkdownExport` | Shared steps, and any team can add a format | Each subclass writes the order of the steps |

**Where stage three fails.** `MarkdownExport` was written later and never calls
`recordAudit`. It compiles and makes a correct file, and its exports are missing from the
audit log. The steps were shared; the algorithm was not.

| Run this | Slide | What it prints |
|---|---|---|
| `copies.Main` | stage one | Mert, who may not export, is refused by both copies; then the audit log after Deniz's CSV and HTML exports: two lines |
| `switching.Main` | stage two | Mert is refused for CSV and HTML; then the same two audit lines, from the switching exporter |
| `baseClass.MissingAuditMain` | the problem with stage three | The Markdown file; Mert refused by `MarkdownExport`, which checks permission but never audits; then an audit log with the CSV export only |

`common.SampleReport` holds the report and two users: Deniz may export it, Mert may not. Every stage
checks permission correctly, so Mert is always refused and never audited; only the audit step
is forgotten, in stage three.

## The pattern — `solution`

| Class | Role | What it does |
|---|---|---|
| `ReportExporter` | AbstractClass | `export()` is the template method, and `final`. `header`, `row` and `extension` are abstract; `footer` is a hook. |
| `CsvExporter`, `HtmlExporter`, `MarkdownExporter` | ConcreteClass | Only the text of each format. `HtmlExporter` also uses the hook. |
| `ThreeExportsMain` | — | Exports the report in the three formats and prints each file |
| `AuditLogsMain` | — | Runs stage three and the solution on the same report, and prints both audit logs |

## Run it with

```bash
cd ~/"Development/Java/Idea/Design Patterns/Design Patterns with Java"
mvn -o -q compile

# the three attempts, one slide at a time
java -cp target/classes dev.kaldiroglu.dp.behavioral.templateMethod.export.problem.copies.Main
java -cp target/classes dev.kaldiroglu.dp.behavioral.templateMethod.export.problem.switching.Main
java -cp target/classes dev.kaldiroglu.dp.behavioral.templateMethod.export.problem.baseClass.MissingAuditMain

# the pattern
java -cp target/classes dev.kaldiroglu.dp.behavioral.templateMethod.export.solution.ThreeExportsMain
java -cp target/classes dev.kaldiroglu.dp.behavioral.templateMethod.export.solution.AuditLogsMain

# the tests of this example
mvn -o -q test -Dtest='dev.kaldiroglu.dp.behavioral.templateMethod.export.**'
```
