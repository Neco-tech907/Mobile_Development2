package ru.mirea.ivanovrr.lapka.domain;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ru.mirea.ivanovrr.lapka.domain.models.ActionResult;
import ru.mirea.ivanovrr.lapka.domain.models.AuthResult;
import ru.mirea.ivanovrr.lapka.domain.models.BreedCollectionEntry;
import ru.mirea.ivanovrr.lapka.domain.models.Encounter;
import ru.mirea.ivanovrr.lapka.domain.models.RecognitionResult;
import ru.mirea.ivanovrr.lapka.domain.models.User;
import ru.mirea.ivanovrr.lapka.domain.repository.AuthRepository;
import ru.mirea.ivanovrr.lapka.domain.repository.BreedCollectionRepository;
import ru.mirea.ivanovrr.lapka.domain.repository.BreedRecognitionRepository;
import ru.mirea.ivanovrr.lapka.domain.repository.EncounterRepository;
import ru.mirea.ivanovrr.lapka.domain.usecases.DeleteEncounterUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.GetBreedCollectionUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.GetEncountersUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.LoginUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.RecognizeBreedUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.RegisterUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.ResetPasswordUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.SaveEncounterUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.SetBreedStatusUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.UpdateEncounterDetailsUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.UpdateProfileNameUseCase;

import static org.junit.Assert.*;

/** Модульные тесты чистой бизнес-логики слоя :domain (без Android SDK). */
public class DomainUseCasesTest {

    @Test
    public void loginAndResetPasswordValidateInput() {
        FakeAuthRepository auth = new FakeAuthRepository(null);
        LoginUseCase login = new LoginUseCase(auth);
        assertFalse(login.execute("bad-email", "123456").isSuccess());
        assertFalse(login.execute("test@lapka.ru", "123").isSuccess());
        assertTrue(login.execute("test@lapka.ru", "123456").isSuccess());

        RegisterUseCase register = new RegisterUseCase(auth);
        assertFalse(register.execute("a@b.ru", "123456", "   ").isSuccess());
        assertTrue(register.execute("a@b.ru", "123456", "Раул").isSuccess());

        ResetPasswordUseCase reset = new ResetPasswordUseCase(auth);
        assertFalse(reset.execute("nope").isSuccess());
        ActionResult ok = reset.execute("a@b.ru");
        assertTrue(ok.isSuccess());
    }

    @Test
    public void recognizeAppliesConfidenceThreshold() {
        BreedRecognitionRepository lowConfidence = uri -> new RecognitionResult("Шпиц", 0.10f);
        BreedRecognitionRepository highConfidence = uri -> new RecognitionResult("Шпиц", 0.72f);

        assertNull(new RecognizeBreedUseCase(highConfidence).execute("  "));
        assertNull(new RecognizeBreedUseCase(lowConfidence).execute("/tmp/dog.jpg"));
        RecognitionResult result = new RecognizeBreedUseCase(highConfidence).execute("/tmp/dog.jpg");
        assertNotNull(result);
        assertEquals("Шпиц", result.getBreedName());
    }

    @Test
    public void guestCannotModifyEncountersOrCollection() {
        FakeAuthRepository guestAuth = new FakeAuthRepository(null);
        FakeEncounterRepository encRepo = new FakeEncounterRepository();
        FakeCollectionRepository colRepo = new FakeCollectionRepository();

        Encounter sample = new Encounter("e1", "Шпиц", "/p.jpg", 1000L, "", "", "");
        assertFalse(new SaveEncounterUseCase(encRepo, guestAuth).execute(sample));
        assertTrue(new GetEncountersUseCase(encRepo, guestAuth).execute().isEmpty());
        assertFalse(new UpdateEncounterDetailsUseCase(encRepo, guestAuth)
                .execute("e1", "Барни", "Парк", "Очень добрый"));
        assertFalse(new DeleteEncounterUseCase(encRepo, guestAuth).execute("e1"));
        assertNull(new SetBreedStatusUseCase(colRepo, guestAuth)
                .execute("Шпиц", BreedCollectionEntry.STATUS_WANT));
        assertTrue(new GetBreedCollectionUseCase(colRepo, guestAuth).execute().isEmpty());
        assertFalse(new UpdateProfileNameUseCase(guestAuth).execute("Новое имя").isSuccess());
    }

    @Test
    public void signedInUserManagesStatusAndEncounterDetailsIsolatedPerUser() {
        User u1 = new User("uid-1", "u1@lapka.ru", "Раул");
        User u2 = new User("uid-2", "u2@lapka.ru", "Другой");
        FakeAuthRepository auth = new FakeAuthRepository(u1);
        FakeEncounterRepository encRepo = new FakeEncounterRepository();
        FakeCollectionRepository colRepo = new FakeCollectionRepository();

        SaveEncounterUseCase save = new SaveEncounterUseCase(encRepo, auth);
        GetEncountersUseCase get = new GetEncountersUseCase(encRepo, auth);
        UpdateEncounterDetailsUseCase updateDetails = new UpdateEncounterDetailsUseCase(encRepo, auth);
        DeleteEncounterUseCase delete = new DeleteEncounterUseCase(encRepo, auth);
        SetBreedStatusUseCase setStatus = new SetBreedStatusUseCase(colRepo, auth);
        GetBreedCollectionUseCase getCol = new GetBreedCollectionUseCase(colRepo, auth);

        assertTrue(save.execute(new Encounter("e1", "Сибирский хаски", "/a.jpg", 100L,
                "Балто", "Парк", "")));
        assertEquals(1, get.execute().size());
        assertEquals("Балто", get.execute().get(0).getPetName());
        assertEquals("Парк", get.execute().get(0).getLocation());

        assertTrue(updateDetails.execute("e1", "Балто", "Парк Горького", "Дружелюбный и активный"));
        Encounter updated = get.execute().get(0);
        assertEquals("Парк Горького", updated.getLocation());
        assertEquals("Дружелюбный и активный", updated.getNote());
        assertTrue(updated.hasAnyDetails());

        // Статус переключается и при повторном нажатии удаляется из коллекции
        assertEquals(BreedCollectionEntry.STATUS_WANT,
                setStatus.execute("Шпиц", BreedCollectionEntry.STATUS_WANT));
        assertEquals(1, getCol.execute().size());
        assertEquals(BreedCollectionEntry.STATUS_WANT, getCol.execute().get(0).getStatus());

        assertEquals(BreedCollectionEntry.STATUS_PET,
                setStatus.execute("Шпиц", BreedCollectionEntry.STATUS_PET));
        assertEquals(BreedCollectionEntry.STATUS_PET, getCol.execute().get(0).getStatus());

        assertEquals(BreedCollectionEntry.STATUS_NONE,
                setStatus.execute("Шпиц", BreedCollectionEntry.STATUS_PET));
        assertTrue(getCol.execute().isEmpty());

        // Изоляция между пользователями
        assertEquals(BreedCollectionEntry.STATUS_PET,
                setStatus.execute("Мейн-кун", BreedCollectionEntry.STATUS_PET));
        auth.current = u2;
        assertTrue(get.execute().isEmpty());
        assertTrue(getCol.execute().isEmpty());

        auth.current = u1;
        assertTrue(delete.execute("e1"));
        assertTrue(get.execute().isEmpty());
    }

    private static class FakeAuthRepository implements AuthRepository {
        User current;

        FakeAuthRepository(User current) { this.current = current; }

        @Override public AuthResult login(String email, String password) {
            current = new User("uid-1", email, "User");
            return AuthResult.success(current);
        }

        @Override public AuthResult register(String email, String password, String name) {
            current = new User("uid-1", email, name);
            return AuthResult.success(current);
        }

        @Override public ActionResult resetPassword(String email) {
            return ActionResult.success("Sent to " + email);
        }

        @Override public AuthResult updateDisplayName(String name) {
            current = new User(current.getId(), current.getEmail(), name);
            return AuthResult.success(current);
        }

        @Override public User getCurrentUser() { return current; }
        @Override public void logout() { current = null; }
    }

    private static class FakeEncounterRepository implements EncounterRepository {
        private final Map<String, List<Encounter>> store = new HashMap<>();

        @Override
        public boolean saveEncounter(String userId, Encounter encounter) {
            store.computeIfAbsent(userId, k -> new ArrayList<>()).add(encounter);
            return true;
        }

        @Override
        public boolean updateEncounterDetails(String userId, String encounterId,
                                              String petName, String location, String note) {
            List<Encounter> list = store.get(userId);
            if (list == null) return false;
            for (int i = 0; i < list.size(); i++) {
                Encounter e = list.get(i);
                if (e.getId().equals(encounterId)) {
                    list.set(i, new Encounter(e.getId(), e.getBreedName(), e.getPhotoUri(),
                            e.getDateMillis(), petName, location, note));
                    return true;
                }
            }
            return false;
        }

        @Override
        public List<Encounter> getEncounters(String userId) {
            return new ArrayList<>(store.getOrDefault(userId, new ArrayList<>()));
        }

        @Override
        public boolean deleteEncounter(String userId, String encounterId) {
            List<Encounter> list = store.get(userId);
            if (list == null) return false;
            return list.removeIf(e -> e.getId().equals(encounterId));
        }
    }

    private static class FakeCollectionRepository implements BreedCollectionRepository {
        private final Map<String, Map<String, BreedCollectionEntry>> store = new HashMap<>();

        @Override
        public List<BreedCollectionEntry> getEntries(String userId) {
            Map<String, BreedCollectionEntry> map = store.get(userId);
            return map == null ? new ArrayList<>() : new ArrayList<>(map.values());
        }

        @Override
        public BreedCollectionEntry getEntry(String userId, String breedName) {
            Map<String, BreedCollectionEntry> map = store.get(userId);
            return map == null ? null : map.get(breedName.toLowerCase());
        }

        @Override
        public boolean saveEntry(String userId, BreedCollectionEntry entry) {
            store.computeIfAbsent(userId, k -> new HashMap<>())
                    .put(entry.getBreedName().toLowerCase(), entry);
            return true;
        }

        @Override
        public boolean deleteEntry(String userId, String breedName) {
            Map<String, BreedCollectionEntry> map = store.get(userId);
            return map != null && map.remove(breedName.toLowerCase()) != null;
        }
    }
}
