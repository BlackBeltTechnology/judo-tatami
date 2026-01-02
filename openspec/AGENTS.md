# OpenSpec Agent Instructions

This document provides guidance for AI assistants working with OpenSpec in the judo-tatami project.

## Project Context

Judo Tatami is a model transformation framework using Eclipse Epsilon (ETL/EVL/EOL). The project is migrating to also support Java-based transformations using the Judo Zeta framework, allowing dual execution mode.

## OpenSpec Workflow

### Creating a Proposal

1. **Initialize** - Create change directory under `openspec/changes/<change-id>/`
2. **Proposal** - Write `proposal.md` describing the change
3. **Design** - Write `design.md` for architectural decisions (when needed)
4. **Tasks** - Write `tasks.md` with ordered implementation steps
5. **Specs** - Create spec deltas under `changes/<id>/specs/<capability>/spec.md`
6. **Validate** - Run `openspec validate <id> --strict`

### Change ID Convention

Use verb-led identifiers:
- `add-zeta-transformations`
- `migrate-esm2psm-to-zeta`
- `add-dual-mode-testing`

### File Structure

```
openspec/
├── AGENTS.md           # This file
├── project.md          # Project overview
├── specs/              # Approved specifications
│   └── <capability>/
│       └── spec.md
└── changes/            # Change proposals
    └── <change-id>/
        ├── proposal.md
        ├── design.md   # Optional
        ├── tasks.md
        └── specs/      # Spec deltas
            └── <capability>/
                └── spec.md
```

### Proposal Template

```markdown
# <Change Title>

## Summary
Brief description of the change.

## Motivation
Why this change is needed.

## Scope
What is included/excluded.

## Dependencies
Related changes or external dependencies.

## Risks
Potential issues and mitigations.
```

### Tasks Template

```markdown
# Tasks

## Phase 1: <Phase Name>

- [ ] Task 1 description
  - Acceptance: How to verify completion
- [ ] Task 2 description
  - Depends on: Task 1
  - Acceptance: How to verify completion

## Phase 2: <Phase Name>
...
```

### Spec Delta Template

```markdown
# <Capability Name> Specification

## ADDED Requirements

### Requirement: REQ-XXX - Requirement Name
Description of new requirement.

#### Scenario: Scenario Name
- Given: preconditions
- When: action
- Then: expected outcome

## MODIFIED Requirements

### Requirement: REQ-YYY - Existing Requirement (Modified)
Updated description.

## REMOVED Requirements

### Requirement: REQ-ZZZ - Deprecated Requirement
Reason for removal.
```

Note: The `### Requirement:` prefix is required by the openspec parser. Format: `### Requirement: <ID> - <Name>`

## Project-Specific Guidelines

### Transformation Modules

When working with transformation modules:
- Each module has ETL files under `src/main/epsilon/transformations/`
- EOL extension operations are under `src/main/epsilon/operations/`
- Java implementations go under `src/main/java/`
- Tests are under `src/test/java/`

### Zeta Framework Annotations

Key annotations for Java transformations:
- `@TransformRule` - Defines a transformation rule
- `@Constraint` - Error-level validation
- `@Critique` - Warning-level validation
- `@ExtensionMethod` - Extension operations (like EOL operations)
- `@Cached` - Cache method results
- `@Lazy` - Lazy rule execution
- `@Guard` - Conditional rule execution
- `@Extends` - Rule inheritance
- `@Abstract` - Abstract rules

### Dual Mode Architecture

The dual mode allows:
1. Running ETL transformations (Epsilon)
2. Running Java transformations (Zeta)
3. Comparing results for validation
4. Performance benchmarking

Configuration via workflow parameters:
- `transformationMode`: `epsilon` | `zeta` | `dual`
- `validationMode`: `epsilon` | `zeta` | `dual`

### Testing Patterns

For dual-mode testing:
1. Use JUnit 5 parameterized tests
2. Run same test with both engines
3. Compare output models structurally
4. Report differences as test failures

### Version Properties

Key version properties in pom.xml:
- `judo-zeta-version` - Zeta framework version
- `judo-tatami-base-version` - Base transformations version
- `judo-tatami-core-version` - Core framework version
- `epsilon-runtime-version` - Epsilon runtime version

## Commands

```bash
# Validate a change proposal
openspec validate <change-id> --strict

# List all changes
openspec list

# List all specs
openspec list --specs

# Show change details
openspec show <change-id>
```
