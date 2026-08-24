package com.bankdemo.account;

import java.math.BigInteger;
import java.security.SecureRandom;

/**
 * Generates IBAN-style account numbers using the real ISO 13616 check-digit
 * algorithm (mod-97-10, ISO 7064), so the numbers are structurally valid,
 * not just random-looking. Uses an Albania-shaped IBAN (AL + 2 check digits
 * + 8-digit bank/branch identifier + 16-character account identifier = 28
 * chars total) with a fixed fictional bank/branch code for this demo bank.
 */
public final class IbanGenerator {

    private static final String COUNTRY_CODE = "AL";
    private static final String BANK_CODE = "999";   // fictional demo bank identifier
    private static final String BRANCH_CODE = "0001"; // fictional single branch
    private static final String NATIONAL_CHECK_DIGIT = "1";

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String ALPHANUMERIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private IbanGenerator() {
    }

    public static String generate() {
        String accountIdentifier = randomAlphanumeric(16);
        String bban = BANK_CODE + BRANCH_CODE + NATIONAL_CHECK_DIGIT + accountIdentifier;
        String checkDigits = computeCheckDigits(bban);
        return COUNTRY_CODE + checkDigits + bban;
    }

    private static String randomAlphanumeric(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(ALPHANUMERIC.charAt(RANDOM.nextInt(ALPHANUMERIC.length())));
        }
        return sb.toString();
    }

    // ISO 7064 mod-97-10: rearrange as BBAN + country code + "00", convert
    // letters to numbers (A=10..Z=35), take mod 97, check digits = 98 - remainder.
    private static String computeCheckDigits(String bban) {
        String rearranged = bban + COUNTRY_CODE + "00";
        String numeric = toNumericString(rearranged);
        BigInteger remainder = new BigInteger(numeric).mod(BigInteger.valueOf(97));
        int checkDigits = 98 - remainder.intValue();
        return String.format("%02d", checkDigits);
    }

    private static String toNumericString(String input) {
        StringBuilder sb = new StringBuilder();
        for (char c : input.toCharArray()) {
            if (Character.isDigit(c)) {
                sb.append(c);
            } else {
                sb.append(Character.getNumericValue(c)); // A=10, B=11, ... Z=35
            }
        }
        return sb.toString();
    }
}
