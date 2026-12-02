# 🗳️ Votezy – Smart Online Voting System

<p align="center">
  <img src="https://readme-typing-svg.herokuapp.com?font=Poppins&size=27&pause=1000&color=E63946&center=true&vCenter=true&width=750&lines=Smart+Online+Voting+System;Admin+%7C+Voter+%7C+Candidate;Spring+Security+%2B+JWT+Authentication;Java+Full+Stack+Web+Application" alt="Votezy project highlights" />
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=openjdk" alt="Java 17" />
  <img src="https://img.shields.io/badge/Spring_Boot-3.5-green?style=for-the-badge&logo=springboot" alt="Spring Boot 3.5" />
  <img src="https://img.shields.io/badge/Spring_Security-RBAC-6DB33F?style=for-the-badge&logo=springsecurity" alt="Spring Security RBAC" />
  <img src="https://img.shields.io/badge/JWT-Authentication-202020?style=for-the-badge&logo=jsonwebtokens" alt="JWT authentication" />
  <img src="https://img.shields.io/badge/Oracle-XE-red?style=for-the-badge&logo=oracle" alt="Oracle XE" />
  <img src="https://img.shields.io/badge/JavaScript-Frontend-F7DF1E?style=for-the-badge&logo=javascript&logoColor=black" alt="JavaScript" />
</p>

<p align="center"><b>A Java full-stack election management application with role-based authentication, account approval, authenticated voting, and election analytics.</b></p>

<p align="center">
  <a href="https://votezy-voting-rxaa.vercel.app/">Frontend Preview</a> ·
  <a href="https://github.com/paridhi-turkar3/Votezy_Voting">GitHub Repository</a> ·
  <a href="#-run-locally">Local Setup</a> ·
  <a href="#-rest-api-reference">REST APIs</a>
</p>

---

## 📖 Project Overview

Votezy is an academic online voting system designed to demonstrate full-stack development, database integration, authentication, authorization, and election management. It separates administrative operations from voter participation and candidate access through three dedicated user portals.

Voters and candidates submit registration requests that require manual administrator verification and approval. Approved voters can cast a vote through their own account, while candidates can access their profile and the candidate directory. Administrators manage election records, monitor voting statistics, and declare or reset results.

The current implementation uses a single voting cycle with an administrator-controlled reset. It is a learning and demonstration project, not a certified public-election platform.

## 🚀 Demo

- **Frontend preview:** [votezy-voting-rxaa.vercel.app](https://votezy-voting-rxaa.vercel.app/)
- **Source code:** [paridhi-turkar3/Votezy_Voting](https://github.com/paridhi-turkar3/Votezy_Voting)

> The Vercel URL is a frontend preview from the existing project. The updated authentication and voting features require a running Spring Boot backend and Oracle database. The current frontend defaults to `http://localhost:8080`; a separate backend deployment, API URL configuration, and allowed CORS origin are required for a fully hosted demo. The latest hosted version has not been verified here.

## ✨ Core Features

### 🛡️ Admin Portal
- Username and password authentication
- Manage voter and candidate records
- Verify and approve voter and candidate registrations
- Link approved accounts to existing profiles or create new profiles
- View election statistics, vote distribution, and winner information
- Declare results and reset the voting cycle
- No vote-casting permission

### 🗳️ Voter Portal
- Email-based registration and login
- Administrator approval before account access
- Dedicated dashboard with profile and voting status
- Browse candidates and party details
- Cast a vote using authenticated voter identity
- Duplicate-vote checks within the current voting cycle

### 👤 Candidate Portal
- Register with name, email, password, and party details
- Administrator verification and approval
- Dedicated candidate dashboard
- View approved account details and available candidates
- No election-management or vote-casting permission

### 🔐 Authentication and Security
- Spring Security with role-based API authorization
- Signed JWT access tokens with a 30-minute lifetime
- BCrypt password hashing for new accounts
- Legacy admin password migration to BCrypt after successful login
- Administrator-controlled account approval
- Server-side voter identity checks and transactional duplicate-vote prevention
- Environment-based database password and JWT signing secret
- Restricted local-development CORS origins

## 👥 Role-Based Access Control

| Capability | Admin | Voter | Candidate |
|---|:---:|:---:|:---:|
| Sign in | ✅ | ✅ | ✅ |
| Self-register | — | ✅ | ✅ |
| Dedicated dashboard | ✅ | ✅ | ✅ |
| View candidate directory | ✅ | ✅ | ✅ |
| Approve registrations | ✅ | — | — |
| Manage voter records | ✅ | — | — |
| Manage candidate records | ✅ | — | — |
| Contest as a candidate | — | — | ✅ |
| Cast a vote | — | ✅ | — |
| View administrative analytics | ✅ | — | — |
| Declare results / reset election | ✅ | — | — |

## 🛠️ Technology Stack

| Layer | Technology |
|---|---|
| Frontend | HTML5, CSS3, JavaScript, Bootstrap |
| Backend | Java 17 (build target), Spring Boot 3.5.15 |
| Authentication | Spring Security, JWT, BCrypt |
| API | REST, JSON |
| Persistence | Spring Data JPA, Hibernate |
| Database | Oracle Database 21c Express Edition (XE) |
| Visualization | Chart.js |
| Build tool | Maven Wrapper |
| Frontend preview | Vercel |
| Version control | Git, GitHub |

## 🏗️ System Architecture

```mermaid
flowchart TD
    A[Admin portal] --> D[HTML / CSS / JavaScript]
    B[Voter portal] --> D
    C[Candidate portal] --> D
    D -->|HTTP / JSON / Bearer JWT| E[Spring Security]
    E --> F[REST Controllers]
    F --> G[Authentication and business logic]
    G --> H[Spring Data JPA / Hibernate]
    H --> I[(Oracle XE)]
```

The frontend communicates with Spring Boot REST APIs. The security filter chain validates JWTs and enforces role permissions before protected controller operations are executed. JPA repositories handle database persistence.

## 🔄 Registration and Voting Workflow

```mermaid
flowchart TD
    A[Register as voter or candidate] --> B[Pending account]
    B --> C[Admin verifies identity and eligibility]
    C --> D[Approve and link profile]
    D --> E[Login with email and password]
    E --> F[BCrypt verification and JWT issuance]
    F --> G{Authenticated role}
    G -->|Voter| H[View candidates and voting status]
    G -->|Candidate| I[View profile and candidate directory]
    H --> J[Select candidate]
    J --> K{Eligible account and no previous vote?}
    K -->|Yes| L[Save vote]
    K -->|No| M[Reject request]
    L --> N[Admin analytics and result declaration]
```

Registration does not automatically grant voting rights. The administrator must verify eligibility outside the application before approving an account.

## 🗄️ Database Design

```mermaid
erDiagram
    ADMINS {
        long id PK
        string username
        string password
    }
    VOTEZY_ACCOUNTS {
        long id PK
        string email UK
        string password_hash
        string role
        boolean approved
        boolean active
        string requested_name
        string requested_party
        long voter_id FK
        long candidate_id FK
    }
    VOTERS {
        long id PK
        string name
        string email UK
    }
    CANDIDATES {
        long id PK
        string name
        string party
    }
    VOTES {
        long id PK
        long voter_id
        long candidate_id
    }
    VOTERS o|--o| VOTEZY_ACCOUNTS : "linked account"
    CANDIDATES o|--o| VOTEZY_ACCOUNTS : "linked account"
    VOTERS ||..o{ VOTES : "logical voter reference"
    CANDIDATES ||..o{ VOTES : "logical candidate reference"
```

The account table links approved users to voter or candidate profiles. Vote records store voter and candidate IDs; the application checks for previous votes and locks the voter row during vote submission. The dashed vote relationships above are logical references, not claims of database-enforced foreign keys. The current vote model does not include an election ID.

## 📁 Project Structure

```text
Votezy_Voting/
├── votezy frontend/
│   ├── index.html
│   ├── login.html
│   ├── register.html
│   ├── dashboard.html
│   ├── accounts.html
│   ├── voter-dashboard.html
│   ├── candidate-dashboard.html
│   ├── candidates.html
│   ├── voters.html
│   ├── voting.html
│   ├── results.html
│   └── assets/
│       ├── css/
│       └── js/
├── votezy-backend/
│   ├── pom.xml
│   ├── mvnw.cmd
│   └── src/main/
│       ├── java/com/votezy/votezy_backend/
│       │   ├── config/
│       │   ├── controller/
│       │   ├── dto/
│       │   ├── entity/
│       │   ├── repository/
│       │   └── service/
│       └── resources/
│           └── application.properties
├── .gitignore
└── README.md
```

The legacy `voting.html` page remains in the source tree; approved voters should cast votes from `voter-dashboard.html` instead.

## ⚙️ Run Locally

### Prerequisites

- JDK 17 or a compatible newer JDK
- Oracle Database XE 21c with the `XEPDB1` service running
- Git
- VS Code with the Live Server extension (or another local HTTP server)
- An existing Oracle application user with permission to manage its own schema

### 1. Clone the repository

```powershell
git clone https://github.com/paridhi-turkar3/Votezy_Voting.git
cd Votezy_Voting
```

### 2. Configure Oracle XE

Create or use a dedicated Oracle schema account named `votezy` in `XEPDB1`. Configure a strong private password, provide the required schema privileges, and confirm connectivity. The default connection settings in `votezy-backend/src/main/resources/application.properties` are:

```properties
spring.datasource.url=jdbc:oracle:thin:@localhost:1521/XEPDB1
spring.datasource.username=votezy
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
```

Hibernate attempts to create or update application tables on startup. Back up existing data before applying schema changes. For production-style deployments, use reviewed schema migrations rather than automatic updates.

### 3. Set environment variables (Windows PowerShell)

Run these commands in the same PowerShell terminal that will start the backend:

```powershell
$secure = Read-Host "Enter Oracle database password" -AsSecureString
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", $secure).Password
Remove-Variable secure

if (-not $env:VOTEZY_JWT_SECRET) {
    $bytes = New-Object byte[] 32
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    try {
        $rng.GetBytes($bytes)
        $env:VOTEZY_JWT_SECRET = [Convert]::ToBase64String($bytes)
    } finally {
        $rng.Dispose()
        Remove-Variable bytes,rng
    }
}
```

| Variable | Description |
|---|---|
| `DB_PASSWORD` | Oracle application account password |
| `VOTEZY_JWT_SECRET` | Base64-encoded cryptographic signing key of at least 32 decoded bytes |

Never commit these values to Git. The variables above are session-specific. Generating a new signing key invalidates tokens issued with a previous key.

### 4. Start the backend

```powershell
cd votezy-backend
.\mvnw.cmd spring-boot:run
```

Backend URL: `http://localhost:8080`

### 5. Provision an administrator (fresh database only)

The application uses the existing `ADMINS` table for administrator authentication. There is no public admin registration endpoint. If your local schema already has an administrator account, use it. For a fresh database, a trusted database operator must provision an admin record using a BCrypt password hash compatible with Spring Security. Do not seed a shared or hardcoded plaintext password.

For example, generate a hash locally using Python with the `bcrypt` package installed (optional setup utility):

```powershell
python -m pip install bcrypt
python -c "import bcrypt,getpass; print(bcrypt.hashpw(getpass.getpass('New admin password: ').encode(), bcrypt.gensalt()).decode())"
```

After the backend has created the table, connect to your own Oracle schema using SQL*Plus or SQL Developer. Replace the placeholder below with the generated hash before executing:

```sql
INSERT INTO admins (username, password)
VALUES ('admin', '<GENERATED_BCRYPT_HASH>');
COMMIT;
```

Run this only when provisioning a new administrator. Do not publish the password or hash in the repository.

### 6. Start the frontend

Open the `votezy frontend` directory in VS Code. Right-click `login.html` and select **Open with Live Server**.

- If Live Server serves the frontend folder: `http://127.0.0.1:5500/login.html`
- If Live Server serves the repository root on port 5501: `http://127.0.0.1:5501/votezy%20frontend/login.html`

Use port 5500 or 5501 with `localhost` or `127.0.0.1`, which are the configured development CORS origins. Keep the backend running while testing.

### 7. Try the three portals

1. Log in as the existing administrator.
2. Register a test voter and candidate from `register.html`.
3. Open **Account approvals** on the admin dashboard. Verify the test registrations and approve them. If an existing profile matches, supply its verified ID.
4. Sign in using the approved voter and candidate accounts in turn.
5. Use the voter dashboard to cast a test vote and check that a second attempt is rejected.
6. Return to the admin dashboard to inspect the election statistics.

Use a test database or test records when exercising the election reset function.

## 📡 REST API Reference

All routes are relative to `http://localhost:8080`. Protected endpoints require `Authorization: Bearer <JWT>`.

| Method | Endpoint | Access / Purpose |
|---|---|---|
| POST | `/api/auth/login` | Public – authenticate a user |
| POST | `/api/auth/register` | Public – submit voter/candidate registration |
| GET | `/api/admin/accounts` | Admin – list registrations |
| POST | `/api/admin/accounts/{id}/approve` | Admin – approve account |
| GET | `/api/account/me` | Voter / Candidate – own profile |
| GET | `/api/candidates` | All authenticated roles – list candidates |
| GET | `/api/candidates/{id}` | All authenticated roles – candidate details |
| POST | `/api/candidates/add` | Admin – add candidate |
| PUT | `/api/candidates/update/{id}` | Admin – update candidate |
| DELETE | `/api/candidates/delete/{id}` | Admin – delete candidate |
| GET | `/api/candidates/count` | Admin – candidate count |
| GET | `/api/voters` | Admin – list voters |
| POST | `/api/voters/register` | Admin – create voter record |
| DELETE | `/api/voters/delete/{id}` | Admin – delete voter record |
| GET | `/api/voters/count` | Admin – voter count |
| POST | `/api/votes/cast` | Approved voter – submit own vote |
| GET | `/api/votes/count` | Admin – total votes |
| GET | `/api/dashboard/vote-distribution` | Admin – voting analytics |
| GET | `/api/dashboard/winner` | Admin – winner information |
| GET | `/api/dashboard/candidates` | Admin – candidate statistics |
| POST | `/api/election-results/declare` | Admin – declare result |
| DELETE | `/api/dashboard/reset` | Admin – reset voting cycle |

### Example: Voter login request

`POST /api/auth/login`

```json
{
  "role": "VOTER",
  "email": "voter@example.com",
  "password": "<your-password>"
}
```

Admin login uses `username` instead of `email`. Candidate login uses `role: CANDIDATE`.

### Example: Cast a vote

`POST /api/votes/cast` with the approved voter's Bearer token:

```json
{
  "candidateId": 1
}
```

The backend resolves the voter's identity from the authenticated account. The client does not supply a voter ID.

## 📸 Project Preview

The screenshots below show the original project interface and are retained from the existing README. They predate the role-based portal upgrade.

<details open>
<summary><b>🏠 Home Page</b></summary>
<br />
<img width="100%" alt="Original Votezy home page" src="https://github.com/user-attachments/assets/102a0877-bfc4-42b6-89ab-5e0afd99859f" />
</details>

<details>
<summary><b>📊 Admin Dashboard and Analytics</b></summary>
<br />
<img width="100%" alt="Original admin dashboard" src="https://github.com/user-attachments/assets/b6f11e89-e33e-43a7-a856-d39148c20f21" />
<img width="100%" alt="Original dashboard analytics" src="https://github.com/user-attachments/assets/9d4748aa-d780-4b33-8ad2-ab45f9ed4831" />
</details>

<details>
<summary><b>🏆 Candidate Management</b></summary>
<br />
<img width="100%" alt="Original candidate management page" src="https://github.com/user-attachments/assets/c311daed-b0fd-4454-bccc-1f1cb3618885" />
</details>

<details>
<summary><b>🗳️ Legacy Voting Page</b></summary>
<br />
<img width="100%" alt="Legacy voting interface, replaced for voting by the authenticated voter dashboard" src="https://github.com/user-attachments/assets/1133bb71-c725-4370-840e-bd4b9f0ec159" />
</details>

<details>
<summary><b>📈 Results</b></summary>
<br />
<img width="100%" alt="Original election results page" src="https://github.com/user-attachments/assets/9e093cee-2a1b-4b20-bf38-a7057e22f6d6" />
</details>

The new role-specific pages are `login.html`, `register.html`, `accounts.html`, `voter-dashboard.html`, and `candidate-dashboard.html`. Updated screenshots can be added after capturing them locally with test data.

## 🧪 Testing and Validation

The backend has been compiled and started against Oracle XE. The three role portals were exercised locally during development. Additional automated and security testing is recommended, including:

- Correct and incorrect login credentials
- Pending-account login rejection
- Role-restricted endpoint access (401 / 403)
- Duplicate registration and vote rejection
- Concurrent vote submission attempts
- Expired or invalid JWT handling
- Database persistence and restart with environment-based credentials

## 🔒 Security Scope and Limitations

Votezy demonstrates application-level authentication and access control. It does not implement independently verified voter identity, ballot secrecy, election auditability, or cryptographic end-to-end verifiability. Vote records associate voter IDs with candidate IDs. Administrator verification is manual, and election management uses a reset-based cycle rather than multiple independently stored elections.

Before any real-world deployment, review authorization, token handling, HTTPS, rate limiting, account recovery, audit logging, database constraints, credential rotation, and election integrity requirements. Keep all real credentials outside version control.

## 🎯 Learning Outcomes

- Java full-stack web application development
- Spring Boot REST API design and layered architecture
- Spring Security, JWT, BCrypt, and role-based authorization
- Oracle database integration with JPA and Hibernate
- Account approval and profile relationships
- Transactional business logic and duplicate-vote prevention
- Frontend–backend integration and dashboard visualization
- Git branching, version control, and deployment fundamentals

## 🔮 Future Enhancements

- Election scheduling and independent election history
- Candidate photographs, profiles, and manifestos
- Dedicated political party management
- Published results for voters and candidates
- Email verification and password recovery
- Database-level election-specific uniqueness and audit trails
- Privacy-preserving ballot architecture and independent security review
- Hosted backend, database, and configurable frontend API URL
- Automated integration and authorization testing

## 👩‍💻 Developer

**Paridhi Turkar**  
B.Tech CSE (AI & ML)  
Oriental Institute of Science & Technology, Bhopal

GitHub: [@paridhi-turkar3](https://github.com/paridhi-turkar3)

---

<p align="center">⭐ If you find Votezy useful, consider starring the repository.</p>
<p align="center">Built with Java, Spring Boot, Oracle XE, and JavaScript.</p>
