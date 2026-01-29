package academy.report;

import static academy.report.ReportUtil.httpStatusName;

import academy.processor.LogStatistics;
import java.util.List;
import java.util.Map;

public class MarkdownReportGenerator extends AbstractReportGenerator {

    @Override
    protected String generateString(LogStatistics s, List<String> files) {
        StringBuilder sb = new StringBuilder();

        sb.append("#### Общая информация\n\n")
                .append("| Метрика | Значение |\n")
                .append("|---------|----------|\n")
                .append("| Файл(-ы) | `")
                .append(String.join(", ", files))
                .append("` |\n")
                .append("| Количество запросов | ")
                .append(s.getTotalRequests())
                .append(" |\n")
                .append("| Средний размер ответа | ")
                .append(format(s.getMeanResponseSize()))
                .append("b |\n")
                .append("| 95p размера ответа | ")
                .append(format(s.getPercentile(0.95)))
                .append("b |\n\n");

        sb.append("#### Запрашиваемые ресурсы\n\n")
                .append("| Ресурс | Количество |\n")
                .append("|--------|------------|\n");
        for (Map.Entry<String, Integer> e : s.getTopResources(Integer.MAX_VALUE)) {
            sb.append("| `")
                    .append(e.getKey())
                    .append("` | ")
                    .append(e.getValue())
                    .append(" |\n");
        }
        sb.append("\n");

        sb.append("#### Коды ответа\n\n").append("| Код | Имя | Количество |\n").append("|-----|-----|------------|\n");
        for (Map.Entry<Integer, Integer> e : s.getResponseCodes().entrySet()) {
            sb.append("| ")
                    .append(e.getKey())
                    .append(" | ")
                    .append(httpStatusName(e.getKey()))
                    .append(" | ")
                    .append(e.getValue())
                    .append(" |\n");
        }

        return sb.toString();
    }

    private String format(double v) {
        return String.format("%.2f", v);
    }
}
