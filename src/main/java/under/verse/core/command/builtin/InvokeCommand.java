package under.verse.core.command.builtin;

import under.verse.core.command.*;
import java.lang.reflect.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.*;
import java.util.Arrays;
import java.util.Map;

public class InvokeCommand implements CommandExecutor {
    
    private static final ConcurrentHashMap<String, Object> objMap = new ConcurrentHashMap<>();
    private static final AtomicInteger atomicInt = new AtomicInteger();
    private static final Pattern pattern = Pattern.compile("([%a-zA-Z0-9_.]+)\\.([a-zA-Z0-9_.]+)\\(([%a-zA-Z0-9_., ]*)\\)");
    
    public boolean onCommand(CommandSender sender, String label, String[] args) throws Exception {
        if (args.length == 0) {
            sender.sendMessage("§aИспользование: /invoke <%ссылка%|класс>.<метод>(<аргументы>)");
            return true;
        }
        String pointer = null;
        int startIdx = 0;

        if (args.length > 1 && args[0].startsWith("%") && args[0].endsWith("%") && !args[0].contains(".")) {
            pointer = args[0];
            startIdx = 1;
        }
        Matcher matcher = pattern.matcher(String.join(" ", java.util.Arrays.copyOfRange(args, startIdx, args.length)));

        if (!matcher.find()) return true;
        String[] command = new String[] { matcher.group(1), matcher.group(2), matcher.group(3) };
        Object target = null;
        if (command[0].startsWith("%") && command[0].endsWith("%")) target = objMap.get(command[0]);
        Class<?> clazz = target != null ? target.getClass() : Class.forName(command[0]);
        String[] methodArgs = command[2].split(",");
        Object[] argss = new Object[command[2].isEmpty() ? 0 : methodArgs.length];
        parseArgs(argss, command[2]);
        Method method = findMethod(clazz, command[1], argss);
        Object returnn = method.invoke(target, argss);
        sender.sendMessage("Метод " + command[1] + " отработал ");
        if (method.getReturnType() == void.class) {
            sender.sendMessage("§cМетод возвращает void! Значения не будет");
            return true;
        }
        if (returnn == null) {
            sender.sendMessage("§cМетод вернул null! Ссылки не будет");
            return true;
        }
        String id = pointer == null ? "%" + atomicInt.incrementAndGet() + "%" : pointer;
        sender.sendMessage("§aСсылка: §e" + id);
        objMap.put(id, returnn);
        return true;
    }
    private static final Map<Class<?>, Class<?>> PRIMITIVES = Map.of(
    Integer.class, int.class,
    Long.class, long.class,
    Double.class, double.class,
    Float.class, float.class,
    Boolean.class, boolean.class,
    Byte.class, byte.class,
    Short.class, short.class,
    Character.class, char.class
);

public static Method findMethod(Class<?> clazz, String name, Object[] args) throws NoSuchMethodException {
    for (Method m : clazz.getMethods()) {
        if (!m.getName().equals(name) || m.getParameterCount() != args.length) continue;
        
        Class<?>[] params = m.getParameterTypes();
        boolean match = true;
        for (int i = 0; i < params.length; i++) {
            if (args[i] == null) {
                if (params[i].isPrimitive()) { match = false; break; }
            } else {
                Class<?> argType = args[i].getClass();
                if (!params[i].isAssignableFrom(argType) && params[i] != PRIMITIVES.get(argType)) {
                    match = false;
                    break;
                }
            }
        }
        if (match) return m;
    }
    throw new NoSuchMethodException(clazz.getName() + "." + name);
}
    private static void parseArgs(Object[] objs, String args) {
        int i = -1;
        if (args.isEmpty()) return;
        for (String arg : args.split(",")) {
            i++;
            arg = arg.trim();
            Object obj = null;
            if (arg.startsWith("%") && arg.endsWith("%")) {
                obj = objMap.get(arg);
                objs[i] = obj;
                continue;
            }
            if (arg.equals("null")) continue;
            char last = arg.charAt(arg.length() - 1);
            try {
                if (arg.length() >= 2 && arg.startsWith("\"") && arg.endsWith("\"")) obj = arg.substring(1, arg.length() - 1);
                else if (arg.length() == 3 && arg.startsWith("'") && arg.endsWith("'")) obj = (Object) arg.toCharArray()[1];
                else if (last == 'L' || last == 'l') obj = Long.parseLong(arg.substring(0, arg.length() - 1));
                else if (last == 'F' || last == 'f') obj = Float.parseFloat(arg);
                else if (last == 'D' || last == 'd') obj = Double.parseDouble(arg);
                else if (arg.indexOf('.') != -1) obj = Double.parseDouble(arg);
                else if (arg.equals("true") || arg.equals("false")) obj = Boolean.parseBoolean(arg);
                else obj = Integer.parseInt(arg);
                objs[i] = obj;
            } catch (NumberFormatException ignored) {}
        }
    }
}
