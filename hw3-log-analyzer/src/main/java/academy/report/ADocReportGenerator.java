package academy.report;

import static academy.report.ReportUtil.httpStatusName;

import academy.processor.LogStatistics;
import java.util.List;

public class ADocReportGenerator extends AbstractReportGenerator {

    @Override
    protected String generateString(LogStatistics s, List<String> files) {
        StringBuilder sb = new StringBuilder();

        sb.append("== Общая информация\n\n[options=\"header\"]\n|===\n")
                .append("| Метрика | Значение\n")
                .append("| Файл(-ы) | ")
                .append(String.join(", ", files))
                .append('\n')
                .append("| Количество запросов | ")
                .append(s.getTotalRequests())
                .append('\n')
                .append("| Средний размер ответа | ")
                .append(s.getMeanResponseSize())
                .append("b\n")
                .append("| 95p размера ответа | ")
                .append(s.getPercentile(0.95))
                .append("b\n|===\n\n");

        sb.append("== Запрашиваемые ресурсы\n\n[options=\"header\"]\n|===\n| Ресурс | Количество\n");
        for (var e : s.getTopResources(Integer.MAX_VALUE))
            sb.append("| ")
                    .append(e.getKey())
                    .append(" | ")
                    .append(e.getValue())
                    .append('\n');
        sb.append("|===\n\n");

        sb.append("== Коды ответа\n\n[options=\"header\"]\n|===\n| Код | Имя | Количество\n");
        for (var e : s.getResponseCodes().entrySet())
            sb.append("| ")
                    .append(e.getKey())
                    .append(" | ")
                    .append(httpStatusName(e.getKey()))
                    .append(" | ")
                    .append(e.getValue())
                    .append('\n');
        sb.append("|===\n");

        return sb.toString();
    }
}
