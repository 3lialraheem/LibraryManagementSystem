package LibraryManagementSystem;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.*;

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
				System.out.println("Borrow and return: coming soon.");
				break;

			case 5: // Reports
				reportsMenu();
				break;

			case 6: // Help
				quit();
				break;

			default:
				System.out.println("Invalid choice. Please enter a number from 1 to 6.");
			}

		} while (val != 6);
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
	
	
	
	
	
	// Report methods and menu - Ali Ali
	
	// report menu (calls the other report methods)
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
		// Search methods and menu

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
}
