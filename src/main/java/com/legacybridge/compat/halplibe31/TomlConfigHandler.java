
package com.legacybridge.compat.halplibe31;

import net.fabricmc.loader.api.FabricLoader;
import turniplabs.halplibe.HalpLibe;
import com.legacybridge.compat.halplibe31.toml.Toml;
import com.legacybridge.compat.halplibe31.toml.TomlParser;

import java.io.*;

public class TomlConfigHandler {
    private static final String CONFIG_DIRECTORY = FabricLoader.getInstance().getGameDir().toString() + "/config/";
    private final Toml defaults;
    private final Toml config;
    private Toml rawParsed;
    private String configFileName = "";

    private ConfigUpdater updater;

    public TomlConfigHandler(String modID, Toml defaults) {
        this(null, modID, defaults);
    }

    public TomlConfigHandler(ConfigUpdater updater, String modID, Toml defaults) {
        this.updater = updater;
        if(modID==null||!modID.matches("[a-z0-9_-]+"))throw new IllegalArgumentException("Invalid historical config owner");
        this.configFileName = modID + ".cfg";
        this.defaults = defaults;
        if (defaults.getComment().isPresent())
            this.config = new Toml(defaults.getComment().get());
        else this.config = new Toml();


        config.addMissing(defaults);

        HalpLibe.LOGGER.info("Config file name: " + this.configFileName);

        File configFile = new File(getFilePath());
        HalpLibe.LOGGER.info("Config file path: " + configFile.getAbsolutePath());
        try {
            if (!configFile.exists()) {
                HalpLibe.LOGGER.info("Config file does not exist. Creating...");
                configFile.getParentFile().mkdirs();
                configFile.createNewFile();
                writeConfig();
            } else {

                loadConfig();

                writeConfig();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public String getFilePath() {
        return CONFIG_DIRECTORY + configFileName;
    }

    public String getString(String key) {
        Object o = this.config.get(key);
        if (o == null) return null;
        return o.toString();
    }

    public int getInt(String key) {
        return this.config.get(key, Integer.class);
    }

    public long getLong(String key) {
        return this.config.get(key, Long.class);
    }

    public float getFloat(String key) {
        return this.config.get(key, Float.class);
    }

    public double getDouble(String key) {
        return this.config.get(key, Double.class);
    }

    public boolean getBoolean(String key) {
        return this.config.get(key, Boolean.class);
    }

    public void writeConfig() {
        File configFile = new File(getFilePath());


        config.merge(defaults);
        if (rawParsed != null) {


            rawParsed.merge(true, config);
        } else rawParsed = config;


        try {
            java.nio.file.Path target=configFile.toPath();
            if(java.nio.file.Files.isSymbolicLink(target))throw new IOException("Refusing symlink historical config");
            java.nio.file.Path temp=java.nio.file.Files.createTempFile(target.getParent(),".legacy-toml-",".tmp");
            try{java.nio.file.Files.writeString(temp,rawParsed.toString(),java.nio.charset.StandardCharsets.UTF_8);try{java.nio.file.Files.move(temp,target,java.nio.file.StandardCopyOption.REPLACE_EXISTING,java.nio.file.StandardCopyOption.ATOMIC_MOVE);}catch(java.nio.file.AtomicMoveNotSupportedException e){java.nio.file.Files.move(temp,target,java.nio.file.StandardCopyOption.REPLACE_EXISTING);}}finally{java.nio.file.Files.deleteIfExists(temp);}
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadConfig() {
        File configFile = new File(getFilePath());

        config.merge(defaults);
        loadConfig(configFile, this.config);
    }

    private void loadConfig(File configFile, Toml properties) {
        try (InputStream input = new FileInputStream(configFile)) {
            if(java.nio.file.Files.isSymbolicLink(configFile.toPath())||configFile.length()>2*1024*1024)throw new IOException("Unsupported historical config file");

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            while (true) {
                byte[] buf = new byte[Math.max(2048, input.available())];
                int count = input.read(buf);
                if (count == -1) break;
                baos.write(buf, 0, count);
            }

            Toml parsed = TomlParser.parse(baos.toString());



            if (defaults.getComment().isPresent())  {
                rawParsed = new Toml(defaults.getComment().get());
                rawParsed.addMissing(parsed);
            } else rawParsed = parsed;

            if (updater != null) {
                updater.updating = rawParsed;
                updater.update();
            }
            properties.merge(true, rawParsed);

            input.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Toml getRawParsed() {
        return rawParsed;
    }
}