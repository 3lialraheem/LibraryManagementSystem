# Library Management System — Test Plan

This plan tests every operation of the program. Follow the tests **in order**: each one starts from the
**main menu** and uses the data left by the tests before it. After each test, take a screenshot of the
console for the report.

---

## 1. Setup (do this once)

1. **Pull the latest code** from GitHub.
2. **Load the sample data:** copy the 5 files from `testing/sample-data/` into the **project folder**
   (the folder that contains `src` and `bin`). Replace any files that are already there.
   - If they are already there from a previous run, copy them again to start fresh.
3. **Set the console to UTF-8** so Arabic shows correctly:
   Eclipse → **Run → Run Configurations… → LibraryApp → Common → Encoding → Other: UTF-8** → Apply.
4. **Make the console easy to read:** maximise the Console view (double-click its tab), and clear it
   before each test with the **Clear Console** button (the page icon with an X), so each screenshot
   only shows one test.
5. Run `LibraryApp.java` (right-click → **Run As → Java Application**).

**How to take a screenshot:** press **Win + Shift + S**, drag around the console, then paste it into the
report (Ctrl + V). Name each one after its test ID, e.g. *Figure: T05 – Adding a book*.

---

## 2. The sample data

| Authors | Books (ISBN – title – copies on the shelf) |
|---|---|
| 1 طه حسين (مصر) | 9789770001 – الأيام – 0 (borrowed by Omar, **overdue**) |
| 2 نجيب محفوظ (مصر) | 9789770002 – زقاق المدق – 2 |
| 3 George Orwell (UK) | 9789770003 – الثلاثية – 0 (borrowed by Mona, **overdue**) |
| 4 Frank Herbert (USA) | 9780451524 – 1984 – 0 (borrowed by Ali) |
| | 9780441172 – Dune – 3 |

| Members | Type |
|---|---|
| 1 علي جواد | Regular — has *1984*, waiting for *الأيام* |
| 2 سارة أحمد | **Premium** (until 2027-09-15) — waiting for *1984* |
| 3 Omar Khalid | Regular — has *الأيام* (overdue) |
| 4 Mona Saleh | Regular — has *الثلاثية* (overdue), waiting for *1984* (joined before Sara) |
| 5 Yusuf Ali | Premium, **subscription ended** (2026-06-01) |

---

## 3. Test cases

Inputs are what you type, in order, pressing **Enter** after each one.
Dates like "today + 15 days" depend on the day you run the test.

### Program start and menu

| ID | What it tests | Inputs | Expected result |
|---|---|---|---|
| T01 | Program starts and loads the data | *(just run the program)* | The main menu appears with options 1–6. No error message. |
| T02 | Help | `1` | The Help screen explains options 1–6, then the menu shows again. |
| T03 | Invalid input | `abc` then `9` | `"abc" is not a number. Try again.` then `Invalid choice. Please enter a number from 1 to 6.` |

### Data management (main menu option 2)

| ID | What it tests | Inputs | Expected result |
|---|---|---|---|
| T04 | Add an author (Arabic) | `2`, `4`, `غسان كنفاني`, `فلسطين`, `8` | `Author added with ID 5: غسان كنفاني (فلسطين)` |
| T05 | Add a book (Arabic) | `2`, `1`, `9789770004`, `رجال في الشمس`, `5`, `120`, `1963`, `2`, `8` | The author list is shown (IDs 1–5), then `Book added: رجال في الشمس by غسان كنفاني (ISBN: 9789770004, copies: 2)` |
| T06 | Edit a book's title | `2`, `2`, `9789770004`, `1`, `رجال في الشمس - طبعة جديدة`, `8` | `Book updated: رجال في الشمس - طبعة جديدة by غسان كنفاني …` |
| T07 | Delete a borrowed book (refused) | `2`, `3`, `9780451524`, `8` | `This book is currently borrowed, so it cannot be deleted.` |
| T08 | Delete a book | `2`, `3`, `9789770004`, `8` | `Book deleted: رجال في الشمس - طبعة جديدة` |
| T09 | Add a regular member (Arabic) | `2`, `5`, `خالد يوسف`, `33336666`, `khaled@example.com`, `1`, `8` | `Member added with ID 6: خالد يوسف` |
| T10 | Add a premium member | `2`, `5`, `Lina Hassan`, `33337777`, `lina@example.com`, `2`, `12`, `8` | `Premium member added with ID 7: Lina Hassan` |
| T11 | Edit a member's phone | `2`, `6`, `6`, `1`, `39990000`, `8` | `Member updated: خالد يوسف` |
| T12 | Delete a member who has books (refused) | `2`, `7`, `3`, `8` | `This member still has books borrowed, so they cannot be deleted.` |
| T13 | Delete a member | `2`, `7`, `7`, `8` | `Member deleted: Lina Hassan` |

### Search (main menu option 3)

| ID | What it tests | Inputs | Expected result |
|---|---|---|---|
| T14 | Search a book by Arabic title | `3`, `1`, `الأيام`, `4` | `الأيام by طه حسين (ISBN: 9789770001, copies: 0)` |
| T15 | Search a book by ISBN | `3`, `1`, `9780441172`, `4` | `Dune by Frank Herbert (ISBN: 9780441172, copies: 3)` |
| T16 | Search an author by Arabic name | `3`, `2`, `محفوظ`, `4` | `نجيب محفوظ (مصر)` |
| T17 | Search a member by ID | `3`, `3`, `2`, `4` | `سارة أحمد (ID: 2, Premium)` with her phone and email |
| T18 | Search with no results | `3`, `1`, `Harry`, `4` | `No books found.` |

### Borrow and return (main menu option 4)

| ID | What it tests | Inputs | Expected result |
|---|---|---|---|
| T19 | Regular member borrows (15 days) | `4`, `1`, `4`, `9780441172`, `5` | `Mona Saleh borrowed "Dune". Due date:` today + 15 days |
| T20 | Premium member borrows (30 days) | `4`, `1`, `2`, `9789770002`, `5` | `سارة أحمد borrowed "زقاق المدق". Due date:` today + 30 days |
| T21 | Premium member with an ended subscription | `4`, `1`, `5`, `9780441172`, `5` | `Yusuf Ali cannot borrow right now (limit reached or subscription ended).` |
| T22 | Book not available → join the waiting list | `4`, `1`, `3`, `9780451524`, `y`, `5` | `No copies of "1984" are available right now.` then `Omar Khalid joined the waiting list for "1984". Position in line: 3` (Sara is 1st because she is premium, Mona 2nd) |
| T23 | Join the same waiting list twice (refused) | `4`, `3`, `3`, `9780451524`, `5` | `Omar Khalid is already on the waiting list for "1984".` |
| T24 | Leave a waiting list | `4`, `4`, `3`, `9780451524`, `5` | `Omar Khalid left the waiting list for "1984".` |
| T25 | Return → the **premium** member is served first | `4`, `2`, `1`, `9780451524`, `5` | `Book returned: 1984` then `سارة أحمد borrowed "1984"` — Sara gets it even though Mona joined earlier, because premium members have priority |
| T26 | Return an overdue book → fine, next in line served | `4`, `2`, `3`, `9789770001`, `5` | `Book returned: الأيام`, `The book was … days late. Fine: …` (days since 2026-11-16 × 0.5), then `علي جواد borrowed "الأيام"` |
| T27 | Renew a premium subscription, then borrow | `2`, `6`, `5`, `3`, `12`, `8`, `4`, `1`, `5`, `9780441172`, `5` | `New subscription end: 2027-06-01`, `Member updated: Yusuf Ali`, then `Yusuf Ali borrowed "Dune"` |

### Reports (main menu option 5)

| ID | What it tests | Inputs | Expected result |
|---|---|---|---|
| T28 | Overdue books with fines | `5`, `1`, `6` | `الثلاثية borrowed by Mona Saleh (due 2026-11-25) - … days late, fine: …` |
| T29 | Waiting list (all books) | `5`, `2`, `6` | `Mona Saleh (Regular) waiting for 1984 since 2026-12-06` |
| T30 | Waiting list for one book | `5`, `3`, `9780451524`, `6` | `Waiting list for 1984` with Mona Saleh |
| T31 | Currently borrowed books | `5`, `4`, `6` | 6 loans: الثلاثية and Dune (Mona), زقاق المدق and 1984 (Sara), الأيام (Ali), Dune (Yusuf) |
| T32 | A member's borrowing history | `5`, `5`, `1`, `6` | Ali's history: الأيام (current), then 1984 (returned today), then Dune (returned 2026-10-14) — newest first |

### Saving and reloading (persistence)

| ID | What it tests | Inputs | Expected result |
|---|---|---|---|
| T33 | Quit saves all data | `6` | `All data saved.` and `Goodbye!` |
| T34 | Restart: the changes are still there | Run the program again, then `3`, `2`, `كنفاني`, `3`, `6`, `4` | The author added in T04 is found, and member 6 (خالد يوسف) shows the **new** phone `39990000` from T11 |
| T35 | The text files contain the data (Arabic in UTF-8) | Open `authors.txt` and `members.txt` in the project folder (Eclipse: refresh the project, then double-click the file) | The files show the new records, e.g. `5\|غسان كنفاني\|فلسطين`, with the Arabic readable |

---

## 4. For the report's Testing section

Copy this table into the report and fill in the last column after each test.
The screenshot for each test goes below the table (or in an appendix), labelled with the test ID.

| ID | Operation | Result |
|---|---|---|
| T01 | Program starts and loads data | Pass / Fail |
| T02 | Help | |
| T03 | Invalid menu input | |
| T04 | Add author (Arabic) | |
| T05 | Add book (Arabic) | |
| T06 | Edit book | |
| T07 | Delete borrowed book (refused) | |
| T08 | Delete book | |
| T09 | Add regular member | |
| T10 | Add premium member | |
| T11 | Edit member | |
| T12 | Delete member with books (refused) | |
| T13 | Delete member | |
| T14 | Search book by Arabic title | |
| T15 | Search book by ISBN | |
| T16 | Search author | |
| T17 | Search member | |
| T18 | Search with no results | |
| T19 | Borrow (regular, 15 days) | |
| T20 | Borrow (premium, 30 days) | |
| T21 | Borrow with ended subscription (refused) | |
| T22 | Join waiting list | |
| T23 | Join waiting list twice (refused) | |
| T24 | Leave waiting list | |
| T25 | Return → premium member served first | |
| T26 | Return overdue book with fine | |
| T27 | Renew subscription, then borrow | |
| T28 | Overdue report | |
| T29 | Waiting list report | |
| T30 | Waiting list for one book | |
| T31 | Currently borrowed report | |
| T32 | Member borrowing history | |
| T33 | Quit and save | |
| T34 | Restart and reload | |
| T35 | Text files in UTF-8 | |

---

## 5. If something goes wrong

- **Arabic shows as `???` or boxes:** check step 3 of the setup (console encoding), then rerun.
- **A result does not match:** you probably skipped a test or ran one twice. Stop the program, copy the
  sample data files into the project folder again, and start over from T01.
- **To reset everything at any time:** copy the 5 files from `testing/sample-data/` into the project folder again.
