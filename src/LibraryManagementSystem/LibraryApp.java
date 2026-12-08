package LibraryManagementSystem;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Scanner;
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
			System.out.println("[2] Data management (add, edit and delete books, authors and members)");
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
				System.out.println("Data management: coming soon.");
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
		System.out.println("2 - Data management: add, edit and delete books, authors and members.");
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
	// Reads one line of text and removes the spaces at the end
	private String readLine(String prompt) {
		System.out.print(prompt);
		return scan.nextLine().trim();
	}

	
	// ===================== DATA MANAGEMENT =====================
	
	public class Library {
	    private List<Book> books = new ArrayList<>();
	    private List<Author> authors = new ArrayList<>();
	    private List<Member> members = new ArrayList<>();

	    // Find one book by its ISBN, and returns null if not found
	    private Book findBook(String isbn) {
	        for (Book b : books) {
	            if (b.getIsbn().equals(isbn)) {
	                return b;
	            }
	        }
	        return null;
	    }

	    // Finds one member by their ID and returns null if not found
	    private Member findMember(int id) {
	        for (Member m : members) {
	            if (m.getId() == id) {
	                return m;
	            }
	        }
	        return null;
	    }

	    // Adds new book to the list
	    public void addBook(Book book) {
	        books.add(book);
	    }

	    // Change book's title, pages, and year, returns false if ISBN isn't found
	    public boolean editBook(String isbn, String title, int pages, int year) {
	        Book book = findBook(isbn);
	        if (book == null) {
	            return false;
	        }
	        book.updateTitle(title);
	        book.updatePages(pages);
	        book.updateYear(year);
	        return true;
	    }

	    // Removes a book, returns false if ISBN isn't found
	    public boolean deleteBook(String isbn) {
	        Book book = findBook(isbn);
	        if (book == null) {
	            return false;
	        }
	        books.remove(book);
	        return true;
	    }

	    // Adds a new author to the list
	    public void addAuthor(Author author) {
	        authors.add(author);
	    }

	    // Adds a new member to the list
	    public void addMember(Member member) {
	        members.add(member);
	    }

	    // Changes a member's phone and email and returns false if the ID isn't found
	    public boolean editMember(int id, String phone, String email) {
	        Member member = findMember(id);
	        if (member == null) {
	            return false;
	        }
	        member.updatePhone(phone);
	        member.updateEmail(email);
	        return true;
	    }

	    // condition removes member only if there are no books being borrowed
	    public boolean deleteMember(int id) {
	        Member member = findMember(id);
	        if (member == null || member.getActiveBorrowings() > 0) {
	            return false;
	        }
	        members.remove(member);
	        return true;
	    }
	}
	
	
	
	
	// ===================== SEARCH- =====================
	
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
						&& !book.isAvailable() && member.canBorrow()
						&& findActiveRecord(member, book) == null) {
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

		// Only the first person in line can take the book
		PriorityQueue<WaitingEntry> queue = book.getWaitingList();
		WaitingEntry first = queue.peek();
		if (first != null) {
			if (first.getMember().getId() != member.getId()) {
				System.out.println("Other members are waiting for this book. Please join the waiting list.");
				return false;
			}
			queue.poll(); // this member was first in line, so remove their entry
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

	// Returns a book, records the return date, and gives the book to the next waiting member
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

		if (book.isAvailable()) {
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

	// Returns the member's active (not returned) borrow record for this book, or null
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
		if (!book.isAvailable()) {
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

		if (!served) {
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
	    } 
	    else {
	        System.out.println("===== Waiting list for " + found.getTitle() + " =====");
	        ArrayList<WaitingEntry> line = new ArrayList<>(found.getWaitingList());
	        Collections.sort(line);
	        if (line.isEmpty()) {
	            System.out.println("Nobody is waiting for this book.");
	        } 
	        else {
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
