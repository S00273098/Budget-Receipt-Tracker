# Budget & Receipt Tracker

An Android mobile application designed to help users manage personal finances, track income and expenses, monitor monthly budgets and store digital copies of receipts.

## Features

- **Dashboard:** Overview of total balance, income, expenses and recent transactions.
- **Transaction management:** Create, read, update and delete financial transactions.
- **Search and filtering:** Search transactions and filter by income or expense.
- **Monthly budgets:** Set spending limits and monitor budget progress.
- **Statistics:** View spending by category, savings rate and financial summaries.
- **Receipt capture:** Capture receipts using CameraX and attach them to transactions.
- **Accelerometer:** Shake the device on the Dashboard to quickly add a transaction.
- **Ambient light sensor:** Automatically adjust the application theme based on surrounding brightness.
- **Background monitoring:** Receive budget warnings through WorkManager when spending reaches 80% or 100% of the monthly budget.
- **Appearance:** Light, dark, system default and sensor-controlled themes.
- **Responsive design:** Supports portrait and landscape orientations.

## Technologies Used

| Technology | Purpose |
|---|---|
| Kotlin | Primary programming language |
| Jetpack Compose | Declarative user interface |
| Material 3 | UI components and design system |
| Room | Local database and CRUD operations |
| ViewModel | Application state management |
| StateFlow | Reactive data updates |
| Navigation Compose | Screen navigation |
| CameraX | Camera preview and receipt capture |
| Coil | Receipt image rendering |
| SensorManager | Accelerometer and ambient light sensor |
| WorkManager | Background budget monitoring |
| SharedPreferences | Persistent application settings |
| Kotlin Coroutines | Asynchronous operations |
| JUnit | Automated unit testing |
| Compose UI Testing | Automated interface testing |

## Application Architecture

The application follows a layered MVVM architecture that separates the user interface, application state and data access.

    Jetpack Compose UI
            |
            v
        ViewModel
            |
            v
        Repository
            |
            v
      Room Database

Additional components include sensor management, background workers, shared preferences and private receipt image storage.

## Project Structure

    com.example.budgetreceipttracker/
    ├── data/
    │   ├── local/
    │   ├── preferences/
    │   └── repository/
    ├── sensors/
    ├── ui/
    │   ├── navigation/
    │   ├── screens/
    │   └── theme/
    ├── utils/
    ├── viewmodel/
    ├── workers/
    └── MainActivity.kt

## Application Screens

1. Dashboard
2. Transaction History
3. Add and Edit Transaction
4. Monthly Budgets
5. Statistics
6. Settings
7. Receipt Camera

## Testing

The application includes 30 dedicated automated tests.

| Test category | Number of tests |
|---|---:|
| Financial calculation unit tests | 17 |
| Room database tests | 9 |
| Compose UI tests | 4 |
| Total | 30 |

Manual testing was also performed for receipt capture, sensors, notifications, data persistence, theme switching and orientation changes.

## Privacy and Data Storage

Financial transactions are stored locally using Room. Receipt images are stored in the application's private internal storage. Application preferences are stored using SharedPreferences.

The application does not require an online account or external database.

## Known Limitations

- Financial data is stored locally without cloud synchronisation.
- Sensor functionality depends on device hardware availability.
- WorkManager execution times are controlled by the Android operating system.
- Receipt information must be entered manually because OCR is not implemented.
- Removing or replacing a receipt does not currently delete the original image file.

## Future Improvements

- Automatic receipt recognition using OCR.
- Export transactions to CSV or PDF.
- Cloud backup and synchronisation.
- Multiple category-specific budgets.
- Improved financial charts and reports.
- Automatic cleanup of unused receipt images.

## Author

Viktor Senkin

Student ID: S00273098
