---
name: agents-md
description: Use whenever setting up a repo, creating or editing an AGENTS.md file, or noticing that a repo has no AGENTS.md. Every repo should have one containing Karpathy's four rules.
---

# AGENTS.md

Every repo has an `AGENTS.md` at its root.
It includes these four rules, alongside any project-specific instructions:

```markdown
## Working rules

1. **Think before coding.**
   State assumptions.
   If a request is ambiguous or unclear, ask instead of guessing.
   Say when a simpler approach exists.
1. **Simplicity first.**
   Write the minimum code that solves the problem.
   No speculative features, abstractions, or configurability.
1. **Surgical changes.**
   Touch only what the request requires.
   Match the existing style.
   Remove only what your change made unused; mention other dead code without deleting it.
1. **Goal-driven execution.**
   Turn the task into a verifiable goal, such as a failing test to make pass, and loop until it is verified.
```

If `AGENTS.md` already exists, add the rules without replacing what's there.

These are a paraphrase of [andrej-karpathy-skills](https://github.com/forrestchang/andrej-karpathy-skills), which is derived from Andrej Karpathy's observations on LLM coding mistakes.

## Background

- Problem: nothing said what an agents file should contain, or that a repo should have one.
- Tried: adding this skill.
- Result: not yet known.
