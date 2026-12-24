package net.minecraft.src;

   
                                              
   
public class ChatAllowedCharacters {
                                                          
        public static final String allowedCharacters = net.minecraft.src.ChatAllowedCharacters.getAllowedCharacters();

        static String getAllowedCharacters() {
                StringBuilder sb = new StringBuilder();
                for (char c = 32; c < 127; c++) sb.append(c);
                sb.append("\u00c0\u00c1\u00c2\u00c8\u00ca\u00cb\u00cd\u00d3\u00d4\u00d5\u00da\u00df\u00e0\u00e1\u00e2\u00e8\u00ea\u00eb\u00ed\u00f3\u00f4\u00f5\u00fa\u00f9\u0152\u0153\u2018\u2019\u201c\u201d\u2026\u2039\u203a\u20ac");
                return sb.toString();
        }

                                             
        public static boolean isAllowedCharacter(char c) {
                return allowedCharacters.indexOf(c) >= 0;
        }
}
