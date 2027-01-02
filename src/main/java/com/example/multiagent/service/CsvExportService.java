package com.example.multiagent.service;

import com.example.multiagent.model.UserStories;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class CsvExportService {
    private static final Logger log = LoggerFactory.getLogger(CsvExportService.class);
    private static final Path EXPORT_DIR = Path.of("exports");

    public Path exportUserStories(UserStories userStories) {
        try {
            Files.createDirectories(EXPORT_DIR);
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
            Path filePath = EXPORT_DIR.resolve("user-stories-" + timestamp + ".csv");

            StringBuilder csv = new StringBuilder();
            csv.append("Epic Title,User Story,Acceptance Criteria,Definition of Done\n");

            List<String> stories = userStories.stories() != null ? userStories.stories() : List.of();
            String joinedCriteria = joinItems(userStories.acceptanceCriteria());
            String joinedDod = joinItems(userStories.definitionOfDone());

            if (stories.isEmpty()) {
                csv.append(escapeCsv(userStories.epicTitle())).append(",")
                   .append("\"\",")
                   .append(escapeCsv(joinedCriteria)).append(",")
                   .append(escapeCsv(joinedDod)).append("\n");
            } else {
                for (String story : stories) {
                    csv.append(escapeCsv(userStories.epicTitle())).append(",")
                       .append(escapeCsv(story)).append(",")
                       .append(escapeCsv(joinedCriteria)).append(",")
                       .append(escapeCsv(joinedDod)).append("\n");
                }
            }

            Files.writeString(filePath, csv.toString());
            log.info("=== [CSV EXPORTED] Saved user stories to {} ===", filePath.toAbsolutePath());
            return filePath;
        } catch (IOException e) {
            throw new RuntimeException("Failed to write user stories CSV file", e);
        }
    }

    private String joinItems(List<String> items) {
        if (items == null || items.isEmpty()) {
            return "";
        }
        return String.join("; ", items);
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "\"\"";
        }
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
