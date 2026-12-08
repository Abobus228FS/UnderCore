package under.verse.core;

public enum Flag {
    DEBUG(boolean.class, false, true, false);
    
    private final Class<?> type;
    private final boolean hasValue;
    private final Object value;
    private final Object noValue;
    
    <T> Flag(Class<T> type, boolean hasValue, T value, T noValue) {
        this.type = type;
        this.hasValue = hasValue;
        this.value = value;
        this.noValue = noValue;
    }
    
    public Class<?> getType() { return type; }
    public boolean hasValue() { return hasValue; }
    public Object getDefaultValue() { return noValue; }
    public Object getValue() { return value; }
}
