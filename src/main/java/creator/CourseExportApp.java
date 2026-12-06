package creator;

import java.util.List;
import java.util.UUID;

public final class CourseExportApp {
    public static void main(String[] args) throws Exception {
        String bucket = "export-" + UUID.randomUUID().toString().replace("-", "");
        String objectKey = "java-foundations/subscribers.csv";
        List<Subscriber> subscribers = List.of(
                new Subscriber("lee@example.com", "java-foundations", true),
                new Subscriber("sam@example.com", "java-foundations", false),
                new Subscriber("ravi@example.com", "spring-basics", true));
        String csv = new CsvExportService().buildCsv(subscribers, "java-foundations");
        InfraiStorageClient storage = new InfraiStorageClient();
        storage.ensureBucket(bucket);
        System.out.println("Created export bucket: " + bucket);
        try {
            storage.put(bucket, objectKey, csv);
            System.out.println(storage.downloadLink(bucket, objectKey));
            System.out.println("Press Enter after downloading to delete this export (EOF also cleans up).");
            System.in.read();
        } finally {
            try {
                storage.deleteObject(bucket, objectKey);
            } finally {
                storage.deleteBucket(bucket);
                System.out.println("Deleted export bucket: " + bucket);
            }
        }
    }
}
