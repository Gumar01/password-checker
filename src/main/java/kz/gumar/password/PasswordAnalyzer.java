package kz.gumar.password;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/** Educational estimate, not a guarantee of password security. */
public final class PasswordAnalyzer {
    private static final Set<String> COMMON = Set.of("123456", "12345678", "123456789", "1234567890", "password", "password1", "password123", "qwerty", "qwerty123", "admin", "admin123", "111111", "000000", "iloveyou", "letmein", "abc123", "qazwsx", "123123", "welcome", "12345");
    private static final Pattern LOWER = Pattern.compile("[a-z]");
    private static final Pattern UPPER = Pattern.compile("[A-Z]");
    private static final Pattern DIGIT = Pattern.compile("[0-9]");
    private static final Pattern SYMBOL = Pattern.compile("[\\x21-\\x2F\\x3A-\\x40\\x5B-\\x60\\x7B-\\x7E]");
    private static final Pattern REPEAT = Pattern.compile("(.)\\1{2,}", Pattern.DOTALL);
    public record Result(int length, double entropy, String strength, boolean common,
                         boolean lower, boolean upper, boolean digit, boolean symbol, List<String> tips) {}

    public Result analyze(String password) {
        if (password == null) throw new IllegalArgumentException("Password cannot be null");
        int length = password.codePointCount(0, password.length());
        boolean lower = LOWER.matcher(password).find(), upper = UPPER.matcher(password).find();
        boolean digit = DIGIT.matcher(password).find(), symbol = SYMBOL.matcher(password).find();
        boolean space = password.indexOf(' ') >= 0;
        boolean nonAscii = password.codePoints().anyMatch(c -> c > 127);
        int alphabet = (lower?26:0)+(upper?26:0)+(digit?10:0)+(symbol?32:0)+(space?1:0)+(nonAscii?1:0);
        double entropy = alphabet > 0 ? length * Math.log(alphabet) / Math.log(2) : 0;
        boolean common = COMMON.contains(password.toLowerCase(Locale.ROOT));
        boolean predictable = REPEAT.matcher(password).find() || containsSequence(password);
        List<String> tips = new ArrayList<>();
        if (length < 15) tips.add("Кемінде 15 таңба қолданыңыз.");
        if (common) tips.add("Бұл жиі кездесетін құпиясөз. Оны толық ауыстырыңыз.");
        if (predictable) tips.add("Қайталанатын таңбалар мен қарапайым тізбектерден аулақ болыңыз.");
        if (nonAscii) tips.add("Unicode таңбаларының энтропиясы бұл модельде толық есептелмейді.");
        if (length > 0 && !(lower && upper && digit && symbol)) tips.add("Кездейсоқ таңбалар немесе ұзын кездейсоқ сөздер тіркесін таңдаңыз.");
        String strength = length == 0 ? "empty" : common || length < 8 || predictable || entropy < 40 ? "weak" : length < 15 || entropy < 70 ? "medium" : "strong";
        if ("strong".equals(strength)) tips.add("Әр аккаунтқа бөлек құпиясөз қолданыңыз және MFA қосыңыз.");
        return new Result(length, entropy, strength, common, lower, upper, digit, symbol, List.copyOf(tips));
    }
    private boolean containsSequence(String value) {
        String s = value.toLowerCase(Locale.ROOT);
        return List.of("1234", "2345", "3456", "4567", "5678", "6789", "abcd", "qwerty", "asdf", "4321").stream().anyMatch(s::contains);
    }
}
