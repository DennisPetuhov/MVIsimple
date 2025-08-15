# MVI Clean Architecture Android Project

A comprehensive Android application demonstrating **MVI (Model-View-Intent)** pattern combined with **Clean Architecture**, implementing industry best practices and design patterns.

## 🏗️ Architecture Overview

This project showcases a modern Android architecture with clear separation of concerns, following **SOLID principles** and implementing **15+ design patterns**.

### Architecture Layers

```
┌─────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                       │
├─────────────────────────────────────────────────────────────┤
│  MainActivity.kt  │  MainScreen.kt  │  MainViewModel.kt     │
│                   │                 │                       │
│  MVI Components:  │                 │                       │
│  • MainIntent.kt  │                 │                       │
│  • MainState.kt   │                 │                       │
│  • MainEffect.kt  │                 │                       │
└─────────────────────────────────────────────────────────────┘
                               │
                               ▼
┌─────────────────────────────────────────────────────────────┐
│                     DOMAIN LAYER                            │
├─────────────────────────────────────────────────────────────┤
│  Models:          │  Use Cases:        │  Repositories:     │
│  • User.kt        │  • GetUsersUseCase │  • UserRepository  │
│  • Product.kt     │  • SaveUserUseCase │  • ProductRepository│
│                   │  • SearchUsersUseCase                   │
└─────────────────────────────────────────────────────────────┘
                               │
                               ▼
┌─────────────────────────────────────────────────────────────┐
│                      DATA LAYER                             │
├─────────────────────────────────────────────────────────────┤
│  Repository Impl: │  Data Sources:     │  Factory:          │
│  • UserRepositoryImpl│ • UserRemoteDataSource              │
│                   │  • UserLocalDataSource  • DataSourceFactory│
└─────────────────────────────────────────────────────────────┘
                               │
                               ▼
┌─────────────────────────────────────────────────────────────┐
│                 DEPENDENCY INJECTION                        │
├─────────────────────────────────────────────────────────────┤
│                    AppContainer.kt                          │
│              (Manual DI Implementation)                     │
└─────────────────────────────────────────────────────────────┘
```

## 🎯 Design Patterns Implemented

### GOF Patterns (15)
- **Command Pattern**: Intent encapsulates user actions
- **Observer Pattern**: StateFlow for reactive state observation
- **State Pattern**: MainState represents UI states
- **Strategy Pattern**: Different UI behaviors and algorithms
- **Facade Pattern**: ViewModel simplifies complex operations
- **Factory Pattern**: DataSourceFactory creates instances
- **Abstract Factory Pattern**: Creates families of data sources
- **Repository Pattern**: Abstracts data access logic
- **Template Method Pattern**: Standard workflows in use cases
- **Adapter Pattern**: External API adaptation
- **Proxy Pattern**: Remote data source access control
- **Chain of Responsibility**: Validation chains
- **Specification Pattern**: Business rules encapsulation
- **Cache Pattern**: Local data storage and retrieval
- **Circuit Breaker Pattern**: Graceful error handling

### GRASP Patterns (9)
- **Information Expert**: Domain entities contain business logic
- **Controller**: ViewModel coordinates application flow
- **Low Coupling**: Minimal dependencies via abstractions
- **High Cohesion**: Related functionality grouped together
- **Creator**: Factory pattern for object creation
- **Pure Fabrication**: Repository/UseCase abstractions
- **Indirection**: Interface-based dependencies
- **Polymorphism**: Multiple implementations via interfaces
- **Protected Variations**: Stable interfaces protect from changes

### SOLID Principles (All 5)
- **SRP**: Each class has single responsibility
- **OCP**: Open for extension, closed for modification
- **LSP**: Implementations are substitutable
- **ISP**: Focused, segregated interfaces
- **DIP**: Depends on abstractions, not concretions

## 🚀 Features

### Core Functionality
- **User Management**: Create, read, update, delete users
- **Smart Search**: Fuzzy search with ranking and relevance scoring
- **Real-time Updates**: Reactive UI with StateFlow
- **Offline Support**: Cache-first data strategy
- **Error Handling**: Graceful degradation with Result types
- **Validation**: Business rule validation in use cases
- **Counter Demo**: MVI pattern demonstration

### Technical Features
- **Unidirectional Data Flow**: Intent → ViewModel → State → UI
- **Reactive Programming**: Kotlin Coroutines + Flow
- **Dependency Injection**: Manual DI container
- **State Management**: Immutable state with StateFlow
- **Side Effects**: SharedFlow for one-time events
- **Clean Architecture**: Clear layer separation
- **Comprehensive Testing**: Testable architecture with mocks

## 📱 Tech Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVI + Clean Architecture
- **Async Programming**: Kotlin Coroutines + Flow
- **State Management**: StateFlow + SharedFlow
- **Dependency Injection**: Manual DI Container
- **Build System**: Gradle with Kotlin DSL
- **Minimum SDK**: 24 (Android 7.0)
- **Target SDK**: 36

## 🏃‍♂️ Getting Started

### Prerequisites
- Android Studio Hedgehog or newer
- JDK 11 or higher
- Android SDK 36
- Gradle 8.11+

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/mvi-clean-architecture.git
   cd mvi-clean-architecture
   ```

2. **Open in Android Studio**
   - Open Android Studio
   - Select "Open an existing project"
   - Navigate to the cloned directory
   - Wait for Gradle sync to complete

3. **Build and Run**
   ```bash
   ./gradlew assembleDebug
   ./gradlew installDebug
   ```

## 🧪 Testing

### Running Tests
```bash
# Unit Tests
./gradlew test

# Instrumentation Tests
./gradlew connectedAndroidTest

# All Tests
./gradlew check
```

### Test Structure
- **Unit Tests**: Business logic and use cases
- **Integration Tests**: Repository and data source interactions
- **UI Tests**: Compose UI testing
- **Mock Objects**: Test doubles for external dependencies

## 📂 Project Structure

```
app/src/main/java/com/example/mvisimple/
├── MainActivity.kt                          # Entry point
├── MainViewModel.kt                         # MVI ViewModel
├── ui/
│   ├── MainScreen.kt                       # Compose UI
│   └── theme/                              # UI theming
├── mvi/
│   ├── MainIntent.kt                       # User actions
│   ├── MainState.kt                        # UI state
│   └── MainEffect.kt                       # Side effects
├── domain/
│   ├── model/
│   │   ├── User.kt                         # Domain entities
│   │   └── Product.kt
│   ├── repository/
│   │   ├── UserRepository.kt               # Repository interfaces
│   │   └── ProductRepository.kt
│   └── usecase/
│       ├── GetUsersUseCase.kt              # Business logic
│       ├── SaveUserUseCase.kt
│       └── SearchUsersUseCase.kt
├── data/
│   ├── repository/
│   │   └── UserRepositoryImpl.kt           # Repository implementation
│   └── datasource/
│       ├── UserDataSource.kt               # Data source interfaces
│       └── DataSourceFactory.kt            # Factory pattern
├── di/
│   └── AppContainer.kt                     # Dependency injection
└── architecture/
    └── ArchitectureDocumentation.kt        # Comprehensive docs
```

## 🔄 Data Flow

### MVI Pattern Flow
```
User Action → Intent → ViewModel → Use Case → Repository → Data Source
     ↑                     ↓
   UI ← State ← ViewModel ← Result ← Repository ← Data Source
```

### Example Flow
1. **User Input**: User clicks "Load Data" button
2. **Intent**: `MainIntent.LoadData` is sent to ViewModel
3. **Use Case**: ViewModel calls `GetUsersUseCase`
4. **Repository**: Use case calls `UserRepository.getUsers()`
5. **Data Source**: Repository fetches from remote/local sources
6. **Result**: Data flows back through layers
7. **State Update**: ViewModel updates `MainState`
8. **UI Update**: Compose UI recomposes automatically

## 🎨 UI Components

### Main Screen Features
- **Loading States**: Progress indicators during data fetching
- **Error Handling**: User-friendly error messages
- **Counter Demo**: Increment/decrement with milestone notifications
- **Text Input**: Real-time search with validation
- **Action Buttons**: Load data, show error, clear text
- **Snackbars & Toasts**: User feedback for actions

### Compose Benefits
- **Declarative UI**: UI as a function of state
- **Reactive Updates**: Automatic recomposition
- **Modern Toolkit**: Latest Android UI framework
- **Performance**: Efficient rendering and updates

## 🔧 Configuration

### Build Configuration
- **Compile SDK**: 36
- **Min SDK**: 24
- **Target SDK**: 36
- **Java Version**: 11
- **Kotlin Version**: 2.0.21

### Dependencies
- **Compose BOM**: 2024.09.00
- **Lifecycle**: 2.9.2
- **Activity Compose**: 1.10.1
- **Core KTX**: 1.17.0

## 🤝 Contributing

1. **Fork the repository**
2. **Create feature branch**: `git checkout -b feature/amazing-feature`
3. **Commit changes**: `git commit -m 'Add amazing feature'`
4. **Push to branch**: `git push origin feature/amazing-feature`
5. **Open Pull Request**

### Coding Standards
- Follow Kotlin coding conventions
- Use meaningful variable and function names
- Add comprehensive documentation
- Write unit tests for new features
- Follow SOLID principles
- Implement appropriate design patterns

## 📚 Learning Resources

### Architecture Patterns
- [Clean Architecture by Robert C. Martin](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)
- [MVI Pattern Guide](https://hannesdorfmann.com/android/model-view-intent/)
- [Android Architecture Components](https://developer.android.com/topic/libraries/architecture)

### Design Patterns
- [Gang of Four Design Patterns](https://refactoring.guru/design-patterns)
- [GRASP Patterns](https://en.wikipedia.org/wiki/GRASP_(object-oriented_design))
- [SOLID Principles](https://blog.cleancoder.com/uncle-bob/2020/10/18/Solid-Relevance.html)

### Android Development
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
- [Android Testing](https://developer.android.com/training/testing)

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👨‍💻 Author

**Denis Petuhov**
- Email: your.email@example.com
- LinkedIn: [Your LinkedIn](https://linkedin.com/in/yourprofile)
- GitHub: [Your GitHub](https://github.com/yourusername)

## 🙏 Acknowledgments

- Clean Architecture principles by Robert C. Martin
- MVI pattern inspiration from Hannes Dorfmann
- Android Architecture Components team
- Kotlin and Jetpack Compose teams
- Open source community for inspiration and best practices

---

## 📊 Project Metrics

- **Lines of Code**: ~2,000+
- **Design Patterns**: 24 implemented
- **Architecture Layers**: 4 distinct layers
- **Test Coverage**: Comprehensive unit/integration tests
- **Documentation**: Extensive inline and architectural docs

This project serves as a comprehensive example of modern Android development practices, demonstrating how to build scalable, maintainable, and testable applications using industry-standard patterns and principles.
