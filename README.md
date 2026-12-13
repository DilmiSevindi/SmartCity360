# ⚡ Smartcity360 — Smart City Energy Data Management System

<p align="center">
  <strong>Smart Energy. Smarter Cities. Better Management.</strong>
</p>

<p align="center">
  An Enterprise Java Web Application for Intelligent Urban Energy Management
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17+-orange?style=for-the-badge&logo=openjdk" />
  <img src="https://img.shields.io/badge/Jakarta%20EE-Enterprise-blue?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Maven-Build%20Tool-C71A36?style=for-the-badge&logo=apachemaven" />
  <img src="https://img.shields.io/badge/Architecture-Layered-success?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Patterns-Composite%20%7C%20Decorator-purple?style=for-the-badge" />
</p>

---

## 📌 Overview

**Smartcity360** is an enterprise web platform developed using **Jakarta EE** to ingest, aggregate, and monitor smart city energy consumption metrics.

The system provides a centralized environment for managing municipal electricity infrastructure, processing energy consumption readings, analyzing hierarchical grid structures, and dynamically calculating utility tariffs.

Engineered with clean object-oriented architecture, Smartcity360 demonstrates how enterprise Java technologies and software design patterns can be applied to solve complex energy management challenges.

The application uses the **Composite Design Pattern** to manage hierarchical electricity grids and the **Decorator Design Pattern** to dynamically apply flexible billing rules without relying on rigid, hardcoded pricing logic.

## ✨ Key Features

### ⚡ 1. Real-Time Energy Telemetry Ingestion

- Processes incoming electricity consumption readings in kWh.
- Manages energy readings across municipal zones and grid nodes.
- Supports consumption monitoring at different infrastructure levels.
- Provides energy usage information for analysis.

### 🏙️ 2. Hierarchical Grid Aggregation

**Composite Design Pattern**

- Represents the city's electrical infrastructure using a recursive tree structure.
- Organizes infrastructure into cities, districts, substations, and smart meters.
- Calculates total energy consumption at any hierarchical level.
- Provides a common interface for individual meters and grid groups.

### 💰 3. Modular Tariff Engine

**Decorator Design Pattern**

- Dynamically extends base electricity tariff calculations.
- Supports peak-hour surcharges.
- Applies renewable energy credits.
- Supports commercial bulk discounts.
- Includes municipal levies.
- Combines multiple billing modifiers at runtime.

### ⚙️ 4. Enterprise Service Layer

**Enterprise JavaBeans (EJB)**

- Encapsulates core business logic.
- Manages grid state and business operations.
- Coordinates tariff calculation services.
- Promotes modularity and maintainability.

### 📊 5. Operator Web Dashboard

**Jakarta Servlets and JSP**

- Provides an interactive operator interface.
- Displays zone-level energy consumption.
- Allows inspection of hierarchical grid structures.
- Generates instant tariff breakdowns.
- Helps operators evaluate energy distribution.

---

## 🏗️ System Architecture

Smartcity360 follows a layered enterprise architecture that separates web presentation, business processing, and application services.

### Architecture Diagram

```mermaid
flowchart TB
    A["Smartcity360 Energy Management System"]

    A --> B["Presentation Layer"]
    A --> C["Business Logic Layer"]

    B --> D["JSP Pages"]
    B --> E["Jakarta Servlets"]

    E --> F["EJB Service Layer"]

    F --> G["Grid Management"]
    F --> H["Tariff Calculation"]

    G --> I["Composite Pattern"]
    H --> J["Decorator Pattern"]

    I --> K["Hierarchical Energy Aggregation"]
    J --> L["Dynamic Tariff Calculation"]

    K --> M["Energy Consumption Results"]
    L --> N["Final Billing Breakdown"]

    M --> O["Operator Dashboard"]
    N --> O

    style A fill:#123B63,color:#fff
    style F fill:#176B87,color:#fff
    style I fill:#287A54,color:#fff
    style J fill:#7952A3,color:#fff
```

### Architecture Components

| Layer | Technology | Responsibility |
|---|---|---|
| Presentation Layer | JSP | User interface |
| Web Layer | Jakarta Servlets | HTTP request handling |
| Business Layer | EJB | Business logic and service orchestration |
| Grid Management | Composite Pattern | Hierarchical energy aggregation |
| Tariff Engine | Decorator Pattern | Dynamic billing calculations |
| Build Management | Maven | Dependency and build management |

---

## 🧩 Object-Oriented Design Patterns

Smartcity360 demonstrates two important software design patterns that improve code reusability, flexibility, and maintainability.

### 1. Composite Design Pattern

The Composite Pattern represents the city's electricity infrastructure as a hierarchical tree.

It allows individual smart meters and groups of energy components to be treated through a common `EnergyComponent` interface.

#### Hierarchical Grid Structure

```mermaid
flowchart TD
    A["City"]

    A --> B["District A"]
    A --> C["District B"]

    B --> D["Substation 01"]
    B --> E["Substation 02"]

    C --> F["Substation 03"]

    D --> G["Smart Meter 001"]
    D --> H["Smart Meter 002"]

    E --> I["Smart Meter 003"]

    F --> J["Smart Meter 004"]

    style A fill:#123B63,color:#fff
    style B fill:#176B87,color:#fff
    style C fill:#176B87,color:#fff
    style D fill:#287A54,color:#fff
    style E fill:#287A54,color:#fff
    style F fill:#287A54,color:#fff
```

#### Class Relationship Diagram

```mermaid
classDiagram
    class EnergyComponent {
        <<interface>>
        +getEnergyConsumption() double
    }

    class SmartMeter {
        -meterId String
        -consumption double
        +getEnergyConsumption() double
    }

    class GridComposite {
        -components List~EnergyComponent~
        +addComponent(EnergyComponent)
        +removeComponent(EnergyComponent)
        +getEnergyConsumption() double
    }

    EnergyComponent <|.. SmartMeter
    EnergyComponent <|.. GridComposite
    GridComposite o-- EnergyComponent
```

**Benefits:**

- Simplifies hierarchical grid management.
- Supports recursive energy consumption calculations.
- Provides a common interface for individual and grouped components.
- Allows the infrastructure hierarchy to be extended easily.

### 2. Decorator Design Pattern

The Decorator Pattern dynamically extends the base tariff calculation with additional pricing rules.

Instead of creating separate classes for every possible tariff combination, the system wraps the base calculator with additional decorators.

#### Tariff Calculation Flow

```mermaid
flowchart TD
    A["Base Tariff Calculator"]

    A --> B["Peak Hour Decorator"]
    B --> C["Green Energy Discount Decorator"]
    C --> D["Commercial Bulk Discount Decorator"]
    D --> E["Municipal Tax Decorator"]
    E --> F["Final Electricity Bill"]

    style A fill:#123B63,color:#fff
    style B fill:#176B87,color:#fff
    style C fill:#287A54,color:#fff
    style D fill:#7952A3,color:#fff
    style E fill:#A65D35,color:#fff
    style F fill:#176B87,color:#fff
```

#### Class Relationship Diagram

```mermaid
classDiagram
    class TariffCalculator {
        <<interface>>
        +calculateCost(double) double
    }

    class BaseTariffCalculator {
        +calculateCost(double) double
    }

    class TariffDecorator {
        <<abstract>>
        -calculator TariffCalculator
        +calculateCost(double) double
    }

    class PeakHourDecorator {
        +calculateCost(double) double
    }

    class GreenEnergyDiscountDecorator {
        +calculateCost(double) double
    }

    class CommercialBulkDiscountDecorator {
        +calculateCost(double) double
    }

    class TaxDecorator {
        +calculateCost(double) double
    }

    TariffCalculator <|.. BaseTariffCalculator
    TariffCalculator <|.. TariffDecorator
    TariffDecorator <|-- PeakHourDecorator
    TariffDecorator <|-- GreenEnergyDiscountDecorator
    TariffDecorator <|-- CommercialBulkDiscountDecorator
    TariffDecorator <|-- TaxDecorator
    TariffDecorator o-- TariffCalculator
```

**Benefits:**

- Supports flexible billing configurations.
- Allows multiple pricing rules to be combined.
- Avoids modifying the original tariff calculation.
- Reduces unnecessary class duplication.
- Improves code reusability and maintainability.

---

## 🔄 Energy Processing Workflow

The following diagram illustrates the overall flow of energy information through the system.

```mermaid
flowchart TD
    A["Incoming Energy Readings"]
    B["Energy Telemetry Processing"]
    C["Identify Grid Component"]
    D["Composite Grid Aggregation"]
    E["Calculate Total Energy Usage"]
    F["Base Tariff Calculation"]
    G["Apply Tariff Decorators"]
    H["Generate Billing Breakdown"]
    I["Display Results on Dashboard"]

    A --> B
    B --> C
    C --> D
    D --> E
    E --> F
    F --> G
    G --> H
    H --> I

    style A fill:#176B87,color:#fff
    style D fill:#287A54,color:#fff
    style G fill:#7952A3,color:#fff
    style I fill:#123B63,color:#fff
```

---

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Java 17+ | Core programming language |
| Jakarta EE | Enterprise application platform |
| Jakarta Servlets | HTTP request and response handling |
| JSP | Dynamic web interface |
| EJB | Enterprise business logic and service orchestration |
| Maven | Build automation and dependency management |
| GlassFish / Payara / WildFly | Jakarta EE application server |

### Core Concepts Applied

- Object-Oriented Programming (OOP)
- Layered Enterprise Architecture
- Composite Design Pattern
- Decorator Design Pattern
- Modular Business Logic
- Enterprise Application Development
- Dynamic Pricing and Billing Logic

---

## 📂 Project Structure

The following is an illustrative project structure. Actual package and folder names may vary depending on the implementation.

```text
smartcity360/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/smartcity360/
│       │       │
│       │       ├── composite/
│       │       │   ├── EnergyComponent.java
│       │       │   ├── SmartMeter.java
│       │       │   └── GridComposite.java
│       │       │
│       │       ├── decorator/
│       │       │   ├── TariffCalculator.java
│       │       │   ├── BaseTariffCalculator.java
│       │       │   ├── TariffDecorator.java
│       │       │   ├── PeakHourDecorator.java
│       │       │   ├── GreenEnergyDiscountDecorator.java
│       │       │   └── TaxDecorator.java
│       │       │
│       │       ├── service/
│       │       │   └── EJB Services
│       │       │
│       │       └── servlet/
│       │           └── Jakarta Servlets
│       │
│       └── webapp/
│           ├── WEB-INF/
│           ├── css/
│           ├── js/
│           ├── images/
│           └── index.jsp
│
├── screenshots/
│
├── pom.xml
├── README.md
└── .gitignore
```

---

## 🚀 Getting Started

### Prerequisites

Make sure you have installed:

- JDK 17 or higher
- Jakarta EE compatible application server
- Apache Maven
- Git
- An IDE such as NetBeans, IntelliJ IDEA, or Eclipse

### 1. Clone the Repository

```bash
git clone https://github.com/DilmiSevindi/smartcity360.git
```

### 2. Navigate to the Project Directory

```bash
cd smartcity360
```

### 3. Open the Project

Open the cloned project using your preferred Java IDE.

Make sure the Maven dependencies are successfully resolved.

### 4. Build the Application

Run the following command from the project root:

```bash
mvn clean package
```

### 5. Deploy the Application

Deploy the generated WAR artifact from the `target/` directory to a compatible Jakarta EE application server.

Start the application server and access Smartcity360 through the configured application URL.

---

## 📸 Application Screenshots

Screenshots will be added here to showcase the application's user interface and functionality.

### 1. Operator Dashboard

![Smartcity360 Operator Dashboard](screenshots/dashboard.png)

### 2. Energy Consumption Monitoring

![Energy Consumption Monitoring](screenshots/energy-monitoring.png)

### 3. Hierarchical Grid Management

![Hierarchical Grid Management](screenshots/grid-management.png)

### 4. Dynamic Tariff Calculation

![Dynamic Tariff Calculation](screenshots/tariff-calculation.png)

### 5. Billing Breakdown

![Energy Billing Breakdown](screenshots/billing-breakdown.png)

> Replace the sample screenshot paths with your actual application screenshots. Create a `screenshots` folder in the repository and upload the corresponding images.

---

## 🔮 Future Enhancements

Potential improvements for future versions:

- Integration with physical IoT smart meters.
- Advanced energy consumption analytics.
- Interactive geographical energy distribution maps.
- AI-powered electricity demand forecasting.
- Automated energy anomaly detection.
- Renewable energy production monitoring.
- REST API integration for external smart city platforms.

---

## 🎯 Project Objectives

- Apply enterprise Java development concepts using Jakarta EE.
- Implement scalable object-oriented application architecture.
- Demonstrate practical applications of Composite and Decorator design patterns.
- Develop modular enterprise business services using EJB.
- Manage hierarchical energy infrastructure.
- Implement flexible and dynamic utility tariff calculations.
- Build an interactive web-based energy management platform.

---

## 👩‍💻 Author

**Keembiya Hettige Dilmi Sevindi**

Software Engineering Student

- GitHub: [@DilmiSevindi](https://github.com/DilmiSevindi)

---

## 📄 License

Copyright © 2026 Keembiya Hettige Dilmi Sevindi.

All rights reserved unless otherwise stated.

---

<p align="center">
  <strong>⚡ Smartcity360</strong>
  <br/>
  Smart Energy. Smarter Cities. Better Management.
</p>
