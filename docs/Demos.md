# Component demos

Requirements for the interactive demos that accompany every component. Referenced from
**[Components.md](Components.md)**; every new component MUST have a demo, and every demo MUST follow
these rules.

## Location

- Demos MUST live in the demo module of what they show (`:components:demo`, `:modifiers:demo`,
  `:formats:demo`), in a package that mirrors the component's package
  (a `components/media/SkipButton.kt` component has a `components/demo/media/SkipButtonDemo.kt` demo).
- Each demo SHOULD exist in its own `<ComponentName>Demo.kt` file.

## File contents & order

A demo file is ordered:

1. **`<Component>Demo(modifier, state, control)`** — the entry composable. It MUST wrap the component
   in a `Demo` (or `DemoList`), pass `control.controls` to it, and render the component inside the
   `Demo` content. `state`/`control` default to their `remember…` factories.
2. **`DemoScope.<Component>Demo(...)`** *(optional)* — an extension on `DemoScope` that renders the
   actual component, so it can be composed inside an existing `Demo`. When present, the entry
   composable delegates to it.
3. **State** — `remember<Component>DemoState(...)`, a `@Stable class <Component>DemoState(...)`, and
   (when the state is savable) a `<Component>DemoStateSaver`.
4. **Control** — `remember<Component>DemoControl(state)` and a `@Stable class
   <Component>DemoControl(state)`.
5. **`@Preview`** — a private preview of the demo. Every demo MUST have one.

Every demo MUST have State and Control classes, however simple, so other demos can embed it (see
[Composing demos](#composing-demos)). Demos MUST NOT hold their state inline with
`remember { mutableStateOf(...) }` or build their `controls` list inline.

## State & Control classes

- State and Control classes MUST be `@Stable`.
- Members MUST be ordered properties first, then functions.
- Trivial docstrings (restating the obvious) MUST NOT be added.
- Editable state exposed to controls MUST be `mutableStateOf`-backed; setters that only the demo
  framework mutates SHOULD be `internal set` (use a public setter only when an app screen must set
  it, e.g. `ButtonStyleScreen`).

## Composing demos

When a component renders another component, or edits a value another demo already covers, its demo MUST
reuse that demo's State and Control rather than redeclaring their properties and controls:

- The parent State holds the child State as a constructor `val`
  (`val textDemoState: TextDemoState = TextDemoState()`). The parent's `remember…State` seeds it, from the
  parent's theme style where the child has a style.
- The parent Saver nests the child's Saver (see [Savers](#savers)).
- The parent Control creates the child Control from the child State and puts its `controls` in an indented
  `Control.ControlColumn` named after the child ("Text", "Reveal toggle", "Placement"). Columns can nest.
- The parent renders the child through its `DemoScope.<Child>Demo(...)` where it has one.
- When the parent drives one of the child's inputs (a `SecureTextField`'s enabled state drives its reveal
  toggle's), or a control has no effect inside the parent (a disabled alpha in a dialog that can't be
  disabled), the child Control takes an `include<Name>Control: Boolean = true` flag and the parent passes
  `false`, rather than showing a control that does nothing. Likewise, a child Control MAY take a label for
  a control whose meaning changes in the parent (`ToggleDemoControl(valueName = "Revealed")`).
- A thin wrapper whose component adds nothing a demo can change beyond the component it wraps
  (`LogInButton` over `AuthButton`) MAY expose the wrapped demo's controls directly instead of nesting them in
  a column that would hold every control.
- A value type that several demos edit (a `TextStyle`, a `ButtonStyle`, an `EdgePlacement`) gets its own
  `<Type>DemoState` / `<Type>DemoControl` / `<Type>DemoStateSaver`, in the demo file of the component that
  owns the type (`EdgePlacementDemoState` lives in `EdgeLayoutDemo.kt`).
- A demo with a style token control keeps a separate child State for each token's style, so that switching
  tokens shows the selected token's style (`ButtonStyleTokenDemoState`).

## Savers

- A savable Compose/framework type MUST be persisted with a shared `*Saver` from
  `components/util` (`ColorSaver`, `DpSizeSaver`, `PaddingValuesSaver`, …) via
  `save(value = …, saver = TheSaver, scope = this)` / `map.requireRestore(key = …, saver = TheSaver)`, rather
  than hand-serialising it field-by-field.
- A State whose initial values come from the theme MUST be remembered with `rememberThemedSaveable` instead of
  `rememberSaveable`, so that a theme change keeps edited values and moves the others to the new theme.
- If a needed saver does not exist, add it next to the others in `components/util` and reuse it.
- Each `*DemoState` MUST have a `<Name>DemoStateSaver` beside it, built with `mapSaverSafe`, so its own
  demo can `rememberSaveable` it and parent demos can nest it the same way. A Saver that takes an argument
  or a type parameter is a function instead (`<name>DemoStateSaver(...)`).

## Controls

- A control that edits a `*Style` property SHOULD be grouped under a `Control.ControlColumn` named
  `"Style"` (expanded by default), so the demo reads as editing the component's style. Non-style
  inputs (enabled, playing, width, …) stay at the top level.
- A child demo's controls stay in the child's column even when they edit the parent's style (a
  `SecureTextField`'s reveal toggle placement lives under "Reveal toggle", not "Style"). The "Style"
  column is for the component's own style properties.
- A demo SHOULD have a control for every property of its component's style, its own or through a child demo,
  except an `Indication`, which comes from the theme.
- Reusable control helpers (e.g. `paddingValuesControls`, `paddingEdgesControls`, `enumControl`) SHOULD be used instead of
  re-building the same control shape inline.
