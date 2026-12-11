package hexlet.code.app.model;

import hexlet.code.app.fixture.LabelFixtures;
import hexlet.code.app.fixture.StatusFixtures;
import hexlet.code.app.fixture.TaskFixtures;
import hexlet.code.app.fixture.UserFixtures;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class EntityEqualityTest {

    @Autowired
    private TestEntityManager db;

    @Test
    void testUserEquality() {
        checkEquality(User.class, () -> UserFixtures.newUser("test-password"));
    }

    @Test
    void testLabelEquality() {
        checkEquality(Label.class, () -> LabelFixtures.newLabel("backend"));
    }

    @Test
    void testTaskStatusEquality() {
        checkEquality(TaskStatus.class, StatusFixtures::newStatus);
    }

    @Test
    void testTaskEquality() {
        var status = db.persist(StatusFixtures.newStatus());
        checkEquality(Task.class, () -> TaskFixtures.newTask("Проверить задачу", status));
    }

    private <T> void checkEquality(Class<T> type, Supplier<T> fixture) {
        T entity = fixture.get();
        T other = fixture.get();
        Set<T> entities = new HashSet<>();
        entities.add(entity);

        assertEquals(entity, entities.iterator().next());
        assertNotEquals(null, entity);
        assertNotEquals(new Object(), entity);
        assertNotEquals(entity, other);

        int originalHash = entity.hashCode();
        db.persistAndFlush(entity);

        Long id = db.getId(entity, Long.class);
        assertNotNull(id);
        assertEquals(originalHash, entity.hashCode());
        assertTrue(entities.contains(entity));

        db.persistAndFlush(other);
        assertNotEquals(entity, other);
        assertFalse(entities.contains(other));

        db.clear();
        T loaded = db.find(type, id);
        assertNotSame(entity, loaded);
        assertEquals(entity, loaded);
        assertEquals(entity.hashCode(), loaded.hashCode());
        assertTrue(entities.contains(loaded));

        db.clear();
        T proxy = db.getEntityManager().getReference(type, id);
        assertEquals(entity, proxy);
        assertEquals(proxy, entity);
        assertEquals(originalHash, proxy.hashCode());
        assertTrue(entities.contains(proxy));

        db.clear();
        T merged = db.merge(entity);
        assertNotSame(entity, merged);
        assertTrue(entities.contains(merged));

        db.remove(merged);
        db.flush();
        assertNull(db.find(type, id));
        assertTrue(entities.contains(merged));
    }
}
