# ⚙️ Modular Core Architecture (Server Central Project)

This project represents the **Core** of the system, employing a sophisticated architecture based on **Strong Modularity** and **Loose Coupling**. The goal is to move beyond a monolithic plugin by distributing functionality across independent submodules to ensure **Maintainability**, **Code Reusability**, and **Scalability**.

## 🧩 Components and Structure

| Component/Module | Architectural Role | Primary Responsibility |
| :--- | :--- | :--- |
| **`dungeons-api`** | **The Contract (Blueprint)** | Defines all **interfaces** and data models (POJOs) that submodules must adhere to and use. **Contains NO business logic**. Ensures Loose Coupling. |
| **`dungeons-core`** | **The Chassis / Manager** | Contains the *bootstrap* logic, the *Main Plugin* (`JavaPlugin`), and is responsible for loading submodules and configuring the runtime. |
| **Submodules** | **Pluggable Components** | Implement the specific business logic (e.g., `dungeons-weapons`, `dungeons-events`). They depend only on the API. |
| **Gradle (Shadowing)** | **The Assembly Line** | Orchestrates the compilation and **unified packaging (shading)**, merging all classes from all submodules and the API into a **single final JAR file**. |

## 🚀 How the System Works

1.  **API vs. Implementation Separation:** All submodules exclusively depend on `dungeons-api`. This prevents one submodule from logically accessing the internal implementations of another, ensuring separation and Loose Coupling.
2.  **Unified Packaging:** The final Gradle step "flattens" and unifies all internal JARs into a single plugin. The server only needs to load **one single JAR**, simplifying deployment while keeping the source code modularly organized.

## 🏆 Benefits

* **Loose Coupling:** Changes in one submodule are isolated.
* **Testability:** Each feature can be tested in isolation.
* **Scalability:** New features are added by creating new submodules without touching the core code.
