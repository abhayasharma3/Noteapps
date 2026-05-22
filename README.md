# Notes — Modern Java Desktop App

A clean, minimalist note-taking desktop application built with **Java Swing**
following the **MVC** architecture. Zero external dependencies — everything
runs on the standard JDK (17+).

## Features
- Create, read, update, delete notes (CRUD)
- Title, body, comma-separated tags
- Live search across title, content and tags
- Local persistence to `~/.note_app/notes.json` (hand-written JSON repo)
- Modern UI: forest-green accents, rounded cards, hover states, focus borders
- Confirmation dialog before delete
- Last-modified timestamps shown per note

## Project layout
```
src/com/notes/
├── Main.java                          # entry point
├── model/Note.java                    # data model
├── repository/NoteRepository.java     # JSON persistence
├── view/MainView.java                 # Swing UI
└── controller/NoteController.java     # glue
```

## Build & Run
Requires JDK 17 or higher.

```bash
cd NoteApp
javac -d out $(find src -name "*.java")
java  -cp out com.notes.Main
```

Notes are stored at `~/.note_app/notes.json`.
