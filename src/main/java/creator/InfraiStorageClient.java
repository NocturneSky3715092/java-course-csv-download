package creator;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public final class InfraiStorageClient {
    private final HttpClient http = HttpClient.newHttpClient();
    private final String key = System.getenv("INFRAI_API_KEY");
    private final String base = "https://api.infrai.cc";

    public InfraiStorageClient() {
        if (key == null || key.isBlank()) throw new IllegalStateException("INFRAI_API_KEY is required");
    }

    private String call(String method, String path, String body) throws IOException, InterruptedException {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(base + path))
                .header("Authorization", "Bearer " + key).header("Content-Type", "application/json");
        if (body == null) b.method(method, HttpRequest.BodyPublishers.noBody());
        else b.method(method, HttpRequest.BodyPublishers.ofString(body));
        HttpResponse<String> r = http.send(b.build(), HttpResponse.BodyHandlers.ofString());
        String env = r.body();
        if (!env.contains("\"ok\":true")) throw new IOException("Infrai request rejected: " + env);
        return env;
    }

    public void ensureBucket(String bucket) throws IOException, InterruptedException {
        call("POST", "/v1/storage/bucket/create", "{\"name\":\"" + bucket + "\"}");
    }

    public void put(String bucket, String objectKey, String csv) throws IOException, InterruptedException {
        String encoded = java.util.Base64.getEncoder().encodeToString(csv.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        call("PUT", "/v1/storage/object/put/" + bucket + "/" + objectKey,
                "{\"data_base64\":\"" + encoded + "\",\"content_type\":\"text/csv\"}");
    }

    public void deleteObject(String bucket, String objectKey) throws IOException, InterruptedException {
        call("DELETE", "/v1/storage/object/delete/" + bucket + "/" + objectKey, null);
    }

    public void deleteBucket(String bucket) throws IOException, InterruptedException {
        call("DELETE", "/v1/storage/bucket/delete/" + bucket, null);
    }

    public String downloadLink(String bucket, String objectKey) throws IOException, InterruptedException {
        // The repository's canonical idiom is storage.object.presign for a GET URL.
        String env = call("POST", "/v1/storage/object/presign/" + bucket + "/" + objectKey,
                "{\"op\":\"get\",\"expires_seconds\":600,\"response_disposition\":\"attachment\"}");
        int p = env.indexOf("\"url\":\"");
        if (p < 0) throw new IOException("Presign response did not include a URL");
        int start = p + 7, end = env.indexOf('"', start);
        return env.substring(start, end);
    }
}
