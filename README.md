# AutoBro

**AutoBro** is a Java CLI application for managing an automotive repair and service shop network, architected around **Clean Architecture** and **Domain-Driven Design (DDD)** principles.

## Architecture

The codebase is organized into four distinct layers enforcing **Dependency Inversion**:

- **`domain/`** — Core business entities (`Shop`, `Vehicle`, `RepairJob`, `Appointment`, `ExpertiseReport`, `InventoryItem`, `Invoice`, `Review`), actors (`Customer`, `ShopOwner`, `Technician`), value objects, and status enums. Business rules (e.g., cost calculation, stock thresholds) are encapsulated directly within entities.
- **`application/`** — Single-responsibility Use Cases (`FindAvailableShopsUseCase`, `CreateAppointmentUseCase`, `ProcessRepairJobUseCase`, `CompleteJobAndGenerateInvoiceUseCase`, `ManageInventoryUseCase`, etc.) and Output Ports (`I*Repository` interfaces).
- **`interfaceadapters/`** — Role-based CLI controllers (`MainController`, `CustomerCLIController`, `ShopOwnerCLIController`, `TechnicianCLIController`) and `ConsolePresenter`.
- **`infrastructure/`** — File-based repository implementations (`AbstractFileRepository` and `File*RepositoryImpl`) persisting state to `database/*.txt`.

## Project Structure

```text
├── src/
│   ├── domain/
│   │   ├── actors/
│   │   ├── entities/
│   │   ├── enums/
│   │   └── valueobjects/
│   ├── application/
│   │   ├── ports/
│   │   └── usecases/
│   ├── interfaceadapters/
│   │   ├── controllers/
│   │   └── presenters/
│   ├── infrastructure/
│   │   └── repositories/
│   └── test/
│       ├── main.java
│       └── ShopDataSeeder.java
├── database/
└── shops_data.txt
```

## Core Features

- **Shop Discovery & Booking:** Search available repair shops by fault group, book appointments, flag crash scenarios, and propose alternative dates when slots are full.
- **Check-In & Repair Workflow:** Standard and tow-dispatch check-in flows, technician assignment by expertise, and `ExpertiseReport` attachment for crash scenarios.
- **Inventory Replenishment:** Automatic stock deduction on part usage with low-stock handling.
- **Invoicing & Reviews:** Automated invoice generation upon job completion and customer shop ratings/reviews.

## Getting Started

### Prerequisites
- Java Development Kit (JDK 17 or higher recommended)

### Compile & Run

```bash
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out test.main
```

## License

See [LICENSE](LICENSE) for details.
