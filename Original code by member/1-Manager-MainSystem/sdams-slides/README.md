# SDAMS - Manager module (Member 1)

Java Swing, written only with what the lecture slides cover.

## Run

VS Code: install "Extension Pack for Java", open this folder (the one that contains `src` and `users.txt`),
open `src/Main.java` and press Run above `main`.

Or double-click `run.bat`, or in a terminal in this folder:

    javac -d out src\*.java
    java -cp out Main

Start the program from this folder, because `users.txt`, `payments.txt` and `registrations.txt` are read from the current folder.

Login: Manager `M001` / `manager123`.  Administrator `AD001` / `admin123` (shows "not connected yet").
If `users.txt` is empty, the first start creates `M001` / `manager123`.

## My five classes

| Class | File |
|---|---|
| Manager | `src/Manager.java` (extends `User`) |
| AuthenticationService | `src/AuthenticationService.java` |
| Main | `src/Main.java` |
| LoginFrame | `src/LoginFrame.java` |
| ManagerFrame | `src/ManagerFrame.java` |

## What the Manager screen does

* Manage Administrators: Add, Load (search by ID), Update, Delete, Search by keyword, View all.
  Delete needs the "Tick to confirm delete" box. A blank password on Update keeps the old password.
* Staff Report: filter by role (radio buttons) and name, with totals per role and overall.
* Revenue Report: monthly revenue or the whole year, with payment counts and registration counts (cancelled shown separately).

## Slide topics used

| Topic | Where |
|---|---|
| Classes, private attributes, getters and setters | `User`, `Manager`, `Administrator` |
| Inheritance, `extends`, `super`, `@Override` | `Manager`, `Administrator`, `GenericUser` |
| Abstract class and abstract method | `User.getRole()` |
| Custom exception (`extends RuntimeException`), `throw`, `try / catch` | `AppException`, services, frames |
| `NumberFormatException` with `Integer.parseInt` | `ManagerFrame.generateRevenueReport` |
| `File`, `BufferedReader`, `FileReader`, `PrintWriter`, `FileWriter`, `StringTokenizer`, `IOException` | `UserService`, `PaymentService`, `ClassRegistrationService` |
| `BigDecimal` | `PaymentService`, `ManagerFrame` |
| `JFrame`, `JLabel`, `JTextField`, `JButton`, `JPanel`, `null` layout with `setBounds` | both frames |
| `JOptionPane.showMessageDialog` | both frames |
| Button events with a lambda | both frames |
| `JRadioButton` with `ButtonGroup`, `JCheckBox` | Staff Report, Delete confirmation |

## Things used that are not shown in the slides

These are basic, but tell your lecturer or change them if they are not allowed:

* `ArrayList` for lists of users (needed because the number of users changes).
* `JTextArea` and `JScrollPane` to show lists and reports, and `JPasswordField` to hide passwords.
* `LocalDate` for dates (your assignment table says to use it) and `Font` for the report text.
* Small `String` and `Character` methods such as `trim`, `contains`, `toLowerCase`, `equalsIgnoreCase`, `charAt`, `isDigit`.

## Plugging in the other members' screens

In `LoginFrame.openMenu`, add one branch per role, for example for students:

    } else if (user.getRole().equals(Roles.STUDENT)) {
        dispose();
        new StudentFrame(user, auth);

Each frame needs a Log out button that calls `auth.logout()`, `dispose()` and `new LoginFrame(auth)`.
Role menu permissions are in `AuthenticationService.hasAccess`.
`User.getExtra()` is the sixth column of `users.txt` for role-specific data; a role class overrides it, and `UserService.createUser` creates that class for the role.

## Text file formats (agree these with the team)

    users.txt          userID|name|contactNum|password|role|extra
    payments.txt       paymentID|registrationID|amount|paymentDate|paymentMethod|status
    registrations.txt  registrationID|studentID|classID|bookingDate|status

Dates are `YYYY-MM-DD`, amounts are like `120.50`, and no field may contain `|`.
Roles: `MANAGER ADMINISTRATOR STUDENT INSTRUCTOR FACILITIES_OFFICER ATTENDANCE_OFFICER`.

## Assumptions to confirm with Members 2 and 3

1. A payment counts as revenue when its status is `PAID` (by payment date).
2. A cancelled booking has the status `CANCELLED` (registrations counted by booking date).
3. "Staff" means every role except `STUDENT`.
4. Passwords are stored as plain text in `users.txt`, as the class diagram's `password: String` implies.
5. `UserService.findUser(String userID)` is an extra method (not on the diagram) used by login and the Manager screen.
