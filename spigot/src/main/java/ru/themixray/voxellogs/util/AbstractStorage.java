package ru.themixray.voxellogs.util;

import org.bukkit.plugin.java.JavaPlugin;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public abstract class AbstractStorage<T> extends ArrayList<T> {
    private final File file;

    private static final boolean COMPRESS = false;

    public AbstractStorage(JavaPlugin plugin, String filename) {
        file = Paths.get(plugin.getDataFolder().getPath(),filename).toFile();
        if (!file.exists()) {
            try {
                file.createNewFile();
                save();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        reload();
    }

    protected abstract T loadObject(Map<String,Object> data);
    protected abstract Map<String,Object> dumpObject(T data);

    private List<T> loadData(File file) throws Exception {
        String data = COMPRESS ?
            decompressString(Files.readAllBytes(file.toPath())) :
            Files.readString(file.toPath(), StandardCharsets.UTF_8);
        List<Map<String, Object>> list = (List<Map<String, Object>>) JSON.load(data);
        if (list == null) return List.of();
        return list.stream().map(this::loadObject).toList();
    }

    private void dumpData(File file, List<T> data) throws Exception {
        String dump = JSON.dump(data.stream().map(this::dumpObject).toList());
        byte[] content = COMPRESS ?
            compressString(dump) :
            dump.getBytes(StandardCharsets.UTF_8);
        Files.write(file.toPath(), content);
    }

    public void reload() {
        try {
            clear();
            addAll(loadData(file));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void save() {
        try {
            dumpData(file, this);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public List<T> clone() {
        return new ArrayList<>(this);
    }

    public static byte[] compressString(String str) throws IOException {
        if (str == null || str.isEmpty()) {
            return null;
        }
        ByteArrayOutputStream obj = new ByteArrayOutputStream();
        GZIPOutputStream gzip = new GZIPOutputStream(obj);
        gzip.write(str.getBytes(StandardCharsets.UTF_8));
        gzip.flush();
        gzip.close();
        return obj.toByteArray();
    }

    public static String decompressString(byte[] compressed) throws IOException {
        StringBuilder outStr = new StringBuilder();
        if (compressed == null || compressed.length == 0) {
            return "";
        }
        GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(compressed));
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(gis, StandardCharsets.UTF_8));

        String line;
        while ((line = bufferedReader.readLine()) != null) {
            outStr.append(line);
        }
        return outStr.toString();
    }

    public static class JSON {
        public static String dump(Object o) {
            if (o instanceof Map<?,?> m)
                return JSONObject.toJSONString(m);
            if (o instanceof List<?> l)
                return JSONArray.toJSONString(l);
            return JSONValue.toJSONString(o);
        }

        private static Object load(Object o) {
            if (o instanceof JSONObject j) {
                Map<Object,Object> m = new HashMap<>();
                for (Object k:j.keySet())
                    m.put(load(k),load(j.get(k)));
                return m;
            } else if (o instanceof JSONArray j) {
                List<Object> m = new ArrayList<>();
                for (Object v:j) m.add(load(v));
                return m;
            }
            return o;
        }

        public static Object load(String s) {
            return load(JSONValue.parse(s));
        }
    }
}
