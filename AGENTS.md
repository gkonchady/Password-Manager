# AGENTS.md - Android Engineering Constitution

## 1. Core Tech Stack & Constraints
* **Language:** Kotlin 2.x (Strict null-safety; no Java files unless maintaining legacy interop).
* **UI Framework:** Jetpack Compose + Material 3 (Strictly NO new XML layouts or Fragments).
* **Dependency Injection:** Dagger Hilt (`@HiltViewModel`, `@Inject`).
* **Async & Concurrency:** Kotlin Coroutines & `StateFlow` / `SharedFlow` (No RxJava or LiveData). **Dispatchers:** Inject Dispatchers (don't hardcode `Dispatchers.IO`) to allow testing.
* **Architecture:** Clean Architecture (MVVM) + Unidirectional Data Flow.
* **Presentation Layer:** StateFlow/SharedFlow in ViewModels. UI defined in Jetpack Compose (or XML if legacy). Unidirectional Data Flow (UDF).
- **Domain Layer:** Optional UseCases for complex business logic.
- **Data Layer:** Repository pattern to abstract data sources (Room for local data only. No network data).
* **Navigation:** Type-safe navigation using Navigation 3.
* **Build System:** Gradle Kotlin DSL (`build.gradle.kts`) using Version Catalogs (`gradle/libs.versions.toml`).

## 2. Module & Layer Boundaries
* `:app` — Application setup, Hilt DI graph assembly, top-level navigation.
* `:core:ui` — Reusable Compose components, Theme, Typography, Colors.
* `:core:database` — Data sources and DTOs/Entities.
* `:feature:<name>` — Self-contained feature modules containing `ui/` (Screens, ViewModels, UiState) and `domain/` (UseCases, Repository interfaces).
* **Rule:** UI layers (`@Composable`) must NEVER import data models/DTOs directly or reference `Context` for business logic.

## 3. Coding Standards (Android / Compose)
* **State Hoisting:** Screens must be split into a stateful route (`FeatureRoute(viewModel = hiltViewModel())`) and a stateless composable (`FeatureScreen(state: FeatureUiState, onEvent: (FeatureEvent) -> Unit)`).
* **Side Effects:** Use `LaunchedEffect` or `Channel`/`SharedFlow` for one-off UI events (navigation, snackbars); never store one-off events as booleans in `UiState`.
* **Keyboard & IME Insets:** Every UI screen with input fields or scrollable content MUST ensure that software keyboard (IME) input does not cover text fields and that entered content remains visible above the keyboard. Use `Scaffold(contentWindowInsets = WindowInsets.safeDrawing)` along with `.consumeWindowInsets(innerPadding)`, `.imePadding()`, and `.verticalScroll(rememberScrollState())` so focused content is automatically scrolled and visible when the soft keyboard is open.
* **Form Field Auto-Focus Navigation:** When a screen contains multiple form text fields, the software keyboard MUST auto-focus to the next field upon completing text entry in a field. Configure `KeyboardOptions` and `KeyboardActions` so pressing Next moves focus (`imeAction = ImeAction.Next`, `onNext = { focusManager.moveFocus(FocusDirection.Down) }`) and pressing Done on the final field clears focus and/or triggers the primary submit action (`imeAction = ImeAction.Done`, `onDone = { focusManager.clearFocus(); ... }`).
* **Dependencies:** Never hardcode version numbers in `build.gradle.kts`. Always check and update `gradle/libs.versions.toml` first.
* **Dependencies:** No hardcoded strings in Composables. Always add to `strings.xml`
* **Previews:** Every stateless screen composable must include a `@Preview` function with mock state.

## 4. Testing Philosophy
- **Unit Tests:** JUnit4/JUnit5, MockK for mocking, Turbine for Flow testing. UI Tests not expected to be implemented
- Prefer testing ViewModel state emission over testing implementation details.
