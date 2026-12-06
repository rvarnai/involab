# AI-assisted collaboration

## Purpose and accountability

InvoLab explores human-led, AI-assisted software engineering. AI tools may help with analysis, discussion, implementation, and documentation, but they do not own the requirements, decisions, or result. The human maintainer is accountable for scope, architecture, reviewing suggestions, integration quality, and testing.

This document records the maintainer's declared collaboration model. The repository does not archive prompts, conversations, or a per-commit record of which AI tool contributed. Tool roles below describe intended collaboration, not a claim that every tool participated in every milestone or change.

## Peer roles

| Collaborator | Intended role |
| --- | --- |
| ChatGPT | Peer architect for architectural discussions, design reviews, and technical brainstorming. |
| OpenAI Codex | Peer programmer for implementation assistance and code generation. |
| GitHub Copilot | Peer programmer for coding assistance and development productivity. |
| Human maintainer | Owns scope and requirements, makes final technical decisions, reviews and integrates generated work, and validates behavior. |

These are collaboration roles, not delegated authority. Suggestions must be evaluated against the repository, user requirements, security constraints, existing conventions, and test evidence.

## Working approach

The following describes the intended process for future work; it should not be read as a detailed historical account of every completed milestone.

1. **Frame the problem.** The maintainer defines the user need, boundaries, and acceptance criteria. Ambiguity that materially affects behavior should be resolved before implementation.
2. **Discuss architecture.** Use peer-architect discussions to compare options, identify tradeoffs, and check consistency with the implemented system. Record accepted decisions in the decision baseline or a forward-dated ADR.
3. **Implement in bounded changes.** Use coding assistants for focused implementation or code-generation tasks. Keep generated changes reviewable and within the approved scope.
4. **Review critically.** The maintainer checks code and documentation against the actual repository, validates API and security implications, and rejects unsupported claims or unnecessary complexity.
5. **Verify.** Run relevant tests and builds; inspect the resulting behavior where tests alone are insufficient, such as generated PDF structure and packaged resources.
6. **Record durable outcomes.** Update milestone reports with actual decisions, implementation, verification results, challenges, lessons, and remaining work. Do not fabricate AI interactions or retrospective rationales.

## Resolving conflicting recommendations

When recommendations differ, use this order:

1. Confirm the requirements and explicit project constraints.
2. Inspect existing source, configuration, tests, and documented decisions.
3. Compare correctness, security, maintainability, and operational impact.
4. Verify claims with targeted tests or other direct evidence.
5. Let the human maintainer make and record the final decision.

If evidence is incomplete, document the uncertainty instead of presenting a proposal as an implemented fact.

## Practices and evidence

**Visible in the repository:** milestone plans and reports, backend and frontend tests, Maven integration of frontend build/test steps, and documented requirements/architecture. These demonstrate engineering artifacts, but do not by themselves establish which tool was used for a particular contribution.

**Practice guidance, not a historical claim:** the review and conflict-resolution workflow above is the recommended operating model for future changes. Tool-specific conversation logs are not maintained in this repository.
