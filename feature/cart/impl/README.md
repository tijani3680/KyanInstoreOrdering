# `:feature:cart:impl`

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
  subgraph :feature
    direction TB
    subgraph :feature:cart
      direction TB
      :feature:cart:api[api]:::android-library
      :feature:cart:impl[impl]:::android-library
    end
    subgraph :feature:receipt
      direction TB
      :feature:receipt:api[api]:::android-library
    end
    subgraph :feature:profile
      direction TB
      :feature:profile:api[api]:::android-library
    end
  end
  subgraph :core
    direction TB
    :core:common[common]:::jvm-library
    :core:designsystem[designsystem]:::android-library
    :core:domain[domain]:::jvm-library
    :core:model[model]:::jvm-library
    :core:navigation[navigation]:::android-library
    :core:navigation-model[navigation-model]:::jvm-library
    :core:ui[ui]:::android-library
  end

  :core:domain -.-> :core:common
  :core:domain --> :core:model
  :core:navigation-model -.-> :core:model
  :core:ui --> :core:designsystem
  :core:ui --> :core:model
  :feature:cart:api --> :core:navigation
  :feature:cart:api --> :core:navigation-model
  :feature:cart:impl -.-> :core:designsystem
  :feature:cart:impl -.-> :core:domain
  :feature:cart:impl -.-> :core:ui
  :feature:cart:impl -.-> :feature:cart:api
  :feature:cart:impl -.-> :feature:profile:api
  :feature:cart:impl -.-> :feature:receipt:api
  :feature:profile:api --> :core:navigation
  :feature:profile:api --> :core:navigation-model
  :feature:receipt:api --> :core:navigation
  :feature:receipt:api --> :core:navigation-model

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
