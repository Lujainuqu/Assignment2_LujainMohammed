package Java;

public class exception extends Exception {

    public exception(String message) {
        super(message);
    }

    public static class InsufficientArgumentsException extends exception {
        public InsufficientArgumentsException(String message) {
            super(message);
        }
    }

    public static class InvalidFileNameException extends exception {
        public InvalidFileNameException(String message) {
            super(message);
        }
    }

    public static class InvalidISBNException extends exception {
        public InvalidISBNException(String message) {
            super(message);
        }
    }

    public static class MalformedBookEntryException extends exception {
        public MalformedBookEntryException(String message) {
            super(message);
        }
    }

    public static class DuplicateISBNException extends exception {
        public DuplicateISBNException(String message) {
            super(message);
        }
    }
}
