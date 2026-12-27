package com.legacybridge;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public class LegacyModContainer {

    public String id;
    public final String jarName;
    public final File jar;
    final File loadedJar;



    final File loadedJarAbsolute;
    final String loadedJarBasename;
    boolean finishedLegacyCallbacks;

    public File parentJar;
    public com.legacybridge.experimental.FutureLegacyNormalization.Prepared future;

    public File dataDependency;
    public final String kind;
    public final ClassLoader classLoader;
    public final List<String> entryClasses = new ArrayList<String>();
    public final List<Object> baseMods = new ArrayList<Object>();
    public final List<String> registeredBlocks = new ArrayList<String>();
    public final List<String> registeredItems = new ArrayList<String>();
    public String version = "?";
    String babricParentId;
    String babricParentLocation;
    LegacyBabricFabricContainer babricProvider;
    public String status = "loaded";
    public String error;
    public final Map<String, String> failures = new LinkedHashMap<>();
    public final Map<String, String> skipped = new LinkedHashMap<>();

    public boolean active() {
        return "loaded".equals(status) || "partial".equals(status);
    }

    void failure(String stage, Throwable error) {
        Throwable root = error;
        for (int i = 0; i < 16 && root.getCause() != null && root.getCause() != root; i++) root = root.getCause();
        String message = root.toString().split("[\\r\\n]", 2)[0];
        failures.put(stage, message);
        if (this.error == null) this.error = stage + " - " + message;
    }

    public String classRoot = "";



    public String displayName;
    public String patchVersion;
    public String description;
    public String iconPath;
    public String authors;
    public String license;
    public String website;

    public LegacyModContainer(String id, String jarName, File jar, String kind, ClassLoader cl) {
        this(id, jarName, jar, kind, cl, jar);
    }

    LegacyModContainer(String id, String jarName, File jar, String kind, ClassLoader cl, File loadedJar) {
        this.id = id;
        this.jarName = jarName;
        this.jar = jar;
        this.loadedJar = loadedJar;
        this.loadedJarAbsolute = loadedJar == null ? null : loadedJar.getAbsoluteFile();
        this.loadedJarBasename = loadedJar == null ? null : loadedJar.getName();
        this.kind = kind;
        this.classLoader = cl;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("id", id);
        m.put("version", version);
        m.put("jar", jarName);
        m.put("kind", kind);
        if(future!=null){m.put("sourceVersion",future.generation().sourceVersion);m.put("originalArchive",future.original().getFileName().toString());m.put("originalSha256",future.originalSha());}
        m.put("status", status);
        if (error != null) m.put("error", error);
        m.put("entryClasses", entryClasses);
        if (!failures.isEmpty()) m.put("failures", failures);
        if (!skipped.isEmpty()) m.put("skipped", skipped);
        if (parentJar != null) m.put("distribution", parentJar.getName());
        if (dataDependency != null) m.put("dataDependency", dataDependency.getName());
        if (!classRoot.isEmpty()) m.put("classRoot", classRoot);
        m.put("blocks", registeredBlocks);
        m.put("items", registeredItems);




        if (future != null) {
            List<Map<String,Object>> physicalBlocks = new ArrayList<>();
            List<Map<String,Object>> physicalItems = new ArrayList<>();
            for (var p : LegacyContentRegistry.blocks()) {
                if (id.equals(p.modId) && p.registered && p.btaBlock != null
                        && p.btaId >= 0 && p.btaId < net.minecraft.core.block.Blocks.blocksList.length
                        && net.minecraft.core.block.Blocks.blocksList[p.btaId] == p.btaBlock) {
                    var row = new LinkedHashMap<String,Object>();
                    row.put("sourceId", p.legacyId);
                    row.put("nativeId", p.btaId);
                    row.put("name", p.display);
                    physicalBlocks.add(row);
                }
            }
            for (var p : LegacyContentRegistry.items()) {
                if (id.equals(p.modId) && p.registered && p.btaItem != null
                        && p.btaSlot >= 0 && p.btaSlot < net.minecraft.core.item.Item.itemsList.length
                        && net.minecraft.core.item.Item.itemsList[p.btaSlot] == p.btaItem) {
                    var row = new LinkedHashMap<String,Object>();
                    row.put("sourceId", p.legacyId);
                    row.put("nativeId", p.btaSlot);
                    row.put("name", p.display);
                    physicalItems.add(row);
                }
            }
            m.put("nativeRegisteredBlocks", physicalBlocks);
            m.put("nativeRegisteredItems", physicalItems);
        }
        return m;
    }
}
