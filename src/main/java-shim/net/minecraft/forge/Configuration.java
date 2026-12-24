package forge;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

   
                                                          
  
                                                                          
                                                                        
                                                                            
                                                                            
                                                                  
   
public class Configuration {
        public final File file;
                                                                                 
                                                                        
        public java.util.TreeMap<String, Property> generalProperties =
                        new java.util.TreeMap<String, Property>();
        public final Map<String, Property> properties = new HashMap<String, Property>();

        public Configuration(File file) {
                this.file = file;
        }

        public void load() {
        }

        public void save() {
        }

                                                                                    
        public static final int KIND_BOOLEAN = 0;
        public static final int KIND_INT = 1;
        public static final int KIND_STRING = 2;

                                                                        
        public Property getOrCreateProperty(String key, int kind, String defaultValue) {
                return stored(key, defaultValue);
        }

                                                             
        public Property getOrCreateProperty(String key, String category, String defaultValue) {
                return stored(key, defaultValue);
        }

        public Property getOrCreateIntProperty(String key, String category, int def) {
                return stored(key, String.valueOf(def));
        }

        public Property getOrCreateBooleanProperty(String key, String category, boolean def) {
                return stored(key, def ? "true" : "false");
        }

                                                    
        public Property getOrCreateIntProperty(String key, int category, int def) {
                return getOrCreateIntProperty(key, String.valueOf(category), def);
        }

        public Property getOrCreateBooleanProperty(String key, int category, boolean def) {
                return getOrCreateBooleanProperty(key, String.valueOf(category), def);
        }

                                                                         
        public Property getOrCreateBlockIdProperty(String key, int defaultId) {
                return stored(key, String.valueOf(defaultId));
        }

        public Property get(String key, String category) {
                Property p = properties.get(key);
                return p != null ? p : null;
        }

        public Property get(String key, String category, String defaultValue) {
                return stored(key, defaultValue);
        }

        public Property get(String key, String category, int def) {
                return getOrCreateIntProperty(key, category, def);
        }

        private Property stored(String key, String value) {
                Property p = properties.get(key);
                if (p == null) {
                        p = new Property(value);
                        p.name = key;
                        properties.put(key, p);
                }
                return p;
        }
}
