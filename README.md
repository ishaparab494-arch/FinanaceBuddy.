# Finance Buddy — Folder Structure

```
FinanceBuddy/
├── database/
│   └── schema.sql          ← run this in MySQL first
├── backend/
│   └── financebuddy/
│       ├── db/               (DBConnection)
│       ├── model/            (User, Expense, Goal, QuizQuestion)
│       ├── dao/               (BaseDAO, RowMapper, UserDAO, ExpenseDAO, GoalDAO)
│       └── service/          (FinanceService, CoachService, QuizService, UserAuthService)
└── frontend/
    └── financebuddy/
        ├── Main.java          ← application entry point
        └── ui/                (MainFrame, LandingPanel, DashboardPanel, CoachPanel, components/)
```

Package names were simplified from `com.financebuddy.*` to just
`financebuddy.*` — the `com.` prefix is only a convention (reversed
domain name), not a Java requirement, so dropping it removes one
folder level everywhere without changing how anything works.

## Why two source folders still compile together

`backend` and `frontend` are separate folders, but their classes
still import each other (e.g. `DashboardPanel` in frontend uses
`ExpenseDAO` from backend). To make that work, compile with **both
folders on the sourcepath** so javac can resolve classes across them.

### 1. Set up the database
Run `database/schema.sql` in MySQL (creates the `finance_buddy`
database and its tables).

### 2. Add the MySQL JDBC driver
Download **MySQL Connector/J** (the `.jar` file) and keep its path
handy — you'll need it on the classpath below.

### 3. Compile (from the FinanceBuddy/ folder)
```bash
javac -d out -cp "path/to/mysql-connector-j.jar" -sourcepath "backend:frontend" frontend/financebuddy/Main.java
```
(On Windows, use `;` instead of `:` to separate paths — both for
`-sourcepath` and the classpath below.)

### 4. Run
```bash
java -cp "out:path/to/mysql-connector-j.jar" financebuddy.Main
```

### If you're using an IDE (IntelliJ / Eclipse) instead
Just mark **both** `backend` and `frontend` as *Source Roots* (or
*Source Folders*) in your project settings — the IDE will then treat
them as one combined classpath automatically, and you won't need the
manual commands above at all.
