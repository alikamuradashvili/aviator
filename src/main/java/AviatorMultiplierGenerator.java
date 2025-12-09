import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;

public final class AviatorMultiplierGenerator {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private AviatorMultiplierGenerator() {
        // utility class
    }

    /**
     * Returns a crash multiplier similar to Aviator's odds.
     * Low multipliers (1.0–3.0) are common, while big spikes are rare.
     */
    public static double getAviatorMultiplier() {
        double roll = SECURE_RANDOM.nextDouble();
        double multiplier;

        if (roll < 0.78) { // ~78% chance for low outcomes between 1.0 and 3.0
            multiplier = 1.0 + SECURE_RANDOM.nextDouble() * 2.0;
        } else if (roll < 0.95) { // ~17% chance for mid outcomes between 3.0 and ~10.0
            double skew = Math.pow(SECURE_RANDOM.nextDouble(), 2.0); // bias toward the lower end of the band
            multiplier = 3.0 + skew * 7.0;
        } else { // ~5% chance for high outcomes between 10.0 and ~50.0
            double tail = Math.pow(SECURE_RANDOM.nextDouble(), 4.0); // heavily skew toward the low end of the tail
            multiplier = 10.0 + tail * 40.0;
        }

        return BigDecimal.valueOf(multiplier)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
