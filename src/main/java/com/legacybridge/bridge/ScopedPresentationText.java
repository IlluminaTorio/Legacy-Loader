package com.legacybridge.bridge;
import java.util.*;
import java.util.function.BiFunction;
import java.util.regex.*;

final class ScopedPresentationText {
    static final String P="legacybridge.hardcoded.";
    static final String T="net/danygames2014/tropicraft/item/ColorClonerItem";
    static final String F="io/github/sayuzaur/foodies/item/";
    static final String S=F+"food/Sandwich";
    static final String[] FILLINGS={"air","meat and veggies","meat and cheese","meat and egg","fish and veggies","fish and cheese","fish and egg","fish and meat","cheese and veggies","cheese and egg","veggies and egg"};
    static record Match(String key,String fallback,String[] args){
        String render(BiFunction<String,String,String> lookup){
            String template=lookup.apply(P+key,fallback);
            try {
                Object[] typed=Arrays.copyOf(args,args.length,Object[].class);
                int j=0;
                Matcher m=Pattern.compile("%[ds]").matcher(template);
                while(m.find()&&j<typed.length){
                    if(m.group().equals("%d"))typed[j]=Integer.valueOf(args[j]);
                    j++;
                }
                return String.format(Locale.ROOT,template,typed);
            } catch(RuntimeException e) {
                Object[] typed=new Object[args.length];
                int j=0;
                Matcher m=Pattern.compile("%[ds]").matcher(fallback);
                while(m.find()&&j<typed.length){typed[j]=m.group().equals("%d")?Integer.valueOf(args[j]):args[j];j++;}
                return String.format(Locale.ROOT,fallback,typed);
            }
        }
    }
    static Match exact(String key,String en,String ... args){return new Match(key,en,args);}
    static Pattern COLOR=Pattern.compile("^Current Color: (-?\\d+)$");
    static Pattern NEAR=Pattern.compile("^Nearest biome location at: §a(-?\\d+) (-?\\d+)§r \\(§b(\\d+)§r blocks away\\)$");
    static Pattern WEATHER=Pattern.compile("^Weather set to §a([a-zA-Z_]+)§r$");
    static String[] tooltip(String owner,String[] original,BiFunction<String,String,String> lookup) {
        if(original==null||original.length<2||original.length>64)return original;
        if(!Set.of(T,F+"Bottle",F+"crops/MysterySeeds",S).contains(owner))return original;
        String[] result=original.clone();
        for(int i=1;i<result.length;i++) {
            String s=result[i]; if(s==null)continue;
            Match match=null;
            if(owner.equals(T)){
                Matcher m=COLOR.matcher(s);
                if(m.matches())match=exact("tropicraft.color.color","Current Color: %d",m.group(1));
                else if(s.equals("§7Shift + RMB to save color. "))match=exact("tropicraft.color.save",s);
                else if(s.equals("§7RMB to apply color. "))match=exact("tropicraft.color.apply",s);
                else if(s.equals("§7Shift + LMB to randomize color."))match=exact("tropicraft.color.random",s);
            } else if(owner.equals(F+"Bottle")){
                if(s.equals("§7Unused, left for compatibility."))match=exact("foodies.bottle.unused",s);
                else if(s.equals("§7Can be converted into jars."))match=exact("foodies.bottle.jars",s);
            } else if(owner.equals(F+"crops/MysterySeeds")&&s.equals("§7Can grow into any overworld vegetable")){
                match=exact("foodies.seeds",s);
            } else if(owner.equals(S)){
                for(int j=0;j<FILLINGS.length;j++)if(s.equals("§7with "+FILLINGS[j]))match=exact("foodies.sandwich."+j,s);
            }
            if(match!=null)result[i]=match.render(lookup);
        }
        return result;
    }

    static Match bnb(String line) {
        return switch(line){
            case "No biome found nearby" -> exact("bnb.not_found",line);
            case "§6List of available commands:§r" -> exact("bnb.help_header",line);
            case "Invalid weather type" -> exact("bnb.weather_invalid",line);
            case "Weather length should be an integer number" -> exact("bnb.weather_length",line);
            case "Unknown command, use /bnb help" -> exact("bnb.unknown",line);
            case "to get list of available commands" -> exact("bnb.unknown_tail",line);
            default -> {
                Matcher n=NEAR.matcher(line);
                if(n.matches())yield exact("bnb.nearest","Nearest biome location at: §a%d %d§r (§b%d§r blocks away)",n.group(1),n.group(2),n.group(3));
                Matcher w=WEATHER.matcher(line);
                if(w.matches())yield exact("bnb.weather_set","Weather set to §a%s§r",w.group(1));
                for(String cmd:new String[]{"biome <biome_name>","weather <weather_type> §8[length]§r","help"}){
                    if(line.equals("Usage: /bnb "+cmd))yield exact("bnb.usage","Usage: /bnb %s",cmd);
                }
                yield null;
            }
        };
    }
}
