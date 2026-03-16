package se.yrgo.libraryapp.dao;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import javax.sql.DataSource;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.*;
import com.radcortez.flyway.test.annotation.H2;

import se.yrgo.libraryapp.entities.*;

@Tag("integration")
@H2
public class BookDaoIntegrationTest {
    private static DataSource ds;

    @BeforeAll
    static void initDataSource() {
        final JdbcDataSource ds = new JdbcDataSource();
        ds.setURL("jdbc:h2:mem:test");
        BookDaoIntegrationTest.ds = ds;
    }

    @Test
    void getExistingBook_returnsBook() {
        BookDao bookDao = new BookDao(ds);
        var maybeBook = bookDao.get(BookId.of(1));
        assertThat(maybeBook).isPresent();
        assertThat(maybeBook.get().getId()).isEqualTo(BookId.of(1));
    }

    @Test
    void getNonExistingBook_returnsEmpty() {
        BookDao bookDao = new BookDao(ds);
        assertThat(bookDao.get(BookId.of(9999))).isEmpty();
    }

    @Test
    void findByTitle_returnsMatchingBooks() {
        BookDao bookDao = new BookDao(ds);
        Set<BookEdition> books = bookDao.find(null, "Pippi", null);
        assertThat(books).isNotEmpty();
        assertThat(books).anyMatch(b -> b.getTitle().contains("Pippi"));
    }

    @Test
    void findByAuthor_returnsMatchingBooks() {
        BookDao bookDao = new BookDao(ds);
        Set<BookEdition> books = bookDao.find(null, null, "Lindgren");
        assertThat(books).isNotEmpty();
    }

    @Test
    void findByIsbn_returnsMatchingBooks() {
        BookDao bookDao = new BookDao(ds);
        Set<BookEdition> books = bookDao.find("9789129697285", null, null);
        assertThat(books).isNotEmpty();
    }

    @Test
    void findWithAllNullParaams_returnsEmptySet() {
        BookDao bookDao = new BookDao(ds);
        Set<BookEdition> books = bookDao.find(null, null, null);
        assertThat(books).isEmpty();
    }

    @Test
    void findWithAllBlankParams_returnsEmptySet() {
        BookDao bookDao = new BookDao(ds);
        Set<BookEdition> books = bookDao.find(" ", " ", " ");
        assertThat(books).isEmpty();
    }

    @Test
    void withClass_returnsBooks() {
        BookDao bookDao = new BookDao(ds);
        Set<BookEdition> books = bookDao.withClass(new DdsClassification(898, null));
        assertThat(books).isNotEmpty();
    }

    @Test
    void loans_forUserWithLoans_returnsLoans() {
        BookDao bookDao = new BookDao(ds);
        var loans = bookDao.loans(UserId.of(2));
        assertThat(loans).isNotEmpty();
    }

    @Test
    void loans_forUserWithoutLoans_returnsEmptyList() {
        BookDao bookDao = new BookDao(ds);
        var loans = bookDao.loans(UserId.of(9999));
        assertThat(loans).isEmpty();
    }

    @Test
    void overdueLoans_returnsoverdueLoans() {
        BookDao bookDao = new BookDao(ds);
        var loans = bookDao.overdueLoans();
        assertThat(loans).isNotEmpty();
    }
}
