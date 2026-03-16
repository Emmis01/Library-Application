package se.yrgo.libraryapp.dao;

import static org.assertj.core.api.Assertions.assertThat;

import javax.sql.DataSource;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.*;
import com.radcortez.flyway.test.annotation.H2;

import se.yrgo.libraryapp.entities.DdsClassification;

@Tag("integration")
@H2
public class ClassificationDaoIntegrationTest {
    private static DataSource ds;

    @BeforeAll
    static void initDataSource() {
        final JdbcDataSource ds = new JdbcDataSource();
        ds.setURL("jdbc:h2:mem:test");
        ClassificationDaoIntegrationTest.ds = ds;
    }

    @Test
    void getAvaliable_returnsClassificationsWithBooks() {
        ClassificationDao dao = new ClassificationDao(ds);
        var classifications = dao.getAvailable();
        assertThat(classifications).isNotEmpty();
    }

    @Test
    void getAvaliable_onlyReturnnsClassificationsWithBooks() {
        ClassificationDao dao = new ClassificationDao(ds);
        var classifications = dao.getAvailable();
        assertThat(classifications)
            .extracting(DdsClassification::getCode)
            .contains(5, 898);
    }

    @Test
    void getAvaliable_resultIsOrdered() {
        ClassificationDao dao = new ClassificationDao(ds);
        var classifications = dao.getAvailable();
        for (int i = 0; i < classifications.size() - 1; i++) {
            assertThat(classifications.get(i).getCode())
                .isLessThan(classifications.get(i + 1).getCode());
        }
    }
}
