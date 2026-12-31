# Palette

The rules for this repository are moving from `docs/` into the harness graph, one area at a time. Each
rule lives in one of the two: update it there rather than restating it elsewhere.

## Harness

`.harness/` holds the rules that have moved, as entities that extend the core in embarrasdf/harness, which
is private. Generated copies in `.claude/` and `.agents/` load by themselves, so change the entity and run
`harness-cli sync`. The `harness` skill explains the other commands.

## Docs

Read the relevant document before changing its area:

- [`docs/Components.md`](docs/Components.md): building components (packages, file order, signatures,
  `*Style` classes), exposing their styles through the theme, `:theme:components` wrappers, screenshot tests
  and golden images, and wiring components and style editors into the demo app.
- [`docs/Demos.md`](docs/Demos.md): the demo every component needs, including its State and Control classes,
  savers, controls, and how demos reuse and nest other demos.
- [`docs/Tokens.md`](docs/Tokens.md): the primitive, semantic and component token tiers, token sets, and
  editing tokens in the theme editor.
