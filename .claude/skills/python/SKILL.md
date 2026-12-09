---
name: python
description: Use whenever writing, editing, or reviewing Python code (.py files or Python scripts).
---

# Python

## Multi-line strings

Use `textwrap.dedent("""\` for multi-line strings.
It lets the string be indented to match the surrounding code.
The trailing backslash keeps a blank line from starting the string.

```python
import textwrap

def usage():
    return textwrap.dedent("""\
        Usage: greet NAME
        Prints a greeting.
        """)
```
