package com.legacybridge.experimental;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.tree.*;


public final class LegacyR125Normalizer {
    private static final String MARKER="legacybridge_r125_generated_adapter_marker";
    private static final String ADAPTER="com/legacybridge/experimental/Beta181ItemBlockBridge";
    private static final String SCHEMA="R125_EXACT_RESEARCH_V1";
    private static final String EXACT_MAP_SHA256="a917872c11a843f13fa577644e932bc61c53ed346fb283db056e3a9def0654b0";
    private static final int MAX_ENTRIES=4096,MAX_ENTRY=8<<20,MAX_TOTAL=64<<20;
    private static final Set<String> UNSAFE_API=Set.of("getPrivateValue","setPrivateValue","AddSmelting","addSmelting",
            "RegisterAllTextureOverrides");
    private static final Set<String> UNSAFE_FIELDS=Set.of("blocksList","itemsList","blockID","itemID","shiftedIndex");
    private static final Set<String> UNSAFE_METHODS=Set.of("getBlockId","getBlockID","setBlock","setBlockWithNotify",
            "setBlockAndMetadata","setBlockAndMetadataWithNotify","setBlockID","setBlockId","setBlockData",
            "setBlockTypeDataRaw","setBlockTypeDataNotify");
    private record Key(String kind,String name,String desc){}
    private record Row(String betaOwner,String betaName,String betaDesc,String namedOwner,String namedName){}
    private static final class Header {
        final String parent; final List<String> interfaces; final Map<Key,Integer> declared=new HashMap<>();
        Header(String parent,List<String> interfaces){this.parent=parent;this.interfaces=List.copyOf(interfaces);}
    }
    private record Declaration(String owner,int flags) {}
    private static final class Unsupported extends RuntimeException {
        Unsupported(String message){super(message);}
    }

    private final Map<String,Header> game=new HashMap<>(),authored=new HashMap<>();
    private final Map<String,String> names=new HashMap<>();
    private final Set<String> betaUniverse=new HashSet<>();
    private final Map<String,Map<Key,Row>> members=new HashMap<>();
    private final Map<String,Set<Key>> readOnlyGetters=new HashMap<>();
    private final java.awt.image.BufferedImage sourceTerrain;
    private record AtlasDomain(String blockClass,int count){}
    private final Map<String,AtlasDomain> clampedAtlasDomains=new HashMap<>();
    private final Set<String> ambiguousAtlasDomains=new HashSet<>();

    private LegacyR125Normalizer(Path map,Path donor)throws IOException{
        byte[] mappingBytes=Files.readAllBytes(map);
        try{
            String hash=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(mappingBytes));
            if(!EXACT_MAP_SHA256.equals(hash))throw new IOException("Unverified exact source/target mapping hash");
        }catch(java.security.NoSuchAlgorithmException impossible){throw new IOException(impossible);}
        try(BufferedReader in=new BufferedReader(new InputStreamReader(new ByteArrayInputStream(mappingBytes),java.nio.charset.StandardCharsets.UTF_8))){
            if(!SCHEMA.equals(in.readLine()))throw new IOException("Wrong source-version mapping schema");
            for(String line;(line=in.readLine())!=null;){
                String[] r=line.split("\t",-1);
                switch(r[0]){
                    case "H" -> game.put(r[1],new Header(r[2],r[3].isEmpty()?List.of():Arrays.asList(r[3].split(","))));
                    case "D" -> game.get(r[1]).declared.put(new Key(r[2],r[3],r[4]),Integer.parseInt(r[5]));
                    case "K" -> betaUniverse.add(r[1]);
                    case "C" -> names.put(r[1],r[2]);
                    case "A","G" -> {
                        Key key=new Key(r[2],r[3],r[4]);
                        members.computeIfAbsent(r[1],unused->new HashMap<>()).put(key,new Row(r[5],r[6],r[7],r[8],r[9]));
                        if(r[0].equals("G"))readOnlyGetters.computeIfAbsent(r[1],unused->new HashSet<>()).add(key);
                    }
                    default -> throw new IOException("Unrecognized mapping row "+r[0]);
                }
            }
        }
        if(!"gm".equals(names.get("yr"))||!"iz".equals(names.get("aan"))||!"uu".equals(names.get("pb")))
            throw new IOException("Wrong Beta client identity join");
        try{
            byte[] donorBytes=Files.readAllBytes(donor);
            String hash=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(donorBytes));
            if(!hash.equals("c1c3740a912ef523a8bd46605ab5708643498330140cba175c7ce6f177e468e1"))throw new IOException("Unverified exact release 1.2.5 donor");
        }catch(java.security.NoSuchAlgorithmException impossible){throw new IOException(impossible);}
        try(ZipFile zip=new ZipFile(donor.toFile())){
            var terrain=zip.getEntry("terrain.png");if(terrain==null)throw new IOException("Exact source terrain missing");
            try(InputStream in=zip.getInputStream(terrain)){sourceTerrain=javax.imageio.ImageIO.read(in);}
        }
        if(sourceTerrain==null||sourceTerrain.getWidth()!=256||sourceTerrain.getHeight()!=256)throw new IOException("Unexpected exact source terrain layout");
    }

    public static void normalize(Path map,Path source,Path target,Path donor)throws IOException{
        try{new LegacyR125Normalizer(map,donor).convert(source,target);}catch(Unsupported e){throw new IOException(e.getMessage(),e);}
    }

    public static void main(String[] args)throws Exception{
        if(args.length!=4)throw new IllegalArgumentException("Usage: exact-r125-map.tsv input.zip output.zip exact-official-r125-client.jar");
        Path map=Path.of(args[0]),source=Path.of(args[1]),target=Path.of(args[2]),donor=Path.of(args[3]);
        try{
            var converter=new LegacyR125Normalizer(map,donor);
            converter.convert(source,target);
            System.out.println("R125_NORMALIZED "+target+" (explicit experimental archive, not general runtime support)");
        }catch(Unsupported failure){
            System.err.println("R125_UNSUPPORTED "+failure.getMessage());
            System.exit(2);
        }
    }

    private void convert(Path source,Path target)throws IOException{
        if(!Files.isRegularFile(source)||Files.exists(target)||source.toAbsolutePath().normalize().equals(target.toAbsolutePath().normalize()))
            throw new IOException("Read-only input required; output must be a new file");
        var entries=new LinkedHashMap<String,byte[]>();
        int total=0;boolean entrypoint=false;
        try(ZipFile zip=new ZipFile(source.toFile())){
            if(zip.size()>MAX_ENTRIES)throw new Unsupported("Archive too large for initial version-isolated experiment");
            var iter=zip.entries();
            while(iter.hasMoreElements()){
                var z=iter.nextElement();String name=z.getName();
                if(z.isDirectory())continue;
                if(name.isBlank()||name.startsWith("/")||name.startsWith("__ll_r125/")||name.contains("\\")||name.contains(":")
                        ||Arrays.asList(name.split("/")).contains("..")||entries.containsKey(name))
                    throw new Unsupported("Unsafe or duplicate archive entry "+name);
                String lower=name.toLowerCase(Locale.ROOT);
                if(lower.equals("fabric.mod.json")||lower.equals("quilt.mod.json")||lower.endsWith("mcmod.info")
                        ||lower.endsWith(".jar")||lower.endsWith(".zip")||lower.startsWith("meta-inf/"))
                    throw new Unsupported("Only standalone root ModLoader client archives are admitted: "+name);
                byte[] data;
                try(InputStream in=zip.getInputStream(z)){data=in.readNBytes(MAX_ENTRY+1);}
                if(data.length>MAX_ENTRY||(total+=data.length)>MAX_TOTAL)throw new Unsupported("Archive entry budget exceeded");
                if(name.equals("META-INF/legacybridge-future-generation")||name.equals(FutureLegacyNormalization.SNEAK_HELD))throw new Unsupported("Reserved future-generation marker in authored archive");
                entries.put(name,data);
                if(!name.endsWith(".class"))continue;
                ClassNode cn=new ClassNode();new ClassReader(data).accept(cn,ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);
                if(!name.equals(cn.name+".class"))throw new Unsupported("Not a root class archive: "+name);
                if(game.containsKey(cn.name)||betaUniverse.contains(cn.name))
                    throw new Unsupported("Base edit/shared loader collision "+cn.name);
                Header header=new Header(cn.superName,cn.interfaces);
                for(FieldNode f:cn.fields)header.declared.put(new Key("F",f.name,f.desc),f.access);
                for(MethodNode m:cn.methods)header.declared.put(new Key("M",m.name,m.desc),m.access);
                authored.put(cn.name,header);
                if(cn.name.startsWith("mod_")&&!cn.name.contains("$"))entrypoint=true;
            }
        }
        if(!entrypoint||authored.isEmpty())throw new Unsupported("No root authored ModLoader entrypoint");
        var transformed=new LinkedHashMap<String,byte[]>();
        Map<String,ClassNode> trees=new LinkedHashMap<>();
        for(var e:entries.entrySet())if(e.getKey().endsWith(".class")){
            String raw=new String(e.getValue(),java.nio.charset.StandardCharsets.ISO_8859_1);
            if(raw.contains(MARKER)||raw.contains(ADAPTER))throw new Unsupported("Authored internal adapter reference");
            ClassNode cn=new ClassNode();new ClassReader(e.getValue()).accept(cn,0);rejectAuthoredAdapterReferences(cn);trees.put(e.getKey(),cn);
        }
        Map<String,byte[]> generatedTextures=new LinkedHashMap<>();
        rewriteExactSourceAtlasArrays(trees,generatedTextures);
        for(var e:entries.entrySet()){
            if(!e.getKey().endsWith(".class")){transformed.put(e.getKey(),e.getValue());continue;}
            try{
                ClassNode cn=trees.get(e.getKey());
                rewriteOwnedBlockItemRegistration(cn);
                rewriteExactSourceRecipeIngredient(cn);
                rewriteExactLocalBlockPredicates(cn);
                rewriteDeadInventoryLocals(cn);
                rewriteDiscardedTessellatorDraw(cn);
                ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);
                cn.accept(new OpcodeGuard());
                cn.accept(new ClassRemapper(writer,new StrictRemapper()));
                ClassNode mapped=new ClassNode();new ClassReader(writer.toByteArray()).accept(mapped,0);
                for(MethodNode mm:mapped.methods)for(AbstractInsnNode nn:mm.instructions.toArray()){
                    if(nn instanceof MethodInsnNode c&&c.owner.equals(ADAPTER)&&c.name.equals("drawIgnoringResult")&&c.desc.equals("(Lnw;)V"))
                        mm.instructions.set(c,new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"nw","a","()V",false));
                }
                ClassWriter finalWriter=new ClassWriter(ClassWriter.COMPUTE_MAXS);mapped.accept(finalWriter);
                transformed.put(e.getKey(),finalWriter.toByteArray());
            }catch(Unsupported failure){throw new Unsupported(e.getKey()+": "+failure.getMessage());}
        }
        transformed.putAll(generatedTextures);
        transformed.put("META-INF/legacybridge-future-generation","1.2.5\n".getBytes(java.nio.charset.StandardCharsets.UTF_8));

        Path absolute=target.toAbsolutePath();
        Files.createDirectories(absolute.getParent());
        Path temp=Files.createTempFile(absolute.getParent(),".b181-normalized-",".part");
        try{
            try(ZipOutputStream out=new ZipOutputStream(Files.newOutputStream(temp))){
                for(var e:transformed.entrySet()){
                    var entry=new ZipEntry(e.getKey());entry.setTime(0L);
                    out.putNextEntry(entry);out.write(e.getValue());out.closeEntry();
                }
            }
            Files.move(temp,absolute,StandardCopyOption.ATOMIC_MOVE);
        }finally{Files.deleteIfExists(temp);}
    }

    private record AtlasAssignment(MethodNode method,AbstractInsnNode literal,int tile,int index){}
    private record AtlasAccessor(String owner,MethodNode method,int clamp){}
    private static ArrayList<AbstractInsnNode> opcodes(MethodNode method){var a=new ArrayList<AbstractInsnNode>();for(AbstractInsnNode n:method.instructions)if(n.getOpcode()>=0)a.add(n);return a;}
    private AtlasAccessor exactAtlasAccessor(ClassNode cn,MethodNode m,String owner,String name){
        if(!authoredExtends(cn.name,"uu")||!m.desc.equals("(I)I")||(m.access&Opcodes.ACC_STATIC)!=0||!m.tryCatchBlocks.isEmpty())return null;
        var a=opcodes(m);
        if(a.size()==6&&field(a.get(0),Opcodes.GETSTATIC,owner,name,"[I")&&load1(a.get(1))&&constantInteger(a.get(2))!=null
                &&a.get(3).getOpcode()==Opcodes.IAND&&a.get(4).getOpcode()==Opcodes.IALOAD&&a.get(5).getOpcode()==Opcodes.IRETURN)
            return new AtlasAccessor(cn.name,m,-1);


        if(a.size()==17&&load1(a.get(0))&&constantInteger(a.get(1))!=null&&a.get(2).getOpcode()==Opcodes.IAND
                &&a.get(3) instanceof VarInsnNode save&&save.getOpcode()==Opcodes.ISTORE&&save.var==1&&load1(a.get(4))
                &&constantInteger(a.get(5))!=null&&jumpTo(a.get(6),Opcodes.IF_ICMPLE,a.get(11))
                &&field(a.get(7),Opcodes.GETSTATIC,owner,name,"[I")&&Objects.equals(constantInteger(a.get(8)),constantInteger(a.get(5)))
                &&a.get(9).getOpcode()==Opcodes.IALOAD&&a.get(10).getOpcode()==Opcodes.IRETURN
                &&field(a.get(11),Opcodes.GETSTATIC,owner,name,"[I")&&load1(a.get(12))&&Objects.equals(constantInteger(a.get(13)),constantInteger(a.get(1)))
                &&a.get(14).getOpcode()==Opcodes.IAND&&a.get(15).getOpcode()==Opcodes.IALOAD&&a.get(16).getOpcode()==Opcodes.IRETURN)
            return new AtlasAccessor(cn.name,m,constantInteger(a.get(5)));
        return null;
    }
    private boolean exactTextureCallback(ClassNode cn,MethodNode m){
        if(!authoredExtends(cn.name,"uu")||!m.desc.equals("(II)I")||(m.access&Opcodes.ACC_STATIC)!=0)return false;
        Key key=new Key("M",m.name,m.desc);Declaration d=resolveParents(authored.get(cn.name),key,new HashSet<>());
        if(d==null)return false;
        Row mapped=members.getOrDefault(d.owner,Map.of()).get(key);
        return mapped!=null&&mapped.namedName.equals("getBlockTextureFromSideAndMetadata");
    }
    private String sourceTerrainTile(int tile,Map<String,byte[]> textures)throws IOException{
        String name="__ll_r125/terrain_"+tile+".png";
        if(!textures.containsKey(name)){
            var bytes=new ByteArrayOutputStream();
            var crop=sourceTerrain.getSubimage((tile%16)*16,(tile/16)*16,16,16);
            if(!javax.imageio.ImageIO.write(crop,"png",bytes))throw new IOException("PNG encoder unavailable");
            textures.put(name,bytes.toByteArray());
        }
        return "/"+name;
    }
    private void rewriteExactSourceAtlasArrays(Map<String,ClassNode> trees,Map<String,byte[]> textures)throws IOException{




        for(ClassNode owner:trees.values()){
            if(!owner.name.startsWith("mod_"))continue;
            for(FieldNode field:owner.fields){
                if(!field.desc.equals("[I")||(field.access&Opcodes.ACC_STATIC)==0)continue;
                int allocation=-1;var assigns=new ArrayList<AtlasAssignment>();var accessors=new ArrayList<AtlasAccessor>();boolean valid=true;
                scan:for(ClassNode cn:trees.values())for(MethodNode m:cn.methods){
                    var a=opcodes(m);
                    for(int i=0;i<a.size();i++){
                        if(!(a.get(i) instanceof FieldInsnNode use)||!use.owner.equals(owner.name)||!use.name.equals(field.name)||!use.desc.equals("[I"))continue;
                        if(use.getOpcode()==Opcodes.PUTSTATIC){
                            if(allocation!=-1||!cn.name.equals(owner.name)||!m.name.equals("<clinit>")||i<2||constantInteger(a.get(i-2))==null
                                ||!(a.get(i-1) instanceof IntInsnNode arr)||arr.getOpcode()!=Opcodes.NEWARRAY||arr.operand!=Opcodes.T_INT){valid=false;break scan;}
                            allocation=constantInteger(a.get(i-2));if(allocation<=0||allocation>16){valid=false;break scan;}
                        }else if(use.getOpcode()==Opcodes.GETSTATIC){
                            if(cn.name.equals(owner.name)&&isRegistrationLifecycle(cn,m)&&i+3<a.size()&&constantInteger(a.get(i+1))!=null&&constantInteger(a.get(i+2))!=null&&a.get(i+3).getOpcode()==Opcodes.IASTORE){
                                int index=constantInteger(a.get(i+1)),tile=constantInteger(a.get(i+2));
                                if(index<0||index>=16||tile<0||tile>=256){valid=false;break scan;}
                                assigns.add(new AtlasAssignment(m,a.get(i+2),tile,index));
                            }else{
                                AtlasAccessor accessor=exactAtlasAccessor(cn,m,owner.name,field.name);
                                if(accessor==null){valid=false;break scan;}
                                if(!accessors.contains(accessor))accessors.add(accessor);
                            }
                        }else{valid=false;break scan;}
                    }
                }
                if(!valid||allocation<=0||assigns.size()!=allocation||accessors.isEmpty())continue;
                Set<Integer> indices=new HashSet<>();for(var a:assigns)if(a.index>=allocation||!indices.add(a.index)){valid=false;break;}
                if(!valid)continue;
                for(var accessor:accessors){
                    if(accessor.clamp>=0&&accessor.clamp!=allocation-1){valid=false;break;}
                    int calls=0;
                    for(ClassNode cn:trees.values())for(MethodNode m:cn.methods)for(AbstractInsnNode n:m.instructions)
                        if(n instanceof MethodInsnNode call&&call.owner.equals(accessor.owner)&&call.name.equals(accessor.method.name)&&call.desc.equals(accessor.method.desc)){
                            calls++;if(!exactTextureCallback(cn,m))valid=false;
                        }
                    if(calls==0)valid=false;
                }
                if(!valid)continue;



                Set<String> clampedClasses=new HashSet<>();boolean allClamped=true;
                for(var accessor:accessors){if(accessor.clamp!=allocation-1)allClamped=false;else clampedClasses.add(accessor.owner);}
                if(allClamped&&clampedClasses.size()==1){
                    AtlasDomain domain=new AtlasDomain(clampedClasses.iterator().next(),allocation);
                    AtlasDomain previous=clampedAtlasDomains.putIfAbsent(owner.name,domain);
                    if(previous!=null&&!previous.equals(domain))ambiguousAtlasDomains.add(owner.name);
                }
                for(var a:assigns){String image=sourceTerrainTile(a.tile,textures);InsnList patch=new InsnList();patch.add(new LdcInsnNode("/terrain.png"));patch.add(new LdcInsnNode(image));
                    patch.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"ModLoader","addOverride","(Ljava/lang/String;Ljava/lang/String;)I",false));
                    a.method.instructions.insertBefore(a.literal,patch);a.method.instructions.remove(a.literal);
                    System.out.println("R125_SOURCE_TERRAIN_LITERAL "+owner.name+"."+field.name+"["+a.index+"] tile="+a.tile+" -> owner-local override");
                }
            }
        }
    }

    private void rejectAuthoredAdapterReferences(ClassNode cn){
        if(cn.name.equals(MARKER)||cn.name.equals(ADAPTER))throw new Unsupported("Authored internal adapter collision");

        for(MethodNode m:cn.methods)for(AbstractInsnNode insn:m.instructions){
            String owner=insn instanceof MethodInsnNode x?x.owner:insn instanceof FieldInsnNode x?x.owner:insn instanceof TypeInsnNode x?x.desc:null;
            if(MARKER.equals(owner)||ADAPTER.equals(owner))throw new Unsupported("Authored internal adapter reference");
        }
    }
    private static boolean field(AbstractInsnNode n,int op,String o,String name,String desc){
        return n instanceof FieldInsnNode x&&x.getOpcode()==op&&x.owner.equals(o)&&x.name.equals(name)&&x.desc.equals(desc);
    }
    private static boolean method(AbstractInsnNode n,int op,String o,String name,String desc){
        return n instanceof MethodInsnNode x&&x.getOpcode()==op&&x.owner.equals(o)&&x.name.equals(name)&&x.desc.equals(desc);
    }
    private boolean authoredItemBlock(String cl){
        return authoredExtends(cl,"ck");
    }
    private boolean isRegistrationLifecycle(ClassNode cn,MethodNode method){
        if(!cn.name.startsWith("mod_"))return false;
        if(method.name.equals("<init>"))return true;
        if(!method.name.equals("load")||!method.desc.equals("()V"))return false;
        var decl=resolveParents(authored.get(cn.name),new Key("M","load","()V"),new HashSet<>());
        return decl!=null&&decl.owner.equals("BaseMod");
    }
    private void rewriteOwnedBlockItemRegistration(ClassNode cn){
        if(!cn.name.startsWith("mod_"))return;
        for(MethodNode m:cn.methods){
            if(!isRegistrationLifecycle(cn,m))continue;
            var code=new ArrayList<AbstractInsnNode>();
            var targets=Collections.newSetFromMap(new IdentityHashMap<LabelNode,Boolean>());
            for(var t:m.tryCatchBlocks){targets.add(t.start);targets.add(t.end);targets.add(t.handler);}
            for(AbstractInsnNode n:m.instructions){
                if(n instanceof JumpInsnNode j)targets.add(j.label);
                if(n instanceof TableSwitchInsnNode j){targets.add(j.dflt);targets.addAll(j.labels);}
                if(n instanceof LookupSwitchInsnNode j){targets.add(j.dflt);targets.addAll(j.labels);}
                if(n.getOpcode()>=0)code.add(n);
            }
            for(int i=0;i+19<code.size();i++){
                var a=code.subList(i,i+20);
                if(!(a.get(0) instanceof FieldInsnNode block)||block.getOpcode()!=Opcodes.GETSTATIC||!block.owner.equals(cn.name)||!block.desc.equals("Lpb;"))continue;
                Integer access=authored.get(cn.name).declared.get(new Key("F",block.name,block.desc));
                if(access==null||(access&Opcodes.ACC_STATIC)==0)continue;
                if(!method(a.get(1),Opcodes.INVOKESTATIC,"ModLoader","registerBlock","(Lpb;)V")
                  ||!field(a.get(2),Opcodes.GETSTATIC,"yr","e","[Lyr;")
                  ||!field(a.get(3),Opcodes.GETSTATIC,cn.name,block.name,"Lpb;")
                  ||!field(a.get(4),Opcodes.GETFIELD,"pb","bO","I")||a.get(5).getOpcode()!=Opcodes.ACONST_NULL||a.get(6).getOpcode()!=Opcodes.AASTORE
                  ||!field(a.get(7),Opcodes.GETSTATIC,"yr","e","[Lyr;")
                  ||!field(a.get(8),Opcodes.GETSTATIC,cn.name,block.name,"Lpb;")
                  ||!field(a.get(9),Opcodes.GETFIELD,"pb","bO","I")
                  ||!(a.get(10) instanceof TypeInsnNode created)||created.getOpcode()!=Opcodes.NEW||!authoredItemBlock(created.desc)
                  ||a.get(11).getOpcode()!=Opcodes.DUP||!field(a.get(12),Opcodes.GETSTATIC,cn.name,block.name,"Lpb;")
                  ||!field(a.get(13),Opcodes.GETFIELD,"pb","bO","I")||!(a.get(14) instanceof IntInsnNode k)||k.getOpcode()!=Opcodes.SIPUSH||k.operand!=256
                  ||a.get(15).getOpcode()!=Opcodes.ISUB||!method(a.get(16),Opcodes.INVOKESPECIAL,created.desc,"<init>","(I)V")
                  ||!(a.get(17) instanceof LdcInsnNode label)||!(label.cst instanceof String)
                  ||!method(a.get(18),Opcodes.INVOKEVIRTUAL,created.desc,"a","(Ljava/lang/String;)Lyr;")||a.get(19).getOpcode()!=Opcodes.AASTORE)continue;

                boolean straight=true;
                for(AbstractInsnNode n=a.get(0).getNext();n!=a.get(19);n=n.getNext())if(n instanceof FrameNode||n instanceof LabelNode l&&targets.contains(l)){straight=false;break;}
                if(!straight)continue;
                int temp=m.maxLocals++;
                InsnList patch=new InsnList();
                patch.add(new FieldInsnNode(Opcodes.GETSTATIC,cn.name,block.name,"Lpb;"));
                patch.add(new MethodInsnNode(Opcodes.INVOKESTATIC,MARKER,"registerAndGetConstructorId","(Lpb;)I",false));
                patch.add(new VarInsnNode(Opcodes.ISTORE,temp));
                patch.add(new FieldInsnNode(Opcodes.GETSTATIC,cn.name,block.name,"Lpb;"));
                patch.add(new TypeInsnNode(Opcodes.NEW,created.desc));patch.add(new InsnNode(Opcodes.DUP));
                patch.add(new VarInsnNode(Opcodes.ILOAD,temp));
                patch.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,created.desc,"<init>","(I)V",false));
                patch.add(new LdcInsnNode(label.cst));
                patch.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,created.desc,"a","(Ljava/lang/String;)Lyr;",false));
                AtlasDomain domain=ambiguousAtlasDomains.contains(cn.name)?null:clampedAtlasDomains.get(cn.name);
                if(domain==null){patch.add(new InsnNode(Opcodes.ACONST_NULL));patch.add(new InsnNode(Opcodes.ICONST_0));}
                else {patch.add(new LdcInsnNode(Type.getObjectType(domain.blockClass)));patch.add(new LdcInsnNode(domain.count));}
                patch.add(new MethodInsnNode(Opcodes.INVOKESTATIC,MARKER,"verifyTypedReplacement","(Lpb;Lyr;Ljava/lang/Class;I)V",false));
                m.instructions.insertBefore(a.get(0),patch);
                for(AbstractInsnNode n:a)m.instructions.remove(n);
                System.out.println("R125_TYPED_OWNED_BLOCK_ITEM "+cn.name+"."+block.name+" -> "+created.desc);
                i+=19;
            }
        }
    }

    private static Integer constantInteger(AbstractInsnNode insn){
        int op=insn.getOpcode();if(op>=Opcodes.ICONST_M1&&op<=Opcodes.ICONST_5)return op-Opcodes.ICONST_0;
        if(insn instanceof IntInsnNode n&&(op==Opcodes.BIPUSH||op==Opcodes.SIPUSH))return n.operand;
        if(insn instanceof LdcInsnNode n&&n.cst instanceof Integer value)return value;
        return null;
    }
    private void rewriteExactSourceRecipeIngredient(ClassNode cn){
        for(MethodNode m:cn.methods){
            var code=new ArrayList<AbstractInsnNode>();
            var targets=Collections.newSetFromMap(new IdentityHashMap<LabelNode,Boolean>());
            for(var t:m.tryCatchBlocks){targets.add(t.start);targets.add(t.end);targets.add(t.handler);}
            for(AbstractInsnNode n:m.instructions){
                if(n instanceof JumpInsnNode j)targets.add(j.label);
                if(n instanceof TableSwitchInsnNode j){targets.add(j.dflt);targets.addAll(j.labels);}
                if(n instanceof LookupSwitchInsnNode j){targets.add(j.dflt);targets.addAll(j.labels);}
                if(n.getOpcode()>=0)code.add(n);
            }
            for(int i=1;i<code.size();i++){
                if(!(code.get(i) instanceof TypeInsnNode array)||array.getOpcode()!=Opcodes.ANEWARRAY||!array.desc.equals("java/lang/Object"))continue;
                Integer size=constantInteger(code.get(i-1));if(size==null||size<3||size>5)continue;
                int p=i+1;boolean valid=true;String[] pattern=new String[size-2];
                for(int row=0;row<pattern.length;row++){
                    if(p+3>=code.size()||code.get(p).getOpcode()!=Opcodes.DUP||!Objects.equals(constantInteger(code.get(p+1)),row)
                       ||!(code.get(p+2) instanceof LdcInsnNode literal)||!(literal.cst instanceof String text)||text.isEmpty()||text.length()>3
                       ||code.get(p+3).getOpcode()!=Opcodes.AASTORE){valid=false;break;}
                    pattern[row]=text;p+=4;
                }
                if(!valid||p+9>=code.size())continue;
                if(code.get(p).getOpcode()!=Opcodes.DUP||!Objects.equals(constantInteger(code.get(p+1)),size-2)
                    ||constantInteger(code.get(p+2))==null||!method(code.get(p+3),Opcodes.INVOKESTATIC,"java/lang/Character","valueOf","(C)Ljava/lang/Character;")||code.get(p+4).getOpcode()!=Opcodes.AASTORE)continue;
                char symbol=(char)(int)constantInteger(code.get(p+2));boolean symbolUsed=false;
                for(String row:pattern)for(int ch=0;ch<row.length();ch++){char c=row.charAt(ch);if(c!=symbol&&c!=' '){valid=false;break;}if(c==symbol)symbolUsed=true;}
                if(!valid||!symbolUsed)continue;p+=5;
                if(code.get(p).getOpcode()!=Opcodes.DUP||!Objects.equals(constantInteger(code.get(p+1)),size-1)
                    ||!field(code.get(p+2),Opcodes.GETSTATIC,"pb","bm","Lpb;")||code.get(p+3).getOpcode()!=Opcodes.AASTORE
                    ||!method(code.get(p+4),Opcodes.INVOKESTATIC,"ModLoader","addRecipe","(Laan;[Ljava/lang/Object;)V"))continue;
                boolean straight=true;
                for(AbstractInsnNode n=code.get(i).getNext();n!=code.get(p+4);n=n.getNext())if(n instanceof FrameNode||n instanceof LabelNode l&&targets.contains(l)){straight=false;break;}
                if(!straight)continue;
                m.instructions.set(code.get(p+2),new MethodInsnNode(Opcodes.INVOKESTATIC,MARKER,"recipeStoneBrick","()Ljava/lang/Object;",false));
                System.out.println("R125_SOURCE_RECIPE_STONE_BRICK "+cn.name+"."+m.name+" (native regular/mossy; cracked unavailable)");
            }
        }
    }

    private record LocalPredicate(String targetClass,String helper){}
    private static AbstractInsnNode realAt(AbstractInsnNode n){while(n!=null&&n.getOpcode()<0)n=n.getNext();return n;}
    private static boolean jumpTo(AbstractInsnNode n,int op,AbstractInsnNode target){return n instanceof JumpInsnNode j&&j.getOpcode()==op&&realAt(j.label)==target;}
    private static boolean load1(AbstractInsnNode n){return n instanceof VarInsnNode v&&v.getOpcode()==Opcodes.ILOAD&&v.var==1;}
    private boolean authoredExtends(String name,String betaRoot){
        if(!authored.containsKey(name))return false;
        Set<String> seen=new HashSet<>();
        while(name!=null&&seen.add(name)){
            if(betaRoot.equals(names.get(name)))return true;
            Header h=authored.get(name);if(h==null)h=game.get(name);
            if(h==null)return false;
            name=h.parent;
        }
        return false;
    }
    private boolean authoredBlock(String name){
        return authoredExtends(name,"uu");
    }
    private LocalPredicate exactLocalPredicate(MethodNode m){
        if((m.access&Opcodes.ACC_PRIVATE)==0||(m.access&Opcodes.ACC_STATIC)!=0||!m.desc.equals("(I)Z")||!m.tryCatchBlocks.isEmpty())return null;
        var a=new ArrayList<AbstractInsnNode>();for(AbstractInsnNode n:m.instructions)if(n.getOpcode()>=0)a.add(n);
        if(a.size()==5&&field(a.get(0),Opcodes.GETSTATIC,"pb","m","[Lpb;")&&load1(a.get(1))&&a.get(2).getOpcode()==Opcodes.AALOAD
                &&a.get(3) instanceof TypeInsnNode type&&type.getOpcode()==Opcodes.INSTANCEOF&&authoredBlock(type.desc)&&a.get(4).getOpcode()==Opcodes.IRETURN)
            return new LocalPredicate(type.desc,"ownedSourceBlockAt");
        if(a.size()==10&&load1(a.get(0))&&Objects.equals(constantInteger(a.get(1)),61)&&jumpTo(a.get(2),Opcodes.IF_ICMPEQ,a.get(6))
                &&load1(a.get(3))&&Objects.equals(constantInteger(a.get(4)),62)&&jumpTo(a.get(5),Opcodes.IF_ICMPNE,a.get(8))
                &&a.get(6).getOpcode()==Opcodes.ICONST_1&&jumpTo(a.get(7),Opcodes.GOTO,a.get(9))&&a.get(8).getOpcode()==Opcodes.ICONST_0&&a.get(9).getOpcode()==Opcodes.IRETURN)
            return new LocalPredicate(null,"sourceFurnaceEither");
        if(a.size()==7&&load1(a.get(0))&&Objects.equals(constantInteger(a.get(1)),62)&&jumpTo(a.get(2),Opcodes.IF_ICMPNE,a.get(5))
                &&a.get(3).getOpcode()==Opcodes.ICONST_1&&jumpTo(a.get(4),Opcodes.GOTO,a.get(6))&&a.get(5).getOpcode()==Opcodes.ICONST_0&&a.get(6).getOpcode()==Opcodes.IRETURN)
            return new LocalPredicate(null,"sourceLitFurnaceCaller");
        return null;
    }
    private static String stockPredicate(Integer value){return value==null?null:switch(value){case 0->"sourceAir";case 51->"sourceFire";case 61->"sourceIdleFurnace";case 62->"sourceLitFurnace";default->null;};}
    private void rewriteExactLocalBlockPredicates(ClassNode cn){
        var predicates=new LinkedHashMap<String,LocalPredicate>();
        for(MethodNode m:cn.methods){var kind=exactLocalPredicate(m);if(kind!=null)predicates.put(m.name,kind);}
        var replaced=new HashSet<String>();int calls=0;
        for(MethodNode m:cn.methods){
            var code=new ArrayList<AbstractInsnNode>();var targets=Collections.newSetFromMap(new IdentityHashMap<LabelNode,Boolean>());
            for(var t:m.tryCatchBlocks){targets.add(t.start);targets.add(t.end);targets.add(t.handler);}
            for(AbstractInsnNode n:m.instructions){if(n.getOpcode()>=0)code.add(n);if(n instanceof JumpInsnNode j)targets.add(j.label);if(n instanceof TableSwitchInsnNode j){targets.add(j.dflt);targets.addAll(j.labels);}if(n instanceof LookupSwitchInsnNode j){targets.add(j.dflt);targets.addAll(j.labels);}}
            for(int i=0;i+1<code.size();i++){
                var world=code.get(i);


                if(method(world,Opcodes.INVOKEVIRTUAL,"xd","i","(III)Z")){
                    m.instructions.set(world,new MethodInsnNode(Opcodes.INVOKESTATIC,MARKER,"sourceAir","(Lxd;III)Z",false));calls++;continue;
                }
                if(!method(world,Opcodes.INVOKEVIRTUAL,"xd","a","(III)I"))continue;
                var consumer=code.get(i+1);boolean straight=true;
                for(AbstractInsnNode n=world.getNext();n!=consumer;n=n.getNext())if(n instanceof FrameNode||n instanceof LabelNode l&&targets.contains(l)){straight=false;break;}
                if(!straight)continue;
                if(consumer instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKESPECIAL&&call.owner.equals(cn.name)&&call.desc.equals("(I)Z")){
                    LocalPredicate pred=predicates.get(call.name);if(pred==null)continue;
                    String descriptor="(Ljava/lang/Object;Lxd;III"+(pred.targetClass==null?"":"Ljava/lang/Class;")+")Z";
                    if(pred.targetClass!=null)m.instructions.insertBefore(world,new LdcInsnNode(Type.getObjectType(pred.targetClass)));
                    m.instructions.set(world,new MethodInsnNode(Opcodes.INVOKESTATIC,MARKER,pred.helper,descriptor,false));
                    m.instructions.remove(call);replaced.add(call.name);calls++;continue;
                }
                if(consumer instanceof JumpInsnNode unary&&(unary.getOpcode()==Opcodes.IFEQ||unary.getOpcode()==Opcodes.IFNE)){
                    m.instructions.set(world,new MethodInsnNode(Opcodes.INVOKESTATIC,MARKER,"sourceAir","(Lxd;III)Z",false));
                    unary.setOpcode(unary.getOpcode()==Opcodes.IFEQ?Opcodes.IFNE:Opcodes.IFEQ);calls++;continue;
                }
                if(i+2>=code.size()||!(code.get(i+2) instanceof JumpInsnNode cmp)||(cmp.getOpcode()!=Opcodes.IF_ICMPEQ&&cmp.getOpcode()!=Opcodes.IF_ICMPNE))continue;
                String helper=stockPredicate(constantInteger(consumer));if(helper==null)continue;
                for(AbstractInsnNode n=consumer.getNext();n!=cmp;n=n.getNext())if(n instanceof FrameNode||n instanceof LabelNode l&&targets.contains(l)){straight=false;break;}
                if(!straight)continue;
                m.instructions.set(world,new MethodInsnNode(Opcodes.INVOKESTATIC,MARKER,helper,"(Lxd;III)Z",false));
                m.instructions.remove(consumer);cmp.setOpcode(cmp.getOpcode()==Opcodes.IF_ICMPEQ?Opcodes.IFNE:Opcodes.IFEQ);calls++;
            }
        }

        for(String name:replaced)for(MethodNode m:cn.methods)for(AbstractInsnNode n:m.instructions)
            if(n instanceof MethodInsnNode call&&call.owner.equals(cn.name)&&call.name.equals(name)&&call.desc.equals("(I)Z"))
                throw new Unsupported("Local source block predicate also used with an unverified numeric producer: "+name);
        cn.methods.removeIf(m->replaced.contains(m.name)&&m.desc.equals("(I)Z")&&exactLocalPredicate(m)!=null);
        if(calls>0)System.out.println("R125_EXACT_LOCAL_WORLD_PREDICATES "+cn.name+" calls="+calls+" private predicates="+replaced.size());
    }

    private void rewriteDeadInventoryLocals(ClassNode cn){
        for(MethodNode m:cn.methods){
            if(!m.name.equals("renderInvBlock")||!m.desc.equals("(Lvl;Lpb;II)V")||!m.tryCatchBlocks.isEmpty())continue;
            var code=opcodes(m);
            for(int i=0;i<code.size();i++){
                var start=code.get(i);AbstractInsnNode end=null,store=null;
                if(i+2<code.size()&&method(start,Opcodes.INVOKESTATIC,"ModLoader","getMinecraftInstance","()Lnet/minecraft/client/Minecraft;")&&code.get(i+1) instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&f.owner.equals("net/minecraft/client/Minecraft")&&f.name.equals("p")&&f.desc.equals("Laaw;")){end=code.get(i+1);store=code.get(i+2);}
                else if(i+1<code.size()&&start instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.owner.equals("adz")&&f.name.equals("a")&&f.desc.equals("Ladz;")){end=start;store=code.get(i+1);}
                if(!(store instanceof VarInsnNode v)||v.getOpcode()!=Opcodes.ASTORE)continue;
                int uses=0;boolean straight=true;for(AbstractInsnNode n:m.instructions){if(n instanceof VarInsnNode q&&q.var==v.var||n instanceof IincInsnNode z&&z.var==v.var)uses++;}
                for(AbstractInsnNode n=start.getNext();n!=store;n=n.getNext())if(n instanceof LabelNode||n instanceof FrameNode)straight=false;
                if(uses!=1||!straight)continue;
                if(end!=start)m.instructions.remove(end);m.instructions.set(start,new InsnNode(Opcodes.ACONST_NULL));
                System.out.println("R125_EXACT_DEAD_UNUSED_RENDER_LOCAL "+cn.name+" local="+v.var);
            }
        }
    }

    private void rewriteDiscardedTessellatorDraw(ClassNode cn){
        int calls=0;
        for(MethodNode m:cn.methods){
            var code=opcodes(m);var targets=Collections.newSetFromMap(new IdentityHashMap<LabelNode,Boolean>());
            for(var t:m.tryCatchBlocks){targets.add(t.start);targets.add(t.end);targets.add(t.handler);}
            for(AbstractInsnNode n:m.instructions){if(n instanceof JumpInsnNode j)targets.add(j.label);if(n instanceof TableSwitchInsnNode j){targets.add(j.dflt);targets.addAll(j.labels);}if(n instanceof LookupSwitchInsnNode j){targets.add(j.dflt);targets.addAll(j.labels);}}
            for(int i=0;i+1<code.size();i++){
                var draw=code.get(i);var pop=code.get(i+1);
                if(!method(draw,Opcodes.INVOKEVIRTUAL,"adz","a","()I")||pop.getOpcode()!=Opcodes.POP)continue;
                boolean straight=true;for(AbstractInsnNode n=draw.getNext();n!=pop;n=n.getNext())if(n instanceof FrameNode||n instanceof LabelNode l&&targets.contains(l)){straight=false;break;}
                if(!straight)continue;
                m.instructions.set(draw,new MethodInsnNode(Opcodes.INVOKESTATIC,MARKER,"drawIgnoringResult","(Ladz;)V",false));m.instructions.remove(pop);calls++;
            }
        }
        if(calls>0)System.out.println("R125_EXACT_DISCARDED_TESSELLATOR_DRAW "+cn.name+" calls="+calls);
    }
    private static boolean sourceRenderDeclaration(Declaration ancestor,Key key){
        return ancestor.owner.equals("BaseMod")&&key.kind.equals("M")&&(key.name.equals("renderWorldBlock")&&key.desc.equals("(Lvl;Lali;IIILpb;I)Z")
                ||key.name.equals("renderInvBlock")&&key.desc.equals("(Lvl;Lpb;II)V"));
    }

    private final class OpcodeGuard extends ClassVisitor {
        OpcodeGuard(){super(Opcodes.ASM9);}
        @Override public MethodVisitor visitMethod(int access,String name,String descriptor,String signature,String[] exceptions){
            return new MethodVisitor(Opcodes.ASM9){
                @Override public void visitFieldInsn(int opcode,String owner,String name,String descriptor){
                    Key key=new Key("F",name,descriptor);
                    Declaration d=resolve(owner,key,new HashSet<>());
                    if(d!=null&&readOnlyGetters.getOrDefault(d.owner,Set.of()).contains(key)&&opcode!=Opcodes.GETFIELD)
                        throw new Unsupported("Exact source getter permits only GETFIELD: "+owner+"."+name+descriptor);
                }
                @Override public void visitInvokeDynamicInsn(String name,String descriptor,Handle method,Object... args){
                    throw new Unsupported("Dynamic linkage is outside this initial source-version experiment");
                }
                @Override public void visitLdcInsn(Object value){
                    if(value instanceof Handle||value instanceof ConstantDynamic)
                        throw new Unsupported("Dynamic constant is outside this initial source-version experiment");
                }
            };
        }
    }

    private final class StrictRemapper extends Remapper {
        @Override public String map(String name){
            if(MARKER.equals(name))return ADAPTER;
            if(name==null||name.isEmpty()||authored.containsKey(name)||external(name))return name;
            String beta=names.get(name);
            if(beta!=null)return beta;
            if(game.containsKey(name))throw new Unsupported("Version-only game class "+name);
            throw new Unsupported("Unknown external dependency "+name);
        }
        @Override public String mapFieldName(String owner,String name,String desc){
            if(external(owner))return name;
            return member(owner,new Key("F",name,desc));
        }
        @Override public String mapMethodName(String owner,String name,String desc){
            if(MARKER.equals(owner)){
                if(name.equals("registerAndGetConstructorId")&&desc.equals("(Lpb;)I")||name.equals("verifyTypedReplacement")&&desc.equals("(Lpb;Lyr;Ljava/lang/Class;I)V")||name.equals("recipeStoneBrick")&&desc.equals("()Ljava/lang/Object;")
                   ||Set.of("sourceAir","sourceFire","sourceIdleFurnace","sourceLitFurnace").contains(name)&&desc.equals("(Lxd;III)Z")
                   ||Set.of("sourceFurnaceEither","sourceLitFurnaceCaller").contains(name)&&desc.equals("(Ljava/lang/Object;Lxd;III)Z")
                   ||name.equals("ownedSourceBlockAt")&&desc.equals("(Ljava/lang/Object;Lxd;IIILjava/lang/Class;)Z")
                   ||name.equals("drawIgnoringResult")&&desc.equals("(Ladz;)V"))return name;
                throw new Unsupported("Unverified generated adapter method "+name+desc);
            }
            if(external(owner)){
                if(reflective(owner,name))throw new Unsupported("Reflection cannot be source-version isolated: "+owner+"."+name);
                return name;
            }
            return member(owner,new Key("M",name,desc));
        }
        @Override public Object mapValue(Object value){
            if(value instanceof String s&&game.containsKey(s))
                throw new Unsupported("Opaque game class name string "+s);
            return super.mapValue(value);
        }
    }

    private String member(String owner,Key key){
        Header own=authored.get(owner);
        if(own!=null){
            Integer declared=own.declared.get(key);
            if(declared!=null){


                if(!key.kind.equals("M")||key.name.startsWith("<")||(declared&(Opcodes.ACC_PRIVATE|Opcodes.ACC_STATIC))!=0)
                    return key.name;
                Declaration ancestor=resolveParents(own,key,new HashSet<>());
                if(ancestor==null||authored.containsKey(ancestor.owner)||external(ancestor.owner)
                        ||(ancestor.flags&(Opcodes.ACC_PRIVATE|Opcodes.ACC_STATIC))!=0)return key.name;



                if(sourceRenderDeclaration(ancestor,key))return key.name;
                return stable(ancestor.owner,key).betaName;
            }
        }
        Declaration declaration=resolve(owner,key,new HashSet<>());
        if(declaration==null)
            throw new Unsupported("Unverified source member "+owner+"."+key.name+key.desc);
        if(authored.containsKey(declaration.owner)||external(declaration.owner))return key.name;
        return stable(declaration.owner,key).betaName;
    }

    private Row stable(String sourceOwner,Key key){
        Row row=members.getOrDefault(sourceOwner,Map.of()).get(key);
        if(row==null)throw new Unsupported("Version-only/unmapped source member "+sourceOwner+"."+key.name+key.desc);
        if("ModLoader".equals(sourceOwner)&&UNSAFE_API.contains(key.name))
            throw new Unsupported("Unverified numeric/reflection/lifecycle loader API "+key.name+key.desc);
        if(key.kind.equals("F")&&UNSAFE_FIELDS.contains(row.namedName))
            throw new Unsupported("Unverified stock numeric identity field "+row.namedOwner+"."+row.namedName);
        if(key.kind.equals("M")&&UNSAFE_METHODS.contains(row.namedName))
            throw new Unsupported("Unverified world numeric-ID operation "+row.namedOwner+"."+row.namedName);
        if("net/minecraft/src/ItemStack".equals(row.namedOwner)&&"<init>".equals(key.name)
                &&key.desc.startsWith("(I"))
            throw new Unsupported("Numeric ItemStack constructor requires source-version ID semantics");
        return row;
    }

    private Declaration resolve(String owner,Key key,Set<String> seen){
        if(owner==null||owner.isEmpty()||!seen.add(owner))return null;
        Header h=authored.get(owner);if(h==null)h=game.get(owner);
        if(h==null){
            if(external(owner)&&externalDeclares(owner,key))return new Declaration(owner,0);
            return null;
        }
        Integer flags=h.declared.get(key);if(flags!=null)return new Declaration(owner,flags);
        if(key.kind.equals("M")&&key.name.startsWith("<"))return null;
        return resolveParents(h,key,seen);
    }
    private Declaration resolveParents(Header h,Key key,Set<String> seen){
        Declaration d=resolve(h.parent,key,seen);if(d!=null)return d;
        for(String i:h.interfaces){d=resolve(i,key,seen);if(d!=null)return d;}
        return null;
    }
    private static boolean external(String owner){
        return owner!=null&&(owner.startsWith("java/")||owner.startsWith("javax/")
                ||owner.startsWith("org/lwjgl/")||owner.startsWith("org/omg/"));
    }
    private static boolean reflective(String owner,String name){
        return owner.startsWith("java/lang/reflect/")||owner.startsWith("java/lang/invoke/")
                ||owner.equals("java/lang/Class")&&(name.startsWith("getDeclared")||name.equals("forName")
                ||name.equals("getField")||name.equals("getMethod")||name.equals("getConstructor")||name.equals("newInstance"));
    }
    private static boolean externalDeclares(String owner,Key key){

        if(!owner.startsWith("java/")&&!owner.startsWith("javax/"))return false;
        try{
            Class<?> type=Class.forName(owner.replace('/','.'),false,ClassLoader.getPlatformClassLoader());
            if(key.kind.equals("F"))for(var f:type.getFields())if(f.getName().equals(key.name)&&Type.getDescriptor(f.getType()).equals(key.desc))return true;
            if(key.kind.equals("M")){
                if("<init>".equals(key.name))for(var c:type.getConstructors())if(Type.getConstructorDescriptor(c).equals(key.desc))return true;
                for(var m:type.getMethods())if(m.getName().equals(key.name)&&Type.getMethodDescriptor(m).equals(key.desc))return true;
            }
        }catch(ReflectiveOperationException|LinkageError ignored){}
        return false;
    }
}
