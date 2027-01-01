# Component demos

Requirements for the interactive demos that accompany every component. Referenced from
**[Components.md](Components.md)**; every new component MUST have a demo, and every demo MUST follow
these rules.

## Location

- Demos MUST live in the demo module of what they show (`:components:demo`, `:modifiers:demo`,
  `:formats:demo`), in a package that mirrors the component's package
  (a `components/media/SkipButton.kt` component has a `components/demo/media/SkipButtonDemo.kt` demo).
- Each demo SHOULD exist in its own `<ComponentName>Demo.kt` file.

## Pattern

A demo is one `demo(...)` definition over a `DemoState` ([why](#why-definitions)). New demos MUST follow it.
Older demos still have `remember<Component>DemoState`, `<Component>DemoStateSaver` and
`<Component>DemoControl` declarations written by hand. They are [being converted](#converting-a-demo) and
MUST NOT be copied. `SliderDemo.kt` is the reference for a component and `PixelateDemo.kt` for a modifier.

A demo file is ordered:

1. **`val <Component>Demo = demo(...)`**: its name, `rememberState`, `controls` and content.
2. **State**: `remember<Component>DemoState(...)` when its initial values come from the theme, then
   `@Stable class <Component>DemoState : DemoState()`.
3. **Shared controls** *(optional)*: `DemoControlsBuilder.<name>DemoControls(state, ...)`, for controls that
   another demo adds with different options.
4. **`@Preview`**: a private preview of the demo. Every demo MUST have one.

`<Component>Demo()` shows the demo on its own screen. A modifier's demo is a composable that calls
`ModifierDemo`, because it renders another component's demo.

## State

- State classes MUST be `@Stable` and extend `DemoState`, however simple, so other demos can embed them. A
  demo MUST NOT hold its state inline with `remember { mutableStateOf(...) }`.
- Each value MUST be declared once with `by saveable(initial)`, which saves it under its property name. A type
  without its own `saveable` overload passes a saver: `saveable(initial, saver = ...)`.
- Text fields MUST be declared with `by textField(...)`, and nested demo states with `by child(...)`.
- A value that should not survive a restore is a plain `mutableStateOf` property.
- A `DemoState` MUST be remembered with `rememberDemoState`. It keeps edited values when the theme changes and
  moves the others to the new theme.
- Setters SHOULD be `internal set`. Use a public setter only when an app screen must set the value.
- Edit the properties of a style one by one and build the style in a getter
  (`SliderStyleDemoState.sliderStyle`), so that each control can bind to a property.
- State MUST NOT hold a `Density` or a value derived from one. Convert in the content.
- Members MUST be ordered properties first, then functions. Trivial docstrings (restating the obvious) MUST
  NOT be added.

## Savers

- If a needed saver does not exist, add it next to the others in `components/util`, expose it through
  `DemoSavers`, and reuse it.
- A `<Name>DemoStateSaver` SHOULD exist only while a demo that has not been converted nests the state. Write it
  as `demoStateSaver { <Name>DemoState() }`.

## Controls

- Controls MUST be bound to state properties with the `DemoControlsBuilder` functions
  (`slider(property = state::steps, range = 0..9)`). A control is named after its property, so pass `name` only when that
  name would be wrong.
- Use `add(...)` for a control that edits something other than a single property. Reusable helpers (e.g.
  `paddingEdgesControls`) SHOULD be used instead of re-building the same control shape inline.
- Choose which controls to show with `if` and `when` in the block.
- A control that edits a `*Style` property SHOULD be in `group(name = "Style", expanded = true)`, so the demo reads as
  editing the component's style. Non-style inputs (enabled, playing, width, …) stay at the top level.
- A child demo's controls stay in the child's group even when they edit the parent's style (a
  `SecureTextField`'s reveal toggle placement lives under "Reveal toggle", not "Style"). The "Style" group is
  for the component's own style properties.
- A demo SHOULD have a control for every property of its component's style, its own or through a child demo,
  except an `Indication`, which comes from the theme.

## Composing demos

When a component renders another component, or edits a value another demo already covers, its demo MUST reuse
that demo rather than redeclaring its properties and controls:

- The parent state holds the child's with `val <child>DemoState by child(...)`, seeded from the parent's theme
  style where the child has a style.
- The parent adds the child's controls with `group(demo = <Child>Demo, state = state.<child>DemoState)`, which
  puts them in a column named after the child. Groups can nest.
- The parent renders the child with `Embed(demo = <Child>Demo, state = state.<child>DemoState, modifier = modifier)`.
- When the parent drives one of the child's inputs (a `SecureTextField`'s enabled state drives its reveal
  toggle's), or a control has no effect inside the parent (a disabled alpha in a dialog that can't be
  disabled), the child has a shared controls function with an `include<Name>Controls: Boolean = true` parameter
  and the parent passes `false`, rather than showing a control that does nothing. Likewise, it MAY take a name
  for a control whose meaning changes in the parent.
- A thin wrapper whose component adds nothing a demo can change beyond the component it wraps (`LogInButton`
  over `AuthButton`) MAY add the wrapped demo's controls directly with `include(...)`.
- A value type that several demos edit (a `TextStyle`, a `ButtonStyle`, an `EdgePlacement`) gets its own
  `<Type>DemoState` and shared controls function, in the demo file of the component that owns the type
  (`SliderStyleDemoState` lives in `SliderDemo.kt`).
- A demo with a style token control keeps a separate child state for each token's style, so that switching
  tokens shows the selected token's style.

## Converting a demo

Convert the demos that a demo nests before the demo itself.

1. Make the state extend `DemoState`. Replace constructor parameters that only existed for restoring, the key
   constants and the hand-written saver with `saveable`, `textField` and `child`.
2. Replace the Control class with the `controls` block. Keep the order and ranges of the controls, and drop
   names that the property already gives.
3. Replace the two `<Component>Demo` composables with one `demo(...)`.
4. In a parent that has not been converted, use
   `buildDemoControls { include(demo = <Child>Demo, state = state) }` for the controls and `Embed` for the content, and keep a `<Name>DemoStateSaver`.
5. Test that every property is restored (see `SliderDemoStateTest`).

## Why definitions

A hand-written demo declared each property up to four times: as state, as a key, in the saver and in a
control. Nothing failed when one was missed, and several demos lost edits on restore. Its two composables also
repeated each other's parameters, and every parent wired up the child's state, saver and controls again. With
`demo(...)` a property is declared once, and a parent reuses a child through one value.

Savers were kept over `kotlinx.serialization`, which would need a second class that mirrors each state and
serializers for Compose types. Reconsider if demo state has to be exported, such as for shareable presets.
