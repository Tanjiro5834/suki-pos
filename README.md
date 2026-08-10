# Suki — Point-of-Sale System

A desktop POS application built for small Filipino retail businesses, starting with sari-sari stores. Suki addresses the one gap generic POS software ignores: **utang** (customer credit) tracking — alongside real-time inventory and barcode-driven checkout.

This is v1: a single-device, offline-first desktop app. No internet connection required to operate.

---

## Features

- **Barcode / name-search checkout** — scan or search products, build a cart, checkout in seconds
- **Utang ledger** — per-customer running balance with full transaction history; record payments against outstanding balances
- **Real-time inventory** — automatic stock deduction on sale, manual restock, low-stock threshold alerts
- **Daily sales summary** — today's total sales, cash vs. utang split, low-stock alert list
- **Fully offline** — local SQLite database, zero setup beyond installing the app, no dependency on internet connectivity

---

## Tech Stack

| Layer | Technology |
|---|---|
| UI | Java Swing + [FlatLaf](https://www.formdev.com/flatlaf/) (modern look and feel) |
| Data | SQLite (embedded, file-based — no separate DB server) |
| Build | Maven |
| Language | Java 17+ |

---

## Architecture

The codebase follows a layered structure similar to Spring MVC, adapted for a JDBC-based desktop app:

```
com.mycompany.pos_system
├── Main.java              # application entry point
├── model/                 # plain data classes (Product, Customer, Sale, CartItem)
├── dao/                   # data access layer — one DAO per aggregate root
│   ├── ProductDAO.java
│   ├── CustomerDAO.java
│   └── SaleDAO.java        # also owns sale_item and utang_ledger (dependent tables)
├── service/
│   └── POSService.java     # cart state + checkout orchestration
├── view/                  # Swing UI panels
│   ├── MainFrame.java
│   ├── POSPanel.java
│   ├── InventoryPanel.java
│   ├── UtangPanel.java
│   └── SummaryPanel.java
└── util/
    └── DBUtil.java          # singleton SQLite connection + schema bootstrap
```

**Design notes:**
- One DAO per table with independent lifecycle (`Product`, `Customer`, `Sale`). Dependent tables (`sale_item`, `utang_ledger`) are owned by `SaleDAO`, since they only ever exist as part of a sale or payment transaction.
- `SaleDAO.checkout()` runs as a single JDBC transaction — sale header, line items, stock deduction, and utang ledger entry all commit together or roll back together.
- `utang_ledger` is an append-only ledger (not a single balance column), so customer balance is always derived from the latest entry — avoids balance drift bugs from double bookkeeping.

---

## Getting Started

### Prerequisites

- **JDK 17 or newer** — [Adoptium Temurin](https://adoptium.net/) or Oracle JDK
- **Apache Maven 3.9.x** — [Download](https://maven.apache.org/download.cgi) (get the **Current** stable release, not Preview/RC)

Verify both are installed and on your system `PATH`:
```bash
java -version
mvn -version
```

If `mvn` isn't recognized, see [Maven setup](#maven-setup-windows) below.

### Running the app

```bash
git clone <repo-url>
cd POS_System
mvn clean compile
mvn exec:java -Dexec.mainClass="com.mycompany.pos_system.Main"
```

**PowerShell users:** if the `exec:java` command fails with a lifecycle phase error, use:
```powershell
mvn --% exec:java -Dexec.mainClass=com.mycompany.pos_system.Main
```

On first launch, `suki.db` (SQLite database file) is created automatically in the project's working directory, along with all required tables.

### Building a distributable JAR

```bash
mvn clean package
java -jar target/suki-pos.jar
```

---

## Maven Setup (Windows)

If `mvn` is not recognized in your terminal:

1. Download the **Binary zip archive** from the [Maven downloads page](https://maven.apache.org/download.cgi) (current stable release, e.g. 3.9.x)
2. Extract to `C:\Program Files\maven\apache-maven-3.9.x`
3. Add `C:\Program Files\maven\apache-maven-3.9.x\bin` to your system `PATH`
4. Set `JAVA_HOME` (system variable, not user) to your JDK **root** folder — e.g. `C:\Program Files\Java\jdk-17` (the folder containing `bin`, not `bin` itself)
5. Restart your terminal/IDE completely
6. Verify: `mvn -version`

---

## Database Schema

SQLite, 5 tables:

| Table | Purpose |
|---|---|
| `product` | Inventory items — barcode, pricing, stock levels |
| `customer` | Utang customers — name, contact |
| `sale` | Sale transaction header — total, payment type, timestamp |
| `sale_item` | Line items per sale — qty, price frozen at time of sale |
| `utang_ledger` | Append-only credit ledger — charges (positive) and payments (negative), running balance |

Schema source: `src/main/resources/schema.sql` — applied automatically on first launch via `DBUtil`.

---

## Roadmap

Planned for future versions, not yet implemented:

- Multi-device sync (PostgreSQL backend)
- Web/mobile access (PWA)
- PIN-based owner/staff login and roles
- Receipt printing / export
- CSV/backup export for offline peace of mind
- Idempotent background sync queue for offline-to-online reconciliation

---

## Author

**Nathaniel Coronacion**
BS Computer Science, STI College Bacoor (2026)
Software Developer — Imus, Cavite, Philippines

Built as part of an independent product initiative to bring practical, offline-first point-of-sale tooling to small Filipino retail businesses.
