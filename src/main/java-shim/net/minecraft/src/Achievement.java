package net.minecraft.src;

import net.minecraft.core.item.ItemStack;

   
                                                                   
  
                                                          
                                                                           
                                                                              
                                                                              
                                                                            
                                
   
public class Achievement extends net.minecraft.core.achievement.Achievement {

        public Achievement(int id, String key, int column, int row, Item icon, Achievement parent) {
                this(id, key, column, row, icon == null ? null : new net.minecraft.src.ItemStack(icon), parent);
        }

        public Achievement(int id, String key, int column, int row, Block icon, Achievement parent) {
                this(id, key, column, row, icon == null ? null : new net.minecraft.src.ItemStack(icon), parent);
        }

        public Achievement(int id, String key, int column, int row, ItemStack icon, Achievement parent) {
                this(id, key, column, row, net.minecraft.src.ItemStack.of(icon), parent);
        }

                                                                                          
                                                                                          
                                                                                   
                                                                 
        public Achievement(int id, String key, int column, int row, net.minecraft.src.ItemStack icon, Achievement parent) {
                super(new net.minecraft.core.util.collection.NamespaceID("legacybridge",
                                key == null ? "achievement" : key),
                                key == null ? "legacy.achievement" : key,
                                initialStack(icon),
                                (net.minecraft.core.achievement.Achievement) parent);
                this.displayColumn = column;
                this.displayRow = row;
                this.theItemStack = icon;
                this.parentAchievement = parent;
        }

                                                                              
                                                                                 
                                                                             
        private static ItemStack initialStack(net.minecraft.src.ItemStack icon) {
                ItemStack stack = icon == null ? null : icon.toCore();
                return stack != null ? stack : new ItemStack(0, 1, 0, null);
        }

        private void resolveIcon() {
                if (iconStack.itemID != 0) return;
                ItemStack actual = theItemStack == null ? null : theItemStack.toCore();
                if (actual == null && net.minecraft.core.item.Items.BOOK != null) {
                        actual = new ItemStack(net.minecraft.core.item.Items.BOOK);
                }
                if (actual != null) {
                        iconStack.itemID = actual.itemID;
                        iconStack.stackSize = actual.stackSize;
                        iconStack.setMetadata(actual.getMetadata());
                        iconStack.setData(actual.getData());
                }
        }

        public net.minecraft.src.Achievement setIndependent() {
                setClientsideAchievement();
                return this;
        }

        public net.minecraft.src.Achievement setSpecial() {
                isSpecial = true;
                setType(TYPE_SPECIAL);
                return this;
        }

                                                                           
        private static final java.util.List<Achievement> PENDING =
                        new java.util.ArrayList<Achievement>();

                                                                                  
        private static boolean engineReady() {
                try {
                        Class<?> items = Class.forName("net.minecraft.core.item.Items");
                        return items.getField("BOOK").get(null) != null;
                } catch (Throwable t) {
                        return false;
                }
        }

                                                                                      
        public static void flushPendingRegistrations() {
                java.util.List<Achievement> p;
                synchronized (PENDING) {
                        p = new java.util.ArrayList<Achievement>(PENDING);
                        PENDING.clear();
                }
                for (Achievement a : p) {
                        try {
                                a.superRegister();
                        } catch (LinkageError | RuntimeException e) {
                                com.legacybridge.Logger.warn("[achievements] Couldn't register " + a.statId + ": " + e);
                        }
                }
        }

        private boolean registered;

        private synchronized void superRegister() {
                if (registered) return;
                resolveIcon();
                super.registerAchievement();
                registered = true;
        }

                                                                 
                                                                            
                                                                           
                                                                              
        @Override
        public net.minecraft.src.Achievement registerAchievement() {
                if (engineReady()) {
                        try {
                                superRegister();
                        } catch (Throwable t) {
                                synchronized (PENDING) { PENDING.add(this); }
                        }
                } else {
                        synchronized (PENDING) { PENDING.add(this); }
                }
                return this;
        }

                                                         
        @Override
        public String getDescription() {
                return super.getDescription();
        }

                                                                                       
        public net.minecraft.src.Achievement setStatStringFormatter(Object formatter) {
                return this;
        }

                                       
        @Override
        public boolean isAchievement() {
                return true;
        }

                                                                         

                                                                         
        public void setNameSafe(String name) {
                try {
                        java.lang.reflect.Field f = getClass().getField("achievementName");
                        f.set(this, name);
                } catch (Throwable ignored) {
                }
        }

                                     
        public int displayColumn;
                                  
        public int displayRow;
                                            
        public Achievement parentAchievement;
                                                               
        public String achievementDescription;
                                                                                       
                                                                                                
        public net.minecraft.src.ItemStack theItemStack;
                                 
        public boolean isSpecial;
}
