package com.legacybridge;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public final class LegacyForgeConfigMenu {
    private static final long LIMIT=2L*1024*1024;
    private static final int MAX_FILES=128,MAX_ROWS=2048;
    private static final Map<Path,FileInfo> files=new LinkedHashMap<>();
    private static final Pattern SECTION=Pattern.compile("([A-Za-z0-9.]+)\\s*\\{");
    private static final Pattern ENTRY=Pattern.compile("([ \\t]*)([A-Za-z0-9.]+)([ \\t]*=)(.*)");
    private LegacyForgeConfigMenu(){}
    private enum Kind { BOOLEAN,INT,DECIMAL,TEXT }
    private record Key(String category,String key){}
    private record Declaration(Kind kind,boolean explicit){}
    private static final class FileInfo {
        final Set<LegacyModContainer> owners=Collections.newSetFromMap(new IdentityHashMap<>());
        final Map<Key,Declaration> declared=new LinkedHashMap<>();
    }
    private record Raw(Key key,String value,int start,int end,String comment){}
    private record Document(String text,List<Raw> values){}
    public record Option(String file,String category,String key,String type,String value,String info,boolean editable,String reason){}
    public record ConfigFile(String file,String status){}
    public static Path allowedPath(Path requested){
        if(requested==null)return null;
        Path root=FabricPaths.gameDir().toAbsolutePath().normalize();
        Path p=(requested.isAbsolute()?requested:root.resolve(requested)).normalize();
        Path base=root.resolve("config");
        if(!(p.startsWith(base)&&!p.equals(base))&&!p.equals(root.resolve("buildcraft/config/buildcraft.cfg")))return null;
        if(!p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".cfg"))return null;
        if(p.startsWith(base.resolve("legacybridge"))||p.equals(base.resolve("ModLoader.cfg"))||p.equals(base.resolve("halplibe.cfg")))return null;
        for(Path x=p;x!=null&&x.startsWith(root);x=x.getParent())if(Files.isSymbolicLink(x))return null;
        if(Files.exists(p,LinkOption.NOFOLLOW_LINKS)&&!Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS))return null;
        return p;
    }

    public static synchronized void observed(Path path,LegacyModContainer owner){
        if(owner==null||path==null)return;
        Path p=allowedPath(path);if(p==null)return;
        FileInfo f=files.get(p);
        if(f==null){if(files.size()>=MAX_FILES)return;files.put(p,f=new FileInfo());}
        f.owners.add(owner);
    }
    public static synchronized void declared(Path path,LegacyModContainer owner,String category,String key,String def,String explicit){
        if(path==null||owner==null||key==null)return;
        observed(path,owner);FileInfo f=files.get(path);if(f==null||f.declared.size()>=MAX_ROWS)return;
        String cat=switch(category==null?"general":category){case "0"->"general";case "1"->"block";case "2"->"item";default->category==null?"general":category;};
        if(!Set.of("general","block","item").contains(cat))return;
        Kind kind;
        if("boolean".equals(explicit))kind=Kind.BOOLEAN;
        else if("int".equals(explicit))kind=Kind.INT;
        else if(def!=null&&(def.equalsIgnoreCase("true")||def.equalsIgnoreCase("false")))kind=Kind.BOOLEAN;
        else if(def!=null&&def.matches("[+-]?[0-9]{1,10}"))kind=Kind.INT;
        else if(def!=null&&def.matches("[+-]?[0-9]{1,12}\\.[0-9]{1,12}"))kind=Kind.DECIMAL;
        else kind=Kind.TEXT;
        Key k=new Key(cat,key);Declaration prior=f.declared.get(k),next=new Declaration(kind,explicit!=null);
        if(prior==null||(!prior.explicit&&next.explicit))f.declared.put(k,next);
        else if(prior.kind!=next.kind&&prior.explicit==next.explicit)f.declared.put(k,new Declaration(Kind.TEXT,true));
    }
    private static LegacyModContainer owner(String id){
        LegacyModContainer found=null;for(var c:LegacyModManager.loaded())if(c.id.equals(id)){if(found!=null)return null;found=c;}return found;
    }
    private static String label(Path p){return FabricPaths.gameDir().toAbsolutePath().normalize().relativize(p).toString().replace('\\','/');}
    private static Document read(Path p)throws IOException{
        if(!p.equals(allowedPath(p))||!Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)||Files.size(p)>LIMIT)throw new IOException("Original config unavailable or too large");
        byte[] bytes;
        try(var in=Files.newInputStream(p,LinkOption.NOFOLLOW_LINKS)){bytes=in.readNBytes((int)LIMIT+1);}
        if(bytes.length>LIMIT)throw new IOException("Original config exceeds 2 MiB");
        String text=new String(bytes,StandardCharsets.ISO_8859_1);ArrayList<Raw> values=new ArrayList<>();Set<Key> seen=new HashSet<>();String category=null,comment="";
        int offset=0;
        while(offset<text.length()){
            int end=offset;while(end<text.length()&&text.charAt(end)!='\r'&&text.charAt(end)!='\n')end++;
            String raw=text.substring(offset,end),line=raw.trim();int next=end;if(next<text.length()&&text.charAt(next)=='\r')next++;if(next<text.length()&&text.charAt(next)=='\n')next++;
            if(line.isEmpty())comment="";
            else if(line.startsWith("#"))comment=line.substring(1).trim();
            else if(line.equals("}")){if(category==null)throw new IOException("Invalid Forge section");category=null;comment="";}
            else{Matcher sec=SECTION.matcher(line);if(sec.matches()){if(category!=null||!Set.of("general","block","item").contains(sec.group(1)))throw new IOException("Unsupported Forge section");category=sec.group(1);comment="";}
                else{Matcher e=ENTRY.matcher(raw);if(category==null||!e.matches())throw new IOException("Unsupported Forge property line");Key key=new Key(category,e.group(2));
                    if(!seen.add(key)||values.size()>=MAX_ROWS)throw new IOException("Duplicate or too many original properties");

                    values.add(new Raw(key,e.group(4),offset+e.start(4),offset+e.end(4),comment));comment="";
                }}
            offset=next;
        }
        if(category!=null)throw new IOException("Unclosed Forge section");return new Document(text,List.copyOf(values));
    }
    private static boolean sensitive(String key){String k=key.toLowerCase(Locale.ROOT);return k.contains("password")||k.contains("secret")||k.contains("token")||k.contains("apikey")||k.contains("api.key")||k.contains("username")||k.contains("path")||k.contains("directory")||k.contains("folder")||k.contains("address")||k.contains("url");}
    private static boolean identity(Key k,String value){String s=k.key.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]","");return (!k.category.equals("general")&&value.matches("[+-]?[0-9]+"))||s.equals("id")||s.endsWith("id")||s.startsWith("id")||s.startsWith("blockid")||s.startsWith("itemid")||s.startsWith("entityid")||s.startsWith("biomeid")||s.startsWith("dimensionid");}
    private static Option option(Path path,FileInfo info,Raw r){
        Declaration d=info.declared.get(r.key);Kind k=d==null?Kind.TEXT:d.kind;boolean hide=sensitive(r.key.key);
        boolean id=identity(r.key,r.value),edit=!hide&&!id&&r.key.category.equals("general")&&d!=null&&k!=Kind.TEXT&&valid(k,r.value);
        String reason=id?"Registry IDs are read-only to protect worlds":hide?"Private / manual file":edit?"Restart required":"Original format - manual file";
        String display=hide?"[private setting]":id||k!=Kind.TEXT?r.value:"[text setting]";
        return new Option(label(path),r.key.category,r.key.key,k.name().toLowerCase(Locale.ROOT),display,hide?"":r.comment,edit,reason);
    }
    private static boolean valid(Kind k,String v){
        if(v==null||v.length()>64)return false;
        try{return switch(k){case BOOLEAN->v.equalsIgnoreCase("true")||v.equalsIgnoreCase("false");case INT->{if(!v.matches("[+-]?[0-9]{1,10}"))yield false;Integer.parseInt(v);yield true;}case DECIMAL->{if(!v.matches("[+-]?[0-9]{1,12}(?:\\.[0-9]{1,12})?"))yield false;yield Double.isFinite(Double.parseDouble(v));}case TEXT->false;};}catch(NumberFormatException ex){return false;}
    }
    public static synchronized List<ConfigFile> configFiles(String id){
        LegacyModContainer owner=owner(id);if(owner==null)return List.of();List<ConfigFile> result=new ArrayList<>();
        for(var e:files.entrySet())if(e.getValue().owners.contains(owner)){Path p=e.getKey();if(!p.equals(allowedPath(p))||!Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS))continue;String status;try{read(p);status="Original Forge config";}catch(IOException ex){status="Manual file - unsupported format";}result.add(new ConfigFile(label(p),status));}
        return List.copyOf(result);
    }
    public static synchronized List<Option> options(String id){
        LegacyModContainer owner=owner(id);if(owner==null)return List.of();List<Option> result=new ArrayList<>();
        for(var e:files.entrySet())if(e.getValue().owners.contains(owner))try{for(Raw raw:read(e.getKey()).values)result.add(option(e.getKey(),e.getValue(),raw));}catch(IOException ignored){}
        result.sort(Comparator.comparing(Option::category,Comparator.comparingInt(c->c.equals("general")?0:c.equals("block")?1:2)).thenComparing(Option::file).thenComparing(Option::key));
        return List.copyOf(result);
    }
    private static Path owned(String id,String file)throws IOException{
        LegacyModContainer c=owner(id);if(c!=null)for(var e:files.entrySet())if(e.getValue().owners.contains(c)&&label(e.getKey()).equals(file)&&e.getKey().equals(allowedPath(e.getKey()))&&Files.isRegularFile(e.getKey(),LinkOption.NOFOLLOW_LINKS))return e.getKey();
        throw new IOException("Unknown original configuration file");
    }
    public static synchronized Path openFile(String id,String file)throws IOException{return owned(id,file);}
    public static synchronized void save(String id,Option expected,String replacement)throws IOException{
        Path p=owned(id,expected.file);FileInfo f=files.get(p);Document d=read(p);
        Raw r=d.values.stream().filter(x->x.key.category.equals(expected.category)&&x.key.key.equals(expected.key)).findFirst().orElseThrow(()->new IOException("Original option no longer exists"));
        Option current=option(p,f,r);if(!current.editable||!current.equals(expected))throw new IOException("Option changed or is read-only. Reopen the original settings.");
        Declaration declaration=f.declared.get(r.key);if(!valid(declaration.kind,replacement))throw new IOException("Invalid "+current.type+" value");
        if(declaration.kind==Kind.BOOLEAN)replacement=replacement.toLowerCase(Locale.ROOT);
        String updated=d.text.substring(0,r.start)+replacement+d.text.substring(r.end);
        if(updated.equals(d.text))return;
        Path backup=p.resolveSibling(p.getFileName()+".ll-menu.bak");
        if(Files.exists(backup,LinkOption.NOFOLLOW_LINKS)&&!Files.isRegularFile(backup,LinkOption.NOFOLLOW_LINKS))throw new IOException("Backup file is not a regular file");
        Path tmp=Files.createTempFile(p.getParent(),".ll-forge-menu-",".tmp"),bakTmp=Files.createTempFile(p.getParent(),".ll-forge-backup-",".tmp");
        try{
            Files.writeString(tmp,updated,StandardCharsets.ISO_8859_1);Files.writeString(bakTmp,d.text,StandardCharsets.ISO_8859_1);
            if(!read(p).text.equals(d.text)||!p.equals(allowedPath(p)))throw new IOException("Original config changed while editing");
            Files.move(bakTmp,backup,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
            Files.move(tmp,p,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
        }finally{Files.deleteIfExists(tmp);Files.deleteIfExists(bakTmp);}
    }
}
