# Arogya-Sahaya Local

## Work Carried Out and Learning Outcome

### 1. Work Carried Out

- The project began by analysing the rural healthcare problem statement and converting it into a practical Android application plan. The required modules were identified as Medical Profile, Pill Reminder, ASHA Connect, Vital Log, Emergency Mode and local data storage. This planning stage helped convert the given academic specification into screens, entities, user actions and technical components.

- A Kotlin-based Android application was developed with a structured package design. The UI was implemented in `MainActivity.kt`, while storage and business logic were separated into Room entities, DAO interfaces, `AppDatabase.kt` and `AppRepository.kt`. This ensured that the app did not mix database operations directly with screen code.

- A local Room database was implemented to store patient profile details, medicine reminders, medicine intake history, vital logs and simulated ASHA health camp data. The database was upgraded to include a dedicated `MedicineIntakeHistory` table, allowing the user to mark medicines as **Taken** or **Missed** and maintain adherence history.

- Reminder functionality was added using `AlarmManager`, `ReminderReceiver` and `BootReceiver`. The app schedules daily medicine reminders, shows notifications, and restores active reminders after device restart. Exact and while-idle alarm methods were used to support more reliable reminders even when the device is idle.

- The UI was refined with a healthcare-focused colour theme, large readable fonts, rounded controls, elevated cards and clear navigation. The app also includes a 7-day vital trend graph using MPAndroidChart, enabling users and ASHA workers to visually understand recent BP and heart-rate changes.

### 2. Learning Outcome

- The project improved understanding of how to translate a real-life healthcare problem into a mobile software solution. It showed that rural and elderly users need simple navigation, readable content, minimal complexity and offline-first access rather than feature-heavy designs.

- Practical knowledge of Kotlin Android development was gained, especially in creating screens programmatically, handling user input, managing permissions and building a clean flow across multiple modules such as Profile, Pills, ASHA, Vitals and SOS.

- The implementation strengthened knowledge of Room Database, including entities, DAOs, database versioning, migrations and offline persistence. The addition of medicine intake history demonstrated how app requirements evolve and how a database can be safely extended.

- The project provided hands-on learning in reminder systems using `AlarmManager`, notification channels, broadcast receivers and boot restoration. It also highlighted Android restrictions such as notification permission and exact alarm permission.

- The development process clarified the importance of architecture and testing. Using the Repository Pattern made the app easier to maintain, while repeated builds, APK generation and emulator/mobile testing helped verify that the final application satisfies the project criteria.

---

<div style="page-break-after: always;"></div>

## PROJECT DEVELOPED / RESULT DISCUSSION

## Page 1: Project Overview and Developed Outcome

**Arogya-Sahaya Local** is a Kotlin Android application developed as a localized healthcare companion for rural and elderly users. The central aim of the project is to reduce missed medicine schedules, improve follow-up awareness and maintain a simple health record that can be shown to ASHA workers or family members. The app was designed around the idea that rural healthcare support should be available even without internet access. Therefore, most of the app data is stored locally on the device using Room Database.

The final developed application includes five major functional screens: **Medical Profile**, **Pill Reminder**, **ASHA Connect**, **Vital Log** and **Emergency Mode**. Each screen maps directly to the requirements of the given specification. The Medical Profile screen stores basic patient details such as name, age, chronic conditions and emergency contact number. The Pill Reminder screen allows the user to add medicines, dosage and intake timing. It also includes the enhanced feature of marking each medicine as **Taken** or **Missed**, which creates a useful medicine adherence record. The ASHA Connect screen displays simulated local health camp dates. The Vital Log screen records BP, heart rate and glucose values and shows a 7-day graph. The SOS screen provides a large emergency simulation button.

The result of the project is a complete offline-first Android application with local storage, reminders, visual health tracking and a high-contrast UI. The app does not depend on a server, which makes it suitable for demonstration in rural healthcare contexts where connectivity may not always be stable. The implementation follows the Repository Pattern, so the UI does not directly manage database queries. This improves code readability, maintainability and academic presentation quality.

![Application User Flow](report_assets/user_flow.png)

**Insert UI Photo 1 Here:** Add a screenshot of the first visible app screen showing the header and navigation tabs. This helps the reader understand the overall look and entry point of the application.

---

<div style="page-break-after: always;"></div>

## Page 2: UI/UX Design and Accessibility Discussion

The UI/UX of Arogya-Sahaya Local was developed with elderly accessibility as a priority. The app uses a calm healthcare colour palette, mainly deep green, soft white, warm gold and muted grey. Green was selected because it is commonly associated with health, safety and trust. Gold is used as an accent colour to give the interface a more polished and premium appearance without reducing readability.

The interface avoids unnecessary visual complexity. Each module is accessed through clearly labelled navigation buttons: **Profile**, **Pills**, **ASHA**, **Vitals** and **SOS**. This makes the app easy to understand even for users who are not comfortable with advanced mobile applications. The text size is intentionally large, with page headings, body text and buttons designed for easy reading. Input fields use rounded borders and adequate padding so that the form layout appears clean and touch-friendly.

Cards are used to group related information. For example, medicine reminders appear as separate cards with medicine name, dosage, timing and action buttons. Vital log entries and ASHA camp entries also appear as readable cards. This helps users scan information quickly and reduces confusion. The SOS screen uses a large red button because emergency functions must be immediately visible and emotionally clear.

From a result discussion perspective, the UI successfully meets the success criterion of using high-contrast colours and large fonts for elderly users. The design also balances academic functionality with presentation quality. Instead of looking like a plain form-based app, the final UI resembles a structured health dashboard.

![Screen Map and Screenshot Placement](report_assets/screen_map.png)

**Insert UI Photo 2 Here:** Add screenshots of the Profile, Pills, Vitals, ASHA and SOS screens. Place them in a row or grid if possible.

**Insert UI Photo 3 Here:** Add a close-up screenshot of the Pill Reminder screen showing Taken and Missed buttons.

---

<div style="page-break-after: always;"></div>

## Page 3: Application Usage and User Flow

The application usage begins with the Medical Profile screen. The user or caretaker enters the patient name, age, chronic conditions and emergency contact. This step is important because the rest of the application is designed around patient-specific care. For example, the emergency contact saved in the profile is used in the SOS simulation screen.

The next major workflow is adding medicine reminders. The user enters the medicine name, dosage and selects a time slot such as Morning, Afternoon or Night. When the reminder is added, the app stores it in Room Database and schedules a local alarm using AlarmManager. The reminder then appears under active reminders, where the user can remove it or mark it as Taken or Missed. Marking a medicine as Taken or Missed creates a record in the medicine intake history section. This is useful for reviewing adherence behaviour over time.

The ASHA Connect screen provides a list of local health camps. In this student project, the data is simulated, but it demonstrates how real ASHA camp schedules could be presented. The screen displays camp title, date and location. This supports follow-up awareness for rural users who may forget health camp dates.

The Vital Log screen allows daily BP, heart rate and glucose entry. Once saved, the data appears under recent entries and contributes to the 7-day graph. The graph helps identify whether BP or heart rate is increasing, decreasing or stable. Finally, the Emergency Mode screen provides a large SOS button that simulates sending an alert to the saved emergency contact.

![Application User Flow](report_assets/user_flow.png)

**Insert Working Illustration 1 Here:** Add a step-by-step screenshot sequence: Profile saved → Reminder added → Taken/Missed marked → Vital graph updated → SOS pressed.

---

<div style="page-break-after: always;"></div>

## Page 4: Technical Architecture and Repository Pattern

The technical architecture follows a layered approach. The UI layer is mainly handled by `MainActivity.kt`, which displays screens and collects user input. Instead of directly accessing the database from the UI, the app communicates with `AppRepository.kt`. This file acts as a middle layer between the UI and the Room database. This structure satisfies the requirement that the project must implement the Repository Pattern for data handling.

The Repository Pattern improves separation of concerns. The activity is responsible for presentation, while the repository is responsible for data operations. For example, when the user saves a vital log, the UI passes the log to the repository. The repository then inserts it into the database using the appropriate DAO. Similarly, when medicine history is requested, the repository retrieves it and sends it back to the UI.

Room Database is implemented through `AppDatabase.kt`. It connects entity classes such as `PatientProfile`, `MedicineReminder`, `MedicineIntakeHistory`, `VitalLog` and `HealthCamp` with DAO interfaces. Each DAO defines database operations such as insert, query and update. This makes the code easier to test and explain.

Reminder functionality is handled outside the database layer. `ReminderScheduler.kt` schedules alarms, `ReminderReceiver.kt` displays notifications, and `BootReceiver.kt` restores reminders after restart. MPAndroidChart is used only in the presentation layer to draw the 7-day vitals graph.

![Technical Architecture](report_assets/architecture.png)

**Insert Code Illustration Here:** Add a small screenshot from Android Studio showing the package structure: `data`, `dao`, `entity`, `receivers`, `util` and `MainActivity.kt`.

---

<div style="page-break-after: always;"></div>

## Page 5: Database Storage Schema and Local Persistence

The project uses Room Database for local data storage. Local storage means the data is saved inside the mobile device rather than on a remote server. This is important for rural healthcare applications because internet connectivity may not always be available. With local Room Database storage, the app can continue to show profile data, medicine reminders, intake history, vital logs and ASHA camp information even when offline.

The database contains five key entities. `PatientProfile` stores the patient’s basic information. `MedicineReminder` stores active medicine reminders, including medicine name, dosage, time label, hour, minute and active status. `MedicineIntakeHistory` stores whether a medicine was marked as Taken or Missed, along with dosage, scheduled time and recorded time. `VitalLog` stores BP, heart rate and glucose readings. `HealthCamp` stores simulated ASHA camp title, location and date.

The addition of `MedicineIntakeHistory` improves the project result significantly. Earlier, the app stored medicine reminders but did not store actual adherence behaviour. After adding this table, the app can record whether a medicine was taken or missed. This makes the project more aligned with the stated goal of data-driven care because ASHA workers can review patient history more meaningfully.

Room versioning was updated to support this change. The database version was increased, and a migration was added so the new table can be created without deleting existing user data. This shows an important practical skill in Android database development: evolving the schema safely as project requirements grow.

![Local Room Database Schema](report_assets/database_schema.png)

**Insert Database Illustration Here:** Add a screenshot of the `data/entity` folder and DAO files from Android Studio.

---

<div style="page-break-after: always;"></div>

## Page 6: Reminder, Notification and Intake History Result

The reminder system is one of the most important parts of the application. The specification required that notifications trigger accurately even when the app is closed or the device is in idle mode. To satisfy this, the app uses `AlarmManager`. When a reminder is created, the app calculates the next trigger time and schedules a pending intent. On supported Android versions, `setExactAndAllowWhileIdle()` is used to improve reminder reliability during Doze mode.

When the alarm triggers, `ReminderReceiver` receives the broadcast and displays a notification. The notification contains the medicine name and dosage, which makes it immediately useful to the user. After showing the notification, the system schedules the next daily reminder. This makes the reminder recurring without requiring the user to add it again every day.

The project also includes `BootReceiver`. This receiver listens for device restart and restores active reminders. Without this, reminders may stop working after the phone is restarted. Including this component improves reliability and makes the project stronger from a technical evaluation perspective.

The enhanced medicine intake history feature completes the reminder workflow. After receiving or viewing a reminder, the user can mark it as Taken or Missed. This action is stored in the Room database and displayed in the intake history section. As a result, the app not only reminds users but also records adherence behaviour.

![Reminder and Intake Workflow](report_assets/reminder_workflow.png)

**Insert Notification Screenshot Here:** Add a screenshot of the medicine notification appearing on the device.

**Insert Intake History Screenshot Here:** Add a screenshot showing Taken and Missed entries in the Pill Reminder screen.

---

<div style="page-break-after: always;"></div>

## Page 7: Vital Log, 7-Day Trend Graph and Health Discussion

The Vital Log module allows users to enter daily health readings such as systolic BP, diastolic BP, heart rate and glucose. These indicators are important because many elderly patients in rural areas may have chronic conditions such as diabetes or hypertension. Regular tracking gives the patient and health worker a better picture of health changes.

After a vital entry is saved, it is stored in the `VitalLog` table. The app retrieves recent readings and displays them in a readable list. More importantly, the app generates a 7-day trend graph using MPAndroidChart. The graph includes systolic BP and heart-rate trend lines. This makes the data easier to interpret than a plain list of numbers.

The graph supports the project’s preventive health goal. If a patient’s BP gradually increases over several days, an ASHA worker or family member may decide that the patient needs a check-up. If heart rate readings are abnormal, the user may be advised to seek medical attention. Although the app is not a diagnostic tool, it organizes health data in a way that supports better discussion with healthcare workers.

From a result perspective, the Vital Log module satisfies the required success criterion that the app must generate a 7-day trend graph. It also adds value to the ASHA care model by creating a local health record that can be shown during visits.

![Technical Architecture](report_assets/architecture.png)

**Insert Vital Screen Screenshot Here:** Add a screenshot of the Vital Log form after entering BP and heart rate.

**Insert Graph Screenshot Here:** Add a screenshot of the 7-day trend chart after adding multiple vital records.

---

<div style="page-break-after: always;"></div>

## Page 8: Result Discussion, Impact and Future Scope

The developed project successfully demonstrates a practical Android solution for localized medication and wellness tracking. It addresses the key challenges stated in the original specification: missed medicines, forgotten health camp visits, lack of organized vital history and need for a simple digital health companion. The app’s local-first design makes it appropriate for rural environments where internet access cannot be assumed.

The result is not just a reminder app. It combines patient profile management, medicine scheduling, medicine adherence history, ASHA camp awareness, vital tracking and SOS simulation into a single accessible application. The use of large fonts and high-contrast colours makes the interface suitable for elderly users. The use of Room DB and Repository Pattern makes the internal design suitable for academic evaluation.

The impact goals are also addressed. Health inclusion is supported by giving elderly rural users a structured tool similar to what urban users may already access. Data-driven care is supported by storing patient profile, vital logs and medicine intake history in an organized form. Preventive health is supported by the 7-day graph and regular monitoring workflow.

Some future improvements can be added if the project is extended. Real ASHA camp data could be fetched from a server when internet is available. The SOS feature could be connected to actual SMS or call functionality with permission handling. Multi-language support could be added for local languages. A caregiver mode could allow family members or ASHA workers to manage multiple patients. Export to PDF could also help share patient history with doctors.

Overall, Arogya-Sahaya Local meets the functional, technical and impact goals of the project. It provides a strong demonstration of Kotlin Android development, Room Database, AlarmManager reminders, chart visualization, Repository Pattern and accessibility-focused UI design.

![Screen Map and Screenshot Placement](report_assets/screen_map.png)

**Final Screenshot Page:** Add one combined screenshot collage showing all major screens: Profile, Pills, ASHA, Vitals and SOS.

