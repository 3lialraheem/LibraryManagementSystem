package LibraryManagementSystem;

import java.io.*;
import java.nio.charset.StandardCharsets;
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
				String[] p = line.split("\\|",-1);
				authors.add(new Author(Integer.parseInt(p[0]), p[1], p[2]));
			}
		}
		return authors;
	}
}