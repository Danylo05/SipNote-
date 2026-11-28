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

## Entry 3: ViewModel and Navigation Setup
**Goal:** Set up the app's Navigation graph and connect the Room database to the UI via a ViewModel.
**Prompt:** Asked AI to review my `TastingViewModel` and `NavHost` setup to ensure the database connects to the UI correctly and that navigation flows properly between the three screens.
**AI Output:** Suggested using a `ViewModelProvider.Factory` to pass the repository into the ViewModel, and provided a `NavHost` setup with argument passing so I can pass the entry ID to the Input screen for editing.
**What I actually used/changed:** Implemented the Navigation and ViewModel. I fixed a minor bug where the app crashed on launch because the ViewModel wasn't being initialized with the Repository. I added the Factory pattern suggested by the AI to resolve the initialization crash.

## Entry 4: Compose Material Icons Dependency Bug
**Goal:** Fix a compilation error related to UI icons in the Home Screen.
**Prompt:** Asked AI why I was getting an "Unresolved reference 'icons'" error when trying to use `Icons.Default.Add` and `Icons.Default.Info` in my Home Screen TopAppBar and Floating Action Button.
**AI Output:** Explained that the Compose Material Icons dependencies (`material-icons-core` and `material-icons-extended`) were missing from my project configuration.
**What I actually used/changed:** Added the missing version catalog entries in `gradle/libs.versions.toml` for `androidx-compose-material-icons-core` and `androidx-compose-material-icons-extended`. Then, added the implementation dependencies to `app/build.gradle.kts`. The Gradle sync completed and the app compiled successfully.