# CI/CD Flow — Development Version and Branch Handling

This document describes the branching strategy, versioning policy, and GitHub Actions workflows used by JUDO Tatami.

## Branches

The versioning policy follows [GitFlow](https://www.atlassian.com/git/tutorials/comparing-workflows/gitflow-workflow):

| Branch Pattern | Purpose |
|----------------|---------|
| `develop` | Latest development sources of the active version |
| `feature/JNG-NUMBER_short_summary` | New features, branched from `develop` |
| `(release/)X.Y.Z` | Release stabilization branches (`release/` prefix reserved for CI) |
| `bugfix/JNG-NUMBER_short_summary` | Fixes for release branches; must be applied to newer versions too |
| `support/JNG-NUMBER_short_summary` | Support for release branches; merged back when update is released |
| `master` | Latest released sources of the active version |

### Branch Lifecycle

```mermaid
gitGraph
    commit id: "init"
    branch develop
    checkout develop
    commit id: "dev-1"
    branch feature/JNG-1
    commit id: "feat-1"
    commit id: "feat-2"
    checkout develop
    merge feature/JNG-1
    commit id: "dev-2"
    branch release/1.0-beta1
    commit id: "rc-1"
    branch bugfix/JNG-4
    commit id: "fix-1"
    checkout release/1.0-beta1
    merge bugfix/JNG-4
    checkout develop
    merge release/1.0-beta1
    checkout master
    merge release/1.0-beta1
```

## Version Numbers

Versions follow semantic versioning with these rules:

| Event | Version Change |
|-------|---------------|
| Starting a `feature/` branch | No version change |
| Starting a `release/` branch | 2nd number incremented on `develop` |
| Starting a `bugfix/` branch | No version change (applied during testing before release) |
| Starting a `support/` branch | 3rd number incremented |
| Starting a `hotfix/` branch | 4th number incremented (applied to both release and master) |

## GitHub Actions Workflows

### build.yml — Main Build Pipeline

Triggered on pushes to `develop` and pull requests targeting `develop`, `master`, `increment/*`, or `release/*`.

```mermaid
flowchart TD
    trigger["Push on develop / PR on develop, master, increment/*, release/*"]
    trigger --> branch_check{Branch type?}

    branch_check -->|"master, release/*"| version_pom["Version from pom.xml\n(without -SNAPSHOT)"]
    branch_check -->|"develop, increment/*"| version_calc["Version: major.minor.qualifier.date_commitId_branch\n(without -SNAPSHOT)"]

    version_pom --> build["Build and deploy to Nexus"]
    version_calc --> build

    build --> tag["Create git tag v<version>"]

    tag --> release_check{Branch type?}
    release_check -->|"increment/*, release/*"| merge_tag["Create tag merge-pr/<version>"]
    merge_tag --> trigger_merge["Trigger merge-pr-tagged.yml"]
    release_check -->|develop| changelog["Build changelog"]
    changelog --> gh_release["Create GitHub prerelease"]
```

### merge-pr-tagged.yml — PR Merge Handler

Triggered when a `merge-pr/*` tag is pushed.

```mermaid
flowchart TD
    trigger["Push on merge-pr/* tag"]
    trigger --> extract["Extract version from tag"]
    extract --> format_check{"Version format?"}

    format_check -->|"major.minor.qualifier"| merge_master["Merge PR to master"]
    merge_master --> trigger_release["Trigger create-release-on-master.yml"]

    format_check -->|"other"| squash_develop["Squash PR to develop"]
    squash_develop --> trigger_build["Trigger build.yml"]

    merge_master --> cleanup["Delete merge-pr/<version> tag"]
    squash_develop --> cleanup
```

### create-release-on-master.yml — Release Creation

Triggered on pushes to `master`.

```mermaid
flowchart LR
    trigger["Push on master"] --> version["Get version from tag"]
    version --> changelog["Build changelog"]
    changelog --> release["Create GitHub release (latest)"]
```

### release.yml — Manual Release

Manually triggered with a version parameter (either `auto` or a specific `major.minor.qualifier`).

```mermaid
flowchart TD
    trigger["Manual trigger with version"]
    trigger --> version_check{"Version = 'auto'?"}

    version_check -->|yes| auto_version["Release version from pom.xml\n(without -SNAPSHOT)"]
    version_check -->|no| manual_version["Release version = given version"]

    auto_version --> next["Next version = qualifier + 1"]
    manual_version --> next

    next --> pr_master["Create PR on master\nwith release version"]
    next --> pr_develop["Create PR on develop\nwith next version"]

    pr_master --> build1["Trigger build.yml"]
    pr_develop --> build2["Trigger build.yml"]
```

## Development Rules

> **Important:** There is no commit without a ticket number. Every PR and commit must include a JIRA ticket reference (e.g., `JNG-xxx`).

Issue tracking uses [JIRA](https://blackbelt.atlassian.net/jira/dashboards).
