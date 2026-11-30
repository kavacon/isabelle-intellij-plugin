# Isabelle/HOL IntelliJ Plugin

Modern Isabelle/HOL and Isar language support for IntelliJ IDEA.

## Features

- **Language & Syntax Support (`.thy`)**:
  - Lexer and PSI parser for Isabelle/HOL outer syntax (`theory`, `imports`, `begin`, `definition`, `fun`, `datatype`, `lemma`, `theorem`, `proof`, `qed`, `by`, `apply`, `done`, `sorry`) and Isar structured proofs (`fix`, `assume`, `have`, `show`, `obtain`, `let`, `using`, `unfolding`).
  - Support for nested `(* ... *)` comments, `--` line comments, nested `‹...›` cartouches, `\<symbol>` escapes, and `?schematic` variables.
  - Brace matching, commenting, and customizable color settings.
- **Navigation & Variable Lookup**:
  - **Go to Declaration (`Ctrl+B` / `Cmd+Click`)**: resolves both outer-syntax references (`using`, `unfolding`, `by (simp add: ...)`) and inner-syntax identifiers inside `"..."` and `‹...›` to local `fix`/`assume`/`have` bindings, current-file definitions/lemmas (`_def` suffix aware), and other `.thy` files in the project.
  - **Go to Symbol (`Ctrl+Alt+Shift+N`)** & **Find Usages (`Alt+F7`)** across `.thy` files.
  - **Quick Documentation (`Ctrl+Q`)** for declarations and proof steps.
- **Native Proof Stepping & Outcome Investigation**:
  - **Step Forward** (`Ctrl+Alt+Down`), **Step Back** (`Ctrl+Alt+Up`), **Step to Caret** (`Ctrl+Alt+Right`), and **Reset Proof State**.
  - Editor range highlights for verified commands, `sorry` warnings, and errors.
  - **Isabelle Proof State** tool window showing active subgoals, fixed variables, assumptions, diagnostics, and a clickable step history to inspect any block or line.
- **Isabelle Server Integration**:
  - Configurable `isabelle` executable, default logic (`HOL`), and `isabelle server` JSON-lines protocol client with offline fallback to the built-in Local Isar Analyzer.

## Building & Testing

```bash
./gradlew test
./gradlew buildPlugin
```

Run a sandboxed IntelliJ IDEA instance with the plugin installed:

```bash
./gradlew runIde
```
