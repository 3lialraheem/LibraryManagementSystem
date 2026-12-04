package LibraryManagementSystem;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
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
}
