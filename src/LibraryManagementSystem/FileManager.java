package LibraryManagementSystem;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;

// FileManager saves the library's data to text files and reads it back.
// Each line in a file is one record, and its fields are separated by "|".
// All files use UTF-8 so Arabic text is saved and read correctly.
public class FileManager {

	// The names of the five data files
	private static final String BOOKS = "books.txt";
	private static final String AUTHORS = "authors.txt";
	private static final String MEMBERS = "members.txt";
	private static final String BORROWINGS = "borrowings.txt";
	private static final String WAITING = "waiting.txt";

	// ===================== SAVING =====================

	// Writes every book to books.txt (one book per line)
	public void saveBooks(List<Book> books) throws IOException {
		// try-with-resources closes the file by itself when we are done
		try (PrintWriter out = new PrintWriter(BOOKS, StandardCharsets.UTF_8)) {
			for (Book b : books) {
				out.println(b.toFileString());
			}
		}
	}

	// Writes every author to authors.txt
	public void saveAuthors(List<Author> authors) throws IOException {
		try (PrintWriter out = new PrintWriter(AUTHORS, StandardCharsets.UTF_8)) {
			for (Author a : authors) {
				out.println(a.toFileString());
			}
		}
	}

	// Writes every member to members.txt.
	// Each line starts with "Member" or "PremiumMember",
	// so when loading we know which type to create.
	public void saveMembers(List<Member> members) throws IOException {
		try (PrintWriter out = new PrintWriter(MEMBERS, StandardCharsets.UTF_8)) {
			for (Member m : members) {
				out.println(m.toFileString());
			}
		}
	}

	// Writes every borrow record to borrowings.txt
	public void saveBorrowings(List<BorrowRecord> borrowings) throws IOException {
		try (PrintWriter out = new PrintWriter(BORROWINGS, StandardCharsets.UTF_8)) {
			for (BorrowRecord b : borrowings)
				out.println(b.toFileString());
		}
	}

	// Writes everyone who is waiting for a book to waiting.txt.
	// Each book has its own waiting list, so we go through every book,
	// then through every person waiting for that book.
	public void saveWaiting(List<Book> books) throws IOException {
		try (PrintWriter out = new PrintWriter(WAITING, StandardCharsets.UTF_8)) {
			for (Book b : books) {
				for (WaitingEntry w : b.getWaitingList()) {
					out.println(w.toFileString());
				}
			}
		}
	}

	// Saves all the library data into the five files (used when the user quits)
	public void saveAll(LibraryApp app) throws IOException {
		saveAuthors(app.getAuthors());
		saveBooks(app.getLibraryBooks());
		saveMembers(app.getLibraryMembers());

		// Borrowed books and returned books are kept in two places,
		// but they are saved in one file, so we put them in one list first
		List<BorrowRecord> allBorrowings = new ArrayList<>();
		allBorrowings.addAll(app.getBorrowingList());

		// Add the returned books from oldest to newest.
		// When we load them back and push them onto the stack,
		// the newest one ends up on top again.
		Iterator<BorrowRecord> it = app.getBorrowHistory().descendingIterator();
		while (it.hasNext()) {
			allBorrowings.add(it.next());
		}
		saveBorrowings(allBorrowings);

		// The waiting lists are stored inside the books
		saveWaiting(app.getLibraryBooks());
	}

	// ===================== LOADING =====================

	// Loads all the library data from the five files (used when the program
	// starts).
	// The order is important: books need their authors,
	// and borrowings and waiting lists need the members and books.
	public void loadAll(LibraryApp app) throws IOException {
		// Empty the lists first so nothing gets added twice
		app.getAuthors().clear();
		app.getLibraryBooks().clear();
		app.getLibraryMembers().clear();
		app.getBorrowingList().clear();
		app.getBorrowHistory().clear();

		app.getAuthors().addAll(loadAuthors());
		app.getLibraryBooks().addAll(loadBooks(app.getAuthors()));
		app.getLibraryMembers().addAll(loadMembers());

		// Put each record in the right place:
		// not returned yet -> borrowing list, returned -> history stack
		for (BorrowRecord r : loadBorrowings(app.getLibraryMembers(), app.getLibraryBooks())) {
			if (r.getReturnDate() == null) {
				app.getBorrowingList().add(r);
			} else {
				app.getBorrowHistory().push(r);
			}
		}

		loadWaiting(app.getLibraryMembers(), app.getLibraryBooks());
	}

	// Reads books.txt and returns the list of books.
	// Line: isbn|title|authorId|pages|year|availableCopies
	public List<Book> loadBooks(List<Author> authors) throws IOException {
		List<Book> books = new ArrayList<>();
		File file = new File(BOOKS);
		// No file yet (first time the program runs), so there is nothing to load
		if (!file.exists()) {
			return books;
		}
		try (Scanner read = new Scanner(file, StandardCharsets.UTF_8)) {
			while (read.hasNextLine()) {
				String line = read.nextLine();
				// Cut the line into its fields at every "|"
				String[] p = line.split("\\|");
				// The file only has the author's ID, so find the matching author
				int authorId = Integer.parseInt(p[2]);
				Author author = null;
				for (Author a : authors) {
					if (a.getId() == authorId) {
						author = a;
						break; // found it, stop looking
					}
				}
				books.add(new Book(p[0], p[1], author, Integer.parseInt(p[3]), Integer.parseInt(p[4]),
						Integer.parseInt(p[5])));
			}
		}
		return books;
	}

	// Reads authors.txt and returns the list of authors.
	// Line: id|name|nationality
	public List<Author> loadAuthors() throws IOException {
		List<Author> authors = new ArrayList<>();

		File file = new File(AUTHORS);
		if (!file.exists()) {
			return authors;
		}

		try (Scanner read = new Scanner(file, StandardCharsets.UTF_8)) {
			while (read.hasNextLine()) {
				String line = read.nextLine();
				// -1 keeps empty fields, for example an empty nationality at the end
				String[] p = line.split("\\|", -1);
				authors.add(new Author(Integer.parseInt(p[0]), p[1], p[2]));
			}
		}
		return authors;
	}

	// Reads members.txt and returns the list of members.
	// Member line: Member|id|name|phone|email|joinDate
	// PremiumMember line:
	// PremiumMember|id|name|phone|email|joinDate|subscriptionEnd
	// The borrowing counters start at 0 here; loadBorrowings fills them in later.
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
					continue; // skip empty lines
				}
				String[] p = line.split("\\|", -1);

				int id = Integer.parseInt(p[1]);
				String name = p[2];
				String phone = p[3];
				String email = p[4];
				// Turn the date text (like 2026-11-01) back into a date
				LocalDate joinDate = LocalDate.parse(p[5]);

				// The first field tells us which type of member to create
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

	// Reads borrowings.txt and returns all borrow records.
	// Line: memberId|isbn|borrowDate|dueDate|returnDate
	// returnDate is empty if the book is still borrowed.
	// It needs the members and books lists to find who borrowed which book.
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
					continue; // skip empty lines
				}
				String[] p = line.split("\\|", -1);
				int id = Integer.parseInt(p[0]);
				String isbn = p[1];
				LocalDate borrowDate = LocalDate.parse(p[2]);
				LocalDate dueDate = LocalDate.parse(p[3]);

				// Find the member with this ID
				Member m = null;
				for (Member mem : members) {
					if (mem.getId() == id) {
						m = mem;
						break;
					}
				}

				// Find the book with this ISBN (Strings are compared with equals)
				Book b = null;
				for (Book book : books) {
					if (book.getIsbn().equals(isbn)) {
						b = book;
						break;
					}
				}

				// If the member or book was deleted, skip this record
				if (m == null || b == null) {
					continue;
				}

				BorrowRecord record = new BorrowRecord(b, m, borrowDate, dueDate);

				// Count this borrow for the member again
				// (members.txt does not save the counters)
				m.addBorrow();

				// If there is a return date, the book was already returned
				if (!p[4].isEmpty()) {
					record.setReturnDate(LocalDate.parse(p[4]));
					m.addReturn();
				}

				borrowings.add(record);
			}
		}
		return borrowings;
	}

	// Reads waiting.txt and puts each person back in the waiting list of their
	// book.
	// Line: isbn|memberId|waitingDate
	// It returns nothing, because the waiting lists are kept inside the books.
	public void loadWaiting(List<Member> members, List<Book> books) throws IOException {
		File file = new File(WAITING);
		if (!file.exists()) {
			return;
		}

		try (Scanner read = new Scanner(file, StandardCharsets.UTF_8)) {
			while (read.hasNextLine()) {
				String line = read.nextLine();
				if (line.trim().isEmpty()) {
					continue; // skip empty lines
				}
				String[] p = line.split("\\|", -1);
				String isbn = p[0];
				int id = Integer.parseInt(p[1]);
				// The exact date and time, so the waiting order stays the same after restarting
				LocalDateTime waitingDate = LocalDateTime.parse(p[2]);

				// Find the book with this ISBN
				Book b = null;
				for (Book book : books) {
					if (book.getIsbn().equals(isbn)) {
						b = book;
						break;
					}
				}

				// Find the member with this ID
				Member m = null;
				for (Member mem : members) {
					if (mem.getId() == id) {
						m = mem;
						break;
					}
				}

				// If the member or book was deleted, skip this entry
				if (m == null || b == null) {
					continue;
				}

				WaitingEntry entry = new WaitingEntry(m, b, waitingDate);

				// Add the person to the book's waiting list, unless they are already in it
				if (!b.getWaitingList().contains(entry)) {
					b.getWaitingList().add(entry);
				}
			}
		}
	}
}
