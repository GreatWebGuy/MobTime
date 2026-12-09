---
name: update-skills
description: Use whenever asked to copy, install, update, or sync the latest agent skills from GitHub into the current project.
---

# Update Skills

Copy the latest skills from <https://github.com/JayBazuzi/AgentSkills> into the current project's `.claude/skills/`.

1. Shallow-clone the repo into a new temporary directory outside the project:
   `git clone --depth 1 https://github.com/JayBazuzi/AgentSkills.git <temp-dir>`
1. Copy each folder in `<temp-dir>/.claude/skills/` into the project's `.claude/skills/`, replacing folders with the same name.
   Before replacing one that has uncommitted or project-specific changes, ask.
1. Leave the project's other skills alone.
1. Report which skills were added or changed.
   Don't commit unless asked.
