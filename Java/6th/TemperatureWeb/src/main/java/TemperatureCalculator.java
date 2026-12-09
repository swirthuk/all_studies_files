import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class TemperatureCalculator {

    private static final double MIN_TEMPERATURE = -90.0;
    private static final double MAX_TEMPERATURE = 60.0;
    private static final int MAX_DAYS_IN_MONTH = 31;

    private List<Double> temperatures;

    public TemperatureCalculator() {
        this.temperatures = new ArrayList<>();
    }

    public TemperatureCalculator(List<Double> temperatures) {
        this.temperatures = new ArrayList<>(temperatures);
    }

    public TemperatureCalculator(double[] temperatures) {
        this.temperatures = new ArrayList<>();
        for (double temperature : temperatures) {
            this.temperatures.add(temperature);
        }
    }

    public List<Double> getTemperatures() {
        return List.copyOf(temperatures);
    }

    public void setTemperatures(List<Double> temperatures) {
        this.temperatures = new ArrayList<>(temperatures);
    }

    public int getDaysCount() {
        return temperatures.size();
    }

    public double getTemperature(int dayNumber) {
        if (dayNumber < 1 || dayNumber > temperatures.size()) {
            throw new IllegalArgumentException("Нет дня с номером " + dayNumber);
        }
        return temperatures.get(dayNumber - 1);
    }

    public void load(InputStream inputStream) throws IOException {
        temperatures.clear();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String value = line.trim();
                if (value.startsWith("\uFEFF")) {
                    value = value.substring(1).trim();
                }
                if (value.isEmpty() || value.startsWith("#")) {
                    continue;
                }
                if (temperatures.size() >= MAX_DAYS_IN_MONTH) {
                    throw new IllegalArgumentException("В месяце не может быть больше 31 дня.");
                }
                temperatures.add(parseTemperature(value, lineNumber));
            }
        }
        if (temperatures.isEmpty()) {
            throw new IllegalArgumentException("Файл не содержит значений температуры.");
        }
    }

    private double parseTemperature(String value, int lineNumber) {
        double temperature;
        try {
            temperature = Double.parseDouble(value.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Строка " + lineNumber + ": значение \"" + value + "\" не является числом.");
        }
        if (temperature < MIN_TEMPERATURE || temperature > MAX_TEMPERATURE) {
            throw new IllegalArgumentException(
                    "Строка " + lineNumber + ": температура " + value + " вне диапазона от -90 до +60.");
        }
        return temperature;
    }

    public double getAverage() {
        if (temperatures.isEmpty()) {
            throw new IllegalStateException("Список температур пуст.");
        }
        double sum = 0.0;
        for (double temperature : temperatures) {
            sum += temperature;
        }
        return sum / temperatures.size();
    }

    public int countAboveAverage() {
        double average = getAverage();
        int count = 0;
        for (double temperature : temperatures) {
            if (temperature > average) {
                count++;
            }
        }
        return count;
    }

    public int countBelow(double threshold) {
        int count = 0;
        for (double temperature : temperatures) {
            if (temperature < threshold) {
                count++;
            }
        }
        return count;
    }

    public int[] getWarmestDays(int count) {
        List<Integer> days = new ArrayList<>();
        for (int i = 0; i < temperatures.size(); i++) {
            days.add(i + 1);
        }
        days.sort((first, second) -> {
            int byTemperature = Double.compare(
                    temperatures.get(second - 1), temperatures.get(first - 1));
            return byTemperature != 0 ? byTemperature : Integer.compare(first, second);
        });
        int size = Math.min(count, days.size());
        int[] result = new int[size];
        for (int i = 0; i < size; i++) {
            result[i] = days.get(i);
        }
        return result;
    }
}
