package under.verse.core;

import java.lang.reflect.InvocationTargetException;

public final class Main {
    public static void main(String[] args) throws Throwable {
        String v = System.getProperty("java.specification.version");
        int feature = v.startsWith("1.") ? Integer.parseInt(v.substring(2)) : Integer.parseInt(v);
        if (feature < 21) {
            System.out.println("Для запуска требуется минимум Java 21!");
            System.exit(1);
        }
        System.out.println("Запуск under.verse.core.UnderCore...");
        try {
            Class.forName("under.verse.core.UnderCore")
                .getMethod("main", String[].class)
                .invoke(null, (Object) args);
        } catch (InvocationTargetException e) { throw e.getCause(); }
    }
}
