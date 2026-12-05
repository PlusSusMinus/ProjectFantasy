# Coding, documentation, and verification standards

## Readability

- Use Java naming conventions and four-space indentation.
- Prefer descriptive names such as `remainingShieldHits` over unexplained abbreviations.
- Keep methods focused on one operation. Extract concepts rather than arbitrarily targeting a line count.
- Avoid global mutable managers, magic numeric constants, and character-name conditionals.
- Keep balance values in content definitions or named configuration values.
- Use stable IDs for references; display names may change.
- Choose simple explicit code over reflection, service locators, or unnecessary frameworks.

## SOLID in this project

| Principle | Working rule |
| --- | --- |
| Single responsibility | A damage resolver does not animate sprites, award loot, or save files |
| Open/closed | Extend actions with composed effects or focused handlers; do not grow one switch over every character |
| Liskov substitution | Implementations honour the same documented input/output and error contract; do not require caller checks for concrete types |
| Interface segregation | Keep randomness, action selection, and persistence contracts small and independent |
| Dependency inversion | Domain rules depend on small contracts where external behaviour is needed; application startup supplies implementations |

Do not create an interface for every class. Add one when it represents an actual boundary or interchangeable behaviour.

## Documentation

Public APIs document their purpose, inputs, outputs, side effects, failure cases, and important invariants. Comments explain why a surprising rule exists. Avoid comments that merely restate the code.

Each action/condition definition must explain targeting, costs, timing, duration, stacking, and expiration. When changing behaviour, update the corresponding rules and tests in the same change.

Keep a brief decision log for architectural or gameplay choices that will be expensive to reverse. Label speculative designs as proposals.

## Meaningful verification

JUnit Jupiter 5.11.4 is installed. Run the existing Maven Wrapper with clean verify. Prefer tests on observable behaviour rather than private-method structure.

Priority examples:

- An invalid action leaves HP, SP, and turn state unchanged.
- Defeated units cannot act or be healed by ordinary healing.
- Healing clamps to maximum HP and uses the correct pre-heal threshold.
- Ignite ticks and expires exactly when documented.
- Saria's counter responds to attacks, ignores status damage, and never exceeds five.
- A consumed shield cannot protect a second hit unless the rule explicitly says otherwise.
- Expiring modifiers restore derived stats without corrupting base definitions.
- A restart creates clean state and a reproducible seeded encounter.
- Later: battle result application updates persistent HP and grants rewards once.

During UI work, manually verify target selection, repeated clicks, action feedback, and readable status descriptions. Rendering checks complement domain tests.

## Definition of done for an increment

1. The promised behaviour can be demonstrated.
2. Relevant rules and assumptions are documented.
3. Necessary behavioural tests and build checks pass.
4. Error/invalid-input behaviour is understandable.
5. No unrelated roster, resource, or engine scope has been added.
6. Documentation describes what exists now, separately from future plans.

