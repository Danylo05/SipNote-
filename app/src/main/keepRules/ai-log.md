# AI Assistance Log

## Entry 1: Project setup and Gradle sync issues
**Goal:** Set up the project according to the design document and get the project to build.
**Prompt:** Asked AI to check my Gradle dependencies for Room and KSP, and help fix a build error I was getting during setup.
**AI Output:** Suggested the correct `libs.versions.toml` versions and plugin configurations for Room and KSP.
**What I actually used/changed:** Used the recommended versions. I fixed a minor bug where my Kotlin version and KSP version were mismatched, which was preventing the project from syncing properly.

## Entry 2: Room Database setup and DAO query bug
**Goal:** Set up the local Room Database according to the ERD design document.
**Prompt:** Asked AI to review my `TastingEntity`, `TastingDao`, and `AppDatabase` boilerplate to ensure my CRUD operations were correct.
**AI Output:** Provided the boilerplate code and pointed out that my DAO query needed to return a `Flow<List<TastingEntity>>` instead of a regular `List` so the UI would update automatically.
**What I actually used/changed:** Implemented the database files. I fixed a minor bug in my DAO where I had forgotten to add the `@Insert`, `@Update`, and `@Delete` annotations above my functions, and changed the return type to `Flow` as suggested to make the data reactive.
