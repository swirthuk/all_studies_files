package ServerClient;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public final class ScheduledMessage {
    private final Instant sendTime;
    private final Set<String> recipients;
    private final String text;

    public ScheduledMessage(Instant sendTime, Set<String> recipients, String text) {
        if (sendTime == null || recipients == null || recipients.isEmpty()
                || text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Задай время, получателей и текст сообщения.");
        }

        if (text.contains("\n") || text.contains("\r")) {
            throw new IllegalArgumentException("Сообщение должно занимать одну строку.");
        }

        Set<String> names = new LinkedHashSet<>();
        for (String recipient : recipients) {
            if (recipient == null || recipient.trim().isEmpty()
                    || recipient.contains("\n") || recipient.contains("\r")) {
                throw new IllegalArgumentException("Указано некорректное имя получателя.");
            }
            names.add(recipient.trim());
        }

        this.sendTime = sendTime;
        this.recipients = Collections.unmodifiableSet(names);
        this.text = text;
    }

    public static ScheduledMessage fromSystemProperties() {
        String time = System.getProperty("send.at", "").trim();
        String names = System.getProperty("send.to", "");
        String text = System.getProperty("send.message", "");

        Instant sendTime;
        try {
            sendTime = LocalDateTime.parse(time)
                    .atZone(ZoneId.systemDefault())
                    .toInstant();
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Укажи send.at в формате yyyy-MM-dd'T'HH:mm:ss.", e
            );
        }

        Set<String> recipients = new LinkedHashSet<>();
        Collections.addAll(recipients, names.split(",", -1));

        return new ScheduledMessage(sendTime, recipients, text);
    }

    public Duration delayFrom(Instant now) {
        Duration delay = Duration.between(now, sendTime);
        if (delay.isNegative() || delay.isZero()) {
            throw new IllegalArgumentException("Время отправки должно быть в будущем.");
        }
        return delay;
    }

    public Set<String> getRecipients() {
        return recipients;
    }

    public String getText() {
        return text;
    }
}