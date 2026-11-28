package com.kmp.cargonaut.Message;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MessageUtil {

    public static Long extractRequestIdFromMessage(String content) {
        Pattern pattern = Pattern.compile("#(\\d+)");
        Matcher matcher = pattern.matcher(content);

        if (matcher.find()) {
            return Long.parseLong(matcher.group(1));
        }
        return null;
    }

    public static BigDecimal extractBillFromMessage(String content) {
        Pattern pattern = Pattern.compile("Preisangebot: (\\d+(\\.\\d{1,2})?) €");
        Matcher matcher = pattern.matcher(content);

        if (matcher.find()) {
            return new BigDecimal(matcher.group(1));
        }
        return null;
    }
}

