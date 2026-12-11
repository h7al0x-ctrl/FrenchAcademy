# French Academy — CS526 Mobile Application Programming (Group 2)

An Android app (Java + XML + SQLite) for learning basic French, built exactly to the project report.

## Project structure
```
app/src/main/
├── AndroidManifest.xml
├── java/com/iau/frenchacademy/
│   ├── MainActivity, LessonActivity, VocabularyActivity, QuizActivity,
│   │   ResultActivity, FavoritesActivity, ProgressActivity, ProfileActivity
│   ├── DatabaseHelper.java          (SQLite)
│   ├── ReminderService.java         (Service) + ReminderReceiver.java (daily alarm)
│   ├── FrenchSpeaker.java           (Text-to-Speech, French)
│   ├── WordAdapter.java
│   └── Category, Word, Question, QuizResult, User (models)
└── res/ (layouts, colors, strings, icons)
```
