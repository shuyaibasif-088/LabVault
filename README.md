```markdown
# LabVault — Lab Equipment & Loaner Asset Manager

**LabVault** is a desktop-based CRUD application built with **Java Swing** using a clean 4-layered software architecture. Designed for academic laboratories and technical workspaces, it streamlines the tracking, issuance, and inventory management of **Electronics Kits** and **Consumable Packs** with lightweight CSV persistence.

---

## Key Features

- **4-Layered Clean Architecture:** Strict separation of concerns across `Main`, `Model`, `Service`, and `UI` packages for maintainability and scalability.
- **Asset & Loaner Management (Full CRUD):** Add, view, update, search, and delete lab equipment while tracking availability, borrower status, and consumable stock levels.
- **Auto-Generated Unique Asset IDs:** Automatically assigns structured, collision-free identifiers to newly registered equipment.
- **Adaptive Dark & Light Themes:** Seamless theme switching between a modern dark-mode workspace and a clean light-mode interface.
- **Lightweight CSV Persistence:** Zero-configuration local storage using CSV files—ensuring data portability without external database setup overhead.
- **Responsive & Intuitive Swing UI:** Properly proportioned input controls, structured data tables, real-time filtering, and instant validation feedback.

---

## Project Architecture

```text
LabVault/
├── src/
│   ├── main/        # Application entry point
│   ├── model/       # Domain entities (Electronics Kits, Consumable Packs)
│   ├── service/     # Business logic, ID generation, and CSV file I/O
│   └── ui/          # Java Swing frames, panels, and Dark/Light theme styling
├── .gitignore
└── README.md

```

---

## Tech Stack

* **Language:** Java (JDK 17 or higher recommended)
* **GUI Framework:** Java Swing / AWT
* **Data Storage:** Local CSV File Persistence
* **IDE:** Eclipse IDE
* **Version Control:** Git & GitHub

---

## Getting Started

### Prerequisites

* **Java Development Kit (JDK)** 17 or later installed on your system.
* **Eclipse IDE** (or any Java-compatible IDE) or a terminal with `javac` configured.

### Running from Eclipse IDE

1. Clone the repository:
```bash
git clone [https://github.com/shuyaibasif-088/LabVault.git](https://github.com/shuyaibasif-088/LabVault.git)

```


2. Open **Eclipse IDE** and go to **File > Open Projects from File System...** (or **Import > Existing Projects into Workspace**).
3. Select the cloned `LabVault` folder and click **Finish**.
4. Locate the main entry class inside the `main` package, right-click, and select **Run As > Java Application**.

### Running via Command Line

```bash
git clone [https://github.com/shuyaibasif-088/LabVault.git](https://github.com/shuyaibasif-088/LabVault.git)
cd LabVault
javac -d bin src/**/*.java
java -cp bin main.Main

```

---

## Author

**Shuyaib Al-Hasan Asif**

Department of Software Engineering, Daffodil International University (DIU)

GitHub: [@shuyaibasif-088](https://www.google.com/search?q=https://github.com/shuyaibasif-088)

---

## License

This project is open-source and available under the [MIT License](https://www.google.com/search?q=LICENSE).

```

```
