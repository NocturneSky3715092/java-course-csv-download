package creator;

import java.util.List;
import java.util.stream.Collectors;

public final class CsvExportService {
    public String buildCsv(List<Subscriber> subscribers, String course) {
        String rows = subscribers.stream()
                .filter(s -> s.active() && s.course().equals(course))
                .map(s -> s.email() + "," + s.course())
                .collect(Collectors.joining("\n"));
        return "email,course\n" + rows + (rows.isEmpty() ? "" : "\n");
    }
}
