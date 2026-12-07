# Campus Lost & Found · ENCS5150 Lab Project

```text
.
├── app/                     Android app (open the repo root in Android Studio)
└── server/
    ├── api/                 Spring Boot project (open in IntelliJ)
    └── docker-compose.yml   MySQL + the Spring Boot server
```

## Run the server

```sh
cd server
docker compose up -d --build
```

This starts MySQL on `localhost:3306` and the Spring Boot server on `localhost:8080`. After you change the server code, run the same command again to rebuild it.

## Check that everything is connected

Open <http://localhost:8080/api/health> in a browser:

```json
{"server":"UP","database":"UP"}
```

In the app, tap **Check connection** (allow **Nearby devices** when asked). It calls the same address from the emulator (`http://10.0.2.2:8080/api/health`).

| The app shows | Meaning |
|:--|:--|
| `HTTP 200` and `"database":"UP"` | app, server and database are all connected |
| `HTTP 503` and `"database":"DOWN"` | the server runs, but can't reach MySQL |
| `Server: unreachable` | the server isn't running, or the app can't reach it |
