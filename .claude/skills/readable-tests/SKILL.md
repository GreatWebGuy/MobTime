---
name: readable-tests
description: Use whenever writing, editing, or reviewing tests in any language. A test's most important quality is human-readability, showing every detail that matters and hiding every detail that doesn't.
---

# Readable Tests

The most important quality of a test is human-readability.

The code should make clear what is being tested, with exactly the right level of detail: not too much, not too little.
Every detail that matters is there, and every detail that doesn't matter is hidden.

You may need to extract helper or builder methods to hide details that aren't relevant.
Needing them is a hint that the code under test may want to be refactored to make this easier.
