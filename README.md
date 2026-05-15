# Gaon Sewa — Village Skill Exchange Platform

A Java Swing desktop application that connects rural technicians (plumbers, electricians, carpenters, masons, mechanics, welders, farmers, tailors) with customers in their village and neighboring areas. It also supports **skill-for-skill barter**, which fits how rural economies often actually work.

## Features

- Login / Register as **Technician** or **Customer**
- Browse technicians by trade with ratings and hourly/daily rates
- Post a **service request** describing the job
- **Skill Exchange** board — trade one skill for another (e.g. "I'll wire your shop if you plumb my kitchen")
- Technician dashboard showing incoming requests and open barter offers
- In-memory data store seeded with realistic sample data so you can explore immediately

## Requirements

- JDK 8 or higher

## Run

On Windows (cmd or bash):

```
javac -d out $(find src -name "*.java")
java -cp out com.villagetech.Main
```

Or use the provided scripts:

```
./run.sh      # bash / git-bash
run.bat       # Windows cmd
```

## Project Layout

```
src/com/villagetech/
├── Main.java                 entry point
├── model/                    domain objects (User, Technician, ServiceRequest, BarterOffer)
├── service/DataStore.java    in-memory repository + seed data
├── ui/                       Swing views and panels
└── util/UITheme.java         centralised colours, fonts, component factory
```
