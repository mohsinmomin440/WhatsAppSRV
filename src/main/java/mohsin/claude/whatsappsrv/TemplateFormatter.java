package mohsin.claude.whatsappsrv;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Replaces template placeholders in a single pass so values cannot expand other placeholders. */
final class TemplateFormatter {
    private static final Pattern PLACEHOLDER = Pattern.compile("%([a-zA-Z0-9_]+)%");

    private TemplateFormatter() {
    }

    static String format(String template, Map<String, String> values) {
        if (template == null || template.isEmpty() || values == null || values.isEmpty()) {
            return template == null ? "" : template;
        }
        Matcher matcher = PLACEHOLDER.matcher(template);
        StringBuffer result = new StringBuffer(template.length() + 32);
        while (matcher.find()) {
            String key = matcher.group(1);
            if (!values.containsKey(key)) continue;
            String replacement = values.get(key);
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement == null ? "" : replacement));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    static Map<String, String> mapOf(String... keyValues) {
        Map<String, String> map = new LinkedHashMap<>();
        for (int index = 0; index + 1 < keyValues.length; index += 2) {
            map.put(keyValues[index], keyValues[index + 1]);
        }
        return map;
    }
}
