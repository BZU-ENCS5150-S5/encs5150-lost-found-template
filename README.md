# Campus Lost & Found · ENCS5150 Lab Project

```text
.
├── app/            Android app (open the repo root in Android Studio)
└── server/
    ├── api/        Spring Boot project (open in IntelliJ)
    └── docker-compose.yml   MySQL server
```

## Run MySQL

```sh
cd server
docker compose up -d
```

MySQL listens on `localhost:3306`, database `lostfound`, user `lostfound`, password `lostfound`.
