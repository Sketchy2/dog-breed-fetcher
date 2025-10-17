package dogapi;

import java.util.*;

/**
 * This BreedFetcher caches fetch request results to improve performance and
 * lessen the load on the underlying data source.
 * If a call throws BreedNotFoundException, the result is NOT cached.
 */
public class CachingBreedFetcher implements BreedFetcher {
    private final BreedFetcher underlying;
    private final Map<String, List<String>> cache = new HashMap<>();
    private int callsMade = 0;

    public CachingBreedFetcher(BreedFetcher fetcher) {
        this.underlying = fetcher;
    }

    @Override
    public List<String> getSubBreeds(String breed) throws BreedNotFoundException {
        String key = breed.toLowerCase(Locale.ROOT).trim();

        if (cache.containsKey(key)) {
            return cache.get(key);
        }

        callsMade++;
        List<String> result = underlying.getSubBreeds(breed);

        // Only cache successful lookups
        cache.put(key, result);
        return result;
    }

    public int getCallsMade() {
        return callsMade;
    }
}
