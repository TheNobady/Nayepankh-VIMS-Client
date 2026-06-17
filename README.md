# NayePankh VIMS — Desktop App

A simple desktop app for **NayePankh** staff to manage volunteers and campaigns.
It's built with Java Swing and just talks to the [backend API](../Backend) over
the internet — there's no database here, the backend handles all of that.

---

## What you can do with it

- **Dashboard** — see the big picture: active volunteers, upcoming campaigns,
  total hours logged, and your top volunteers.
- **Volunteers** — add, edit, search (by city / skill / status), deactivate, and
  check anyone's stats.
- **Campaigns** — create and edit campaigns, change their status, and open a
  campaign to see who's enrolled.
- **Sign-ups** — enroll a volunteer, mark them attended (and log their hours), or
  cancel a sign-up.

It also keeps you out of trouble: it won't let you enroll someone in a finished
campaign, log hours for someone who didn't attend, and so on — and if the server
says no, you get a friendly popup instead of a crash.

---

## Run it

You need **Java 21** and **Maven**. Then build and start:

```bash
mvn clean package
java -jar target/vims-client.jar
```

The app opens in a window — pick a tab and go.

---

## Pointing it at a different backend

By default it talks to the live server. If you're running the backend on your own
machine, you can point the app at it without rebuilding:

```bash
java -Dapi.base.url=http://localhost:8080/api/v1 -jar target/vims-client.jar
```

Or change the default for good in `src/main/resources/config.properties`.

> Heads up: the live backend goes to sleep when nobody's using it, so the very
> first action after a quiet spell can take up to a minute. After that it's quick.

---

## How the code is laid out

```
src/main/java/com/nayepankh/vims/client/
├── App.java     # starts the app
├── api/         # talks to the backend
├── model/       # the data shapes (mirror the backend)
├── ui/          # the windows, tabs, and dialogs
└── util/        # background-task + error-popup helper
```
