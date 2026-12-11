package kz.gumar.password;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class PasswordAnalyzerTest {
    private final PasswordAnalyzer a = new PasswordAnalyzer();
    @Test void empty(){assertEquals("empty",a.analyze("").strength());}
    @Test void emptyEntropy(){assertEquals(0.0,a.analyze("").entropy());}
    @Test void nullRejected(){assertThrows(IllegalArgumentException.class,()->a.analyze(null));}
    @Test void shortWeak(){assertEquals("weak",a.analyze("aB7!").strength());}
    @Test void commonPassword(){assertTrue(a.analyze("password").common());}
    @Test void commonIgnoreCase(){assertTrue(a.analyze("PASSWORD").common());}
    @Test void commonWeak(){assertEquals("weak",a.analyze("qwerty123").strength());}
    @Test void lowercaseEntropy(){assertEquals(5*Math.log(26)/Math.log(2),a.analyze("mzkvy").entropy(),0.0001);}
    @Test void digitsEntropy(){assertEquals(5*Math.log(10)/Math.log(2),a.analyze("92748").entropy(),0.0001);}
    @Test void mixedClasses(){var r=a.analyze("aB7!");assertTrue(r.lower()&&r.upper()&&r.digit()&&r.symbol());}
    @Test void strongExample(){assertEquals("strong",a.analyze("mQ7!zP9#vK2@tR5$").strength());}
    @Test void mediumExample(){assertEquals("medium",a.analyze("mQ7!zP9#vK").strength());}
    @Test void repeatedWeak(){assertEquals("weak",a.analyze("aaaQ7!zP9#vK2@tR5$").strength());}
    @Test void sequenceWeak(){assertEquals("weak",a.analyze("mQ7!zP9#1234tR5$").strength());}
    @Test void unicodeLength(){assertEquals(2,a.analyze("A😀").length());}
    @Test void tipsNotEmpty(){assertFalse(a.analyze("123456").tips().isEmpty());}
}
