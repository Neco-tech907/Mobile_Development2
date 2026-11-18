package ru.mirea.ivanovrr.lapka.data.repository;

import android.content.Context;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import ru.mirea.ivanovrr.lapka.data.storage.EncounterStorage;
import ru.mirea.ivanovrr.lapka.data.storage.models.EncounterEntity;
import ru.mirea.ivanovrr.lapka.domain.models.Encounter;
import ru.mirea.ivanovrr.lapka.domain.repository.EncounterRepository;

/** Альбом встреч: доменная модель Encounter <-> EncounterEntity в Room. */
public class EncounterRepositoryImpl implements EncounterRepository {

    private final EncounterStorage encounterStorage;
    private final File photosDir;

    public EncounterRepositoryImpl(EncounterStorage encounterStorage, Context context) {
        this.encounterStorage = encounterStorage;
        this.photosDir = new File(context.getApplicationContext().getFilesDir(), "encounters");
    }

    @Override
    public boolean saveEncounter(String userId, Encounter encounter) {
        String storedPath = keepPhoto(encounter);
        Encounter stored = new Encounter(encounter.getId(), encounter.getBreedName(), storedPath,
                encounter.getDateMillis(), encounter.getPetName(), encounter.getLocation(),
                encounter.getNote());
        return encounterStorage.save(mapToStorage(userId, stored));
    }

    @Override
    public boolean updateEncounterDetails(String userId, String encounterId,
                                          String petName, String location, String note) {
        return encounterStorage.updateDetails(encounterId, userId, petName, location, note);
    }

    @Override
    public List<Encounter> getEncounters(String userId) {
        List<Encounter> result = new ArrayList<>();
        for (EncounterEntity entity : encounterStorage.getByUser(userId)) {
            result.add(mapToDomain(entity));
        }
        return result;
    }

    @Override
    public boolean deleteEncounter(String userId, String encounterId) {
        boolean deleted = encounterStorage.delete(encounterId, userId);
        if (deleted && encounterId != null) {
            File photo = new File(photosDir, encounterId + ".jpg");
            if (photo.isFile()) {
                photo.delete();
            }
        }
        return deleted;
    }

    /** Копия снимка живёт рядом с базой. Следующее распознавание её не затирает. */
    private String keepPhoto(Encounter encounter) {
        String sourcePath = encounter.getPhotoUri();
        if (sourcePath == null || sourcePath.isEmpty()) {
            return "";
        }
        File source = new File(sourcePath);
        if (!source.isFile()) {
            return sourcePath;
        }
        if (!photosDir.exists() && !photosDir.mkdirs()) {
            return sourcePath;
        }
        File dest = new File(photosDir, encounter.getId() + ".jpg");
        if (source.getAbsolutePath().equals(dest.getAbsolutePath())) {
            return dest.getAbsolutePath();
        }
        try (InputStream in = new FileInputStream(source);
             OutputStream out = new FileOutputStream(dest)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) >= 0) {
                out.write(buffer, 0, read);
            }
        } catch (IOException e) {
            return sourcePath;
        }
        return dest.getAbsolutePath();
    }

    private EncounterEntity mapToStorage(String userId, Encounter encounter) {
        EncounterEntity entity = new EncounterEntity();
        entity.id = encounter.getId();
        entity.userId = userId == null ? "" : userId;
        entity.breedName = encounter.getBreedName();
        entity.photoUri = encounter.getPhotoUri();
        entity.createdAt = encounter.getDateMillis();
        entity.petName = encounter.getPetName() == null ? "" : encounter.getPetName();
        entity.location = encounter.getLocation() == null ? "" : encounter.getLocation();
        entity.note = encounter.getNote() == null ? "" : encounter.getNote();
        return entity;
    }

    private Encounter mapToDomain(EncounterEntity entity) {
        return new Encounter(
                entity.id,
                entity.breedName,
                entity.photoUri,
                entity.createdAt,
                entity.petName == null ? "" : entity.petName,
                entity.location == null ? "" : entity.location,
                entity.note == null ? "" : entity.note
        );
    }
}
