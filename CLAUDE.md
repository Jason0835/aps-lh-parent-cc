# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

APS (Advanced Planning and Scheduling) system for tire manufacturing vulcanization scheduling (硫化排程). This system automates the scheduling of tire vulcanization machines, mold changes, and production planning based on monthly production plans, equipment constraints, and material availability.

## Build Commands

```bash
# Build entire project
mvn clean install

# Build specific module
mvn clean install -pl aps-lh -am

# Compile only (faster iteration)
mvn compile -pl aps-lh

# Run tests
mvn test

# Run single test class
mvn test -Dtest=ClassNameTest

# Run single test method
mvn test -Dtest=ClassNameTest#methodName
```

## Module Structure

```
aps-lh-parent-cc/
├── aps-lh-api/          # API interfaces, DTOs, enums (shared contracts)
│   └── com.zlt.aps.lh.api/
│       ├── enums/       # Domain enumerations
│       └── service/     # Service interfaces
├── aps-lh/              # Main application module
│   └── com.zlt.aps/
│       ├── common/      # Shared utilities
│       ├── config/      # Spring configuration
│       ├── constants/   # Application constants
│       ├── context/     # Context holders
│       ├── domain/      # Domain models
│       ├── entity/      # JPA/MyBatis entities
│       ├── enums/       # Application enumerations
│       └── lh/          # Core scheduling logic
│           ├── controller/
│           ├── engine/      # Scheduling algorithm engine
│           ├── handle/      # Event handlers
│           ├── mapper/      # MyBatis mappers
│           └── service/     # Business logic
└── doc/                 # Domain documentation (Chinese)
```

## Key Domain Concepts

- **硫化**: Tire curing/vulcanization process - the core production step
- **换模**: Mold change operations between different tire specifications
- **胎胚**: Uncured tire body ready for vulcanization
- **排程**: Production scheduling algorithm considering multiple constraints
- **结构 (Structure)**: Tire specifications - SKUs with same structure share the same semi-components except tread

## Technology Stack

- **Java 8** - Target compatibility
- **Spring Boot** - Application framework
- **MyBatis-Plus** - ORM with auto-fill fields (`@TableField(fill = ...)`)
- **Maven** - Build tool, multi-module project

## Coding Conventions

- Package base: `com.zlt.aps`
- Entities extend `BaseEntity` which provides: `id`, `createBy`, `createTime`, `updateBy`, `updateTime`, `isDelete`, `remark`
- Use constructor injection over field injection
- Service interfaces in `aps-lh-api`, implementations in `aps-lh`
- Table naming: `T_` prefix (e.g., `T_LH_SCHEDULE_RESULT`)

## Entity Pattern

```java
public class SomeEntity extends BaseEntity {
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField(value = "COLUMN_NAME")
    private String columnName;
}
```

## Constraint Factors for Scheduling Algorithm

The scheduling algorithm (in `lh/engine/`) must consider:
1. Available vulcanization machines and molds
2. Capsule usage count per machine
3. Current production specifications (continuation vs. changeover)
4. Mold cleaning schedule (dry ice/blasting)
5. Planned equipment downtime
6. Green tire inventory and supply duration
7. Priority rules (supply chain > sales)
8. Shift capacity and mold change limits (max 15/day, 8 morning/7 afternoon)

## Documentation

Domain requirements and entity specifications are in `doc/`:
- `硫化排程需求描述.txt` - Detailed requirements
- `硫化排程实体类.txt` - Entity/table mappings
- `硫化排程流程梳理.md` - Process flow documentation
- `Java编程规范-代码规范.md` - Coding standards (Chinese)

## 回复方式
- 使用中文
