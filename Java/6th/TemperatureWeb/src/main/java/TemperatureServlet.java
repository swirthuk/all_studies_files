import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.util.Locale;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class TemperatureServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String DATA_FILE = "/WEB-INF/temperatures.txt";
    private static final int WARMEST_DAYS_COUNT = 3;
    private static final double MIN_THRESHOLD = -90.0;
    private static final double MAX_THRESHOLD = 60.0;
    private static final Locale RU_LOCALE = Locale.forLanguageTag("ru-RU");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.sendRedirect(request.getContextPath() + "/index.html");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");

        String contextPath = request.getContextPath();
        double threshold;
        try {
            threshold = parseThreshold(request.getParameter("threshold"));
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writePage(request, response, "Ошибка ввода", errorBlock(contextPath, e.getMessage()));
            return;
        }

        TemperatureCalculator calculator = new TemperatureCalculator();
        try {
            calculator.load(openDataFile());
            writePage(request, response, "Результаты расчёта", resultBlock(contextPath, calculator, threshold));
        } catch (IOException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            writePage(request, response, "Ошибка чтения данных",
                    errorBlock(contextPath, "Не удалось прочитать файл: " + e.getMessage()));
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            writePage(request, response, "Ошибка чтения данных", errorBlock(contextPath, e.getMessage()));
        }
    }

    private InputStream openDataFile() throws IOException {
        InputStream inputStream = getServletContext().getResourceAsStream(DATA_FILE);
        if (inputStream == null) {
            throw new IOException("файл " + DATA_FILE + " не найден");
        }
        return inputStream;
    }

    private double parseThreshold(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Введите пороговую температуру, например -5 или 2,5.");
        }
        double value;
        try {
            value = Double.parseDouble(text.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Пороговая температура должна быть числом, например -5 или 2,5.");
        }
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new IllegalArgumentException("Пороговая температура должна быть конечным числом.");
        }
        if (value < MIN_THRESHOLD || value > MAX_THRESHOLD) {
            throw new IllegalArgumentException("Пороговая температура должна быть в диапазоне от -90 до +60 градусов.");
        }
        return value;
    }

    private String resultBlock(String contextPath, TemperatureCalculator calculator, double threshold) {
        StringBuilder html = new StringBuilder();
        html.append("<h2>Результаты расчёта</h2>\n");
        html.append("<p class=\"note\">Проанализировано дней: <strong>")
                .append(calculator.getDaysCount()).append("</strong>. ");
        html.append("Порог сравнения для пункта «в»: <strong>")
                .append(formatTemperature(threshold)).append(" &deg;C</strong>.</p>\n");

        html.append("<ul class=\"results\">\n");
        html.append("<li><span class=\"label\">а) Среднемесячная температура</span>")
                .append("<span class=\"value\">").append(formatTemperature(calculator.getAverage()))
                .append(" &deg;C</span></li>\n");
        html.append("<li><span class=\"label\">б) Дней с температурой выше среднемесячной</span>")
                .append("<span class=\"value\">").append(calculator.countAboveAverage())
                .append("</span></li>\n");
        html.append("<li><span class=\"label\">в) Дней с температурой ниже заданного порога (")
                .append(formatTemperature(threshold)).append(" &deg;C)</span>")
                .append("<span class=\"value\">").append(calculator.countBelow(threshold))
                .append("</span></li>\n");
        html.append("</ul>\n");

        html.append("<h3>г) Три самых тёплых дня</h3>\n");
        html.append("<table class=\"warmest\">\n");
        html.append("<thead><tr><th>Место</th><th>Номер дня</th><th>Температура</th></tr></thead>\n");
        html.append("<tbody>\n");
        int[] warmestDays = calculator.getWarmestDays(WARMEST_DAYS_COUNT);
        for (int i = 0; i < warmestDays.length; i++) {
            html.append("<tr><td>").append(i + 1)
                    .append("</td><td>").append(warmestDays[i])
                    .append("</td><td>").append(formatTemperature(calculator.getTemperature(warmestDays[i])))
                    .append(" &deg;C</td></tr>\n");
        }
        html.append("</tbody>\n</table>\n");

        html.append(backLink(contextPath, "Выполнить новый расчёт"));
        return html.toString();
    }

    private String errorBlock(String contextPath, String message) {
        return "<div class=\"error\"><p>" + escapeHtml(message) + "</p></div>\n"
                + backLink(contextPath, "Вернуться к форме");
    }

    private String backLink(String contextPath, String text) {
        return "<p class=\"actions\"><a class=\"button\" href=\"" + contextPath + "/index.html\">"
                + text + "</a></p>\n";
    }

    private void writePage(HttpServletRequest request, HttpServletResponse response, String title, String content)
            throws IOException {
        String contextPath = request.getContextPath();

        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html lang=\"ru\">");
        out.println("<head>");
        out.println("<meta charset=\"UTF-8\">");
        out.println("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">");
        out.println("<title>" + escapeHtml(title) + "</title>");
        out.println("<link rel=\"stylesheet\" href=\"" + contextPath + "/css/style.css\">");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class=\"container\">");
        out.println("<header class=\"page-header\">");
        out.println("<h1>Среднесуточная температура за месяц</h1>");
        out.println("<p class=\"subtitle\">Практическая работа №6, вариант 9</p>");
        out.println("</header>");
        out.println("<main class=\"card\">");
        out.print(content);
        out.println("</main>");
        out.println("<footer class=\"page-footer\">Данные: WEB-INF/temperatures.txt (30 значений)</footer>");
        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }

    private String formatTemperature(double value) {
        String formatted = String.format(RU_LOCALE, "%.1f", value);
        return value > 0 ? "+" + formatted : formatted;
    }

    private String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
