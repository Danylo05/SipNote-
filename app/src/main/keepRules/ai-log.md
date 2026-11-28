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

## Entry 5: Input Screen & Custom Animated Star Rating
**Goal:** Build the Add/Edit screen with a custom UI feature and form validation.
**Prompt:** Asked AI how to handle loading existing data into Compose state when editing an item, and how to implement a custom animated star rating using Compose animation APIs.
**AI Output:** Suggested using a `LaunchedEffect` to populate state variables if `entryId` is not null. For the stars, provided an example using `animateFloatAsState` with a `spring` spec to create a bounce effect when tapped.
**What I actually used/changed:** Implemented the form with the able`). I integrated the animated stars and adjusted the scale animation to 1.2f to make the bounce more noticeable.`ExposedDropdownMenuBox` for the Coffee/Tea selection. I fixed a minor bug where the text fields wouldn't save their state if the screen rotated (fixed by using `rememberSave

## Entry 6: Swipe-to-Delete Functionality
**Goal:** Implement the Delete operation on the Home Screen using swipe gestures, with a confirmation dialog.
**Prompt:** Asked AI how to implement a swipe-left-to-delete feature in Compose using Material 3, and how to attach a confirmation dialog so users don't accidentally delete entries.
**AI Output:** Provided an example using `SwipeToDismissBox` and `rememberSwipeToDismissBoxState`, along with a `confirmValueChange` callback that intercepts the swipe and triggers an `AlertDialog`.
**What I actually used/changed:** Implemented the swipe gesture on the `LazyColumn` items. I fixed a minor bug where the item would disappear before the user confirmed the deletion by setting `confirmValueChange` to return `false` (which snaps the card back) and using a state variable (`entryToDelete`) to trigger the dialog.

## Entry 7: Stats Screen & Network API Integration
**Goal:** Build the third screen to display statistics (total drinks, average rating) and fetch a "Fact of the Day" using a network API.
**Prompt:** Asked AI how to calculate statistics from a list of database entries in Compose, and how to set up Retrofit to make a network request for a random fact.
**AI Output:** Provided the Retrofit setup (interface, data class, and client), and suggested using `sumOf` to calculate the average rating safely. Provided the Compose UI with loading and error states.
**What I actually used/changed:** Added the Internet permission to the Manifest. Implemented the StatsScreen. I fixed a minor bug where the app would crash if there were no entries in the database by adding a check for `totalDrinks > 0` before calculating the average. Added a loading spinner and a retry button for the API call.

## Entry 8: Biometric Fingerprint Lock
**Goal:** Implement a biometric lock screen so the user's data is private, matching Use Case 3 in the design document.
**Prompt:** Asked AI how to implement `BiometricPrompt` in Compose, ensuring it falls back to the device PIN/Pattern after failed attempts. Later asked for help debugging why the prompt wasn't showing up on the emulator.
**AI Output:** Provided the `MainActivity` implementation. When the prompt didn't show, AI suggested adding a `Toast` to check the `BiometricManager` error code.
**What I actually used/changed:** Added the `USE_BIOMETRIC` permission to the Manifest. Implemented the authentication flow. Fixed the "prompt not showing" bug—discovered via the Toast that `BIOMETRIC_ERROR_NONE_ENROLLED` was firing. I resolved this by going into the emulator settings, setting a PIN, and enrolling a fake fingerprint.

## Entry 9: Language Localization and Theme Assets
**Goal:** Fulfill the requirements for two spoken languages (English & Russian), a custom theme, and a vector asset.
**Prompt:** Asked AI to provide the Russian translations for my English `strings.xml` file and how to implement a custom Material 3 coffee-themed color palette.
**AI Output:** Provided the full `values-ru/strings.xml` file with accurate translations, and the Kotlin code for `Color.kt` and `Theme.kt` using a brown/cream palette. Also provided steps to create a vector asset.
**What I actually used/changed:** Implemented the Russian localization and tested it by changing the emulator's system language to Russian. Implemented the Coffee theme colors. Created a custom coffee bean vector asset and updated the `AndroidManifest.xml` to use it as the app icon.

## Entry 10: Two-Language Localization (English & Russian)
**Goal:** Implement full support for English and Russian languages, ensuring the UI updates based on the device's language settings.
**Prompt:** Asked AI for the Russian translations of my `strings.xml` file. Later asked why the app was still showing English even after I changed the emulator's system language to Russian.
**AI Output:** Provided the `values-ru/strings.xml` translations. Explained that Jetpack Compose ignores hardcoded text, so I needed to replace all `Text("...")` with `stringResource(id = R.string...)` for the app to actually translate.
**What I actually used/changed:** Created the `values-ru` directory. Replaced hardcoded strings in `HomeScreen`, `InputScreen`, and `StatsScreen` with `stringResource`. I fixed a bug where the language wasn't updating by fully uninstalling and reinstalling the app on the emulator (clearing the resource cache).

## Entry 11: Custom Material 3 Coffee Theme
**Goal:** Build a custom coffee-inspired color palette using the Material 3 Theme Builder, as required by the design document.
**Prompt:** Asked AI how to properly override the default Material 3 theme colors in Compose to use custom brown and cream colors, and why my colors weren't showing up.
**AI Output:** Provided the updated `Color.kt` and `Theme.kt` boilerplate. AI pointed out that `dynamicColor` must be set to `false` in the `SipNoteTheme` composable, otherwise Android 12+ will override custom colors with the user's wallpaper colors.
**What I actually used/changed:** Defined a `CoffeeBrown` primary color and a `CoffeeCream` background. I changed `dynamicColor` to `false` in `Theme.kt` to ensure the coffee palette is applied consistently across all devices.

## Entry 12: Vector Assets and App Icon
**Goal:** Create a custom vector asset for the app icon and apply it to the launcher.
**Prompt:** Asked AI how to create a vector asset in Android Studio and how to set it as the app launcher icon, as the new icon wasn't showing up on the emulator.
**AI Output:** Provided steps for Vector Asset Studio and modifying `AndroidManifest.xml`. Suggested using the Image Asset (Adaptive & Legacy) tool instead of pointing the manifest directly to the drawable, because modern Android launchers cache icons and require adaptive mipmap files.
**What I actually used/changed:** Created the `ic_coffee_bean.xml` vector asset. Used the Image Asset Studio to generate the proper `mipmap` folder resources. Also added the coffee bean vector icon to the `HomeScreen` TopAppBar to demonstrate UI feature implementation during the viva.