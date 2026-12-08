package under.verse.api;

import java.util.*;
import java.util.function.Supplier;

public class ArrayMap<K, V> extends AbstractMap<K, V> {
    private Object[] keys;
    private Object[] values;
    private Class<K> Kclass;
    private Class<V> Vclass;
    private int pointer = 0;
    
    public ArrayMap() { this(null, null, 16); }
    public ArrayMap(Class<K> var1, Class<V> var2) { this(var1, var2, 16); }
    public ArrayMap(int var3) { this(null, null, var3); }
    
    public ArrayMap(Class<K> var1, Class<V> var2, int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("Невозможно создать массив меньше 1");
        this.Kclass = var1;
        this.Vclass = var2;
        this.keys = new Object[capacity];
        this.values = new Object[capacity];
    }
    
    @SuppressWarnings("unchecked")
    public V put(K k, V v) {
        for (int i = 0; i < pointer; i++) {
            if (equals(k, this.keys[i])) {
                this.keys[i] = k;
                Object returnn = values[i];
                this.values[i] = v;
                return (Vclass != null) ? Vclass.cast(returnn) : (V) returnn;
            }
        }
        if (pointer >= keys.length) extend();
        this.keys[pointer] = k;
        this.values[pointer++] = v;
        return null;
    }
    
    private void extend() {
        int newCapacity = Math.max(pointer + (pointer >> 1), pointer + 1);
        this.keys = Arrays.copyOf(this.keys, newCapacity);
        this.values = Arrays.copyOf(this.values, newCapacity);
    }
    
    private boolean equals(Object k, Object v) {
        if (k == v) return true;
        if (k == null) return false;
        return k.equals(v);
    }
    
    @SuppressWarnings("unchecked")
    public V get(Object k) {
        for (int i = 0; i < pointer; i++) {
            if (equals(k, keys[i])) return (Vclass != null) ? Vclass.cast(values[i]) : (V) values[i];
        }
        return null;
    }
    
    
    public boolean containsKey(Object k) {
        for (int i = 0; i < pointer; i++) if (equals(k, keys[i])) return true;
        return false;
    }
    
    public boolean containsValue(Object v) {
        for (int i = 0; i < pointer; i++) if (equals(v, values[i])) return true;
        return false;
    }
    
    public boolean isEmpty() {
        return pointer == 0;
    }
    
    public int size() {
        return pointer;
    }
    
    @SuppressWarnings("unchecked")
    public Set<K> keySet() {
       return (Set<K>) new HashSet<>(Arrays.asList(Arrays.copyOfRange(keys, 0, pointer)));
    }
    
    @SuppressWarnings("unchecked")
    public Collection<V> values() {
        return (Collection<V>) Arrays.asList(Arrays.copyOfRange(values, 0, pointer));
    }
    
    @SuppressWarnings("unchecked")
    public Set<Map.Entry<K, V>> entrySet() {
        Set<Map.Entry<K, V>> set = new HashSet<>();
        for (int i = 0; i < pointer; i++) set.add(new AbstractMap.SimpleEntry(keys[i], values[i]));
        return set;
    }
    
    public void clear() {
        pointer = 0;
        keys = new Object[16];
        values = new Object[16];
    }
    
 /*   @SuppressWarnings("unchecked")
    public void putAll(Map<? extends K,? extends V> map) {
        for (Map.Entry entry : map.entrySet()) this.put((K) entry.getKey(), (V) entry.getValue());
    }*/
    
    @SuppressWarnings("unchecked")
    public V remove(Object k) {
        for (int i = 0; i < pointer; i++) if (equals(k, keys[i])) {
            Object returnn = values[i];
            values[i] = null;
            keys[i] = null;//и так сойдет
            pointer--;
            for (; i < pointer; i++) {
                values[i] = values[i + 1];
                keys[i] = keys[i + 1];
            }
            values[i] = null;
            keys[i] = null;
            return (V) returnn;
        }
        return null;
    }
    
    public Class<K> getKeysClass() { return Kclass; }
    public Class<V> getValuesClass() { return Vclass; }
}
