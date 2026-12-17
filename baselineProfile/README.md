# `:baselineprofile`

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
    subgraph :feature:inspector
      direction TB
      :feature:inspector:api[api]:::android-library
      :feature:inspector:impl[impl]:::android-library
    end
    subgraph :feature:login
      direction TB
      :feature:login:api[api]:::android-library
      :feature:login:impl[impl]:::android-library
    end
    subgraph :feature:receipt
      direction TB
      :feature:receipt:api[api]:::android-library
      :feature:receipt:impl[impl]:::android-library
    end
    subgraph :feature:cart
      direction TB
      :feature:cart:api[api]:::android-library
      :feature:cart:impl[impl]:::android-library
    end
    subgraph :feature:customer
      direction TB
      :feature:customer:api[api]:::android-library
      :feature:customer:impl[impl]:::android-library
    end
    subgraph :feature:profile
      direction TB
      :feature:profile:api[api]:::android-library
      :feature:profile:impl[impl]:::android-library
    end
  end
  subgraph :feature:profile
    direction TB
    subgraph :feature:profile:orderdetail
      direction TB
      :feature:profile:orderdetail:impl[impl]:::android-library
    end
  end
  subgraph :core
    direction TB
    :core:common[common]:::jvm-library
    :core:data[data]:::android-library
    :core:database[database]:::android-library
    :core:datastore[datastore]:::android-library
    :core:datastore-proto[datastore-proto]:::jvm-library
    :core:designsystem[designsystem]:::android-library
    :core:domain[domain]:::jvm-library
    :core:model[model]:::jvm-library
    :core:navigation[navigation]:::android-library
    :core:navigation-model[navigation-model]:::jvm-library
    :core:network[network]:::android-library
    :core:ui[ui]:::android-library
  end
  subgraph :core
    direction TB
    subgraph :core:hardware
      direction TB
      :core:hardware:scanner[scanner]:::android-library
    end
  end
  :baselineprofile[baselineprofile]:::android-test
  :app[app]:::android-application

  :app -.->|baselineProfile| :baselineprofile
  :app -.-> :core:common
  :app -.-> :core:data
  :app -.-> :core:designsystem
  :app -.-> :core:domain
  :app -.-> :core:hardware:scanner
  :app -.-> :core:model
  :app -.-> :core:ui
  :app -.-> :feature:cart:api
  :app -.-> :feature:cart:impl
  :app -.-> :feature:customer:api
  :app -.-> :feature:customer:impl
  :app -.-> :feature:inspector:api
  :app -.-> :feature:inspector:impl
  :app -.-> :feature:login:api
  :app -.-> :feature:login:impl
  :app -.-> :feature:profile:api
  :app -.-> :feature:profile:impl
  :app -.-> :feature:profile:orderdetail:impl
  :app -.-> :feature:receipt:api
  :app -.-> :feature:receipt:impl
  :baselineprofile -.->|testedApks| :app
  :core:data --> :core:common
  :core:data --> :core:database
  :core:data --> :core:datastore
  :core:data -.-> :core:domain
  :core:data --> :core:hardware:scanner
  :core:data --> :core:network
  :core:database --> :core:model
  :core:datastore -.-> :core:common
  :core:datastore --> :core:datastore-proto
  :core:datastore --> :core:model
  :core:domain -.-> :core:common
  :core:domain --> :core:model
  :core:hardware:scanner --> :core:common
  :core:hardware:scanner --> :core:model
  :core:navigation-model -.-> :core:model
  :core:network --> :core:common
  :core:network --> :core:model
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
  :feature:customer:api --> :core:navigation
  :feature:customer:api --> :core:navigation-model
  :feature:customer:api -.-> :feature:profile:api
  :feature:customer:impl -.-> :core:designsystem
  :feature:customer:impl -.-> :core:domain
  :feature:customer:impl -.-> :core:ui
  :feature:customer:impl -.-> :feature:cart:api
  :feature:customer:impl -.-> :feature:customer:api
  :feature:inspector:api --> :core:navigation
  :feature:inspector:api --> :core:navigation-model
  :feature:inspector:impl -.-> :core:designsystem
  :feature:inspector:impl -.-> :core:domain
  :feature:inspector:impl -.-> :core:ui
  :feature:inspector:impl -.-> :feature:inspector:api
  :feature:login:api --> :core:navigation
  :feature:login:api --> :core:navigation-model
  :feature:login:impl -.-> :core:designsystem
  :feature:login:impl -.-> :core:domain
  :feature:login:impl -.-> :core:ui
  :feature:login:impl -.-> :feature:login:api
  :feature:login:impl -.-> :feature:profile:api
  :feature:profile:api --> :core:navigation
  :feature:profile:api --> :core:navigation-model
  :feature:profile:impl -.-> :core:designsystem
  :feature:profile:impl -.-> :core:domain
  :feature:profile:impl -.-> :core:ui
  :feature:profile:impl -.-> :feature:cart:api
  :feature:profile:impl -.-> :feature:customer:api
  :feature:profile:impl -.-> :feature:login:api
  :feature:profile:impl -.-> :feature:profile:api
  :feature:profile:impl -.-> :feature:profile:orderdetail:impl
  :feature:profile:orderdetail:impl -.-> :core:designsystem
  :feature:profile:orderdetail:impl -.-> :core:domain
  :feature:profile:orderdetail:impl -.-> :core:ui
  :feature:receipt:api --> :core:navigation
  :feature:receipt:api --> :core:navigation-model
  :feature:receipt:impl -.-> :core:designsystem
  :feature:receipt:impl -.-> :core:domain
  :feature:receipt:impl -.-> :core:ui
  :feature:receipt:impl -.-> :feature:customer:api
  :feature:receipt:impl -.-> :feature:profile:api
  :feature:receipt:impl -.-> :feature:receipt:api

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
