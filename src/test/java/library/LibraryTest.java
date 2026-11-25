package library;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
class LibraryTest {
    private static final String ISBN = "978-0-00-000001-1";
    private static final LocalDate DAY = LocalDate.of(2026, 10, 1);
    private Library library;

    @BeforeEach
    void setUp() {
        library = new Library();
        library.addBook(new Book(ISBN, "Software Engineering", 2016));
        library.addCopy(ISBN, "C-001");
        library.registerMember(new Member("M-01", "First member"));
    }

    @Test
    void lendingMakesTheCopyUnavailable() {
        Loan loan = library.lend("M-01", "C-001", DAY);
        assertFalse(library.findCopy("C-001").isAvailable());
        assertEquals(DAY.plusDays(14), loan.getDueDate());
    }

    @Test
    void returningMakesTheCopyAvailableAgain() {
        Loan loan = library.lend("M-01", "C-001", DAY);
        library.returnCopy("C-001", DAY.plusDays(3));
        assertTrue(library.findCopy("C-001").isAvailable());
        assertFalse(loan.isOpen());
    }

    @Test
    void unavailableCopyCannotBeLent() {
        library.registerMember(new Member("M-02", "Second member"));
        library.lend("M-01", "C-001", DAY);
        assertThrows(IllegalStateException.class,
                () -> library.lend("M-02", "C-001", DAY));
    }

    @Test
    void memberCannotHaveMoreThanFiveLoans() {
        for (int i = 2; i <= 6; i++) {
            library.addCopy(ISBN, "C-00" + i);
        }
        for (int i = 1; i <= 5; i++) {
            library.lend("M-01", "C-00" + i, DAY);
        }
        assertThrows(IllegalStateException.class,
                () -> library.lend("M-01", "C-006", DAY));
    }

    @Test
    void unknownMemberIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> library.lend("M-99", "C-001", DAY));
    }

    @Test
    void unknownCopyIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> library.lend("M-01", "C-999", DAY));
        assertThrows(IllegalArgumentException.class,
                () -> library.returnCopy("C-999", DAY));
    }

    @Test
    void returningACopyThatIsNotOnLoanIsRefused() {
        assertThrows(IllegalStateException.class,
                () -> library.returnCopy("C-001", DAY));
    }

    @Test
    void loanIsLateOnlyAfterTheDueDate() {
        Loan loan = library.lend("M-01", "C-001", DAY);
        assertFalse(loan.isLate(DAY.plusDays(14)));
        assertTrue(loan.isLate(DAY.plusDays(15)));
    }

    @Test
    void booksAreEqualWhenIsbnsAreEqual() {
        assertEquals(new Book(ISBN, "A", 2000), new Book(ISBN, "B", 2001));
    }
    @Test
    void searchByTitleIgnoresCase() {
        List<Book> found = library.searchByTitle("software");
        assertEquals(1, found.size());
        assertEquals(ISBN, found.get(0).getIsbn());
    }

    @Test
    void searchByTitleReturnsNothingWhenNoMatch() {
        assertTrue(library.searchByTitle("cooking").isEmpty());
    } 
}