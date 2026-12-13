[![Release](https://jitpack.io/v/umjammer/vavi-idea-plugin-tweaks.svg)](https://jitpack.io/#umjammer/vavi-idea-plugin-tweaks)
[![Java CI](https://github.com/umjammer/vavi-idea-plugin-tweaks/actions/workflows/maven.yml/badge.svg)](https://github.com/umjammer/vavi-idea-plugin-tweaks/actions/workflows/maven.yml)
[![CodeQL](https://github.com/umjammer/vavi-idea-plugin-tweaks/actions/workflows/codeql.yml/badge.svg)](https://github.com/umjammer/vavi-idea-plugin-tweaks/actions/workflows/codeql.yml)
![Java](https://img.shields.io/badge/Java-25-b07219)

# vavi-idea-plugin-tweaks

<img alt="logo" src="src/test/resources/duke_idea_plugin_tweaks.png" width="160" />

small tweaks for intellij idea java editing

## Install

 * `mvn package`, then install `target/vavi-idea-plugin-tweaks-*.zip` by "Settings → Plugins → ⚙ → Install Plugin from Disk..."
 * [maven](https://jitpack.io/#umjammer/vavi-idea-plugin-tweaks)

## Usage

 * structure view (junit5)
   * a `@DisplayName` value is shown at right of a method (or a `@Nested` class) name
   * speed search in the structure view also matches display names
 * java editor
   * click a class or an interface in `extends`/`implements`, methods overriding/implementing it are highlighted
   * the highlights are removed by the next click, escape or a text change
 * intentions/quick fixes
   * the alt+enter popup and the top fix of a problem tooltip are ordered by how many times you applied them
     * by the family first (e.g. "Update version" for "Update version to 1.2.3"), then by the text
     * counted only when applied from a popup or a tooltip shown within a minute, once for each
   * counts are stored in `vaviTweaksIntentionUsage.xml` in the ide config
   * java and xml files (incl. html, `intentionsOrderProvider` is a per language extension)
 * "Math.clamp() can be used" inspection (`MathClampMigration`, new in 2026.1)
   * hidden where its quick fix makes a wrong replacement, also for "fix all" and code cleanup
   * the ide's quick fix is buggy
     * "brave mode" is on by default (its description says the opposite), every non-constant leaf of the nested call
       is offered as the value to clamp in the source order, `Math.max(lo, Math.min(hi, x))` is offered
       `Math.clamp(hi, lo, x)` first
     * `min <= max` is never proven, `Math.clamp()` throws `IllegalArgumentException` if not
       (e.g. `Math.min(d.length, Math.max(4, n))` → `Math.clamp(n, 4, d.length)` for an array shorter than 4)
   * kept only if all values offered are right and the data flow proves `min <= max` for each
 * markdown editor
   * the editor/preview split follows "Settings → Languages & Frameworks → Markdown → Preview layout"
     * the setting defaults to "Split horizontally" (set once for each project, a later change is kept)
     * the ide ignores "Split horizontally" (preview below the editor) and always splits side by side,
       or uses the orientation saved per file in the workspace
   * the split button on the editor's toolbar changes the orientation of that editor (until it is reopened
     or the setting is changed)
 * xml editor (pom.xml etc.)
   * folding states are kept when a file is closed and reopened (the ide forgets them now and then)
     * recorded on closing by tag paths (e.g. `project[0]/build[0]/plugins[0]/plugin[2]`), applied on reopening
       after the ide restored its own, only differences are changed
     * `idea.log` shows "restored n folding state(s) the platform forgot" when it worked,
       or "checked n folding state(s), the platform restored them" when nothing was needed
     * kept in memory for the session only, restarts are left to the ide
 * "Find in Files..." popup
   * the size you resized it to is kept (the ide forgets it now and then and opens it at the default size)
     * the ide keeps the size per project in the workspace, drops it when not updated for 100 days, and falls back
       to `window.state.xml` (keyed by the screen configuration, not always carried over to a new ide version)
     * recorded when you resized the popup (not when the ide fitted it to a smaller screen), handed to the ide
       right before "Find in Files" or "Replace in Files" opens the popup, for all projects
   * stored in `vaviTweaksFindPopupSize.xml` in the ide config
   * `idea.log` shows "find popup size ... is restored to ..." when it worked
 * service loader file (`META-INF/services/foo.bar.Baz`)
   * in the completion popup (basic completion), `shift enter` inserts all implementations of the service at once
     instead of the selected one (the popup shows "Press ⇧⏎ to insert all" at the bottom)
   * candidates are classes in the production sources (not tests, not libraries) of the file's module
     which `ServiceLoader` can load (public, concrete, static nested classes included, a public no-arg constructor
     or a public static `provider()` method), matching the text typed in the line
   * already listed classes are skipped, inserted ones are sorted
   * the key is "Insert All Service Providers" in the keymap settings, it takes priority over
     "Start New Line" only while the popup is shown

## References

- [jb neglect of intentions/quick fixes 14y](https://youtrack.jetbrains.com/issue/IDEA-88512/I-want-to-be-able-to-customize-the-order-of-quickfixes-intention-actions)

## TODO

 * intention ordering for other languages (kotlin etc.)
 * `IntentionsOrderProvider` is an `impl` package api, may break on ide updates
 * idea updater

---

<sub>image designed by @umjammer, drawn by nano banana</sub>
