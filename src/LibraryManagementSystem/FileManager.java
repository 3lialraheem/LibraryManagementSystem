package LibraryManagementSystem;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class FileManager {

	private static final String BOOKS = "books.txt";
	private static final String AUTHORS = "authors.txt";
	private static final String MEMBERS = "members.txt";
	private static final String BORROWINGS = "borrowings.txt";
	private static final String WAITING = "waiting.txt";

	
	// Saves all books, using the format Book.toFileString() already creates
	public void saveBooks(List<Book> books) throws IOException {
		try (PrintWriter out = new PrintWriter(
				new OutputStreamWriter(new FileOutputStream("books.txt"), StandardCharsets.UTF_8))) {
			for (Book b : books) {
				out.println(b.toFileString());
			}
		}
	}

	// Reads books back. Needs the list of authors to link each book to its author.
	public List<Book> loadBooks(List<Author> authors) throws IOException {
		List<Book> books = new ArrayList<>();
		File file = new File("books.txt");
		if (!file.exists()) {
			return books;
		}
		try (BufferedReader in = new BufferedReader(
				new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
			String line;
			while ((line = in.readLine()) != null) {
				String[] p = line.split("\\|");
				int authorId = Integer.parseInt(p[2]);
				Author author = null;
				for (Author a : authors) {
					if (a.getId() == authorId) {
						author = a;
					}
				}
				books.add(new Book(p[0], p[1], author, Integer.parseInt(p[3]), Integer.parseInt(p[4]),
						Integer.parseInt(p[5])));
			}
		}
		return books;
	}
}