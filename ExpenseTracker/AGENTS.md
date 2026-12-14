# Expense Tracker (Android, Java)

This is a college OOP-with-Java micro project. Keep the code simple, readable, and commented so a student can explain it.

## Hard rules

- Java only: no Kotlin files and no Jetpack Compose. Use XML layouts with Activities.
- Package: `com.example.expensetracker`. Minimum SDK: 24. Gradle scripts use Groovy.
- Add no third-party libraries beyond the existing AndroidX and Material dependencies.
- Use plain SQLite through `SQLiteOpenHelper`; do not use Room.
- Do not add unlisted features or refactor working code without a request.
- Every class starts with Javadoc describing its purpose and OOP concept.
- Keep classes small, in their own files, with meaningful names.
- After each milestone, run `export JAVA_HOME=/opt/android-studio/jbr && ./gradlew assembleDebug`. A milestone is complete only when the build prints `BUILD SUCCESSFUL`.
- Do not launch or control the emulator; the student runs the app and reports back.

## App description

A personal expense tracker for students. Users record daily expenses (title, amount, category, date), view expenses newest first with a running total, edit or delete expenses, and view a summary of spending per category. Data persists locally in SQLite.

## Screens

1. `MainActivity`: RecyclerView listing expenses newest first, total spent at the top, add and summary buttons. Tapping an item opens it for editing. A delete action asks for confirmation.
2. `AddEditExpenseActivity`: title, amount, category Spinner, DatePicker dialog, Save and Cancel. Invalid input is reported to the user.
3. `SummaryActivity`: total per category and grand total in a simple text/list view; no charts library.

## Class design

Package structure: `model`, `data`, `ui`, `util`.

- `model.Entry`: abstract class with id, title, amount, date; private fields and getters/setters; abstract `getTypeLabel()`.
- `model.Expense extends Entry`: adds category, overrides `getTypeLabel()`, has constructors with and without id, and overrides `toString()`.
- `model.Category`: enum containing FOOD, TRAVEL, STUDY, ENTERTAINMENT, BILLS, OTHER, each with a display name.
- `data.ExpenseRepository`: interface for add, update, delete, getAll, getById, and getTotalsByCategory.
- `data.DatabaseHelper extends SQLiteOpenHelper`: creates the table and implements `ExpenseRepository`.
- `util.InvalidExpenseException extends Exception`: custom checked exception thrown by `util.ExpenseValidator` for empty title, invalid/non-positive amount, or missing date.
- `util.ExpenseComparators` (or inner classes): Comparator implementations sorting by date and amount; used by a menu option or button.
- `ui.ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ViewHolder>`: uses generics, an inner ViewHolder, and an `OnItemClickListener` interface for callbacks.
- Use `ArrayList<Expense>` for lists and `HashMap<String, Double>` (or `EnumMap`) for category totals.

Concepts to show clearly: classes and objects, encapsulation, inheritance, abstract class, interface, polymorphism/overriding, method and constructor overloading, enum, custom exception handling, collections and generics, inner classes, and Comparator.

## Required concepts from course PDF

(To be filled in by the student.)

## Milestones

Complete one milestone at a time and stop to report, unless the student explicitly asks to combine milestones.

1. Model and data layer: Entry, Expense, Category, ExpenseRepository, DatabaseHelper, InvalidExpenseException, ExpenseValidator. No UI work. Build must pass.
2. MainActivity list: layout, ExpenseAdapter, database-backed list, and total.
3. Add/Edit screen: form, custom validation, save, edit, and confirmed delete.
4. Summary screen and sorting: category totals and Comparator sorting by date/amount.
5. Polish: app name and launcher label, empty state, consistent Material styling, and no crashes on rotation.

## Documentation

Maintain these project-root documents:

- `docs/ARCHITECTURE.md`: classes, responsibilities, relationships, and screen flow.
- `docs/CONCEPTS.md`: table mapping each OOP concept to its exact class/file and a brief explanation.
- `docs/PROGRESS.md`: short entry after every milestone listing work, files, and problems fixed.

## Milestone report

Report what was done, files touched, the result of `./gradlew assembleDebug`, and exactly how the student should test the milestone in the emulator.
