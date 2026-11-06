package com.shatteredpixel.shatteredpixeldungeon.custom.messages;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.DeviceCompat;

public class M {
    public static String L(Class<?> c, String k, Object...args){
        String s = Messages.get(c, k, args);
        if(s.contains("!!!NO TEXT FOUND!!!")){
            // 缺 key 时不要把 "m:类名.key" 这种调试串直接显示给玩家：
            // 退回 key 的最后一段，并在 debug 构建里留下可检索的告警。
            String key = k;
            int lastPoint = k.lastIndexOf('.');
            if (lastPoint >= 0 && lastPoint < k.length() - 1){
                key = k.substring(lastPoint + 1);
            }
            if (DeviceCompat.isDebug()){
                DeviceCompat.log("Messages",
                        "Missing custom text: " + (c == null ? "" : c.getSimpleName() + ".") + k);
            }
            return key;
        }
        return s;
    }

    public static String L(Object o, String k, Object...args){
        return L(o.getClass(), k, args);
    }

    public static String L(String key, Object...args){
        return L(null, key, args);
    }

    public static String C(String string) {return Messages.capitalize(string);}
    public static String CL(Class<?> c, String k, Object...args){return C(L(c,k,args));}
    public static String CL(Object o, String k, Object...args){return C(L(o, k, args));}
    public static String CL(String key, Object...args){return C(L(key, args));}

    public static String T(String string){return Messages.titleCase(string);}
    public static String TL(Class<?> c, String k, Object...args){return T(L(c,k,args));}
    public static String TL(Object o, String k, Object...args){return T(L(o, k, args));}
    public static String TL(String key, Object...args){return T(L(key, args));}

    public static String NNL(Class<?> c, String k, Object...args){return "\n\n"+L(c, k, args);}

    public static String F(String format, Object...args){return Messages.format(format, args);}
}
