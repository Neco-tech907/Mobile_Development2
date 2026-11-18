package ru.mirea.ivanovrr.lapka.data.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import ru.mirea.ivanovrr.lapka.data.network.NetworkApi;
import ru.mirea.ivanovrr.lapka.data.network.NetworkException;
import ru.mirea.ivanovrr.lapka.data.network.PetBreedTranslator;
import ru.mirea.ivanovrr.lapka.data.network.dto.PetBreedDto;
import ru.mirea.ivanovrr.lapka.domain.models.Breed;
import ru.mirea.ivanovrr.lapka.domain.models.DataException;
import ru.mirea.ivanovrr.lapka.domain.repository.BreedRepository;

/**
 * Справочник пород: параллельно загружает собак из TheDogAPI и кошек из TheCatAPI,
 * переводит популярные породы и характеристики на русский и кэширует список в памяти.
 */
public class BreedRepositoryImpl implements BreedRepository {

    private final NetworkApi networkApi;
    private volatile List<Breed> cachedBreeds = Collections.emptyList();

    public BreedRepositoryImpl(NetworkApi networkApi) {
        this.networkApi = networkApi;
    }

    @Override
    public Breed getBreedByName(String breedName) {
        if (breedName == null || breedName.trim().isEmpty()) {
            return null;
        }
        List<Breed> source = cachedBreeds.isEmpty() ? getAllBreeds() : cachedBreeds;
        String needle = breedName.trim().toLowerCase(Locale.ROOT);
        for (Breed breed : source) {
            if (breed.getName().toLowerCase(Locale.ROOT).equals(needle)
                    || breed.getEnglishName().toLowerCase(Locale.ROOT).equals(needle)) {
                return breed;
            }
        }
        return null;
    }

    @Override
    public List<Breed> getAllBreeds() {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<List<PetBreedDto>> dogsFuture = pool.submit(networkApi::getDogBreeds);
            Future<List<PetBreedDto>> catsFuture = pool.submit(networkApi::getCatBreeds);

            List<PetBreedDto> dogDtos = unwrap(dogsFuture);
            List<PetBreedDto> catDtos = unwrap(catsFuture);

            List<Breed> result = new ArrayList<>();
            for (PetBreedDto dto : dogDtos) {
                Breed b = mapToDomain(dto, "dog", "Собака");
                if (b != null) result.add(b);
            }
            for (PetBreedDto dto : catDtos) {
                Breed b = mapToDomain(dto, "cat", "Кошка");
                if (b != null) result.add(b);
            }

            // Популярные породы с русскими названиями — в начале списка, дальше по алфавиту
            result.sort((a, b) -> {
                if (a.isPopular() != b.isPopular()) {
                    return a.isPopular() ? -1 : 1;
                }
                return a.getName().compareToIgnoreCase(b.getName());
            });

            cachedBreeds = Collections.unmodifiableList(result);
            return result;
        } finally {
            pool.shutdownNow();
        }
    }

    private <T> T unwrap(Future<T> future) {
        try {
            return future.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DataException("Загрузка прервана", e);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof NetworkException) {
                throw new DataException(cause.getMessage(), cause);
            }
            throw new DataException("Ошибка загрузки каталога пород", cause);
        }
    }

    private Breed mapToDomain(PetBreedDto dto, String prefix, String speciesRu) {
        if (dto == null || dto.name == null || dto.name.trim().isEmpty()) {
            return null;
        }
        String imageUrl = (dto.image != null && dto.image.url != null) ? dto.image.url.trim() : "";
        if (imageUrl.isEmpty()) {
            // Пропускаем породы без фотографии, чтобы в сетке не было пустых карточек
            return null;
        }
        String eng = dto.name.trim();
        String ru = PetBreedTranslator.translateBreedName(eng);
        boolean popular = PetBreedTranslator.isPopular(eng);
        String weightRaw = dto.weight == null ? "" : dto.weight.metric;
        String heightRaw = dto.height == null ? "" : dto.height.metric;

        return new Breed(
                prefix + ":" + dto.id,
                dto.id,
                ru,
                eng,
                speciesRu,
                imageUrl,
                PetBreedTranslator.formatRange(weightRaw, "кг"),
                PetBreedTranslator.parseMaxDouble(weightRaw),
                PetBreedTranslator.formatRange(heightRaw, "см"),
                PetBreedTranslator.formatRange(dto.lifeSpan, "лет"),
                PetBreedTranslator.parseMaxInt(dto.lifeSpan),
                PetBreedTranslator.translateGroup(dto.breedGroup),
                PetBreedTranslator.translateOrigin(dto.origin),
                PetBreedTranslator.translateTemperament(dto.temperament),
                dto.description == null ? "" : dto.description.trim(),
                popular
        );
    }
}
