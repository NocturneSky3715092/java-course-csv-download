package creator;

import java.util.List;

public final class CsvExportServiceTest {
    public static void main(String[] args) {
        String csv = new CsvExportService().buildCsv(List.of(
                new Subscriber("active@example.com", "course", true),
                new Subscriber("paused@example.com", "course", false),
                new Subscriber("other@example.com", "other", true)), "course");
        if (!csv.equals("email,course\nactive@example.com,course\n")) throw new AssertionError(csv);
        System.out.println("CSV decision test passed");
    }
}
