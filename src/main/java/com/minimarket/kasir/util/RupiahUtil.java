package com.minimarket.kasir.util;

import java.text.NumberFormat;
import java.util.Locale;

public final class RupiahUtil {
    private static final NumberFormat FORMAT = NumberFormat.getCurrencyInstance(
            Locale.forLanguageTag("id-ID"));
    private RupiahUtil() { }
    public static String format(long amount) { return FORMAT.format(amount); }
}
