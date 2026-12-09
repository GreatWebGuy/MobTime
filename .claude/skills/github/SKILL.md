---
name: github
description: Use whenever working with GitHub through the `gh` CLI, especially reading an issue and its comments (`gh issue view`).
---

# GitHub

## Reading an issue

Get the issue and its comments in one call:

```sh
gh issue view 15 --json number,title,state,author,labels,body,comments
```

Never combine `--comments` with `--json`; `gh` rejects it.
With `--json`, request comments by listing the `comments` field.

## Background

- Problem: `gh issue view 15 --comments --json ...,comments` fails with `specify only one of --comments or --json`.
- Tried (gh 2.100.0): `--comments` with `--json`, `--comments` alone, and `--json` including `comments`.
- Result: the combination fails; `--comments` alone, when piped, omits the issue body; `--json` returns both body and comments.
