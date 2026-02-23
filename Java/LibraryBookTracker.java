package Java;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import Java.exception.*;

public class LibraryBookTracker {

    static int valid = 0;
    static int search = 0;
    static int add = 0;
    static int error = 0;
    private static final DateTimeFormatter LOG_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    public static void main(String[] args) {
        File file = null;

        try {
            if (args.length < 2) {
                throw new InsufficientArgumentsException("Not enough arguments.");
            }

            String filePath = args[0];
            String operation = args[1];

            if (!filePath.endsWith(".txt")) {
                throw new InvalidFileNameException("File must end with .txt");
            }

            file = new File(filePath);

            if (!file.exists()) {
                if (file.getParentFile() != null)
                    file.getParentFile().mkdirs();
                file.createNewFile();
            }

            List<Book> books = readBooks(file);

            if (looksLikeRecord(operation)) {
                addBook(file, books, operation);

            } else if (operation.length() == 13) {

                if (!operation.matches("\\d{13}")) {
                    InvalidISBNException ex = new InvalidISBNException("ISBN must be 13 digits.");
                    error++;
                    logError(file, operation, ex.getClass().getSimpleName() + ": " + ex.getMessage());
                    System.out.println("Error: " + ex.getMessage());

                } else {
                    searchByISBN(books, operation);

                }

            } else {
                searchByTitle(books, operation);
            }

        } catch (exception e) {
            error++;
            try {
                if (file != null) {
                    logError(file, args[1],
                            e.getClass().getSimpleName() + ": " + e.getMessage());
                } else {
                    logError(new File("."), args[0],
                            e.getClass().getSimpleName() + ": " + e.getMessage());
                }

            } catch (IOException ignored) {
            }
            System.out.println("Error: " + e.getMessage());

        } catch (IOException e) {
            System.out.println("File error.");

        } finally { // always will be printed
            System.out.println("\nValid records: " + valid);
            System.out.println("Search results: " + search);
            System.out.println("Books added: " + add);
            System.out.println("Errors: " + error);
            System.out.println("\nThank you for using the Library Book Tracker.");
        }
    }

    private static List<Book> readBooks(File file) throws IOException {
        List<Book> books = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(file));
        String line;

        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty())
                continue;

            try {
                Book b = parseBookLine(line);
                books.add(b);
                valid++;

            } catch (exception e) {
                logError(file, line, e.getClass().getSimpleName() + ": " + e.getMessage());
                error++;

            } catch (Exception e) {
                logError(file, line, "Unexpected error: " + e.getMessage());
                error++;
            }
        }

        br.close();
        return books;
    }

    private static Book parseBookLine(String line) throws exception {
        String[] parts = line.split(":", -1);

        if (parts.length != 4)
            throw new MalformedBookEntryException("Wrong format. Must be Title:Author:ISBN:Copies");

        String title = parts[0].trim();
        String author = parts[1].trim();
        String isbn = parts[2].trim();
        String copiesStr = parts[3].trim();

        if (title.isEmpty() || author.isEmpty())
            throw new MalformedBookEntryException("Empty title or author.");

        if (!isbn.matches("\\d{13}"))
            throw new InvalidISBNException("ISBN must be 13 digits.");

        int copies;
        try {
            copies = Integer.parseInt(copiesStr);

        } catch (NumberFormatException e) {
            throw new MalformedBookEntryException("Copies must be an integer.");
        }

        if (copies <= 0)
            throw new MalformedBookEntryException("Copies must be positive.");

        return new Book(title, author, isbn, copies);
    }

    private static void searchByTitle(List<Book> books, String keyword) {
        printHeader();
        for (Book b : books) {
            if (b.getTitle().toLowerCase().contains(keyword.toLowerCase())) {
                printRow(b);
                search++;
            }
        }
    }

    private static void searchByISBN(List<Book> books, String isbn) throws DuplicateISBNException {
        List<Book> results = new ArrayList<>();

        for (Book b : books) {
            if (b.getIsbn().equals(isbn)) {
                results.add(b);
            }
        }

        if (results.size() > 1)
            throw new DuplicateISBNException("Duplicate ISBN found.");

        printHeader();
        if (results.size() == 1) {
            printRow(results.get(0));
            search++;
        }
    }

    private static void addBook(File file, List<Book> books, String record)
            throws IOException {

        try {
            Book newBook = parseBookLine(record);
            books.add(newBook);
            Collections.sort(books, new Comparator<Book>() {
                public int compare(Book a, Book b) {
                    return a.getTitle().compareToIgnoreCase(b.getTitle());
                }
            });

            BufferedWriter bw = new BufferedWriter(new FileWriter(file, false));
            for (Book b : books) {
                bw.write(b.getTitle() + ":" + b.getAuthor() + ":" + b.getIsbn() + ":" + b.getCopies());
                bw.newLine();
            }
            bw.close();
            add++;
            printHeader();
            printRow(newBook);

        } catch (exception e) {
            error++;
            logError(file, record, e.getClass().getSimpleName() + ": " + e.getMessage());
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Logs error message to file called errors.log, so program can continue running
     * 
     * @param file
     * @param text    input that caused error
     * @param message error description
     * @throws IOException
     */
    private static void logError(File file, String text, String message) throws IOException {
        File errorFile = new File(file.getParent(), "errors.log");
        BufferedWriter bw = new BufferedWriter(new FileWriter(errorFile, true));

        String ts = LocalDateTime.now().format(LOG_FMT);
        bw.write("[" + ts + "] " + text + " - " + message);
        bw.newLine();
        bw.close();
    }

    private static void printHeader() {
        System.out.printf("%-30s %-20s %-15s %5s%n", "Title", "Author", "ISBN", "Cop");
        System.out.printf("%-30s %-20s %-15s %5s%n", "-----", "------", "----", "---");
    }

    private static void printRow(Book b) {
        System.out.printf("%-30s %-20s %-15s %5d%n", cut(b.getTitle(), 30), cut(b.getAuthor(), 20), b.getIsbn(),
                b.getCopies());
    }

    private static String cut(String s, int max) {
        if (s.length() <= max)
            return s;
        return s.substring(0, max - 1);
    }

    private static boolean looksLikeRecord(String op) {
        return op.split(":").length == 4;
    }
}