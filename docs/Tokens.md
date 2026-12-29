# Design tokens

Requirements for adding and organizing theme tokens, plus a reference for the token model that
`PaletteTheme` exposes. The `MUST`/`SHOULD`/`MAY` items are rules a new token is expected to follow;
the surrounding prose explains the model those rules build on. Component-tier styling has its own
requirements in **[Components.md](Components.md)** — this document covers the primitive/semantic model
those build on and cross-links rather than repeats the component rules.

## Tiers

Tokens are organized into three tiers, each building on the one before:

- **Primitive** — unopinionated, context-free raw values (a font family, a shape, an indication
  effect). Primitives carry no design intent; they are the catalog a theme chooses from.
- **Semantic** — design-intent tokens that give primitives meaning in context (`ColorToken.Primary`,
  `TypographyToken.Display`, `ShapeToken.Surface`). A semantic token selects a primitive (or, for
  color, holds the values directly) and is what app code and component styles reference.
- **Component** — per-component styling assembled from semantic tokens (`ButtonStyleTokenSet`,
  `TextStyleTokenSet`), resolving to the headless `*Style` a component consumes.

- A new token MUST be placed in the tier that matches its role, by this test: a **capability** is
  primitive, a **choice** is semantic, a **component's assembled styling** is component-tier.
  "ColorSplit is an available effect" is primitive; "interactions use ColorSplit" is semantic; "the
  primary button uses these tokens" is component-tier.
- Tokens MUST depend only downward — component references semantic, semantic references primitive. A
  primitive MUST NOT reference a semantic or component token.

## Accessors

Each tier is reachable from `PaletteTheme`, and each has one editable holder type provided through one
composition local:

| Tier | Accessor | Holder | Local |
| --- | --- | --- | --- |
| Primitive | `PaletteTheme.primitive` | `PrimitiveTokens` | `LocalPrimitiveTokens` |
| Semantic | `PaletteTheme.semantic` | `SemanticTokens` | `LocalSemanticTokens` (+ `LocalIsDarkMode`) |
| Component | `PaletteTheme.component` | `ComponentTokens` | `LocalComponentTokens` |

- Each tier MUST expose exactly one holder type, provided through exactly one composition local, and be
  reachable via `PaletteTheme.<tier>`. A new token belongs on its tier's existing holder — it MUST NOT
  introduce a second holder or a per-value composition local.

`PaletteTheme` provides these locals from the tokens passed to it:

```kotlin
PaletteTheme(
    primitive: PrimitiveTokens = PrimitiveTokens(),
    semantic: SemanticTokens = SemanticTokens(),
    component: ComponentTokens = ComponentTokens(),
    isDarkMode: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
)
```

## Primitive tier

Primitives are stored on `PrimitiveTokens` as maps from a primitive token enum to its resolved value,
exposed through `PaletteTheme.primitive`:

- `PaletteTheme.primitive.fontFamily` — `Map<FontFamily, ComposeFontFamily>`
- `PaletteTheme.primitive.fontWeight` — `Map<FontWeight, ComposeFontWeight>`
- `PaletteTheme.primitive.fontStyle` — `Map<FontStyle, ComposeFontStyle>`
- `PaletteTheme.primitive.shape` — `Map<ShapePrimitiveToken, Shape>`
- `PaletteTheme.primitive.indication` — `Map<IndicationPrimitiveToken, IndicationTokenSet>`
- `PaletteTheme.primitive.easing` — `Map<EasingPrimitiveToken, EasingCurve>`
- `PaletteTheme.primitive.duration` — `Map<DurationPrimitiveToken, Int>` (milliseconds)
- `PaletteTheme.primitive.dampingRatio` — `Map<DampingRatioPrimitiveToken, Float>`
- `PaletteTheme.primitive.stiffness` — `Map<StiffnessPrimitiveToken, Float>`

The map form keeps primitives editable (e.g. the `RoundRect` shape's corner radius, or an indication's
amount and colour mode) and in one place. Requirements for a new primitive family:

- A primitive value MUST be unopinionated — a raw capability with no design intent. Anything that
  encodes a *choice* belongs in the semantic tier.
- A primitive family MUST be exposed as a `Map<*PrimitiveToken, Value>` on `PrimitiveTokens`,
  populated from the token enum (`entries.associateWith { … }`).
- A primitive token enum MUST either convert itself to its value (`FontFamily.Monospace
  .toComposeFontFamily()`) or carry a `default` (`ShapePrimitiveToken.RoundRect.default`,
  `IndicationPrimitiveToken.ColorSplit.default`).
- A primitive whose value bundles parameters (like an indication's amount + colour mode) SHOULD use a
  `*TokenSet` that builds the value via a resolver (see [Token sets](#token-sets)); simple primitives
  (shape, font) resolve directly.

## Semantic tier

Semantic tokens are the editable inputs on `SemanticTokens`; `PaletteTheme.semantic.<family>` (color,
typography, shape, dimension, interaction, format, …) exposes the value components consume, resolving
where needed. Most families follow one shape: a `*Token` enum selects a primitive, and the accessor
resolves that selection through the tier below. A few families carry extra behavior worth calling out:

- **Color** holds its `light`/`dark` `ColorScheme`s directly (there is no color primitive tier), and
  `PaletteTheme.semantic.color` resolves the active one on read from `LocalIsDarkMode` — dark mode is
  runtime state, not a token.
- **Typography** resolves a whole ramp: each `TypographyToken` selects primitive
  `FontFamily`/`FontWeight`/`FontStyle` tokens plus its own size/line-height/letter-spacing, so its
  accessor memoizes the resolved `Typography`.
- **Interaction** additionally exposes `PaletteTheme.semantic.indication`, a convenience that resolves
  the default interaction token to its `Indication` for the many component styles that just want "the"
  indication.
- **Dimension** groups the size families under `PaletteTheme.semantic.dimension`, split by the *role*
  a value plays:
  - `.spacing` — space **between** items (gaps in a `Row`/`Column`, item/row/content spacing). The
    `Spacing` scale is a set of `Dp` steps (`none`/`xs`/`small`/`medium`/`large`) selected by
    `SpacingToken`; `none` (= `0.dp`) is a real step so a zero gap or a zeroed padding edge is a token,
    not a literal.
  - `.padding` — space **inside** a component (internal insets). A `PaddingScheme` of named
    `PaddingValuesToken`s that resolve to a `PaddingValuesTokenSet` (a `SpacingToken` per edge) and then
    to `PaddingValues` through the spacing scale — padding never embeds raw `Dp`s, it selects spacing
    tokens per edge.
  - A `PaddingValuesToken` exists **only for an inset whose edges differ** — asymmetric (`Wide` =
    `Large`/`Small`/`Large`/`Small`, wider horizontally than vertically) or directional (some edges
    `None`). A **uniform** inset carries no per-edge information, so it is expressed straight from a
    single spacing step (`PaddingValues(dimension.spacing.medium)`), not a token.
  - `.size` — how big an element **is** (icon/glyph sizes, min touch target). Distinct from spacing
    (*between*) and padding (*inside*). Unlike spacing, `SizeToken` is named by **role** rather than
    magnitude (like `ColorToken`, not `SpacingToken`) — `TouchTargetMin`, `IconSmall`, … — because
    sizes serve distinct purposes at very different scales, and a single small/medium/large ramp can
    neither convey purpose nor stretch (a large component isn't "xLarge"). Only tokens with a real
    consumer live here; add more as components need them. Components stay headless, so a `SizeToken`
    resolves to a `Dp` in the theme (`SizeToken.IconSmall.toSize()`) and is fed into the component's
    style, exactly like `ColorToken.toColor()`.

- **Animation** holds two scales alongside its spec presets. `PaletteTheme.semantic.animation.duration`
  is a magnitude scale (`DurationToken`: `None`/`Short`/`Medium`/`Long`/`ExtraLong`/`ExtraExtraLong`)
  whose steps each select a step on the primitive duration ramp; `.easing` is a role scale
  (`EasingToken`: `Linear`/`Standard`/`Decelerate`/`Accelerate`/`Emphasized`) whose roles each select a
  primitive curve. Specs select from these scales, never from the primitives, so re-pointing `Medium`
  at a longer ramp step slows every animation that uses medium. Springs are the exception: a spring's
  damping ratio and stiffness select primitives directly, because no role layer has been needed yet.

- **Layout** holds how content is placed relative to other content. `PaletteTheme.semantic.layout.edgeSlot`
  resolves edge slot tokens to the `EdgeSlotStyle` an `EdgeLayout` slot uses: an alignment along the edge plus
  a `SpacingToken` gap. Edge slot tokens are named by **role**, not magnitude, because a magnitude ramp would
  only repeat the spacing scale. Each axis has its own token type, both implementing the sealed
  `EdgeSlotToken`: `InlineSlotToken` for content beside the main content (leading, trailing) and
  `StackedSlotToken` for content above or below it (top, bottom). A role is added as an entry on its axis's
  enum, so the compiler keeps it to the edges it was designed for. Which edge content sits on is a
  component's choice, so it lives in the component tier: `EdgePlacementTokenSet.Inline(InlineEdge, InlineSlotToken)`
  or `.Stacked(StackedEdge, StackedSlotToken)`, and `EdgeLayoutStyleTokenSet` takes inline tokens for its
  leading and trailing edges and stacked tokens for its top and bottom.

Requirements for a new semantic token:

- A semantic token MUST express design intent by **selecting** a primitive (`ShapeToken` → a
  `ShapePrimitiveToken`, `TypographyToken` → primitive font tokens) rather than embedding a raw value —
  except color, which holds its `light`/`dark` `ColorScheme`s directly because there is no color
  primitive tier.
- A semantic accessor MUST resolve on read from its tier local and MUST NOT cache a resolved value on
  the holder. Resolution that is more than a cheap branch SHOULD be memoized in the accessor (as
  typography's ramp is).
- Runtime state that isn't a token (dark mode) MUST NOT live on `SemanticTokens`; it is provided
  separately (`LocalIsDarkMode`) and folded in during resolution.

## Component tier

Component tokens assemble a component's style out of semantic tokens. `ComponentTokens` holds one
`Map<*Token, *TokenSet>` per token family (`text`, `button`, `surface`, `border`, …), and
`PaletteTheme.component` exposes the resolved styles through the `*Styles` facades that mirror the
component packages:

- `PaletteTheme.component.core.button.primary`, `…core.surface.default`, `…core.text.titleMedium`
- `PaletteTheme.component.media.playPauseButton`, `…color.colorDisplay`, …

The requirements for a component `*Style` getter and its `*TokenSet` (reuse existing theme values,
expose a resolver, `.copy()` only in the theme layer, …) live in
**[Components.md → Theme](Components.md#theme)** and
**[Components.md → Token sets](Components.md#token-sets)** — they are not repeated here.

## Token sets

All three tiers share one editing pattern: a token whose value is itself a bundle of other tokens or
parameters is backed by a `*TokenSet`. A `*TokenSet` holds the token selections and literals for one
token (e.g. `TypographyTokenSet` holds primitive `FontFamily`/`FontWeight`/`FontStyle` plus
size/line-height/letter-spacing; `IndicationTokenSet` holds an effect's parameters such as amount and
colour mode). Most are data classes; `IndicationTokenSet` is a sealed type with one variant per effect.

Requirements for a new `*TokenSet`:

- Each `*Token` enum entry MUST carry a `default: *TokenSet`.
- The current set for every token MUST be stored in the tier holder as a `Map<*Token, *TokenSet>` (one
  map per family), populated by `*Token.entries.associateWith { it.default }` — e.g.
  `SemanticTypography.tokens`, `ComponentTokens.button`.
- A `*TokenSet` MUST expose a resolver (`toComposeTextStyle`, `toComponentStyle`, `toIndication`, …)
  that turns it into the final value, looking any token selections up through the tier below.

This is why `PrimitiveTokens.indication`, `SemanticTypography.tokens`, `ShapeScheme`,
`InteractionScheme`, and `ComponentTokens` all read the same way: a map of tokens to selections or
parameters that resolves on read.

## Decomposing tokens

A token should capture **one design decision**, at the **lowest tier** that decision can live in.
When a value bundles several decisions, split it until each piece can be themed on its own, then
compose the pieces back together by reference. The animation and motion families are the worked
example: a screen transition began as a single token that fixed its choreography, timing and curve
together, and is now decomposed into layers that each own one decision.

| Layer | Tier | Example | The decision it owns |
| --- | --- | --- | --- |
| Motion | Semantic | `TransitionToken.Enter` → `[Fade, Translate(X, 0.2)]` | Which properties move, in what order |
| Animation | Semantic | `FiniteAnimationToken.Default` → `Tween(duration = Medium, easing = Standard)` | Which tempo drives a motion |
| Duration and easing scales | Semantic | `DurationToken.Medium` → `Duration300`; `EasingToken.Standard` → `EaseInOut` | What "medium" and "standard" mean for this theme |
| Duration, easing, spring | Primitive | `DurationPrimitiveToken.Duration300` → 300 ms; `EasingPrimitiveToken.EaseInOut` → cubic (0.4, 0, 0.2, 1) | The menu of available time, curve and physics values |

Each layer changes independently: retuning the `Duration300` step to 280 ms retimes every role that
selects it; pointing `Medium` at `Duration500` slows every animation that uses medium; switching the
`Default` tempo to a spring re-drives every motion effect that references it; adding a `Scale` to the
enter transition touches nothing below it.

- **One decision per token.** A token that bundles independent decisions MUST be split so each can be
  themed on its own. The test: could a theme reasonably want to change one of them without the
  others? *Animation:* a transition's choreography (fade + translate) and its tempo are independent,
  so motion and animation are separate families.
- **Primitives are the options; semantic tokens are the decisions.** The primitive tier is a curated
  menu of available values. Curating it (which blues, which durations) is itself a choice, and that
  is fine: what a primitive MUST NOT encode is *what a value is for*. The test: can you describe the
  token without saying where, when or how much it is used? "300 ms" and "ease in-out" pass; "medium"
  and "standard" don't, because they only mean something relative to how the theme uses them, so
  they belong in the semantic tier.
  - A raw value — a duration, an easing curve, a spring's damping ratio or stiffness, a shape, a font
    — MUST be a primitive token that the semantic tier selects rather than embeds. Prefer one
    primitive family per kind of value over a bundled preset, so each can be retuned independently.
  - A primitive name MUST describe the value, not its use: a value on a numeric ramp is named by
    its default (`Duration300`, like a color ramp's `Blue100`), a curve by its shape (`EaseInOut`),
    and a value the platform standardizes by the platform's name for it (`FontWeight.Bold`, and the
    spring constants `StiffnessPrimitiveToken.Medium`, which mirror Compose's `Spring.Stiffness*`).
  - A semantic name describes the magnitude or role it plays (`DurationToken.Medium`,
    `EasingToken.Decelerate`), so re-pointing it changes what the theme means by that word.
  - *Animation:* `Tween` holds no milliseconds and no control points; it selects `DurationToken` and
    `EasingToken`, which the theme maps onto `DurationPrimitiveToken` and `EasingPrimitiveToken`.
    `Spring` selects `DampingRatioPrimitiveToken` and `StiffnessPrimitiveToken` directly, and those
    are separate scales rather than one "spring preset".
- **Reference by token, not by value.** A token that composes others SHOULD hold references
  (`EasingValue.Preset(EasingToken.Standard)`, `FiniteAnimationToken.Default`), so an edit to the referenced token
  propagates. An inline value is a deliberate escape hatch (`EasingValue.Custom` for a one-off
  curve), not the default. A parameter that is not a decision worth theming on its own — a repeat's
  iteration count, an effect's scale factor — MAY stay literal, like a `*TokenSet`'s literals.
- **Layer families within a tier toward the more primitive.** [Tiers](#tiers) only allows references
  downward across tiers; within a tier, a family MAY reference another family that is more
  primitive than itself, and references MUST NOT form a cycle. *Animation:* motion → animation tempos →
  duration and easing scales → (primitive) duration ramp, curves and spring constants. Padding → spacing in the dimension family has the same
  shape.
- **Split along what consumers need guaranteed.** When consumers need different guarantees from a
  family, split it along that line and express the guarantee as a type the consumer can demand.
  *Animation:* finite and infinite tokens are separate families because a transition must settle
  and a loading spinner must loop; `TransitionEffect.animation` is a `FiniteAnimationToken`, so an
  infinite animation cannot be wired into a transition. When the value itself is a type hierarchy:
  - Make the guarantee a marker interface that cuts across the hierarchy rather than a branch of it:
    `AnimationSpec.Finite` is implemented by tweens, snaps, springs and finite repeats alike.
  - Prefer a sealed hierarchy over a generic when variants differ in a guarantee. Kotlin has no
    conditional conformance, so a `Repeat<Count>` could not be finite for one count and not another;
    sealed `Repeat.Finite` and `Repeat.Infinite` each choose their own supertypes.
  - Apply a marker only to variants that genuinely have the guarantee.

The theme editor mirrors the decomposition, one screen per layer: each screen edits its own layer's
values and only *selects* tokens from the layer below (see
**[Components.md → Demo app: theme editor](Components.md#demo-app-theme-editor)**).

## Editing tokens

The demo app's theme editor drives tokens through `ThemeController`, which wraps a `ThemeState`
(`primitive`, `semantic`, `component`, `isDarkMode`, and the resolved `colorScheme`).

- Edits MUST go through the tier's `ThemeController.update*` (or `setIsDarkMode`) and replace tokens by
  value; an editor MUST NOT mutate a resolved value:
  - `themeController.updatePrimitive { it.copy(shape = it.shape + (ShapePrimitiveToken.RoundRect to …)) }`
  - `themeController.updateSemantic { it.copy(interaction = it.interaction.copy(IndicationToken.Default, …)) }`
  - `themeController.updateComponent { it.copy(button = it.button + (token to …)) }`
  - `themeController.setIsDarkMode(true)`

`PaletteTheme` re-provides the tier locals from the updated `ThemeState`, and the `@Composable`
accessors re-resolve. The editor-screen requirements are in
**[Components.md → Demo app: theme editor](Components.md#demo-app-theme-editor)**.
