# 33. Documentation Practices

Strong process documentation adds long-term value.

### 33.1 Keep architecture docs in the repo

Reusable rule:

- keep living technical documents beside the code

### 33.2 Let docs define non-negotiable rules

Good architecture docs do more than explain; they enforce constraints such as:

- no direct `Clock.System` outside the dedicated production time provider
- no hardcoded UI strings
- clear navigation ownership rules
- strict layer separation

That is a good model. Documentation should define enforceable norms, not only aspirations.

### 33.3 Let the code document itself

Reusable rule:

- name types, functions and values so the code reads without comments
- write a comment only when the code cannot say why: a platform quirk, a workaround with its upgrade path, a rule exception (a raw Material3 use, S2)
- no KDoc or doc comments that repeat a signature, no section banners, no commented-out code; module behavior belongs in the module README
