package academiadev.infrastructure.utils;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class GenericCsvExporter {

    private static final String SEPARATOR = ",";
    private static final String LINE_BREAK = "\n";

    public String export(List<?> items, Class<?> type, List<String> columns) {
        if (columns == null || columns.isEmpty()) {
            throw new IllegalArgumentException("Escolha pelo menos uma coluna para exportar.");
        }
        List<Field> fields = columns.stream().map(column -> findField(type, column.trim())).toList();

        StringBuilder csv = new StringBuilder();
        csv.append(String.join(SEPARATOR, fields.stream().map(Field::getName).toList())).append(LINE_BREAK);
        for (Object item : items) {
            List<String> values = fields.stream().map(field -> escape(read(field, item))).toList();
            csv.append(String.join(SEPARATOR, values)).append(LINE_BREAK);
        }
        return csv.toString();
    }

    public List<String> availableColumns(Class<?> type) {
        return instanceFields(type).stream().map(Field::getName).toList();
    }

    private List<Field> instanceFields(Class<?> type) {
        LinkedList<Class<?>> hierarchy = new LinkedList<>();
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            hierarchy.addFirst(current);
        }
        List<Field> fields = new ArrayList<>();
        for (Class<?> current : hierarchy) {
            for (Field field : current.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) && !field.isSynthetic()) {
                    fields.add(field);
                }
            }
        }
        return fields;
    }

    private Field findField(Class<?> type, String column) {
        return instanceFields(type).stream()
                .filter(field -> field.getName().equalsIgnoreCase(column))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("A coluna '" + column + "' não existe em "
                        + type.getSimpleName() + ". Colunas disponíveis: " + String.join(", ", availableColumns(type)) + "."));
    }

    private Object read(Field field, Object item) {
        try {
            field.setAccessible(true);
            return field.get(item);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Não foi possível ler a coluna '" + field.getName() + "'.", e);
        }
    }

    private String escape(Object value) {
        if (value == null) {
            return "";
        }
        String text = value.toString();
        if (text.contains(SEPARATOR) || text.contains("\"") || text.contains(LINE_BREAK)) {
            return "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
    }
}
