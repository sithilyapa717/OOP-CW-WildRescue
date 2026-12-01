package wildrescue.util;

import java.util.ArrayList;
import java.util.List;

/**
 * CSV text helpers.
 *
 * @author Y A Sithil Nethsuka Yapa (RGU 2609816)
 */
public class CsvText {
    private CsvText() {
    }

    public static String clean(String text) {
        if (text == null) {
            return "";
        }
        String result = text.replace(',', ' ');
        result = result.replace(';', ' ');
        result = result.replace('\n', ' ');
        result = result.replace('\r', ' ');
        return result.trim();
    }

    public static String joinNames(Object[] items) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < items.length; i++) {
            if (i > 0) {
                builder.append(";");
            }
            builder.append(items[i].toString());
        }
        return builder.toString();
    }

    public static String joinStrings(List<String> items) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                builder.append(";");
            }
            builder.append(items.get(i));
        }
        return builder.toString();
    }

    public static List<String> splitItems(String field) {
        List<String> items = new ArrayList<String>();
        if (field == null || field.trim().isEmpty()) {
            return items;
        }
        String[] parts = field.split(";");
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i].trim();
            if (!part.isEmpty()) {
                items.add(part);
            }
        }
        return items;
    }
}
