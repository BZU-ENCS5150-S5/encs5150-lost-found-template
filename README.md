# Campus Lost & Found · ENCS5150 Lab Project

Starter repository for the ENCS5150 lab project. Your team's copy of this repo **is** your submission: the TA grades what is in it, and its history shows how the project grew.

> Team: _member 1 name (student number)_ · _member 2 name (student number)_ · Section: _N_

## What's in here

```text
.
├── app/                          the Android app (open the repo root in Android Studio)
│   └── src/main/java/edu/birzeit/encs5150/lostfound/
│       ├── data/db/              SQLiteOpenHelper, DAOs
│       ├── data/api/             HttpURLConnection helper, JSON parsers
│       ├── data/sync/            SyncQueue, Pending Sync, Sync Now
│       ├── model/                User, Report, Claim, ... (plain Java)
│       ├── ui/auth/              welcome, login, registration
│       ├── ui/home/              dashboard, navigation
│       ├── ui/reports/           report form, list, details, search, favorites
│       ├── ui/claims/            claim form, My Claims
│       ├── ui/notifications/     notifications, activity history
│       ├── ui/profile/           profile, Contact Us, campus locations
│       ├── ui/admin/             everything only the admin can open
│       └── util/                 validation, hashing, matching score, session
├── server/                       the course REST server (from the TA, don't change it)
├── docs/                         report, diagrams, development log, source declaration
└── .github/workflows/build.yml   builds the APK on every push
```

Each package has a `package-info.java` that says what belongs in it. Keep to this layout: in the final discussion the TA opens your code and expects to find things where this table says.

## Run the server

You need Docker ([Docker Desktop](https://www.docker.com/products/docker-desktop/) on Windows and macOS).

```sh
cd server
cp .env.example .env        # then put in the admin credentials the TA gives you
docker compose up -d --build
```

Check it in a browser: <http://localhost:8080/api/categories>. From the emulator the same server is `http://10.0.2.2:8080`. Every team starts from the same data. To reset it to that start, run `docker compose down -v` and start it again.

| Method | Path | What it does |
|:--|:--|:--|
| GET | `/api/categories` | active item categories |
| GET | `/api/locations` | active campus locations |
| GET | `/api/reports?type=FOUND&status=ACTIVE` | reports, newest first; both filters optional |
| GET | `/api/reports/{id}` | one report |
| POST | `/api/reports` | new report; send a UUID `clientId`, a resend with the same one returns the first copy |
| PUT | `/api/reports/{id}/status` | admin: change a report's status |
| POST | `/api/claims` | new claim on a FOUND report |
| GET | `/api/claims?studentNumber=...` | one student's claims |
| GET | `/api/claims/all` | admin: every claim |
| PUT | `/api/claims/{id}/status` | admin: decide a claim; APPROVED resolves the report |
| POST | `/api/admin/login` | admin login, returns a token for the admin requests |

Errors come back as `{"error": "..."}` with a 4xx or 5xx status. Your app must show a message and keep working for every one of them.

## Rules for this repository

1. **Commit as yourself.** Each member commits from their own GitHub account. The TA reads `git log` to see who did what.
2. **Commit small and often**, with a message that says what changed: `Report form: validate the date` beats `update`.
3. **Never rewrite history.** No force-push, no squashing pushed commits. At each weekly checkpoint the TA writes down your latest commit hash. A hash covers every commit before it, so a rewrite shows straight away.
4. **Tag each checkpoint** before the lab: `git tag week1 && git push origin week1`. GitHub Actions then builds that commit and attaches the APK to a release named after the tag.
5. **Keep the build green.** A red build on a checkpoint tag means the TA has no APK to test.
6. **No secrets in Git.** `server/.env` is ignored on purpose. Never commit the admin password.

## Libraries

Allowed without asking, as long as you list them in [docs/source-declaration.md](docs/source-declaration.md):

- Material Components (already in the project): cards, chips, text fields, bottom navigation, dialogs
- Glide, for loading photos and thumbnails
- Lottie, for animations

Ask your TA before adding anything else. Room and Retrofit are **not** allowed: the project assesses SQLite and `HttpURLConnection` as taught in the labs.

## Submission

The repository at your `final` tag, plus the files in [docs/](docs/). The APK is the one GitHub Actions attaches to the `final` release.
