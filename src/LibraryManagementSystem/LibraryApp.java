package LibraryManagementSystem;

import java.io.IOException;
import java.util.*;
import java.time.LocalDate;

public class LibraryApp {

	// Attributes
	private ArrayList<Book> libraryBooks = new ArrayList<>();
	private ArrayList<Author> authors = new ArrayList<>();
	private ArrayList<Member> libraryMembers = new ArrayList<>();
	private ArrayList<BorrowRecord> borrowingList = new ArrayList<>();
	private ArrayDeque<BorrowRecord> borrowHistory = new ArrayDeque<>(); // used as a stack

	// One Scanner shared by every method that reads input
	private Scanner scan = new Scanner(System.in);

	// Reads and writes all the data to the text files
	private FileManager fileManager = new FileManager();

	public static void main(String[] args) {
		LibraryApp app = new LibraryApp(); // create the object that holds all the lists

		// load the saved data before showing the menu
		try {
			app.fileManager.loadAll(app);
		} catch (IOException e) {
			System.out.println("Error: could not load the saved data. " + e.getMessage());
		}

		app.menu();
	}

	// MAIN MENU
	public void menu() {

		int val;

		do {

			// print menu options
			System.out.println();
			System.out.println("===== Library Management System =====");
			System.out.println("[1] Help");
			System.out.println("[2] Data management (add, edit and delete books and members, add authors)");
			System.out.println("[3] Search (books, authors, members)");
			System.out.println("[4] Borrow and return");
			System.out.println("[5] Reports (overdue books, member history, waiting list)");
			System.out.println("[6] Quit");

			val = readInt("Enter your choice: ");

			switch (val) {

			case 1:
				help();
				break;

			case 2:
				dataMenu();
				break;

			case 3:
				searchMenu();
				break;

			case 4:
				borrowMenu();
				break;

			case 5:
				reportsMenu();
				break;

			case 6:
				quit();
				break;

			default:
				System.out.println("Invalid choice. Please enter a number from 1 to 6.");
			}

		} while (val != 6);
	}

	// HELP Method
	public void help() {
		System.out.println();
		System.out.println("===== Help =====");
		System.out.println("1 - Help: shows this explanation of the menu.");
		System.out.println("2 - Data management: add, edit and delete books and members, and add authors.");
		System.out.println("3 - Search: find books, authors or members by keyword or ID.");
		System.out.println("4 - Borrow and return: borrow a book, return it, or join a book's waiting list.");
		System.out.println("5 - Reports: overdue books, a member's borrowing history and the waiting list.");
		System.out.println("6 - Quit: saves all data and closes the program.");
	}

	// QUIT Method
	public void quit() {
		// save everything to the text files before closing
		try {
			fileManager.saveAll(this);
			System.out.println("All data saved.");
		} catch (IOException e) {
			System.out.println("Error: could not save the data. " + e.getMessage());
		}
		System.out.println("Goodbye!");
	}

	public ArrayList<Book> getLibraryBooks() {
		return libraryBooks;
	}

	public ArrayList<Author> getAuthors() {
		return authors;
	}

	public ArrayList<Member> getLibraryMembers() {
		return libraryMembers;
	}

	public ArrayList<BorrowRecord> getBorrowingList() {
		return borrowingList;
	}

	public ArrayDeque<BorrowRecord> getBorrowHistory() {
		return borrowHistory;
	}

	// Reads a whole line and keeps asking until the user types a whole number.
	// Using nextLine() avoids the leftover-Enter problem of nextInt().
	private int readInt(String prompt) {
		while (true) {
			System.out.print(prompt);
			String line = scan.nextLine().trim();
			try {
				return Integer.parseInt(line);
			} catch (NumberFormatException e) {
				System.out.println("\"" + line + "\" is not a number. Try again.");
			}
		}
	}

	// Reads one line of text. The "|" character is not allowed
	// because the text files use it to separate the fields.
	private String readLine(String prompt) {
		while (true) {
			System.out.print(prompt);
			String line = scan.nextLine().trim();
			if (!line.contains("|")) {
				return line;
			}
			System.out.println("The character | is not allowed. Try again.");
		}
	}

	// The next free author ID is one more than the biggest ID in use
	private int nextAuthorId() {
		int max = 0;
		for (Author a : authors) {
			if (a.getId() > max) {
				max = a.getId();
			}
		}
		return max + 1;
	}

	// The next free member ID is one more than the biggest ID in use.
	// It also checks the borrowing history so the ID of a deleted member is never
	// given to a new member.
	private int nextMemberId() {
		int max = 0;
		for (Member m : libraryMembers) {
			if (m.getId() > max) {
				max = m.getId();
			}
		}
		for (BorrowRecord r : borrowHistory) {
			if (r.getBorrower().getId() > max) {
				max = r.getBorrower().getId();
			}
		}
		return max + 1;
	}

	// Prints the list of authors so the user can see their IDs
	private void showAuthors() {
		if (authors.isEmpty()) {
			System.out.println("There are no authors yet.");
			return;
		}
		System.out.println("Authors:");
		for (Author a : authors) {
			System.out.println(a.getId() + " - " + a);
		}
	}

	// True if this book is currently out with a member
	private boolean isBookBorrowed(Book book) {
		for (BorrowRecord r : borrowingList) {
			if (r.getBorrowedBook() == book) {
				return true;
			}
		}
		return false;
	}

	// ===================== DATA MANAGEMENT =====================

	// MENU
	public void dataMenu() {

		int choice;

		do {

			System.out.println();
			System.out.println("===== Data Management =====");
			System.out.println("[1] Add book");
			System.out.println("[2] Edit book");
			System.out.println("[3] Delete book");
			System.out.println("[4] Add author");
			System.out.println("[5] Add member");
			System.out.println("[6] Edit member");
			System.out.println("[7] Delete member");
			System.out.println("[8] Back to main menu");

			choice = readInt("Enter your choice: ");

			switch (choice) {

			case 1:
				addBook();
				break;

			case 2:
				editBook();
				break;

			case 3:
				deleteBook();
				break;

			case 4:
				addAuthor();
				break;

			case 5:
				addMember();
				break;

			case 6:
				editMember();
				break;

			case 7:
				deleteMember();
				break;

			case 8:
				break;

			default:
				System.out.println("Invalid choice. Please enter a number from 1 to 8.");
			}

		} while (choice != 8);
	}

	public void addBook() {
		String isbn = readLine("ISBN: ");
		if (isbn.isEmpty()) {
			System.out.println("The ISBN cannot be empty. Book not added.");
			return;
		}
		if (findBook(isbn) != null) {
			System.out.println("A book with this ISBN already exists. Book not added.");
			return;
		}

		String title = readLine("Title: ");
		if (title.isEmpty()) {
			System.out.println("The title cannot be empty. Book not added.");
			return;
		}

		showAuthors();
		int authorId = readInt("Author ID: ");
		Author author = findAuthor(authorId);
		if (author == null) {
			System.out.println("No author with ID " + authorId + ". Add the author first. Book not added.");
			return;
		}

		int pages = readInt("Number of pages: ");
		if (pages < 1) {
			System.out.println("Pages must be at least 1. Book not added.");
			return;
		}

		int year = readInt("Year published: ");

		int copies = readInt("Number of copies: ");
		if (copies < 0) {
			System.out.println("The number of copies cannot be negative. Book not added.");
			return;
		}

		Book book = new Book(isbn, title, author, pages, year, copies);
		libraryBooks.add(book);
		System.out.println("Book added: " + book);
	}

	// Changes the title, pages, year or author of one book
	public void editBook() {
		String isbn = readLine("ISBN of the book to edit: ");
		Book book = findBook(isbn);
		if (book == null) {
			System.out.println("No book found with ISBN: " + isbn);
			return;
		}

		System.out.println("Editing: " + book);
		System.out.println("[1] Title");
		System.out.println("[2] Pages");
		System.out.println("[3] Year");
		System.out.println("[4] Author");
		int choice = readInt("Enter your choice: ");

		if (choice == 1) {
			String title = readLine("New title: ");
			if (title.isEmpty()) {
				System.out.println("The title cannot be empty. Book not changed.");
				return;
			}
			book.updateTitle(title);
		}

		else if (choice == 2) {
			int pages = readInt("New number of pages: ");
			if (pages < 1) {
				System.out.println("Pages must be at least 1. Book not changed.");
				return;
			}
			book.updatePages(pages);
		}

		else if (choice == 3) {
			book.updateYear(readInt("New year: "));
		}

		else if (choice == 4) {
			showAuthors();
			int authorId = readInt("New author ID: ");
			Author author = findAuthor(authorId);
			if (author == null) {
				System.out.println("No author with ID " + authorId + ". Author not changed.");
				return;
			}
			Author oldAuthor = book.getAuthor();
			if (oldAuthor != null) {
				oldAuthor.removeBook(book);
			}
			book.setAuthor(author);
		}

		else {
			System.out.println("Invalid choice. Book not changed.");
			return;
		}

		System.out.println("Book updated: " + book);
	}

	// Removes a book. Not allowed while it is borrowed or people are waiting for
	// it.
	public void deleteBook() {
		String isbn = readLine("ISBN of the book to delete: ");
		Book book = findBook(isbn);
		if (book == null) {
			System.out.println("No book found with ISBN: " + isbn);
			return;
		}

		if (isBookBorrowed(book)) {
			System.out.println("This book is currently borrowed, so it cannot be deleted.");
			return;
		}
		if (!book.getWaitingList().isEmpty()) {
			System.out.println("Members are waiting for this book, so it cannot be deleted.");
			return;
		}

		Author author = book.getAuthor();
		if (author != null) {
			author.removeBook(book);
		}
		libraryBooks.remove(book);
		System.out.println("Book deleted: " + book.getTitle());
	}

	public void addAuthor() {
		String name = readLine("Author name: ");
		if (name.isEmpty()) {
			System.out.println("The name cannot be empty. Author not added.");
			return;
		}
		String nationality = readLine("Nationality: ");

		int id = nextAuthorId();
		Author author = new Author(id, name, nationality);
		authors.add(author);
		System.out.println("Author added with ID " + id + ": " + author);
	}

	public void addMember() {
		String name = readLine("Member name: ");
		if (name.isEmpty()) {
			System.out.println("The name cannot be empty. Member not added.");
			return;
		}
		String phone = readLine("Phone: ");
		String email = readLine("Email: ");

		System.out.println("[1] Regular");
		System.out.println("[2] Premium");
		int type = readInt("Enter the membership type: ");

		LocalDate today = LocalDate.now();
		int id = nextMemberId();

		if (type == 1) {
			Member member = new Member(id, name, phone, email, today);
			libraryMembers.add(member);
			System.out.println("Member added with ID " + id + ": " + member.getName());
		}

		else if (type == 2) {
			int months = readInt("Subscription length in months: ");
			if (months < 1) {
				System.out.println("The subscription must be at least 1 month. Member not added.");
				return;
			}
			LocalDate subscriptionEnd = today.plusMonths(months);
			PremiumMember member = new PremiumMember(id, name, phone, email, today, subscriptionEnd);
			libraryMembers.add(member);
			System.out.println("Premium member added with ID " + id + ": " + member.getName());
		}

		else {
			System.out.println("Invalid membership type. Member not added.");
		}
	}

	// Changes the phone or email of one member,
	// or renews the subscription of a premium member
	public void editMember() {
		int id = readInt("Member ID to edit: ");
		Member member = findMember(id);
		if (member == null) {
			System.out.println("No member found with ID " + id);
			return;
		}

		System.out.println("[1] Phone");
		System.out.println("[2] Email");
		if (member instanceof PremiumMember) {
			System.out.println("[3] Renew subscription");
		}
		int choice = readInt("Enter your choice: ");

		if (choice == 1) {
			member.updatePhone(readLine("New phone: "));
		}

		else if (choice == 2) {
			member.updateEmail(readLine("New email: "));
		}

		else if (choice == 3 && member instanceof PremiumMember) {
			int months = readInt("Months to add: ");
			if (months < 1) {
				System.out.println("Must be at least 1 month. Member not changed.");
				return;
			}
			PremiumMember pm = (PremiumMember) member;
			pm.renewSubscription(months);
			System.out.println("New subscription end: " + pm.getSubscriptionEnd());
		}

		else {
			System.out.println("Invalid choice. Member not changed.");
			return;
		}

		System.out.println("Member updated: " + member.getName());
	}

	// Removes a member. Not allowed while they still have books out.
	// Their places on any waiting list are removed too.
	public void deleteMember() {
		int id = readInt("Member ID to delete: ");
		Member member = findMember(id);
		if (member == null) {
			System.out.println("No member found with ID " + id);
			return;
		}

		if (member.getActiveBorrowings() > 0) {
			System.out.println("This member still has books borrowed, so they cannot be deleted.");
			return;
		}

		for (Book b : libraryBooks) {
			Iterator<WaitingEntry> it = b.getWaitingList().iterator();
			while (it.hasNext()) {
				if (it.next().getMember() == member) {
					it.remove();
				}
			}
		}

		libraryMembers.remove(member);
		System.out.println("Member deleted: " + member.getName());
	}

	// ===================== SEARCH =====================

	// MENU
	public void searchMenu() {
		int choice;

		do {
			System.out.println();
			System.out.println("===== Search =====");
			System.out.println("[1] Search books");
			System.out.println("[2] Search authors");
			System.out.println("[3] Search members");
			System.out.println("[4] Back to main menu");

			choice = readInt("Enter your choice: ");

			if (choice == 1) {
				searchBooks();
			} else if (choice == 2) {
				searchAuthors();
			} else if (choice == 3) {
				searchMember();
			} else if (choice != 4) {
				System.out.println("Invalid choice. Please enter a number from 1 to 4.");
			}

		} while (choice != 4);
	}

	// returns the book with this ISBN, or null if not found
	public Book findBook(String isbn) {
		for (Book b : libraryBooks) {
			if (b.getIsbn().equalsIgnoreCase(isbn)) {
				return b;
			}
		}
		return null;
	}

	// search books by title keyword or exact ISBN
	public void searchBooks() {
		System.out.print("Enter a title keyword or ISBN: ");
		String keyword = scan.nextLine().trim().toLowerCase();
		boolean found = false;

		for (Book b : libraryBooks) {
			if (b.getTitle().toLowerCase().contains(keyword) || b.getIsbn().equalsIgnoreCase(keyword)) {
				System.out.println(b);
				found = true;
			}
		}

		if (!found) {
			System.out.println("No books found.");
		}
	}

	// returns the author with this ID, or null if not found
	public Author findAuthor(int authorId) {
		for (Author a : authors) {
			if (a.getId() == authorId) {
				return a;
			}
		}
		return null;
	}

	// search authors by name keyword or exact ID
	public void searchAuthors() {
		System.out.print("Enter a name keyword or author ID: ");
		String keyword = scan.nextLine().trim().toLowerCase();
		boolean found = false;

		for (Author a : authors) {
			if (a.getName().toLowerCase().contains(keyword) || String.valueOf(a.getId()).equals(keyword)) {
				System.out.println(a);
				found = true;
			}
		}

		if (!found) {
			System.out.println("No authors found.");
		}
	}

	// returns the member with this ID, or null if not found
	public Member findMember(int memberId) {
		for (Member m : libraryMembers) {
			if (m.getId() == memberId) {
				return m;
			}
		}
		return null;
	}

	// search members by name keyword or exact ID
	public void searchMember() {
		System.out.print("Enter a name keyword or member ID: ");
		String keyword = scan.nextLine().trim().toLowerCase();
		boolean found = false;

		for (Member m : libraryMembers) {
			if (m.getName().toLowerCase().contains(keyword) || String.valueOf(m.getId()).equals(keyword)) {
				System.out.println(m);
				found = true;
			}
		}

		if (!found) {
			System.out.println("No members found.");
		}
	}

	// ===================== BORROW AND RETURN =====================

	// MENU
	public void borrowMenu() {

		int choice;

		do {

			System.out.println();
			System.out.println("===== Borrow and Return =====");
			System.out.println("[1] Borrow a book");
			System.out.println("[2] Return a book");
			System.out.println("[3] Join a book's waiting list");
			System.out.println("[4] Leave a book's waiting list");
			System.out.println("[5] Back to main menu");

			choice = readInt("Enter your choice: ");

			if (choice == 1) {
				int memberId = readInt("Member ID: ");
				String isbn = readLine("ISBN: ");
				boolean lent = borrowBook(memberId, isbn);

				// if no copy was free, offer to join the waiting list (idea from Ahmed Quadir)
				Member member = findMember(memberId);
				Book book = findBook(isbn);
				if (!lent && member != null && book != null
						&& (!book.isAvailable() || !book.getWaitingList().isEmpty()) && member.canBorrow()
						&& findActiveRecord(member, book) == null && findWaitingEntry(member, book) == null) {
					System.out.print("Join the waiting list for this book? (y/n): ");
					if (scan.nextLine().trim().equalsIgnoreCase("y")) {
						addWaitingList(memberId, isbn);
					}
				}
			} else if (choice == 2) {
				int memberId = readInt("Member ID: ");
				String isbn = readLine("ISBN: ");
				returnBook(memberId, isbn);
			} else if (choice == 3) {
				int memberId = readInt("Member ID: ");
				String isbn = readLine("ISBN: ");
				addWaitingList(memberId, isbn);
			} else if (choice == 4) {
				int memberId = readInt("Member ID: ");
				String isbn = readLine("ISBN: ");
				leaveWaitingList(memberId, isbn);
			} else if (choice != 5) {
				System.out.println("Invalid choice. Please enter a number from 1 to 5.");
			}

		} while (choice != 5);
	}

	// Lends a book to a member. Returns true if the book was lent.
	// If other people are waiting, the first person in line gets it.
	public boolean borrowBook(int memberId, String isbn) {
		Member member = findMember(memberId);
		if (member == null) {
			System.out.println("No member found with ID " + memberId);
			return false;
		}
		Book book = findBook(isbn);
		if (book == null) {
			System.out.println("No book found with ISBN: " + isbn);
			return false;
		}

		if (findActiveRecord(member, book) != null) {
			System.out.println(member.getName() + " already has \"" + book.getTitle() + "\" borrowed.");
			return false;
		}
		if (!member.canBorrow()) {
			System.out.println(member.getName() + " cannot borrow right now (limit reached or subscription ended).");
			return false;
		}
		if (!book.isAvailable()) {
			System.out.println("No copies of \"" + book.getTitle() + "\" are available right now.");
			return false;
		}

		// Members who are waiting and able to borrow now come first.
		// Waiting members who cannot borrow right now (limit reached or
		// subscription ended) do not block anyone.
		WaitingEntry myEntry = findWaitingEntry(member, book);
		for (WaitingEntry e : book.getWaitingList()) {
			Member other = e.getMember();
			boolean aheadOfMe = (myEntry == null) || (e.compareTo(myEntry) < 0);
			if (other.getId() != member.getId() && aheadOfMe && other.canBorrow()
					&& findActiveRecord(other, book) == null) {
				System.out.println("Other members are ahead in the waiting list for this book.");
				return false;
			}
		}

		// this member is getting the book, so take them off the waiting list
		if (myEntry != null) {
			book.getWaitingList().remove(myEntry);
		}

		createBorrowing(member, book);
		return true;
	}

	// Creates the borrow record and updates the book and member
	private void createBorrowing(Member member, Book book) {
		book.decreaseCopies();
		member.addBorrow();

		LocalDate today = LocalDate.now();
		LocalDate dueDate = today.plusDays(member.getBorrowDays());
		BorrowRecord record = new BorrowRecord(book, member, today, dueDate);
		borrowingList.add(record);

		System.out.println(member.getName() + " borrowed \"" + book.getTitle() + "\". Due date: " + dueDate);
	}

	// Returns a book, records the return date, and gives the book to the next
	// waiting member
	public void returnBook(int memberId, String isbn) {
		BorrowRecord found = null;
		for (BorrowRecord r : borrowingList) {
			if (r.getBorrower().getId() == memberId && r.getBorrowedBook().getIsbn().equals(isbn)) {
				found = r;
				break;
			}
		}
		if (found == null) {
			System.out.println("This member has not borrowed a book with that ISBN.");
			return;
		}

		found.setReturnDate(LocalDate.now());
		borrowingList.remove(found);
		borrowHistory.push(found);
		found.getBorrower().addReturn();

		Book book = found.getBorrowedBook();
		book.increaseCopies();
		System.out.println("Book returned: " + book.getTitle());

		if (found.daysOverdue() > 0) {
			System.out.println("The book was " + found.daysOverdue() + " days late. Fine: " + found.fine());
		}

		serveNextWaiting(book);

		// Returning a book frees a place for this member, so a waiting member who
		// was skipped earlier may now be able to get another book that is on the shelf
		for (Book b : libraryBooks) {
			if (b != book && b.isAvailable() && !b.getWaitingList().isEmpty()) {
				serveNext(b, false);
			}
		}
	}

	// Joins the waiting list for a book that has no copies left
	public void addWaitingList(int memberId, String isbn) {
		Member member = findMember(memberId);
		if (member == null) {
			System.out.println("No member found with ID " + memberId);
			return;
		}
		Book book = findBook(isbn);
		if (book == null) {
			System.out.println("No book found with ISBN: " + isbn);
			return;
		}

		if (book.isAvailable() && book.getWaitingList().isEmpty()) {
			System.out.println("The book has copies available. Borrow it instead.");
			return;
		}
		if (findActiveRecord(member, book) != null) {
			System.out.println(member.getName() + " already has \"" + book.getTitle() + "\" borrowed.");
			return;
		}

		joinWaitingList(member, book);
	}

	// Adds the member to the book's queue and tells them their place in line
	private void joinWaitingList(Member member, Book book) {
		if (findWaitingEntry(member, book) != null) {
			System.out.println(member.getName() + " is already on the waiting list for \"" + book.getTitle() + "\".");
			return;
		}

		WaitingEntry entry = new WaitingEntry(member, book);
		book.getWaitingList().add(entry);

		// position = 1 + number of entries with higher priority
		int position = 1;
		for (WaitingEntry e : book.getWaitingList()) {
			if (e.compareTo(entry) < 0) {
				position++;
			}
		}
		System.out.println(member.getName() + " joined the waiting list for \"" + book.getTitle()
				+ "\". Position in line: " + position);
	}

	// Returns the member's entry in this book's waiting list, or null
	private WaitingEntry findWaitingEntry(Member member, Book book) {
		for (WaitingEntry e : book.getWaitingList()) {
			if (e.getMember().getId() == member.getId()) {
				return e;
			}
		}
		return null;
	}

	// Returns the member's active (not returned) borrow record for this book, or
	// null
	private BorrowRecord findActiveRecord(Member member, Book book) {
		for (BorrowRecord r : borrowingList) {
			if (r.getBorrower().getId() == member.getId() && r.getBorrowedBook().getIsbn().equals(book.getIsbn())) {
				return r;
			}
		}
		return null;
	}

	// Removes a member from a book's waiting list
	public void leaveWaitingList(int memberId, String isbn) {
		Member member = findMember(memberId);
		if (member == null) {
			System.out.println("No member found with ID " + memberId);
			return;
		}
		Book book = findBook(isbn);
		if (book == null) {
			System.out.println("No book found with ISBN: " + isbn);
			return;
		}

		WaitingEntry entry = findWaitingEntry(member, book);
		if (entry == null) {
			System.out.println(member.getName() + " is not on the waiting list for this book.");
			return;
		}
		book.getWaitingList().remove(entry);
		System.out.println(member.getName() + " left the waiting list for \"" + book.getTitle() + "\".");
	}

	// Gives a returned copy to the next member in line who is allowed to borrow.
	// Members who cannot borrow are skipped and keep their place in the queue.
	// Members who already have the book are removed from the queue
	public void serveNextWaiting(Book book) {
		serveNext(book, true);
	}

	// Does the work for serveNextWaiting. If report is true, it says so when
	// people were waiting but none of them could take the book.
	private void serveNext(Book book, boolean report) {
		if (!book.isAvailable() || book.getWaitingList().isEmpty()) {
			return;
		}

		PriorityQueue<WaitingEntry> queue = book.getWaitingList();
		ArrayList<WaitingEntry> skipped = new ArrayList<>();
		boolean served = false;

		while (!queue.isEmpty() && !served && book.isAvailable()) {
			WaitingEntry entry = queue.poll();
			Member m = entry.getMember();

			if (findActiveRecord(m, book) != null) {
				System.out.println(m.getName() + " already has this book, removed from the waiting list.");
				continue;
			}
			if (m.canBorrow()) {
				createBorrowing(m, book);
				served = true;
			} else {
				skipped.add(entry);
			}
		}

		// put back the members who could not borrow, so they keep their place
		queue.addAll(skipped);

		if (!served && report) {
			System.out.println("No waiting member could borrow \"" + book.getTitle() + "\" right now.");
		}
	}

	// ===================== REPORT =====================

	// MENU
	public void reportsMenu() {
		int choice;

		do {

			System.out.println();
			System.out.println("===== Reports =====");
			System.out.println("[1] Overdue books");
			System.out.println("[2] Waiting list (all books)");
			System.out.println("[3] Waiting list for one book");
			System.out.println("[4] Currently borrowed books");
			System.out.println("[5] Member borrowing history");
			System.out.println("[6] Back to main menu");

			choice = readInt("Enter your choice: ");

			if (choice == 1) {
				System.out.println();
				System.out.println("===== Overdue Books =====");
				overdueReport();
			}

			else if (choice == 2) {
				System.out.println();
				System.out.println("===== Waiting List (All Books) =====");
				waitingListReport();
			}

			else if (choice == 3) {
				System.out.print("Enter the ISBN: ");
				String isbn = scan.nextLine().trim();
				waitingListForBook(isbn);
			}

			else if (choice == 4) {
				System.out.println();
				System.out.println("===== Currently Borrowed Books =====");
				borrowingsReport();
			}

			else if (choice == 5) {
				int memberId = readInt("Enter the member ID: ");
				System.out.println();
				System.out.println("===== Borrowing History (Member " + memberId + ") =====");
				List<BorrowRecord> history = viewMemberHistory(memberId);
				if (history.isEmpty()) {
					System.out.println("No borrowing history for this member.");
				} else {
					for (BorrowRecord r : history) {
						System.out.println(r);
					}
				}
			}

			else if (choice != 6) {
				System.out.println("Invalid choice. Please enter a number from 1 to 6.");
			}

		} while (choice != 6);
	}

	// view borrowings that are overdue
	public void overdueReport() {
		boolean found = false;

		for (BorrowRecord r : borrowingList) {
			if (r.isOverdue()) {
				System.out.println(r + " - " + r.daysOverdue() + " days late, fine: " + r.fine());
				found = true;
			}
		}
		if (!found) {
			System.out.println("No overdue books.");
		}
	}

	// view all waiting entries
	public void waitingListReport() {
		boolean found = false;

		for (Book b : libraryBooks) {

			// a PriorityQueue does not print in order, so copy it and sort the copy
			ArrayList<WaitingEntry> line = new ArrayList<>(b.getWaitingList());
			Collections.sort(line);

			for (WaitingEntry e : line) {
				System.out.println(e);
				found = true;
			}
		}

		if (!found) {
			System.out.println("The waiting list is empty.");
		}
	}

	// View waiting entries for a specific book
	public void waitingListForBook(String isbn) {

		Book found = null;

		for (Book b : libraryBooks) {
			if (b.getIsbn().equals(isbn)) {
				found = b;
				break;
			}
		}

		if (found == null) {
			System.out.println("No book found with ISBN: " + isbn);
		} else {
			System.out.println("===== Waiting list for " + found.getTitle() + " =====");
			ArrayList<WaitingEntry> line = new ArrayList<>(found.getWaitingList());
			Collections.sort(line);
			if (line.isEmpty()) {
				System.out.println("Nobody is waiting for this book.");
			} else {
				for (WaitingEntry e : line) {
					System.out.println(e);
				}
			}
		}
	}

	// currently borrowed books
	public void borrowingsReport() {

		if (borrowingList.isEmpty()) {
			System.out.println("No books are currently borrowed.");
		} else {
			for (BorrowRecord r : borrowingList) {
				System.out.println(r);
			}
		}
	}

	// view the borrowing history of a member (current and past)
	public List<BorrowRecord> viewMemberHistory(int memberId) {
		List<BorrowRecord> history = new ArrayList<>();

		// current borrowings first
		for (BorrowRecord r : borrowingList) {
			if (r.getBorrower().getId() == memberId) {
				history.add(r);
			}
		}

		// then returned books, most recent first
		for (BorrowRecord r : borrowHistory) {
			if (r.getBorrower().getId() == memberId) {
				history.add(r);
			}
		}

		return history;
	}

}
