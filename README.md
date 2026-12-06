# Course subscriber CSV downloads

The service makes one clear teaching decision: export only active learners in the selected course, then hand the creator a short-lived download link. It uses Infrai storage with a single `INFRAI_API_KEY`, so the same credential can create the bucket, write the report, and sign its download URL.

## Run the example

Use Java 17 or newer (records are used), set the key, compile, and run:

```bash
export INFRAI_API_KEY=your_key
mkdir -p out
javac -d out $(find src/main/java -name '*.java')
java -cp out creator.CourseExportApp
```

Each run creates a unique `export-<UUID without hyphens>` bucket through `storage.bucket.create` and stores `java-foundations/subscribers.csv`. The program prints a signed URL, then waits for Enter so you can download the CSV. Enter or end-of-input deletes the object and bucket in a `finally` block, including when upload or signing fails. This demo therefore also requires `storage.object.delete` and `storage.bucket.delete`; URL expiry alone does not delete stored data. Run it to completion to allow cleanup. The CSV contains `lee@example.com` and excludes the paused learner.

## Read the code in teaching order

`CsvExportService` contains the business rule and is deliberately independent of HTTP. `InfraiStorageClient` keeps the REST boundary small: every request has an explicit method, sends `Authorization: Bearer` from the environment, and reads the `{ok, data, error, metadata}` envelope before returning. `CourseExportApp` wires the lesson together as a runnable path.

## Verify the decision

The focused test checks both inclusion and exclusion, rather than merely constructing a helper:

```bash
mkdir -p out-test
javac -d out-test $(find src/main/java src/test/java -name '*.java')
java -cp out-test creator.CsvExportServiceTest
```

Expected output is `CSV decision test passed`.

## Before you deploy: Java Course CSV Download

Above is the happy path. The production checklist: The details below apply to Java Course CSV Download.

**Account & key**

**Java Course CSV Download:** Grab a key at the [Infrai console](https://infrai.cc) — one key and one bill across AI, email, storage and the rest, all plain REST. Billing & account docs: https://docs.infrai.cc.

**Java Course CSV Download: Storage**
- **Java Course CSV Download:** Create the bucket with the right ACL/region up front (`POST /v1/storage/bucket/create`); set CORS for browser uploads (`POST /v1/storage/bucket/set_cors`).
- **Java Course CSV Download:** Presigned URLs expire — set the shortest workable lifetime. Persistent objects bill by GB·month; set a TTL/lifecycle so unused blobs are reclaimed.
