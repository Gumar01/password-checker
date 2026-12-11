package kz.gumar.password;

import java.io.Console;
import java.util.Arrays;

public final class Main {
    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("--cli")) {
            Console console = System.console();
            if (console == null) { System.err.println("Run in a terminal with an interactive console."); return; }
            char[] chars = console.readPassword("Құпиясөз: ");
            if (chars == null) return;
            try {
                var result = new PasswordAnalyzer().analyze(new String(chars));
                System.out.printf("Length: %d | Entropy: %.2f bits | Strength: %s%n", result.length(), result.entropy(), result.strength());
                result.tips().forEach(System.out::println);
            } finally { Arrays.fill(chars, '\0'); }
        } else {
            WebServer.start(Integer.getInteger("qorgan.port", 8080));
        }
    }
}
