# Native Android Task Organizer App

A native Android task management application built with Java, Android SDK, and SQLite — featuring priority-based task organization, progress tracking, and category management.

## Features

- **Dashboard** – Overall progress bar with Total, Done, and Pending stats
- **Task Management** – Full CRUD (Create, Read, Update, Delete) for tasks
- **Priority System** – High, Medium, Low priority with color indicators
- **Category System** – Personal, Work, Study, Health, Shopping, Other
- **Due Date** – Date picker for task deadlines with overdue indicators
- **Filter Tabs** – Filter by Pending, Done, High Priority, and Category
- **Sort Options** – Sort by Date or Priority weight
- **Progress Tracking** – Visual progress bar showing completion percentage
- **Mark Complete** – Toggle task completion with checkbox
- **Greeting** – Dynamic greeting based on time of day
- **SQLite Database** – Persistent local storage with relational queries

## Tech Stack

- Java
- Android SDK
- Android Activities & Lifecycle management
- SQLite (local relational database)
- RecyclerView with custom Adapter
- Material Design Components
- ViewBinding

## Project Structure

app/src/main/
├── java/com/bethania/taskorganizer/
│   ├── MainActivity.java
│   ├── AddEditTaskActivity.java
│   ├── DatabaseHelper.java
│   ├── Task.java
│   └── TaskAdapter.java
└── res/
├── layout/
│   ├── activity_main.xml
│   ├── activity_add_edit_task.xml
│   └── item_task.xml
├── drawable/
│   ├── card_white_rounded.xml
│   ├── header_gradient.xml
│   ├── chip_selected.xml
│   └── ...
└── menu/
└── main_menu.xml

## Getting Started

```bash
git clone https://github.com/bethaniapermai/task_organizer
```

1. Open with **Android Studio**
2. Wait for Gradle sync to complete
3. Run on emulator or physical device (API 24+)

## Requirements

- Android Studio Hedgehog or newer
- Android SDK API 24+
- Java 11+

## Author

**Bethania Permai Simangunsong**  
D4 Software Engineering Technology — Institut Teknologi Del  
[github.com/bethaniapermai](https://github.com/bethaniapermai)
