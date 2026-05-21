# 🌿 Smart Village Dashboard
**Full-Stack Project: HTML/CSS/JS Frontend + Java Backend + MySQL Database**

---

## 📁 Project Structure

```
SmartVillage/
├── frontend/
│   └── index.html              ← Dashboard UI (open in browser)
│
├── backend/
│   ├── src/com/smartvillage/
│   │   ├── VillageServer.java  ← Main server (port 8080)
│   │   ├── DatabaseManager.java← MySQL connection + table creation
│   │   ├── CitizenHandler.java ← /api/citizens  (GET, POST)
│   │   └── Handlers.java       ← /api/kpi, /api/grievances, /api/schemes
│   ├── lib/
│   │   └── mysql-connector-j-*.jar   ← Put JDBC driver here
│   └── bin/                    ← Compiled .class files go here
│
├── database/
│   └── setup.sql               ← Run once to create DB + tables
│
└── .vscode/
    └── launch.json             ← VS Code run config
```

---

## ✅ Prerequisites — Install These First

| Tool | Download |
|------|----------|
| **JDK 17+** | https://adoptium.net |
| **MySQL 8** | https://dev.mysql.com/downloads/installer/ |
| **VS Code** | https://code.visualstudio.com |
| **Extension Pack for Java** (VS Code) | Search in VS Code Extensions: `vscjava.vscode-java-pack` |
| **MySQL JDBC Driver** | https://dev.mysql.com/downloads/connector/j/ → Platform Independent .zip |

---

## 🚀 Step-by-Step Setup

### Step 1 — Install VS Code Extensions
1. Open VS Code
2. Press `Ctrl+Shift+X` (Extensions panel)
3. Search and install:
   - **Extension Pack for Java** (by Microsoft)
   - **MySQL** (by cweijan) — optional, for DB GUI inside VS Code

---

### Step 2 — Set Up MySQL Database
1. Open **MySQL Command Line** or **MySQL Workbench**
2. Run the setup script:
   ```sql
   -- In MySQL Workbench: File → Open SQL Script → select setup.sql → Run
   -- OR in terminal:
   mysql -u root -p < database/setup.sql
   ```
3. Verify:
   ```sql
   USE smart_village;
   SHOW TABLES;
   SELECT * FROM citizens;
   ```
   You should see 4 tables and 6 citizens.

---

### Step 3 — Download MySQL JDBC Driver
1. Go to: https://dev.mysql.com/downloads/connector/j/
2. Select **Platform Independent** → Download ZIP
3. Unzip and find `mysql-connector-j-8.x.xx.jar`
4. Copy that JAR file into:
   ```
   SmartVillage/backend/lib/mysql-connector-j-8.x.xx.jar
   ```
   > ⚠️ The exact version number may differ — that's fine.

---

### Step 4 — Update Database Password
1. Open `backend/src/com/smartvillage/DatabaseManager.java`
2. Find this line (around line 12):
   ```java
   private static final String DB_PASS = "your_password_here";
   ```
3. Replace `your_password_here` with your actual MySQL root password
4. Save the file.

---

### Step 5 — Open Project in VS Code
1. Open VS Code
2. `File → Open Folder` → select the `SmartVillage` folder
3. VS Code will detect the Java project automatically

---

### Step 6 — Compile the Java Backend

#### Option A — Using VS Code Terminal
```bash
# Navigate to backend folder
cd backend

# Create bin folder if not exists
mkdir -p bin

# Compile (replace 8.x.xx with your actual JDBC version)
javac -cp "lib/mysql-connector-j-8.x.xx.jar" -d bin src/com/smartvillage/*.java
```

#### Option B — Using VS Code GUI
- Right-click `VillageServer.java` in Explorer panel
- Click **"Run Java"** (VS Code Extension Pack handles classpath automatically)

---

### Step 7 — Run the Server

#### Option A — Terminal
```bash
cd backend
java -cp "bin:lib/mysql-connector-j-8.x.xx.jar" com.smartvillage.VillageServer

# On Windows use semicolon instead of colon:
java -cp "bin;lib\mysql-connector-j-8.x.xx.jar" com.smartvillage.VillageServer
```

#### Option B — VS Code Run/Debug
1. Press `F5` OR click the **Run** button in `VillageServer.java`
2. VS Code uses `.vscode/launch.json` automatically

**Expected output:**
```
[DB] Connecting to MySQL...
[DB] ✓ Connected to: jdbc:mysql://localhost:3306/smart_village
[DB] ✓ Tables verified/created.
[DB] ✓ Data already present, skipping seed.
╔══════════════════════════════════════╗
║  Smart Village Dashboard Server      ║
║  http://localhost:8080               ║
╚══════════════════════════════════════╝
```

---

### Step 8 — Open the Dashboard
**Option A — Via Java server (recommended):**  
Open browser → http://localhost:8080

**Option B — Open frontend directly:**  
Right-click `frontend/index.html` → **Open with Live Server**  
(Install "Live Server" extension in VS Code)

---

## 🌐 API Endpoints

| Method | URL | Description |
|--------|-----|-------------|
| GET | `/api/citizens` | Get all citizens |
| GET | `/api/citizens?ward=Ward+1` | Filter by ward |
| POST | `/api/citizens` | Add new citizen |
| GET | `/api/kpi` | Get KPI metrics |
| GET | `/api/grievances` | Get all grievances |
| POST | `/api/grievances` | File new grievance |
| GET | `/api/schemes` | Get all schemes |

### Example: Add a citizen via curl
```bash
curl -X POST http://localhost:8080/api/citizens \
  -H "Content-Type: application/json" \
  -d '{"id":"VLG007","name":"Rekha Sharma","ward":"Ward 2","aadhaar_status":"Linked","scheme":"PM Kisan","status":"active"}'
```

### Example: Get KPI data
```bash
curl http://localhost:8080/api/kpi
```

---

## 🔌 Connect Frontend to Backend

The frontend `index.html` has this code commented out near the bottom:

```javascript
// Uncomment this block in index.html to fetch live data:
async function loadCitizens() {
  try {
    const res  = await fetch('http://localhost:8080/api/citizens');
    const data = await res.json();
    loadCitizens(data);
  } catch(e) { console.warn('Backend not running, using mock data'); }
}
```

1. Open `frontend/index.html`
2. Find the comment block `/* ... */` near the bottom
3. Remove `/*` and `*/` to uncomment it
4. Save and refresh the browser — citizen data now comes from your Java + MySQL backend!

---

## ❗ Common Errors & Fixes

| Error | Fix |
|-------|-----|
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | JDBC JAR not in classpath. Check step 3 & 6. |
| `Access denied for user 'root'` | Wrong MySQL password in `DatabaseManager.java` |
| `Communications link failure` | MySQL service not running. Start it: `net start MySQL80` (Windows) or `sudo service mysql start` (Linux) |
| `Address already in use: 8080` | Another app using 8080. Change port in `VillageServer.java` line 20. |
| `Cannot find symbol: HttpServer` | Using wrong JDK. Use JDK 17+, not JRE. |

---

## 🏗️ Tech Stack Summary

| Layer | Technology |
|-------|-----------|
| Frontend | HTML5, CSS3 (CSS Variables, Grid), Vanilla JavaScript |
| Backend | Java 17 — built-in `com.sun.net.httpserver.HttpServer` |
| Database | MySQL 8 via JDBC (mysql-connector-j) |
| No frameworks | No Spring, no Maven, no npm — pure Java |

---

*Built for learning full-stack Java development. All three layers are independently understandable.*
