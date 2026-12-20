# AGENTS.md

## Unit Testing

- Use JUnit Jupiter, a de facto Java standard, for broad compatibility
  with Java libraries and tools.
- Prefix all parameterized test method names with `test` (e.g., `testRoundTrip`).
- For reproducible builds, pin JUnit Jupiter and Maven Surefire to
  exact versions in `pom.xml`. Choose the latest compatible stable
  releases when upgrading.

## Linear Tickets

- Check Linear for related issues before drafting a new ticket.
- Draft backlog tickets for human review. Create or update issues
  in Linear only when requested.
- Use an imperative, sentence-case title and briefly explain why
  the work matters.
- Scope each ticket to one independently completable change. Include
  verifiable acceptance criteria when useful.
- Use the long-lived module project (HL7 Express Core for this
  repository) and relevant existing labels.
- Leave backlog tickets unassigned unless otherwise requested.
- Assign accepted work to the responsible human when moving
  it to Todo or In Progress.
- Use Linear's native agent delegation when applicable.
  Retain human ownership throughout the issue lifecycle.
- Do not delegate work to an agent unless explicitly requested.
- Link the GitHub commit for completed work. Estimates and formal
  templates are optional.

## Commit Behavior

- Only create commits when explicitly requested by the user.
- Review the changes before committing.
- Include only changes relevant to the requested work.
- Related changes may be grouped into a single commit.
- Run the following checks before committing:
  - `mvn -o test`
  - `git diff --check`
  - `git diff --cached --check`
- Resolve any failures before committing. If a failure cannot be
  resolved within the scope of the requested work, report it to
  the user.

## Commit Messages

Follow [Conventional Commits 1.0.0](https://www.conventionalcommits.org/en/v1.0.0/)
with the repository-specific conventions below.

### Format

```text
<type>[!]: [ticket] <description>

[optional body]

[optional footer(s)]
```

Omit scopes.

### Allowed Types

| Type       | Purpose |
|------------|---------|
| `feat`     | Introduce a new feature |
| `fix`      | Correct a bug |
| `refactor` | Restructure code without changing behavior |
| `perf`     | Improve performance |
| `docs`     | Update documentation |
| `test`     | Add or update tests |
| `style`    | Change formatting or whitespace |
| `build`    | Update build configuration or dependencies |
| `ci`       | Update continuous integration configuration |
| `chore`    | Perform miscellaneous maintenance |
| `revert`   | Revert a previous commit |

### Subject

- Use lowercase for the type and description.
- Write the description in the imperative mood.
- Limit the entire subject to 72 characters.
- Do not end the subject with a period.
- Use a single space after the colon.
- Preserve uppercase Linear ticket identifiers.

### Linear Tickets

- Include a Linear ticket identifier when explicitly provided
  by the user or reliably identified from the current branch
  or task.
- Place the ticket identifier immediately before the description,
  followed by a single space.
- Use uppercase ticket identifiers (e.g., `ABC-123`).
- Omit the ticket identifier when unavailable or uncertain.
- Never invent a ticket identifier.
- Do not require a Linear ticket to create a commit.

### Body

- Include a body when additional context is useful.
- Separate the body from the subject with a blank line.
- Explain the motivation for the change and any important
  implementation decisions or consequences.

### Breaking Changes

- Append `!` immediately after the commit type when introducing
  a breaking change.
- Describe the breaking change in the subject.
- Include a `BREAKING CHANGE:` footer when additional explanation
  or migration instructions are useful.

For stable releases (1.0.0 and later), the following examples show how
commit types map to [Semantic Versioning](https://semver.org/).
A breaking change takes precedence over the commit type.

| Commit | SemVer increment | Example |
|--------|------------------|---------|
| `fix:` | Patch | 1.2.3 → 1.2.4 |
| `feat:` | Minor | 1.2.3 → 1.3.0 |
| `feat!:` | Major | 1.2.3 → 2.0.0 |
| `refactor!:` | Major | 1.2.3 → 2.0.0 |

### Examples

```text
feat: support custom encoding characters
```

```text
fix: ABC-123 preserve empty trailing subcomponents
```

```text
refactor: simplify segment serialization
```

```text
docs: update message builder examples
```

```text
refactor!: remove deprecated message parsing methods
```

```text
feat!: ABC-124 replace legacy message parsing api

Consolidate message parsing into a single deserialization
entry point to simplify the public API.

BREAKING CHANGE: Replace calls to HL7Message.fromString()
with HL7Message.deserialize().
```
