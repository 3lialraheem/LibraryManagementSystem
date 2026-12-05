package LibraryManagementSystem;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;

public class FileManager {

	private static final String BOOKS = "books.txt";
	private static final String AUTHORS = "authors.txt";
	private static final String MEMBERS = "members.txt";
	private static final String BORROWINGS = "borrowings.txt";
	private static final String WAITING = "waiting.txt";

	// Saves all books, using the format Book.toFileString() already creates
	public void saveBooks(List<Book> books) throws IOException {
		try (PrintWriter out = new PrintWriter(BOOKS, StandardCharsets.UTF_8)) {
			for (Book b : books) {
				out.println(b.toFileString());
			}
		}
	}

	public void saveAuthors(List<Author> authors) throws IOException {
		try (PrintWriter out = new PrintWriter(AUTHORS, StandardCharsets.UTF_8)) {
			for (Author a : authors) {
				out.println(a.toFileString());
			}
		}
	}

	// Saves every member. Member and PremiumMember each write their own line,
	// starting with "Member" or "PremiumMember" so loadMembers knows which one to
	// create.
	public void saveMembers(List<Member> members) throws IOException {
		try (PrintWriter out = new PrintWriter(MEMBERS, StandardCharsets.UTF_8)) {
			for (Member m : members) {
				out.println(m.toFileString());
			}
		}
	}

	public void saveBorrowings(List<BorrowRecord> borrowings) throws IOException {
		try (PrintWriter out = new PrintWriter(BORROWINGS, StandardCharsets.UTF_8)) {
			for (BorrowRecord b : borrowings)
				out.println(b.toFileString());
		}
	}

	// Saves every waiting entry. Each book has its own waiting list
	// (PriorityQueue),
	// so we go through every book, then through every entry in that book's queue.
	// Line format (from WaitingEntry.toFileString()): isbn|memberId|waitingDate
	public void saveWaiting(List<Book> books) throws IOException {
		try (PrintWriter out = new PrintWriter(WAITING, StandardCharsets.UTF_8)) {
			for (Book b : books) {
				for (WaitingEntry w : b.getWaitingList()) {
					out.println(w.toFileString());
				}
			}
		}
	}
	
	// Saves everything in the app to the five text files.
	// Each file is written on its own, so the order does not matter here.
	public void saveAll(LibraryApp app) throws IOException {
		saveAuthors(app.getAuthors());
		saveBooks(app.getLibraryBooks());
		saveMembers(app.getLibraryMembers());

		// Active loans and returned loans are kept in two different structures,
		// but they go into one file, so we combine them into one list first.
		List<BorrowRecord> allBorrowings = new ArrayList<>();
		allBorrowings.addAll(app.getBorrowingList());

		// Looping over a stack goes from the top (newest) down. We save the history
		// oldest first instead, so that loadAll can push the records back in file
		// order and the newest one ends up on top again.
		Iterator<BorrowRecord> it = app.getBorrowHistory().descendingIterator();
		while (it.hasNext()) {
			allBorrowings.add(it.next());
		}
		saveBorrowings(allBorrowings);

		// the waiting entries live inside each book's own queue
		saveWaiting(app.getLibraryBooks());
	}

	// Loads everything from the five text files into the app.
	// The order matters: each step needs the objects loaded before it
	// (books need authors, borrowings and waiting entries need members and books).
	public void loadAll(LibraryApp app) throws IOException {
		// start from empty lists, so loading twice never creates duplicates
		app.getAuthors().clear();
		app.getLibraryBooks().clear();
		app.getLibraryMembers().clear();
		app.getBorrowingList().clear();
		app.getBorrowHistory().clear();

		app.getAuthors().addAll(loadAuthors());
		app.getLibraryBooks().addAll(loadBooks(app.getAuthors()));
		app.getLibraryMembers().addAll(loadMembers());

		// split the records again: not returned -> active list, returned -> history stack
		for (BorrowRecord r : loadBorrowings(app.getLibraryMembers(), app.getLibraryBooks())) {
			if (r.getReturnDate() == null) {
				app.getBorrowingList().add(r);
			} else {
				app.getBorrowHistory().push(r);
			}
		}

		loadWaiting(app.getLibraryMembers(), app.getLibraryBooks());
	}

	// Reads books back. Needs the list of authors to link each book to its author.
	public List<Book> loadBooks(List<Author> authors) throws IOException {
		List<Book> books = new ArrayList<>();
		File file = new File(BOOKS);
		if (!file.exists()) {
			return books;
		}
		try (Scanner read = new Scanner(file, StandardCharsets.UTF_8)) {
			while (read.hasNextLine()) {
				String line = read.nextLine();
				String[] p = line.split("\\|");
				int authorId = Integer.parseInt(p[2]);
				Author author = null;
				for (Author a : authors) {
					if (a.getId() == authorId) {
						author = a;
						break;
					}
				}
				books.add(new Book(p[0], p[1], author, Integer.parseInt(p[3]), Integer.parseInt(p[4]),
						Integer.parseInt(p[5])));
			}
		}
		return books;
	}

	public List<Author> loadAuthors() throws IOException {
		List<Author> authors = new ArrayList<>();

		File file = new File(AUTHORS);
		if (!file.exists()) {
			return authors;
		}

		try (Scanner read = new Scanner(file, StandardCharsets.UTF_8)) {
			while (read.hasNextLine()) {
				String line = read.nextLine();
				String[] p = line.split("\\|", -1);
				authors.add(new Author(Integer.parseInt(p[0]), p[1], p[2]));
			}
		}
		return authors;
	}

	// Reads members back.
	// Member line: Member|id|name|phone|email|joinDate
	// PremiumMember line:
	// PremiumMember|id|name|phone|email|joinDate|subscriptionEnd
	// The borrowing counters start at 0 here; loadBorrowings will rebuild them.
	public List<Member> loadMembers() throws IOException {
		List<Member> members = new ArrayList<>();

		File file = new File(MEMBERS);
		if (!file.exists()) {
			return members;
		}

		try (Scanner read = new Scanner(file, StandardCharsets.UTF_8)) {
			while (read.hasNextLine()) {
				String line = read.nextLine();
				if (line.trim().isEmpty()) {
					continue; // skip blank lines
				}
				String[] p = line.split("\\|", -1);

				int id = Integer.parseInt(p[1]);
				String name = p[2];
				String phone = p[3];
				String email = p[4];
				LocalDate joinDate = LocalDate.parse(p[5]);

				if (p[0].equals("PremiumMember")) {
					LocalDate subscriptionEnd = LocalDate.parse(p[6]);
					members.add(new PremiumMember(id, name, phone, email, joinDate, subscriptionEnd));
				} else {
					members.add(new Member(id, name, phone, email, joinDate));
				}
			}
		}
		return members;
	}

	// Reads borrow records back.
	// Line format (from BorrowRecord.toFileString()):
	// memberId|isbn|borrowDate|dueDate|returnDate
	// returnDate is empty if the book has not been returned yet.
	// Needs the members and books that were already loaded, to link each record to
	// its objects.
	// Returns every record; loadAll puts records with no return date in
	// borrowingList
	// and pushes returned ones onto the borrowHistory stack.
	public List<BorrowRecord> loadBorrowings(List<Member> members, List<Book> books) throws IOException {
		List<BorrowRecord> borrowings = new ArrayList<>();

		File file = new File(BORROWINGS);
		if (!file.exists()) {
			return borrowings;
		}

		try (Scanner read = new Scanner(file, StandardCharsets.UTF_8)) {
			while (read.hasNextLine()) {
				String line = read.nextLine();
				if (line.trim().isEmpty()) {
					continue; // skip blank lines
				}
				String[] p = line.split("\\|", -1);
				int id = Integer.parseInt(p[0]);
				String isbn = p[1];
				LocalDate borrowDate = LocalDate.parse(p[2]);
				LocalDate dueDate = LocalDate.parse(p[3]);

				// find the member with this ID
				Member m = null;
				for (Member mem : members) {
					if (mem.getId() == id) {
						m = mem;
						break;
					}
				}

				// find the book with this ISBN
				Book b = null;
				for (Book book : books) {
					if (book.getIsbn().equals(isbn)) {
						b = book;
						break;
					}
				}

				// skip the record if its member or book no longer exists (for example, it was
				// deleted)
				if (m == null || b == null) {
					continue;
				}

				BorrowRecord record = new BorrowRecord(b, m, borrowDate, dueDate);

				// rebuild the member's counters, since members.txt does not store them
				m.addBorrow();

				// an empty last field means the book is still borrowed
				if (!p[4].isEmpty()) {
					record.setReturnDate(LocalDate.parse(p[4]));
					m.addReturn();
				}

				borrowings.add(record);
			}
		}
		return borrowings;
	}

	// Reads the waiting list back and puts each entry into its book's
	// PriorityQueue.
	// Nothing is returned, because the entries are stored inside the books
	// themselves.
	// Needs the members and books that were already loaded, to link each entry to
	// its objects.
	public void loadWaiting(List<Member> members, List<Book> books) throws IOException {
		File file = new File(WAITING);
		if (!file.exists()) {
			return;
		}

		try (Scanner read = new Scanner(file, StandardCharsets.UTF_8)) {
			while (read.hasNextLine()) {
				String line = read.nextLine();
				if (line.trim().isEmpty()) {
					continue; // skip blank lines
				}
				String[] p = line.split("\\|", -1);
				String isbn = p[0];
				int id = Integer.parseInt(p[1]);
				// the date and time are saved exactly, so the waiting order is kept after a restart
				LocalDateTime waitingDate = LocalDateTime.parse(p[2]);

				// find the book with this ISBN
				Book b = null;
				for (Book book : books) {
					if (book.getIsbn().equals(isbn)) {
						b = book;
						break;
					}
				}

				// find the member with this ID
				Member m = null;
				for (Member mem : members) {
					if (mem.getId() == id) {
						m = mem;
						break;
					}
				}

				// skip the entry if its member or book no longer exists
				if (m == null || b == null) {
					continue;
				}

				WaitingEntry entry = new WaitingEntry(m, b, waitingDate);

				// add it to the book's own queue, unless the same member is already waiting for it
				if (!b.getWaitingList().contains(entry)) {
					b.getWaitingList().add(entry);
				}
			}
		}
	}
}
