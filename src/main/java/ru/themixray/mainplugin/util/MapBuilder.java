package ru.themixray.mainplugin.util;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class MapBuilder<K,V> {
    private LinkedHashMap<K,V> map;

    public MapBuilder(Map<K,V> m) {
        map = new LinkedHashMap<>(m);
    }

    public MapBuilder() {
        map = new LinkedHashMap<>();
    }

    public static <K, V> MapBuilder<K,V> of(K k, V v) {
        return new MapBuilder<K,V>().put(k,v);
    }
    public static <K, V> MapBuilder<K,V> ofKeys(Collection<K> k, V v) {
        MapBuilder<K,V> builder = new MapBuilder<K,V>();
        for (K e : k) builder.put(e, v);
        return builder;
    }
    public static <K, V> MapBuilder<K,V> ofValues(K k, Collection<V> v) {
        MapBuilder<K,V> builder = new MapBuilder<>();
        for (V e : v) builder.put(k, e);
        return builder;
    }

    public LinkedHashMap<K,V> build() {
        return new LinkedHashMap<>(map);
    }

    public MapBuilder<K,V> put(K key, V value) {
        map.put(key,value);
        return this;
    }

    public MapBuilder<K,V> remove(K key) {
        map.remove(key);
        return this;
    }

    public MapBuilder<K,V> putAll(Map<? extends K, ? extends V> m) {
        map.putAll(m);
        return this;
    }

    public MapBuilder<K,V> clear() {
        map.clear();
        return this;
    }
}
