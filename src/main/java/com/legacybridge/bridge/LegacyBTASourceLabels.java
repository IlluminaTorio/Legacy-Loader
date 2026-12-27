package com.legacybridge.bridge;
import java.util.*;
import java.util.regex.Pattern;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.metadata.version.VersionPredicate;


final class LegacyBTASourceLabels {
    private static final Pattern VERSION_TOKEN=Pattern.compile("(?<![A-Za-z0-9._+\\-])(1\\.7\\.7\\.0|7\\.[123])(?:_\\d+|\\.\\d+)?(?![A-Za-z0-9])");
    private static final Pattern TAG=Pattern.compile("[-+](1\\.7\\.7\\.0|7\\.[123])(?:_\\d+|\\.\\d+)?(?:-pre[0-9a-z]+)?$");
    private static final Pattern BETA=Pattern.compile("(?i)(?:beta[.-]7[.-]3|(?:^|[^0-9.])(?:b)?1\\.7\\.3(?:$|[^0-9.]))");
    private static final Map<String,List<String>> REPRESENTATIVES=Map.of(
        "1.7.7.0",List.of("1.7.7.0","1.7.7.0_01","1.7.7.0_02"),
        "7.1",List.of("7.1","7.1.0","7.1-beta.1","7.1-beta.2","7.1-beta.2a","7.1_01"),
        "7.2",List.of("7.2","7.2.0","7.2-beta","7.2-beta.1","7.2-beta.2","7.2_01","7.2_02"),
        "7.3",List.of("7.3","7.3.0","7.3_01","7.3_02","7.3_03","7.3_04"));
    private record Pin(Set<String> explicit,Set<String> matched,boolean nativeAccepted,boolean valid){}
    private static Pin pin(Object raw){
        var specs=new ArrayList<String>();if(raw instanceof String s)specs.add(s);else if(raw instanceof List<?> list){for(Object x:list){if(!(x instanceof String s))return new Pin(Set.of(),Set.of(),false,false);specs.add(s);}}
        if(specs.isEmpty())return new Pin(Set.of(),Set.of(),false,false);
        Set<String> explicit=new LinkedHashSet<>(),matched=new LinkedHashSet<>();boolean nativeAccepted=false;
        try{for(String spec:specs){if(BETA.matcher(spec).find())return new Pin(Set.of(),Set.of(),false,false);var token=VERSION_TOKEN.matcher(spec);while(token.find())explicit.add(token.group(1));var predicate=VersionPredicate.parse(spec);nativeAccepted|=predicate.test(Version.parse("8.0.1"));for(var row:REPRESENTATIVES.entrySet())for(String v:row.getValue())if(predicate.test(Version.parse(v))){matched.add(row.getKey());break;}}
        }catch(Exception invalid){return new Pin(Set.of(),Set.of(),false,false);}
        return new Pin(explicit,matched,nativeAccepted,true);
    }
    static String label(Object minecraftPin,String version,LegacyBTAEarlyGeneration.Evidence evidence,boolean rootClaim){
        Pin pin=pin(minecraftPin);String tag=null;if(version!=null){var m=TAG.matcher(version);if(m.find())tag=m.group(1);}
        if(evidence!=null&&evidence.present()){
            if(evidence.conflicting())return "BTA pre-7.3 (uncertain)";
            Set<String> candidates=new LinkedHashSet<>(evidence.candidates());


            Set<String> hint=new LinkedHashSet<>(pin.explicit());hint.retainAll(pin.matched());
            if(!pin.nativeAccepted()&&pin.valid()&&!hint.isEmpty()){
                Set<String> intersection=new LinkedHashSet<>(candidates);intersection.retainAll(hint);
                if(intersection.size()==1)return "BTA "+intersection.iterator().next();
                if(intersection.isEmpty())return "BTA pre-7.3 (uncertain)";
                candidates=intersection;
            }
            if(tag!=null&&candidates.contains(tag))return "BTA "+tag;
            if(candidates.size()==1)return "BTA "+candidates.iterator().next();
            return "BTA pre-7.3 ("+String.join(" / ",candidates)+")";
        }
        if(pin.valid()&&!pin.nativeAccepted()&&pin.explicit().size()==1){
            String v=pin.explicit().iterator().next();
            if(pin.matched().contains(v)&&(pin.matched().size()==1||v.equals(tag)))return "BTA "+v;
        }
        if(rootClaim&&tag!=null&&tag.equals("7.3"))return "BTA 7.3 (tagged)";
        return rootClaim?"Legacy BTA (7.3 bridge)":"Legacy BTA (source unknown)";
    }
}
