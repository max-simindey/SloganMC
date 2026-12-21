package ru.themixray.mainplugin.util;

import org.jetbrains.annotations.Nullable;
import ru.themixray.mainplugin.MainPlugin;

import java.sql.*;
import java.util.*;

public abstract class TableRow {
    protected abstract String getTableName();
    protected long id;

    private Map<String,Object> loaded = new HashMap<>();

    public TableRow(long id) {
        this.id = id;
    }

    /**
     * @param table_name SQL table name
     * @param data Map of names and objects of row
     * @return ID of row
     */
    public static long insertRow(String table_name, Map<String,Object> data) {
        List<String> keys = new ArrayList<>(data.keySet());
        return insertRow(table_name, keys, st -> {
            for (int i = 0; i < keys.size(); i++)
                st.setObject(i, data.get(keys.get(i)));
        });
    }

    /**
     * @param table_name SQL table name
     * @param keys List of row names
     * @param setter Setter that sets objects to state
     * @return ID of row
     */
    public static long insertRow(String table_name, List<String> keys, StateSetter setter) {
        try {
            String sql = "INSERT INTO "+table_name+" ("+
                    String.join(",",keys)+") VALUES ("+
                    String.join(",",SomeUtil.repeat(List.of("?"),keys.size()))+")";
            PreparedStatement ps = MainPlugin.me.database.conn.prepareStatement(sql, new String[] { "id" });

            setter.set(ps);

            if (ps.executeUpdate() > 0) {
                ResultSet generatedKeys = ps.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int l = generatedKeys.getInt(1);
                    ps.closeOnCompletion();
                    return l;
                }
            }

            ps.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        return -1;
    }

    /**
     * @param table_name SQL table name
     * @param id ID of row
     */
    public static void removeRow(String table_name, long id) {
        try {
            PreparedStatement st = MainPlugin.me.database.conn.prepareStatement("DELETE FROM "+table_name+" WHERE id=?");
            st.setLong(1, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public interface StateGetter {
        Object get(ResultSet st) throws SQLException;
    }

    public interface StateSetter {
        void set(PreparedStatement st) throws SQLException;
    }

    protected Object _getWithGetter(String name, StateGetter g) {
        if (!loaded.containsKey(name)) {
            try {
                PreparedStatement st = MainPlugin.me.database.conn.prepareStatement(
                        "SELECT " + name + " FROM " + getTableName() + " WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) loaded.put(name,g.get(rs));
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        }
        return loaded.get(name);
    }

    protected void _setWithSetter(String name, Object obj, StateSetter s) {
        try {
            PreparedStatement st = MainPlugin.me.database.conn.prepareStatement(
                    "UPDATE "+getTableName()+" SET "+name+"=? WHERE id=?");
            s.set(st);
            loaded.put(name,obj);
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
    }

    protected Object _getObject(String name) {
        return _getWithGetter(name, (rs) -> rs.getObject(name));
    }

    protected void _setObject(String name, Object obj) {
        _setWithSetter(name, obj, (st) -> st.setObject(1, obj));
    }

    protected String _getString(String name) {
        return (String) _getWithGetter(name, (rs) -> rs.getString(name));
    }

    protected void _setString(String name, String obj) {
        _setWithSetter(name, obj, (st) -> st.setString(1, obj));
    }

    protected int _getInt(String name) {
        return (int) _getWithGetter(name, (rs) -> rs.getInt(name));
    }

    protected void _setInt(String name, int obj) {
        _setWithSetter(name, obj, (st) -> st.setInt(1, obj));
    }

    protected float _getFloat(String name) {
        return ((Number) _getWithGetter(name, (rs) -> rs.getFloat(name))).floatValue();
    }

    protected void _setFloat(String name, float obj) {
        _setWithSetter(name, obj, (st) -> st.setFloat(1, obj));
    }

    protected double _getDouble(String name) {
        return ((Number) _getWithGetter(name, (rs) -> rs.getDouble(name))).doubleValue();
    }

    protected void _setDouble(String name, double obj) {
        _setWithSetter(name, obj, (st) -> st.setDouble(1, obj));
    }

    protected boolean _getBool(String name) {
        return (boolean) _getWithGetter(name, (rs) -> rs.getBoolean(name));
    }

    protected void _setBool(String name, boolean obj) {
        _setWithSetter(name, obj, (st) -> st.setBoolean(1, obj));
    }

    @Nullable
    protected <V> V _getCache(String name) {
        return (V) loaded.get(name);
    }

    protected <V> V _setCache(String name, V obj) {
        loaded.put(name, obj);
        return obj;
    }
}
