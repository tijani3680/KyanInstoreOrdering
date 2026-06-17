# `:core:common`

This module serves as the foundational layer of the project. Its primary responsibility is to
provide purely generic Kotlin and Android utilities, helper classes, and configurations that are
used across the entire application.

---

## 🛑 Golden Rules (Module Boundary)

* **Strictly Independent:** This module **must not** depend on any other module within the project.
* **No UI Elements:** No Jetpack Compose, themes, colors, icons, or any UI-related code is allowed
  here.
* **No Business or Data Logic:** Business logic, UseCases, database components, or network clients
  do not belong in this module.

---

## ✅ What Belongs Here?

* ⚙️ **Coroutine Utilities:** Management of custom Hilt-injected Coroutine Dispatchers and
  application-wide Coroutine Scopes.
* 📦 **Data Wrappers:** Core data state wrappers, such as the `Result` class (handling `Loading`,
  `Success`, and `Error` states).
* 🛠️ **General Extensions:** Generic Kotlin/Android extension functions (e.g., String manipulations,
  Date/Time formatting, and Collection helpers).
* 🧱 **Pure Helper Classes:** Completely independent utility classes that are shared concurrently
  across different layers (Database, Network, and Features).

---

## Module dependency graph

<!--region graph-->
```mermaid
---
config:
  layout: elk
  elk:
    nodePlacementStrategy: SIMPLE
---
graph TB
  subgraph :core
    direction TB
    :core:common[common]:::jvm-library
  end

classDef android-application fill:#CAFFBF,stroke:#000,stroke-width:2px,color:#000;
classDef android-feature fill:#FFD6A5,stroke:#000,stroke-width:2px,color:#000;
classDef android-library fill:#9BF6FF,stroke:#000,stroke-width:2px,color:#000;
classDef android-test fill:#A0C4FF,stroke:#000,stroke-width:2px,color:#000;
classDef jvm-library fill:#BDB2FF,stroke:#000,stroke-width:2px,color:#000;
classDef unknown fill:#FFADAD,stroke:#000,stroke-width:2px,color:#000;
```

<details><summary>📋 Graph legend</summary>

```mermaid
graph TB
  application[application]:::android-application
  feature[feature]:::android-feature
  library[library]:::android-library
  jvm[jvm]:::jvm-library

  application -.-> feature
  library --> jvm

classDef android-application fill:#CAFFBF,stroke:#000,stroke-width:2px,color:#000;
classDef android-feature fill:#FFD6A5,stroke:#000,stroke-width:2px,color:#000;
classDef android-library fill:#9BF6FF,stroke:#000,stroke-width:2px,color:#000;
classDef android-test fill:#A0C4FF,stroke:#000,stroke-width:2px,color:#000;
classDef jvm-library fill:#BDB2FF,stroke:#000,stroke-width:2px,color:#000;
classDef unknown fill:#FFADAD,stroke:#000,stroke-width:2px,color:#000;
```

</details>
<!--endregion-->
