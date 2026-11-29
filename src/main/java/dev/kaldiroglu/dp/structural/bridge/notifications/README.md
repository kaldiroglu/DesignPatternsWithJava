<!--
Model: Claude Opus 5 (claude-opus-5)
Created: 2026-07-28
-->

# `bridge.notifications` — two axes that grow for unrelated reasons

*For further enquiry please contact Akin Kaldiroglu at akin@kaldiroglu.dev*

An order system has to tell people things. **What** it says (simple, urgent, digest) is
driven by the product team; **how** it goes out (email, SMS, push) is driven by users,
contracts and vendors. The two lists have nothing to do with each other — and that is the
entire problem.

## Layout

```
notifications/
├── uml/
│   ├── problem/               Bridge - Notifications (Problem) - Class Diagram
│   └── solution/              Bridge - Notifications (Solution) - Class Diagram
│                              Bridge - Notifications (Solution) - Object Diagram
│                              Bridge - Notifications (Solution) - Sequence Diagram
│                              Bridge - Notifications (Variations) - Class Diagram
├── domain/                    Recipient, Message, DeliveryResult, TransportLog,
│                              Transports — the three vendor SDKs, as given
├── problem/                   SwitchingNotifier, the class-per-pair set,
│                              EmailSender + EmailBoundUrgentNotification, and one
│                              run per slide (StageOneMain, ForgottenRuleMain,
│                              StageTwoMain, StageThreeMain)
└── solution/
    ├── classic/               Notification (+3 refinements),
    │                          NotificationChannel (+3 implementations), and
    │                          CombinationsMain, ChannelRulesMain, SwapMain
    ├── factory/               ChannelFactory, PreferenceChannelFactory,
    │                          NotificationService, and PreferenceMain,
    │                          KindAndChannelMain, ReRouteMain
    └── shared/                PooledChannel, and Main
```

## The measuring instrument

Every design here — naive and otherwise — ends at the same three vendor calls in
`Transports`, and every call is recorded by `TransportLog`. So the designs are doing
identical work on identical infrastructure, and each claim below is a count rather than an
opinion. Failures are *scripted* (`failNext(n)`), never random.

## The three naive designs (`problem`)

| Design | It works, but |
|---|---|
| `SwitchingNotifier` | 3 × 3 = **nine branches** in one class. No edit touches one axis alone. The 160-character SMS rule is in two of the three SMS branches — and `sendDigest` forgot it, so an SMS digest **throws**. |
| Class per pair | Nine classes, whose names have to state both axes. The retry loop — the only thing "urgent" means — is written once per channel. |
| `EmailBoundUrgentNotification extends EmailSender` | The notification **is** an email sender, so Bora's stored preference for SMS is silently ignored and the result still says "delivered". |

## The bridge (`solution`)

| | Naive (class per pair) | Bridge |
|---|---|---|
| 3 kinds × 3 channels | 9 classes | **6 classes** |
| A fourth channel | +3 | **+1**, no kind touched |
| A fourth kind | +3 | **+1**, no channel touched |
| Choose the channel at run time | impossible | `setChannel(...)`, or a factory |

The split to point at: **the implementor answers questions about the channel**
(`addressOf`, `maxBodyLength`, `supportsSubject`, `deliver`) and knows nothing about
notifications. The abstraction composes those primitives and never asks which channel it is
holding — there is no `instanceof` anywhere in the solution package.

One long message, one `UrgentNotification` class, three channels: **218 characters over
email, 160 over SMS, 120 over push.**

## Variations

| Variation | GoF issue | What it answers |
|---|---|---|
| `solution/factory` | GoF implementation issue 2 (creating the right Implementor object), p. 155 | *Who* chooses the implementor — here, the recipient's stored preference, at run time |
| `solution/shared` | GoF implementation issue 3 (sharing implementors), p. 155 | One channel object serving many notifications, and what that costs in shared state |

## What the tests establish — 31 tests

| Test | Count | Point |
|---|---|---|
| `ProblemTest` | 10 | The three naive designs work; the switch has nine branches and states the SMS rule in two of its three SMS branches, so the digest forgot it; a class per pair is the product of the axes; inheriting the channel makes twelve classes against nine and cannot follow the user's preference; all three put the same messages on the wire |
| `ClassicBridgeTest` | 11 | Every kind over every channel from 3 + 3 classes; the retry lives in one place; the channel's limit is asked for; a channel without a subject gets one in the body; the channel is swapped on a live notification; a refined abstraction holds state and still knows nothing about channels; a digest keeps its messages after a failed send; a new channel or a new kind is one class; the class arithmetic is counted from the package; a notification needs a channel |
| `VariationsTest` | 8 | The factory reaches each recipient on the channel they chose, chooses kind and channel independently, and takes a fourth channel without touching a kind; one shared channel serves many notifications over one connection, against three without sharing; the abstractions hold the same object; a pooled channel behaves like the one it wraps; the shared run prints `is GoF consequence 3 (hiding implementation details from clients).` |
| `DesignComparisonTest` | 2 | All three designs send the same urgent email; a fourth channel is one class in the bridge, and every kind can use it |

## Run it with

```bash
mvn -o test -Dtest='ProblemTest,ClassicBridgeTest,VariationsTest,DesignComparisonTest'

java -cp target/classes dev.kaldiroglu.dp.structural.bridge.notifications.solution.classic.CombinationsMain
java -cp target/classes dev.kaldiroglu.dp.structural.bridge.notifications.solution.classic.ChannelRulesMain
java -cp target/classes dev.kaldiroglu.dp.structural.bridge.notifications.solution.classic.SwapMain
java -cp target/classes dev.kaldiroglu.dp.structural.bridge.notifications.problem.StageOneMain
java -cp target/classes dev.kaldiroglu.dp.structural.bridge.notifications.problem.ForgottenRuleMain
java -cp target/classes dev.kaldiroglu.dp.structural.bridge.notifications.problem.StageTwoMain
java -cp target/classes dev.kaldiroglu.dp.structural.bridge.notifications.problem.StageThreeMain
java -cp target/classes dev.kaldiroglu.dp.structural.bridge.notifications.solution.factory.PreferenceMain
java -cp target/classes dev.kaldiroglu.dp.structural.bridge.notifications.solution.factory.KindAndChannelMain
java -cp target/classes dev.kaldiroglu.dp.structural.bridge.notifications.solution.factory.ReRouteMain
java -cp target/classes dev.kaldiroglu.dp.structural.bridge.notifications.solution.shared.Main

find uml -name "*.puml" -exec plantuml -tpng {} \;
```
