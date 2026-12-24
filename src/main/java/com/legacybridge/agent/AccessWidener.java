package com.legacybridge.agent;

   
                                                    
  
                                                                             
                                                                                 
                                                                                
                                                                      
                                                                              
                                                                                   
  
                                                                                   
                                                                           
                                                                           
                                                                               
                                          
  
                                         
                                                                    
                                                                      
                                                                
                                                             
                                                           
   
public final class AccessWidener {

    private AccessWidener() {}

                                                                                          
                                                           
    public static byte[] widen(byte[] original) {
        try {
            if (original == null || original.length < 10) return null;
            if ((original[0] & 0xFF) != 0xCA || (original[1] & 0xFF) != 0xFE
                    || (original[2] & 0xFF) != 0xBA || (original[3] & 0xFF) != 0xBE) return null;
            byte[] b = original;
            int pos = 8;                        
            int cpCount = u2(b, pos); pos += 2;
                                                            
            for (int i = 1; i < cpCount; i++) {
                int tag = b[pos] & 0xFF; pos += 1;
                switch (tag) {
                    case 1: {                        
                        pos += 2 + u2(b, pos);
                        break;
                    }
                    case 7: case 8: case 16: case 19: case 20:                                          
                        pos += 2; break;
                    case 15:                                    
                        pos += 3; break;
                    case 3: case 4: case 9: case 10: case 11: case 12: case 17: case 18:
                        pos += 4; break;
                    case 5: case 6:                                   
                        pos += 8; i++; break;
                    default:
                        return null;                                 
                }
            }
                                                                
            int access = u2(b, pos);
            pos += 8 + 2 * u2(b, pos + 6);
            boolean isInterface = (access & 0x0200) != 0;                 
            int widened = 0;
                                  
            for (int section = 0; section < 2; section++) {
                int count = u2(b, pos); pos += 2;
                for (int m = 0; m < count; m++) {
                    int accPos = pos;
                    int acc = u2(b, accPos);
                    boolean isField = section == 0;
                    boolean skip;
                    if (isField) {
                        skip = false;                                             
                    } else {
                                                                              
                                                                                 
                                                                          
                                                                                
                                                                             
                                                                               
                                                                             
                                                                               
                                                              
                        boolean priv = (acc & 0x0002) != 0;
                        boolean stat = (acc & 0x0008) != 0;
                        skip = priv && !stat;
                    }
                    if (!isInterface && !skip && (acc & 0x0001) == 0) {
                        if (b == original) b = original.clone();
                        acc = (acc & ~0x0006) | 0x0001;                                       
                        b[accPos] = (byte) (acc >>> 8);
                        b[accPos + 1] = (byte) acc;
                        widened++;
                    }
                    pos = skipAttributes(b, pos + 6);                                          
                }
            }
            if (skipAttributes(b, pos) != b.length) return null;
            if (widened > 0 && Boolean.getBoolean("legacybridge.trace.widen")) {
                System.out.println("[LegacyAgent] widened " + widened + " members");
            }
            return b;
        } catch (IndexOutOfBoundsException | IllegalArgumentException e) {
            return null;                                                      
        }
    }

    private static int skipAttributes(byte[] b, int pos) {
        int count = u2(b, pos);
        pos += 2;
        for (int i = 0; i < count; i++) {
            int length = u4(b, pos + 2);                                           
            pos += 6;
            if (length < 0 || length > b.length - pos) throw new IllegalArgumentException("Invalid class attribute length");
            pos += length;
        }
        return pos;
    }

    private static int u2(byte[] b, int off) {
        return ((b[off] & 0xFF) << 8) | (b[off + 1] & 0xFF);
    }

    private static int u4(byte[] b, int off) {
        return ((b[off] & 0xFF) << 24) | ((b[off + 1] & 0xFF) << 16) | ((b[off + 2] & 0xFF) << 8) | (b[off + 3] & 0xFF);
    }
}
