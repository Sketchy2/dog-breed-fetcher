package dogapi;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * BreedFetcher implementation that relies on the dog.ceo API.
 * All failures are reported as BreedNotFoundException.
 */
public class DogApiBreedFetcher implements BreedFetcher {
    private static final String BASE = "https://dog.ceo/api/breed/";
    private final OkHttpClient client = new OkHttpClient();

    /**
     * Fetch the list of sub-breeds for the given breed from the dog.ceo API.
     * @param breed the breed to fetch sub-breeds for
     * @return list of sub-breeds for the given breed
     * @throws BreedNotFoundException if the breed does not exist or on any API/parse failure
     */
    @Override
    public List<String> getSubBreeds(String breed) throws BreedNotFoundException {
        if (breed == null || breed.isBlank()) {
            throw new BreedNotFoundException("Breed must be non-empty");
        }

        final String normalized = breed.toLowerCase().trim();
        final String url = BASE + normalized + "/list";

        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            ResponseBody body = response.body();
            if (body == null) {
                throw new BreedNotFoundException("Empty response from API");
            }
            String json = body.string();
            JSONObject obj = new JSONObject(json);

            // Expected success shape: {"status":"success","message":[...]}
            // Error example: {"status":"error","message":"Breed not found (main breed does not exist)","code":404}
            String status = obj.optString("status", "");
            if (!"success".equals(status)) {
                String msg = obj.optString("message", "Unknown error");
                throw new BreedNotFoundException("Breed not found: " + normalized + " (" + msg + ")");
            }

            JSONArray arr = obj.getJSONArray("message");
            List<String> out = new ArrayList<>(arr.length());
            for (int i = 0; i < arr.length(); i++) {
                out.add(arr.getString(i));
            }
            return out;
        } catch (IOException e) {
            throw new BreedNotFoundException("I/O error contacting API", e);
        } catch (Exception e) {
            // Any JSON or unexpected error maps to the checked exception per assignment contract
            throw new BreedNotFoundException("Failed to parse API response", e);
        }
    }
}
