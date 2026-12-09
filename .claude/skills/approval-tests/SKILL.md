---
name: approval-tests
description: Use whenever writing, editing, or reviewing tests in any language, especially when asserting on text, structured, or multi-line output. Covers approval (snapshot) testing with ApprovalTests or Verify, including inline approvals.
---

# Approval Tests

Use approval tests: **Verify** for .NET, **ApprovalTests** for other languages.
Prefer them over long hand-written assertions.

## Inline or file

Prefer inline approvals for small text results (under about 10 lines), so the expected value sits next to the test.
Use approved files for large or non-text results.

## Verify (C#, F#)

```cs
return Verify(result)
    .Snapshot();
```

Leave `.Snapshot()` empty at first.
Accepting the result writes it into the source as a raw string literal.
Inline snapshots are a recent feature, so check that the installed version has them.
See [inline snapshots](https://github.com/VerifyTests/Verify/blob/main/docs/inline-snapshots.md).

## ApprovalTests

Python keeps the expected value in the test's docstring:

```python
def test_greeting():
    """
    hello
    world
    """
    verify(greeting(), options=Options().inline())
```

Java passes it as a string:

```java
Approvals.verify(greeting(), new Options().inline(expected));
```

For other languages, check that library's docs for inline support.

## Approving

- Read the received output and confirm it is correct before approving it.
- Don't leave auto-approve turned on in committed code.
- Commit `*.approved.*` and `*.verified.*` files.
  Ignore `*.received.*` files (see the gitignore skill).

## Background

- Problem: no skill said to use approval tests outside .NET, or mentioned inline approvals.
- Tried: adding this skill, based on the Verify and ApprovalTests docs and source.
- Result: not yet known; the examples have not been run.
