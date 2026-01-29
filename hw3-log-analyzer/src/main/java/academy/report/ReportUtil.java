package academy.report;

import java.net.HttpURLConnection;

public class ReportUtil {
    public static String httpStatusName(int code) {
        return switch (code) {
            case HttpURLConnection.HTTP_OK -> "OK";
            case HttpURLConnection.HTTP_NOT_FOUND -> "Not Found";
            case HttpURLConnection.HTTP_UNAUTHORIZED -> "Unauthorized";
            case HttpURLConnection.HTTP_INTERNAL_ERROR -> "Internal Server Error";
            default -> "Status " + code;
        };
    }
}
