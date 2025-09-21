package brcomkassin.commons.utils;

import java.util.HashMap;
import java.util.Map;

public class FontConverter {

    private static final Map<Character, Character> MCUTILS_FONT = new HashMap<>();

    static {
        String normal = "abcdefghijklmnopqrstuvwxyz";
        String mcutils = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀѕᴛᴜᴠᴡxʏᴢ";

        for (int i = 0; i < normal.length(); i++) {
            MCUTILS_FONT.put(normal.charAt(i), mcutils.charAt(i));
            MCUTILS_FONT.put(Character.toUpperCase(normal.charAt(i)), mcutils.charAt(i));
        }
    }

    public static String toMCUtilsFont(String input) {
        StringBuilder builder = new StringBuilder();
        for (char c : input.toCharArray()) {
            if (MCUTILS_FONT.containsKey(Character.toLowerCase(c))) {
                builder.append(MCUTILS_FONT.get(Character.toLowerCase(c)));
            } else {
                builder.append(c);
            }
        }
        return builder.toString();
    }

}
