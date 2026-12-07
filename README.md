# Campus Lost & Found · ENCS5150 Lab Project

Starter repository for the ENCS5150 course project. It has three parts that already talk to each other:

| Part | Folder | Runs in | Open it with |
|:--|:--|:--|:--|
| Android app | `app/` | the Android emulator | Android Studio |
| Spring Boot server | `server/api/` | Docker (or IntelliJ while you work on it) | IntelliJ IDEA |
| MySQL database | `docker-compose.yml` | Docker | MySQL Workbench, if you want to look inside |

```text
.
├── app/                     Android app
│   └── src/main/java/edu/birzeit/encs5150/lostfound/
│       ├── MainActivity.java      the starter screen with the Check connection button
│       ├── data/api/              REST calls to the server
│       ├── data/db/               SQLite: helper and DAOs
│       ├── data/sync/             offline sync
│       ├── model/                 plain Java classes (User, Report, Claim, ...)
│       ├── ui/                    screens, one folder per feature
│       └── util/                  helpers with no screen
├── server/api/              Spring Boot project
│   └── src/main/java/edu/birzeit/encs5150/lostfound/api/
│       ├── LostfoundApiApplication.java
│       └── HealthController.java  GET /api/health
├── docker-compose.yml       starts MySQL and the server
└── README.md
```

The empty folders under `app/` hold a `.gitkeep` file so Git keeps them. Delete the `.gitkeep` once you add a class to the folder.

## What you need

Install these once. Everything works the same on **Windows 10/11**, **macOS** (Intel or Apple silicon) and **Linux**.

| Tool | Used for | Notes |
|:--|:--|:--|
| [Android Studio](https://developer.android.com/studio) | the app | use the newest stable version; older ones can't open this project |
| [IntelliJ IDEA](https://www.jetbrains.com/idea/download/) | the server | the free version is enough; it downloads Java 21 for you |
| [Docker Desktop](https://www.docker.com/products/docker-desktop/) | MySQL and the server | on Windows it asks to turn on **WSL 2**; say yes and restart. On Linux, Docker Engine with the Compose plugin works too |
| [Git](https://git-scm.com/downloads) | your repository | Android Studio and IntelliJ can also clone for you |

You don't need to install MySQL or Java yourself.

## 1. Get your copy

Accept the project link your TA shares on Classmoji. It makes a repository for your team from this template. Clone **your team's** repository, not this one:

```sh
git clone <your team's repository URL>
cd <the folder it made>
```

## 2. Start MySQL and the server

Open Docker Desktop and wait until it says it's running. Then, in a terminal in the repository folder:

```sh
docker compose up -d --build
```

The first run downloads MySQL and builds the server, which takes a few minutes. Later runs take seconds.

| Command | What it does |
|:--|:--|
| `docker compose up -d --build` | start both, rebuilding the server from your latest code |
| `docker compose ps` | show what's running |
| `docker compose logs -f api` | watch the server's log (Ctrl+C to stop watching) |
| `docker compose down` | stop both; the database keeps its data |
| `docker compose down -v` | stop both and **delete** the database data |

Check it in a browser: <http://localhost:8080/api/health> should show

```json
{"server":"UP","database":"UP"}
```

## 3. Run the app

1. In Android Studio, choose **File → Open** and pick the repository folder itself (the one with `settings.gradle.kts`). Wait for the Gradle sync to finish.
2. Start an emulator and press **Run**.
3. Tap **Check connection**. The first time, Android asks to allow **Nearby devices**: allow it. Android 17 blocks the connection to your laptop without it.

| The app shows | Meaning |
|:--|:--|
| `HTTP 200` and `"database":"UP"` | app, server and database are all connected |
| `HTTP 503` and `"database":"DOWN"` | the server runs, but can't reach MySQL |
| `Server: unreachable` | the server isn't running, or the app can't reach it |

The app uses `http://10.0.2.2:8080`: that address is your laptop as the **emulator** sees it. A real phone can't use it. For a phone, put your laptop's Wi-Fi IP address in `HEALTH_URL` in `MainActivity.java`, with the phone on the same network.

## 4. Work on the server

You have two ways to run the server:

- **In Docker** (as in step 2): run `docker compose up -d --build` again after every change.
- **In IntelliJ** while you write code, which is faster: open the `server/api` folder in IntelliJ, stop the Docker copy with `docker compose stop api` so port 8080 is free, and press the green run button next to `main` in `LostfoundApiApplication`. MySQL keeps running in Docker, and IntelliJ's copy finds it at `localhost:3306`.

To look inside the database, connect MySQL Workbench (or IntelliJ's Database panel) to:

| Host | Port | Database | User | Password |
|:--|:--|:--|:--|:--|
| `localhost` | `3306` | `lostfound` | `lostfound` | `lostfound` |

These passwords are for your laptop only. Never use them on a real server.

## When something doesn't work

| Problem | Fix |
|:--|:--|
| `docker: command not found`, or `Cannot connect to the Docker daemon` | Docker Desktop isn't installed or isn't running. Start it and wait. |
| `port is already allocated` for 3306 | A MySQL from Exp 10 is running on your laptop. Stop it (Windows: **Services → MySQL80 → Stop**), or change the left number in `"3306:3306"` to `"3307:3306"` and use port 3307 in Workbench and in `server/api/src/main/resources/application.properties`. |
| `port is already allocated` for 8080 | The server is already running in IntelliJ. Stop one of the two. |
| The app says `Server: unreachable` but the browser shows the health page | You didn't allow **Nearby devices**. Open **Settings → Apps → Campus Lost & Found → Permissions** and allow it. |
| Android Studio says the Gradle plugin needs a newer version | Update Android Studio (**Help → Check for Updates** on Windows and Linux, **Android Studio → Check for Updates** on macOS). |
| `"database":"DOWN"` right after `docker compose up` | MySQL takes a few seconds to start the first time. Wait 10 seconds and refresh. |
