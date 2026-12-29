package com.legacybridge.client;

import com.legacybridge.*;
import com.legacybridge.bridge.LegacyBTA73Bridge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.util.helper.FileOpener;
import org.lwjgl.input.Keyboard;
import java.io.*;
import java.nio.file.*;
import java.util.*;




public final class LegacyLoaderMenuScreen extends Screen {
    public static final int TITLE_BUTTON_ID=0x4c4c;
    private static final int TEXT=0xffffff,MUTED=0xaaaaaa,ACCENT=0xdddddd,GOLD=0xffd68c,
        GOOD=0xaacb8b,WARN=0xe6c28a,BAD=0xe58c8c;
    private enum Tab { OVERVIEW("Overview"), MODS("Mods"), PATCHES("Patches"), SETTINGS("Settings"), REPORTS("Reports"); final String label; Tab(String label){this.label=label;} }
    private enum Detail { INFO, ENTRIES, CONFIG, PATCH, ISSUES }
    private record Row(String name,String sub,String status,int color,Runnable action,String actionLabel){}
    private record ModRow(String id,String name,String version,String status,String kind,LegacyModContainer source){}
    private final List<ModRow> mods;
    private final List<LegacyExternalPatches.PatchStatus> patches;
    private final List<String> reports;
    private final Map<String,Integer> registeredBlocks=new HashMap<>(),registeredItems=new HashMap<>();
    private final int blockCount,itemCount;
    private Tab tab=Tab.OVERVIEW;
    private Detail detail=Detail.INFO;
    private ModRow selected;
    private LegacyExternalPatches.PatchStatus selectedPatch;
    private LegacyModProperties.MenuOption editor;
    private LegacyForgeConfigMenu.Option forgeEditor;
    private LegacyGcapiConfigMenu.Option gcapiEditor;
    private Runnable confirmation;
    private String confirmText="",notice="",query="";
    private boolean noticeError,showForgeReadOnly;
    private int filter,page,pages,left,top,panel,bottom,body,footer,serial;
    private int listY,rowH=30;
    private TextFieldElement input;
    private final List<Row> visibleRows=new ArrayList<>();
    private final List<String> bodyLines=new ArrayList<>();
    private final List<LegacyMenuPreferences.Option> settingRows=new ArrayList<>();
    private static final String[] FILTERS={"All","Loaded","Partial","Issues","Old BTA"};

    public LegacyLoaderMenuScreen(Screen parent){
        super(parent);ArrayList<ModRow> rows=new ArrayList<>();Set<String> seen=new HashSet<>();
        for(LegacyModContainer c:List.copyOf(LegacyModManager.loaded())){
            rows.add(new ModRow(c.id,name(c),c.version,c.status,c.kind,c));seen.add(c.id);
        }
        for(String id:LegacyBTA73Bridge.active73Namespaces())if(!seen.contains(id)){
            var info=LegacyBTA73Bridge.sourceInfo(id);rows.add(new ModRow(id,safe(info.name()),safe(info.version()),"bridged",safe(info.generation()),null));
        }
        rows.sort(Comparator.comparing(ModRow::name,String.CASE_INSENSITIVE_ORDER).thenComparing(ModRow::id));mods=List.copyOf(rows);
        ArrayList<LegacyExternalPatches.PatchStatus> ps=new ArrayList<>(LegacyExternalPatches.menuStatuses());ps.sort(Comparator.comparing(LegacyExternalPatches.PatchStatus::status).thenComparing(LegacyExternalPatches.PatchStatus::id,String.CASE_INSENSITIVE_ORDER));patches=List.copyOf(ps);
        int blocks=0,items=0;for(var p:LegacyContentRegistry.blocks())if(p.registered){blocks++;registeredBlocks.merge(p.modId,1,Integer::sum);}for(var p:LegacyContentRegistry.items())if(p.registered){items++;registeredItems.merge(p.modId,1,Integer::sum);}blockCount=blocks;itemCount=items;
        reports=reportSnapshot();
    }
    private static String name(LegacyModContainer c){return com.legacybridge.LegacyModPresentation.name(c);}

    private void openFolder(String fixed){try{Path base=FabricPaths.gameDir();Path dir=base.resolve(fixed);if(!Files.isDirectory(dir,LinkOption.NOFOLLOW_LINKS)){setNotice("Folder is not available in this instance.",true);return;}FileOpener.open(dir.toFile());}catch(RuntimeException ex){setNotice("Could not open folder.",true);}}
    private static String safe(String value){
        if(value==null)return "";String s=value;
        try{s=s.replace(FabricPaths.gameDir().toString(),"[game directory]");String home=System.getProperty("user.home");if(home!=null&&!home.isBlank())s=s.replace(home,"[home]");}catch(RuntimeException ignored){}
        s=s.replaceAll("(?i)(password|token|secret|api[_-]?key)\\s*[:=]\\s*[^\\s,;]+","$1=[redacted]");
        s=s.replaceAll("[\\r\\n\\t]"," ").replaceAll("§.","").replaceAll("[\\p{Cntrl}]","");return s.length()>600?s.substring(0,597)+"...":s;
    }
    private List<String> reportSnapshot(){
        ArrayList<String> r=new ArrayList<>();String blocker=LegacyIdMap.worldLoadBlocker();
        if(blocker!=null&&!blocker.isBlank())r.add("World-load protection: "+safe(blocker));
        for(String w:LegacyLoadWarnings.messages()){r.add("Dependency: "+safe(w));if(r.size()>=256)break;}
        for(ModRow m:mods){if(m.source==null)continue;var c=m.source;
            if(c.error!=null&&c.failures.isEmpty())r.add(m.name+": "+safe(c.error));
            c.failures.forEach((stage,message)->{if(r.size()<256)r.add(m.name+" / "+safe(stage)+": "+safe(message));});
            c.skipped.forEach((stage,message)->{if(r.size()<256)r.add(m.name+" / "+safe(stage)+": "+safe(message));});if(r.size()>=256)break;
        }
        for(var p:patches)if(!p.status().equals("Active")&&r.size()<256)r.add("Patch "+safe(p.id())+": "+safe(p.status())+" - "+safe(p.reason()));
        return List.copyOf(r);
    }
    private int count(String status){return (int)mods.stream().filter(m->status.equals(m.status)).count();}
    private static boolean issue(ModRow m){return !Set.of("loaded","partial","bridged","library","disabled","skipped").contains(m.status)||(m.source!=null&&m.source.error!=null&&!m.status.equals("partial"));}
    private int issues(){return (int)mods.stream().filter(LegacyLoaderMenuScreen::issue).count();}
    private int activePatches(){return (int)patches.stream().filter(p->p.status().equals("Active")).count();}
    @Override public void init(){super.init();panel=Math.max(150,Math.min(400,width-12));left=(width-panel)/2;
        top=0;bottom=height;body=height<210?30:37;footer=height-25;input=null;layout();}
    private void switchTab(Tab next){tab=next;selected=null;selectedPatch=null;editor=null;forgeEditor=null;gcapiEditor=null;confirmation=null;query="";filter=0;page=0;input=null;notice="";layout();}
    private void setNotice(String message,boolean error){notice=safe(message);noticeError=error;}
    private void refresh(String message){setNotice(message,false);layout();}
    private void failure(Exception ex){setNotice(ex.getMessage()==null?"Could not save setting.":ex.getMessage(),true);layout();}
    private void back(){if(confirmation!=null){confirmation=null;layout();return;}if(editor!=null){editor=null;forgeEditor=null;gcapiEditor=null;input=null;layout();return;}
        if(selected!=null){if(detail!=Detail.INFO){detail=Detail.INFO;page=0;layout();}else{selected=null;page=0;input=null;layout();}return;}
        if(selectedPatch!=null){selectedPatch=null;page=0;input=null;layout();return;}if(tab!=Tab.OVERVIEW){switchTab(Tab.OVERVIEW);return;}mc.displayScreen(getParentScreen());}
    private void select(ModRow m){selected=m;detail=Detail.INFO;query="";page=0;input=null;layout();}
    private void detail(Detail d){detail=d;query="";page=0;input=null;showForgeReadOnly=false;layout();}
    private void changePage(int delta){int next=Math.max(0,Math.min(pages-1,page+delta));if(next!=page){page=next;layout();}}
    private ButtonElement button(int x,int y,int w,int h,String label,Runnable action){return add(new ButtonElement(serial++,x,y,Math.max(1,w),h,fit(label,Math.max(1,w-8))).setListener(ignored->action.run()));}
    private void layout(){
        buttons.clear();visibleRows.clear();bodyLines.clear();settingRows.clear();serial=100;pages=1;listY=body;rowH=30;
        if(confirmation!=null||editor!=null){modalButtons();return;}
        if(selected!=null)modDetail();else if(selectedPatch!=null)patchDetail();else switch(tab){case OVERVIEW->overview();case MODS->modList();case PATCHES->patchList();case SETTINGS->settings();case REPORTS->reportsPage();}
        int y=footer;if(tab==Tab.OVERVIEW&&selected==null&&selectedPatch==null){button(width/2-100,y,200,20,"Done",this::back);return;}
        ButtonElement prev=button(left+7,y,28,20,"<",()->changePage(-1));prev.enabled=page>0;ButtonElement next=button(left+38,y,28,20,">",()->changePage(1));next.enabled=page+1<pages;
        button(left+panel-87,y,80,20,"Back",this::back);
    }
    private void topSearch(int rightWidth){topSearchAt(body,rightWidth);}
    private void topSearchAt(int y,int rightWidth){
        int x=left+8,w=panel-24-rightWidth;if(input==null||input.width!=w||input.yPosition!=y){input=new TextFieldElement(this,fontRenderer,x,y,w,18,query,"Search...");input.setMaxStringLength(96);input.setTextChangeListener(t->{query=t.getText();page=0;layout();});}
        listY=y+23;
    }
    private boolean match(String haystack){return query.isBlank()||haystack.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT));}
    private boolean filter(ModRow m){return switch(filter){case 1->m.status.equals("loaded");case 2->m.status.equals("partial");case 3->issue(m);case 4->m.status.equals("bridged");default->true;};}
    private static String statusText(String s){return switch(s){case "loaded"->"Loaded";case "partial"->"Partial";case "bridged"->"Bridged";case "failed"->"Failed";case "unsupported"->"Unsupported";case "disabled"->"Disabled";case "library"->"Library";case "skipped"->"Skipped";default->s==null?"Unknown":s;};}
    private static int statusColor(String s){return switch(s){case "loaded","Active","bridged"->GOOD;case "partial","Inactive"->WARN;case "disabled","library","skipped"->MUTED;default->BAD;};}
    private void rows(List<Row> all,int heightPer){rowH=heightPer;int per=Math.max(1,(footer-listY-4)/rowH);pages=Math.max(1,(all.size()+per-1)/per);page=Math.max(0,Math.min(page,pages-1));
        for(int i=page*per;i<Math.min(all.size(),(page+1)*per);i++){Row row=all.get(i);int y=listY+(i%per)*rowH;visibleRows.add(row);if(row.action!=null)button(left+panel-61,y+3,52,20,row.actionLabel,row.action);}}
    private void lines(List<String> all,int y){listY=y;rowH=12;int n=Math.max(1,(footer-listY-3)/12);List<String> wrapped=new ArrayList<>();for(String line:all){String rest=safe(line);while(!rest.isEmpty()&&fontRenderer.stringWidth(rest)>panel-22){int end=rest.length();while(end>1&&fontRenderer.stringWidth(rest.substring(0,end))>panel-22)end--;int space=rest.lastIndexOf(' ',end);if(space>0)end=space;wrapped.add(rest.substring(0,end));rest=rest.substring(end).stripLeading();if(wrapped.size()>1024)break;}wrapped.add(rest);}
        pages=Math.max(1,(wrapped.size()+n-1)/n);page=Math.max(0,Math.min(page,pages-1));bodyLines.addAll(wrapped.subList(Math.min(page*n,wrapped.size()),Math.min((page+1)*n,wrapped.size())));}
    private void overview(){input=null;page=0;pages=1;int by=body+51;int w=Math.min(150,(panel-18)/2);int x=width/2-w-2;
        button(x,by,w,20,"Mods",()->switchTab(Tab.MODS));button(width/2+2,by,w,20,"Patches",()->switchTab(Tab.PATCHES));
        button(x,by+24,w,20,"Settings",()->switchTab(Tab.SETTINGS));button(width/2+2,by+24,w,20,"Reports",()->switchTab(Tab.REPORTS));
    }
    private void modList(){topSearch(72);button(left+panel-78,body,70,18,FILTERS[filter],()->{filter=(filter+1)%FILTERS.length;page=0;layout();});
        List<Row> rr=new ArrayList<>();for(ModRow m:mods)if(filter(m)&&match(m.name+" "+m.id+" "+m.kind+" "+m.version+" "+m.status+" "+(m.source==null?"":m.source.jarName)))rr.add(new Row(m.name,m.id+" | "+m.kind+" | "+m.version,statusText(m.status),statusColor(m.status),()->select(m),"View"));rows(rr,29);
        if(rr.isEmpty())bodyLines.add(mods.isEmpty()?"No legacy archives detected. Add supported mods in mods/ and restart.":"No matching mods.");}
    private void modDetail(){
        if(detail!=Detail.CONFIG&&detail!=Detail.PATCH)input=null;listY=body;
        if(detail==Detail.INFO){int w=Math.min(150,(panel-18)/2),x=width/2-w-2,y=body;
            button(x,y,w,20,"Entries",()->detail(Detail.ENTRIES)).enabled=selected.source!=null;
            button(width/2+2,y,w,20,"Options",()->detail(Detail.CONFIG)).enabled=selected.source!=null;
            button(x,y+24,w,20,"Patch",()->detail(Detail.PATCH)).enabled=selected.source!=null;
            button(width/2+2,y+24,w,20,"Issues",()->detail(Detail.ISSUES)).enabled=selected.source!=null;
            listY=body+50;
        }
        LegacyModContainer c=selected.source;try{switch(detail){
            case INFO->{ArrayList<String> l=new ArrayList<>();l.add(selected.name);l.add("ID: "+selected.id+"   |   "+statusText(selected.status));l.add("Type: "+selected.kind+"   |   Version: "+selected.version);
                if(c!=null){l.add("Archive: "+c.jarName);l.add("Registered LL records: "+registeredBlocks.getOrDefault(c.id,0)+" blocks / "+registeredItems.getOrDefault(c.id,0)+" items");l.add("Instantiated entrypoints: "+c.entryClasses.size()+"   |   Errors: "+c.failures.size());var cfg=LegacyConfigManager.patchFor(c.id,c.jar,c.parentJar);l.add("Presentation patch: "+(cfg.source==null?"None / generated defaults":cfg.source)+" ("+cfg.entries.size()+" entries)");l.add("Built-in descriptions: "+(LegacyConfigManager.hasBuiltinDescriptions(c.id)?"Available":"No"));l.add("Armor wear scaling: "+(Boolean.FALSE.equals(cfg.meta.wearProtection)?"Disabled":"Enabled")+" (original patch config)");l.add("Standalone patches active: "+LegacyExternalPatches.activePatchIds(c.id).size());}
                else l.add("This namespace was claimed by the 7.3 bridge. See startup report for details.");lines(l,listY);}
            case ENTRIES->{ArrayList<Row> all=new ArrayList<>();for(var e:LegacyModProperties.menuEntries(c.id)){String label=e.nextEnabled()?"On next launch":"Off next launch";all.add(new Row(e.name(),"Entry point - not unloaded live",label,e.nextEnabled()?GOOD:WARN,()->{confirmText=(e.nextEnabled()?"Disable ":"Enable ")+e.name()+" on next launch? Back up worlds before changing mods.";confirmation=()->{try{LegacyModProperties.menuSetEntry(c.id,e.name(),!e.nextEnabled());refresh("Saved for next launch; running mods unchanged.");}catch(Exception ex){failure(ex);}};layout();},e.nextEnabled()?"Off":"On"));}rows(all,29);if(all.isEmpty())bodyLines.add("No configurable ModLoader entrypoints.");}
            case CONFIG->{topSearchAt(listY,0);ArrayList<Row> all=new ArrayList<>();for(var o:LegacyModProperties.menuOptions(c.id)){if(!match(o.key()+" "+o.type()+" "+o.reason()+" "+o.info()))continue;Runnable action=o.editable()?()->{if(o.type().equalsIgnoreCase("boolean")){try{boolean on=o.value().equalsIgnoreCase("true")||o.value().equalsIgnoreCase("on")||o.value().equals("1");LegacyModProperties.menuSaveOption(c.id,o.entry(),o.key(),Boolean.toString(!on));refresh("Saved for next launch.");}catch(Exception ex){failure(ex);}}else{forgeEditor=null;gcapiEditor=null;editor=o;input=null;layout();}}:null;all.add(new Row(o.key(),o.value()+" | "+o.reason(),o.editable()?"Restart":"Manual",o.editable()?GOLD:MUTED,action,o.type().equalsIgnoreCase("boolean")?"Toggle":"Edit"));}var forgeFiles=LegacyForgeConfigMenu.configFiles(c.id);var forgeOptions=LegacyForgeConfigMenu.options(c.id);
                for(var file:forgeFiles)if(match(file.file()+" "+file.status())){
                    long editCount=forgeOptions.stream().filter(o->o.file().equals(file.file())&&o.editable()).count();
                    long total=forgeOptions.stream().filter(o->o.file().equals(file.file())).count();
                    String sub=file.status()+" | "+editCount+" editable / "+total+" total";
                    if(editCount==0&&total>0)sub="No editable gameplay settings; "+total+" protected / manual entries";
                    all.add(new Row(file.file(),sub,"File",MUTED,()->{try{FileOpener.open(LegacyForgeConfigMenu.openFile(c.id,file.file()).toFile());setNotice("Original config changes apply after restart.",false);}catch(Exception ex){failure(ex);}},"Open"));
                }
                for(var o:forgeOptions){if(!o.editable()&&!showForgeReadOnly&&query.isBlank())continue;if(!match(o.file()+" "+o.category()+" "+o.key()+" "+o.type()+" "+o.info()+" "+o.reason()))continue;
                    Runnable action=o.editable()?()->{
                        if(o.type().equals("boolean")){try{LegacyForgeConfigMenu.save(c.id,o,Boolean.toString(!Boolean.parseBoolean(o.value())));refresh("Saved for next launch; backup created.");}catch(Exception ex){failure(ex);}}
                        else{gcapiEditor=null;forgeEditor=o;editor=new LegacyModProperties.MenuOption(o.file(),o.key(),o.type(),o.value(),o.info(),true,o.reason(),Double.NEGATIVE_INFINITY,Double.POSITIVE_INFINITY);input=null;layout();}
                    }:null;
                    all.add(new Row(o.category()+" / "+o.key(),o.value()+" | "+(o.editable()&&!o.info().isBlank()?o.info():o.reason()),o.editable()?"Restart":"Read-only",o.editable()?GOLD:MUTED,action,o.type().equals("boolean")?"Toggle":"Edit"));
                }
                for(var o:LegacyGcapiConfigMenu.options(c.id)){
                    if(!match(o.file()+" "+o.path()+" "+o.type()+" "+o.info()+" "+o.reason()))continue;
                    Runnable action=o.editable()?()->{
                        if(o.type().equals("boolean")||o.type().equals("enum")){try{
                            String next=o.type().equals("boolean")?Boolean.toString(!Boolean.parseBoolean(o.value())):o.choices().get((o.choices().indexOf(o.value())+1)%o.choices().size());
                            LegacyGcapiConfigMenu.save(c.id,o,next);refresh("Saved; restart required. Backup created.");
                        }catch(Exception ex){failure(ex);}}else{forgeEditor=null;gcapiEditor=o;editor=new LegacyModProperties.MenuOption(o.file(),o.path(),o.type(),o.value(),o.info(),true,o.reason(),o.min(),o.max());input=null;layout();}
                    }:null;
                    boolean gcapi12=LegacyGcapiConfigMenu.isOriginalGcapi12(o);
                    all.add(new Row(gcapi12?"GCAPI / "+o.info():"GCAPI3 / "+o.path(),o.value()+" | "+(gcapi12?o.reason():o.editable()&&!o.info().isBlank()?o.info():o.reason()),o.editable()?"Restart":"Read-only",o.editable()?GOLD:MUTED,action,o.type().equals("boolean")?"Toggle":o.type().equals("enum")?"Cycle":"Edit"));
                }
                long manualCount=forgeOptions.stream().filter(o->!o.editable()).count();
                if(query.isBlank()&&manualCount>0){Row browse=new Row("Protected / manual entries",manualCount+" original values; search also finds them","Read-only",MUTED,()->{showForgeReadOnly=!showForgeReadOnly;page=0;layout();},showForgeReadOnly?"Hide":"Show");
                    if(showForgeReadOnly)all.add(0,browse);else all.add(browse);}
                rows(all,30);if(all.isEmpty())bodyLines.add(query.isBlank()?"No discovered original scalar settings. See config/ for custom formats.":"No matching original settings.");}
            case PATCH->{int sy=listY;topSearchAt(sy,105);button(left+panel-111,sy,103,18,"Open patch file",()->openLocalPatch(c)).enabled=localPatch(c)!=null;var cfg=LegacyConfigManager.patchFor(c.id,c.jar,c.parentJar);ArrayList<Row> rr=new ArrayList<>();for(var e:cfg.entries.values()){String label=e.displayName==null||e.displayName.isBlank()?e.legacyName:e.displayName;String desc=e.description;String info=e.armorCustom==null?(desc==null||desc.isBlank()?"No custom description":desc):String.format(Locale.ROOT,"Armor C/B/F/F: %.1f / %.1f / %.1f / %.1f",e.armorCustom.combat,e.armorCustom.blast,e.armorCustom.fire,e.armorCustom.fall);if(match(label+" "+e.legacyName+" "+info))rr.add(new Row(label,info,e.type,MUTED,null,""));}rows(rr,29);if(rr.isEmpty())bodyLines.add("No matching local/embedded patch entries; shipped defaults may still apply.");}
            case ISSUES->{ArrayList<String> l=new ArrayList<>();if(c.error!=null)l.add("Archive: "+c.error);c.failures.forEach((k,v)->l.add(k+": "+v));c.skipped.forEach((k,v)->l.add("Skipped "+k+": "+v));if(l.isEmpty())l.add("No loader errors recorded for this archive. Gameplay is not certified.");lines(l,listY);}
        }}catch(Exception ex){lines(List.of("Could not read original settings: "+safe(ex.getMessage())),listY);}
    }
    private static Path localPatch(LegacyModContainer c){
        if(c==null||!c.id.matches("[a-z0-9_-]+"))return null;var cfg=LegacyConfigManager.patchFor(c.id,c.jar,c.parentJar);
        for(String ext:new String[]{".patch",".toml"}){String file=c.id+ext;Path p=FabricPaths.gameDir().resolve("config/legacybridge").resolve(file);
            if(!Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS))continue;
            if(file.equals(cfg.source))return p;



            if(cfg.source==null&&ext.equals(".patch"))try{
                if(Files.size(p)>2L*1024*1024)continue;
                try(InputStream in=Files.newInputStream(p,LinkOption.NOFOLLOW_LINKS)){
                    String header=new String(in.readNBytes(256),java.nio.charset.StandardCharsets.UTF_8);
                    if(header.startsWith("# LegacyBridge config for "))return p;
                }
            }catch(IOException|SecurityException ignored){}
        }return null;
    }
    private void openLocalPatch(LegacyModContainer c){Path p=localPatch(c);if(p==null){setNotice("No editable local patch; an embedded patch may take precedence.",true);return;}try{FileOpener.open(p.toFile());setNotice("Patch edits apply after restart.",false);}catch(RuntimeException ex){setNotice("Could not open patch file.",true);}}
    private void patchList(){topSearch(112);button(left+panel-118,body,110,18,"Open patches",()->openFolder("patches"));List<Row> rr=new ArrayList<>();for(var p:patches)if(match(p.id()+" "+p.target()+" "+p.origin()+" "+p.status()))rr.add(new Row(p.id(),p.origin()+" -> "+p.target()+" | "+p.version(),p.status(),statusColor(p.status()),()->{selectedPatch=p;page=0;input=null;layout();},"View"));rows(rr,29);if(rr.isEmpty())bodyLines.add("No matching standalone patches. Place patch JARs in patches/ and restart.");}
    private void patchDetail(){input=null;var p=selectedPatch;lines(List.of(p.id(),"Status: "+p.status()+"   |   "+p.origin(),"Target: "+p.target()+"   |   Version: "+p.version(),"File: "+p.file(),"Content rules: "+p.rules()+"   |   Replacements: "+p.replacements(),"Reason: "+safe(p.reason()),"Patch JARs are trusted like mods. Changes require restart."),body);}
    private void settings(){input=null;int y=body;int h=height<220?32:38;List<Row> all=new ArrayList<>();for(var o:LegacyMenuPreferences.Option.values()){
        boolean overridden=LegacyMenuPreferences.overridden(o),wanted=LegacyMenuPreferences.wanted(o),pending=LegacyMenuPreferences.pending(o);String when=overridden?"Launcher override":pending?"Restart pending":o.live?"Live":"Next launch";
        all.add(new Row(o.label,o.description,when,overridden?MUTED:pending?WARN:GOOD,overridden?null:()->{try{LegacyMenuPreferences.set(o,!wanted);refresh(o.live?"Applied and saved.":"Saved. Restart to apply.");}catch(Exception ex){failure(ex);}},wanted?"On":"Off"));}
        all.add(new Row("Original mod settings","Edit discovered original scalar options in Mods.","Restart",GOLD,()->switchTab(Tab.MODS),"Open"));
        all.add(new Row("GuiAPI settings","Original supported in-game mod settings, if installed.",LegacyGuiApiScreen.available()?"Available":"Not installed",MUTED,LegacyGuiApiScreen.available()?()->LegacyGuiApiScreen.display(this,LegacyGuiApiScreen.open(this)):null,"Open"));
        all.add(new Row("Legacy Loader config folder","LL presentation, armor and settings files.","Manual",MUTED,()->openFolder("config/legacybridge"),"Open"));rows(all,h);if(!LegacyMenuPreferences.error().isEmpty())setNotice("menu.properties could not be read; edit it manually.",true);}
    private void reportsPage(){input=null;button(left+8,body,panel/2-10,18,"Copy summary",()->copySummary());button(left+panel/2+2,body,panel/2-10,18,"Open reports",()->openFolder("config/legacybridge"));List<String> l=new ArrayList<>();l.add("Local files: bridge.log, load-report.json, registry-dump.txt");if(reports.isEmpty())l.add("No loader issues recorded in this session.");else l.addAll(reports);lines(l,body+23);}
    private void copySummary(){try{StringBuilder out=new StringBuilder("Legacy Loader "+LegacyBridge.VERSION+" / BTA 8.0.1\nLoaded: "+count("loaded")+" | Partial: "+count("partial")+" | Issues: "+issues()+"\n");for(String line:reports){if(out.length()>12000)break;out.append(line).append('\n');}org.lwjgl.glfw.GLFW.glfwSetClipboardString(mc.gameWindow.getHandle(),out.toString());setNotice("Summary copied to clipboard. No files uploaded.",false);}catch(RuntimeException ex){setNotice("Clipboard unavailable.",true);}}
    private void modalButtons(){int y=footer;button(left+8,y,panel/2-10,18,"Cancel",()->{confirmation=null;editor=null;forgeEditor=null;gcapiEditor=null;input=null;layout();});button(left+panel/2+2,y,panel/2-10,18,confirmation!=null?"Confirm next launch":"Save next launch",()->{
        if(confirmation!=null){Runnable task=confirmation;confirmation=null;task.run();}else if(editor!=null&&input!=null){try{if(gcapiEditor!=null)LegacyGcapiConfigMenu.save(selected.id,gcapiEditor,input.getText());else if(forgeEditor!=null)LegacyForgeConfigMenu.save(selected.id,forgeEditor,input.getText());else LegacyModProperties.menuSaveOption(selected.id,editor.entry(),editor.key(),input.getText());editor=null;forgeEditor=null;gcapiEditor=null;input=null;refresh("Saved for next launch; running values unchanged.");}catch(Exception ex){setNotice(ex.getMessage(),true);}}});
        if(editor!=null&&(input==null||input.width!=panel-24)){input=new TextFieldElement(this,fontRenderer,left+12,body+34,panel-24,20,editor.value(),"Value");input.setMaxStringLength(gcapiEditor!=null&&"string_list".equals(gcapiEditor.type())?512:64);input.setFocused(true);}}
    private String title(){if(editor!=null)return "Edit Original Setting";if(confirmation!=null)return "Confirm Change";if(selectedPatch!=null)return "Patch: "+selectedPatch.id();if(selected!=null)return selected.name+switch(detail){case INFO->"";case ENTRIES->" - Entrypoints";case CONFIG->" - Original Settings";case PATCH->" - Presentation Patch";case ISSUES->" - Load Issues";};return switch(tab){case OVERVIEW->"Legacy Loader";case MODS->"Legacy Mods";case PATCHES->"Legacy Patches";case SETTINGS->"Legacy Loader Settings";case REPORTS->"Loader Reports";};}
    @Override public void render(int mx,int my,float delta){



        renderTexturedBackground();int ty=height<210?10:17;String heading=fit(title(),panel-10);
        drawStringCenteredShadow(fontRenderer,heading,width/2,ty,TEXT);
        if(tab==Tab.OVERVIEW&&selected==null&&selectedPatch==null&&confirmation==null&&editor==null){
            String version="alpha 0.0.1  -  BTA 8.0.1";drawStringCenteredShadow(fontRenderer,version,width/2,ty+13,MUTED);
        }
        if(confirmation!=null||editor!=null){renderModal();super.render(mx,my,delta);return;}
        if(tab==Tab.OVERVIEW&&selected==null){
            drawStringCenteredShadow(fontRenderer,fit("Loaded: "+count("loaded")+"    Partial: "+count("partial")+"    Issues: "+issues(),panel-10),width/2,body+3,issues()>0?WARN:TEXT);
            drawStringCenteredShadow(fontRenderer,fit("Registered: "+blockCount+" blocks / "+itemCount+" items",panel-10),width/2,body+15,TEXT);
            drawStringCenteredShadow(fontRenderer,fit("Libraries: "+count("library")+"   Disabled: "+count("disabled")+"   Old BTA: "+count("bridged"),panel-10),width/2,body+27,MUTED);
            drawStringCenteredShadow(fontRenderer,"Active standalone patches: "+activePatches(),width/2,body+39,MUTED);
            if(body+108<footer-8)drawStringCenteredShadow(fontRenderer,fit("Load status is not a gameplay compatibility rating.",panel-10),width/2,body+105,MUTED);
            if(body+121<footer-8)drawStringCenteredShadow(fontRenderer,fit("Back up worlds before changing mods or patches.",panel-10),width/2,body+117,MUTED);
        }
        if(input!=null&&((selected==null&&selectedPatch==null&&(tab==Tab.MODS||tab==Tab.PATCHES))||(selected!=null&&(detail==Detail.CONFIG||detail==Detail.PATCH)))){input.updateCursor(mc,mx,my);input.drawTextBox();}
        for(int i=0;i<visibleRows.size();i++){Row r=visibleRows.get(i);int y=listY+i*rowH;int max=panel-(r.action!=null?76:24),statusWidth=Math.min(max/2,fontRenderer.stringWidth(r.status)+10);

            if(tab==Tab.MODS||tab==Tab.PATCHES)drawRect(left+8,y,left+panel-8,y+rowH-2,0x50000000);
            drawStringShadow(fontRenderer,fit(safe(r.name),max-statusWidth),left+13,y+4,TEXT);drawStringShadow(fontRenderer,fit(r.status,statusWidth),left+13+max-statusWidth,y+4,r.color);
            drawStringShadow(fontRenderer,fit(safe(r.sub),max),left+13,y+15,MUTED);
        }
        for(int i=0;i<bodyLines.size();i++)drawStringShadow(fontRenderer,fit(bodyLines.get(i),panel-22),left+11,listY+i*12,i==0?TEXT:MUTED);
        if(tab!=Tab.OVERVIEW||selected!=null||selectedPatch!=null){if(!notice.isBlank())drawStringCenteredShadow(fontRenderer,fit(notice,panel-155),width/2,footer+3,noticeError?BAD:ACCENT);else drawStringCenteredShadow(fontRenderer,(page+1)+" / "+pages,width/2,footer+6,MUTED);}
        super.render(mx,my,delta);
    }
    private void renderModal(){String text=confirmation!=null?confirmText:editor.key()+" | "+editor.type()+" | Restart required";String rest=safe(text);int y=body+10;while(!rest.isEmpty()&&y<Math.min(footer-10,body+48)){int end=rest.length();while(end>1&&fontRenderer.stringWidth(rest.substring(0,end))>panel-24)end--;int space=rest.lastIndexOf(' ',end);if(space>0&&end<rest.length())end=space;drawStringNoShadow(fontRenderer,rest.substring(0,end),left+12,y,MUTED);rest=rest.substring(end).stripLeading();y+=12;}
        if(editor!=null&&input!=null)input.drawTextBox();if(!notice.isBlank())drawStringNoShadow(fontRenderer,fit(notice,panel-24),left+12,footer-12,noticeError?BAD:ACCENT);}
    private String fit(String value,int w){String s=safe(value);if(w<=0)return "";if(fontRenderer.stringWidth(s)<=w)return s;while(!s.isEmpty()&&fontRenderer.stringWidth(s+"...")>w)s=s.substring(0,s.length()-1);return s.isEmpty()?"":s+"...";}
    @Override public void tick(){super.tick();if(input!=null)input.updateCursorCounter();}
    @Override public void keyPressed(char character,int key,int mx,int my){if(key==Keyboard.KEY_ESCAPE){if(confirmation!=null||editor!=null||selected!=null||selectedPatch!=null)back();else mc.displayScreen(getParentScreen());return;}if(key==Keyboard.KEY_PRIOR){changePage(-1);return;}if(key==Keyboard.KEY_NEXT){changePage(1);return;}if(input!=null&&input.isFocused){input.textboxKeyTyped(character,key);return;}if(key==Keyboard.KEY_LEFT){changePage(-1);return;}if(key==Keyboard.KEY_RIGHT){changePage(1);return;}if(key==Keyboard.KEY_BACK){back();return;}}
    @Override public void mouseClicked(int x,int y,int button){if(input!=null)input.mouseClicked(x,y,button);super.mouseClicked(x,y,button);}



    public static ButtonElement installTitleButton(ScreenMainMenu screen){
        for(ButtonElement b:screen.buttons)if(b.id==TITLE_BUTTON_ID)return b;
        int cx=screen.width/2,base=screen.height/4+48,last=base;
        for(ButtonElement b:screen.buttons)if(b.visible&&b.getX()<cx+100&&b.getX()+b.getWidth()>cx-100&&b.getHeight()>=18&&b.getY()>=base-2)last=Math.max(last,b.getY()+b.getHeight());
        int[][] proposed={{cx-100,last+4,200},{cx+106,base,122},{cx-228,base,122},{cx-100,last+4,160}};
        for(int[] r:proposed)if(free(screen,r[0],r[1],r[2],20))return addTitle(screen,r[0],r[1],r[2]);


        for(ButtonElement b:List.copyOf(screen.buttons))if(b.id==3&&b.visible&&b.getWidth()>=194&&b.getX()==cx-100){int old=b.getWidth();int w=(old-4)/2;b.setWidth(w);int x=b.getX()+w+4;if(free(screen,x,b.getY(),old-w-4,20))return addTitle(screen,x,b.getY(),old-w-4);b.setWidth(old);}


        ButtonElement compact=compactTitle(screen,base);if(compact!=null)return compact;

        for(int y=Math.max(58,base);y+20<=screen.height-22;y+=2)for(int x=4;x+106<=screen.width-4;x+=2)if(free(screen,x,y,106,20))return addTitle(screen,x,y,106);
        return null;
    }
    private static ButtonElement compactTitle(ScreenMainMenu s,int base){


        int cx=s.width/2;TreeMap<Integer,List<ButtonElement>> rows=new TreeMap<>();Map<ButtonElement,int[]> previous=new IdentityHashMap<>();ButtonElement language=null,support=null;
        for(ButtonElement b:s.buttons)if(b.visible&&b.getHeight()>=18&&b.getY()>=base-2){if(b.id==9){language=b;continue;}if(b.id==11){support=b;continue;}if(b.getX()>=cx-104&&b.getX()+b.getWidth()<=cx+104)rows.computeIfAbsent(b.getY(),k->new ArrayList<>()).add(b);}
        if(rows.isEmpty()||rows.size()>6)return null;
        // Leave the native lower-left links/copyright their own space. Keep


        int stride=22,start=Math.max(50,Math.min(base,s.height-20-20-stride*rows.size()-12));
        if(start+rows.size()*stride+20>s.height-20){stride=20;start=Math.max(50,Math.min(base,s.height-20-20-stride*rows.size()-8));}
        if(start+rows.size()*stride+20>s.height-20)return null;
        int row=0;for(List<ButtonElement> rr:rows.values()){for(ButtonElement b:rr){previous.put(b,new int[]{b.getX(),b.getY(),b.getWidth(),b.getHeight()});b.setY(start+row*stride);}row++;}
        int ly=start+rows.size()*stride;


        if(support!=null){previous.put(support,new int[]{support.getX(),support.getY(),support.getWidth(),support.getHeight()});support.setY(start);}
        if(language!=null){previous.put(language,new int[]{language.getX(),language.getY(),language.getWidth(),language.getHeight()});language.setY(start);}
        for(int w:new int[]{132,110}){int lx=cx-w/2;if(free(s,lx,ly,w,20))return addTitle(s,lx,ly,w);}
        previous.forEach((b,p)->{b.setX(p[0]);b.setY(p[1]);b.setWidth(p[2]);b.setHeight(p[3]);});return null;
    }
    private static ButtonElement addTitle(ScreenMainMenu s,int x,int y,int w){return s.add(new ButtonElement(TITLE_BUTTON_ID,x,y,w,20,"Legacy Loader").setListener(b->LegacyGuiApiScreen.display(s,new LegacyLoaderMenuScreen(s))));}
    private static boolean free(Screen s,int x,int y,int w,int h){if(x<4||y<50||x+w>s.width-4||y+h>s.height-20)return false;for(ButtonElement b:s.buttons)if(b.visible){int bw=b.getWidth(),bh=b.getHeight();if(bw<=0)bw=86;if(bh<=0)bh=11;if(x<b.getX()+bw+2&&x+w>b.getX()-2&&y<b.getY()+bh+2&&y+h>b.getY()-2)return false;}return true;}
}
