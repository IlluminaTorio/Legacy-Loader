package com.legacybridge.bridge;
import java.io.*;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.commons.*;

public final class Legacy73RunningCompat {
 private static final String HASH="788d3b4f436c60372877a7a9dcdde82ed7eeab8dcecb426f9d6b177573e68b15", ROOT="jamdoggie/staminamod/", PLAYER=ROOT+"mixins/EntityPlayerMixin", SERVER=ROOT+"mixins/EntityPlayerMPMixin", CLIENT=ROOT+"mixins/EntityPlayerSPMixin", LOGIN=ROOT+"mixins/NetLoginHandlerMixin", MAIN=ROOT+"StaminaMod", INJECT="Lorg/spongepowered/asm/mixin/injection/Inject;", AT="Lorg/spongepowered/asm/mixin/injection/At;", CIR="org/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable", CI="org/spongepowered/asm/mixin/injection/callback/CallbackInfo";
 private static final String OLD_PLAYER="net/minecraft/core/entity/player/EntityPlayer", NEW_PLAYER="net/minecraft/core/entity/player/Player", OLD_SERVER="net/minecraft/server/entity/player/EntityPlayerMP", NEW_SERVER="net/minecraft/server/entity/player/PlayerServer", OLD_CLIENT="net/minecraft/client/entity/player/EntityPlayerSP", NEW_CLIENT="net/minecraft/client/entity/player/PlayerLocal", OLD_NET="net/minecraft/core/net/handler/NetHandler", NEW_NET="net/minecraft/core/net/handler/PacketHandler", OLD_SERVER_NET="net/minecraft/server/net/handler/NetServerHandler", NEW_SERVER_NET="net/minecraft/server/net/handler/PacketHandlerServer", OLD_LOGIN="net/minecraft/server/net/handler/NetLoginHandler", NEW_LOGIN="net/minecraft/server/net/handler/PacketHandlerLogin", OLD_CLIENT_NET="net/minecraft/client/net/handler/NetClientHandler", NEW_CLIENT_NET="net/minecraft/client/net/handler/PacketHandlerClient";
 private static final Map<String,String> TYPES=Map.ofEntries(Map.entry(OLD_PLAYER,NEW_PLAYER),Map.entry("net/minecraft/core/entity/EntityLiving","net/minecraft/core/entity/Mob"),Map.entry(OLD_SERVER,NEW_SERVER),Map.entry(OLD_CLIENT,NEW_CLIENT),Map.entry(OLD_NET,NEW_NET),Map.entry(OLD_LOGIN,NEW_LOGIN),Map.entry(OLD_SERVER_NET,NEW_SERVER_NET),Map.entry(OLD_CLIENT_NET,NEW_CLIENT_NET),Map.entry("com/mojang/nbt/CompoundTag","com/mojang/nbt/tags/CompoundTag"),Map.entry("net/minecraft/core/net/packet/Packet1Login","net/minecraft/core/net/packet/PacketLogin"));
 private static final String HUD="net/minecraft/client/gui/hud/", HC=HUD+"component/", LAYOUT=HC+"layout/", BAR=ROOT+"hud/StaminaBarComponent", HM=ROOT+"hud/HudManager", MM=ROOT+"mixins/MinecraftMixin", OPTIONS_MIXIN=ROOT+"mixins/GameSettingsMixin", SETUP=ROOT+"hud/mainmenu/GuiFirstTimeSetupScreen", MC="net/minecraft/client/Minecraft", OLD_OPTION="net/minecraft/client/option/BooleanOption", OPTION="net/minecraft/client/option/OptionBoolean", SETTINGS="net/minecraft/client/option/GameSettings", GUI="net/minecraft/client/gui/", CLIENT_HELP="com/legacybridge/client/Legacy73RunningClient";
 private static final Map<String,String> CLIENT_TYPES=Map.ofEntries(Map.entry(HUD+"MovableHudComponent",HC+"HudComponentMovable"),Map.entry(HUD+"HudComponent",HC+"HudComponent"),Map.entry(HUD+"HudComponents",HC+"HudComponents"),Map.entry(HUD+"Layout",LAYOUT+"Layout"),Map.entry(HUD+"SnapLayout",LAYOUT+"LayoutSnap"),Map.entry(HUD+"ComponentAnchor",HC+"ComponentAnchor"),Map.entry(GUI+"GuiIngame",HUD+"HudIngame"),Map.entry(GUI+"GuiScreen",GUI+"Screen"),Map.entry(GUI+"GuiButton",GUI+"ButtonElement"),Map.entry("net/minecraft/client/render/FontRenderer","net/minecraft/client/render/font/FontRenderer"),Map.entry("net/minecraft/client/render/RenderEngine","net/minecraft/client/render/TextureManager"),Map.entry(OLD_OPTION,OPTION),Map.entry("net/minecraft/client/option/ImmersiveModeOption","net/minecraft/client/option/OptionImmersiveMode"));
 private Legacy73RunningCompat(){}
 public static boolean matches(File f){if(f==null||f.length()!=567445L)return false;try(var in=java.nio.file.Files.newInputStream(f.toPath())){return HASH.equals(java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}catch(IOException e){return false;}catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}}
 private static String t(String n){return "L"+n+";";}
 private static AbstractInsnNode prior(AbstractInsnNode i){do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
 private static void sourceDamage(MethodNode m,String owner){


  var first=m.instructions.getFirst();while(first!=null&&first.getOpcode()<0)first=first.getNext();AbstractInsnNode check=first;while(check!=null&&!(check instanceof VarInsnNode v&&v.getOpcode()==Opcodes.ILOAD&&v.var==4))check=check.getNext();
  if(check==null)throw new IllegalStateException("Missing original hurt result check "+owner);
  for(AbstractInsnNode i=m.instructions.getFirst();i!=check;){var next=i.getNext();m.instructions.remove(i);i=next;}
  InsnList p=new InsnList();p.add(new VarInsnNode(Opcodes.ALOAD,4));p.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,CIR,"getReturnValueZ","()Z",false));m.instructions.insertBefore(check,p);m.instructions.remove(check);
  for(AbstractInsnNode i:m.instructions.toArray()){
   if(i instanceof FrameNode)m.instructions.remove(i);
   else if(i.getOpcode()==Opcodes.IRETURN){AbstractInsnNode value=prior(i);if(!(value instanceof VarInsnNode v&&v.var==4))throw new IllegalStateException("Unexpected source hurt return");m.instructions.remove(value);m.instructions.set(i,new InsnNode(Opcodes.RETURN));}
  }
  m.name="lb$runningHurt";m.access=Opcodes.ACC_PRIVATE;m.desc="(Lnet/minecraft/core/entity/Entity;ILnet/minecraft/core/util/helper/DamageType;"+t(CIR)+")V";m.localVariables.clear();m.parameters=null;m.visibleAnnotations=new ArrayList<>();AnnotationNode inject=new AnnotationNode(INJECT),at=new AnnotationNode(AT);at.values=new ArrayList<>(List.of("value","RETURN"));inject.values=new ArrayList<>(List.of("method",new ArrayList<>(List.of("hurt(Lnet/minecraft/core/entity/Entity;ILnet/minecraft/core/util/helper/DamageType;)Z")),"at",new ArrayList<>(List.of(at)),"require",1));m.visibleAnnotations.add(inject);
 }
 private static final String TRANSPORT="com/legacybridge/bridge/Legacy73RunningNetwork", MESSAGE="turniplabs/halplibe/helper/network/NetworkMessage", UNIVERSAL="turniplabs/halplibe/helper/network/UniversalPacket", CONTEXT=MESSAGE+"$NetworkContext", PACKET="net/minecraft/core/net/packet/Packet";
 private static void networkMethods(ClassNode n){
  n.interfaces.add(MESSAGE);n.fields.add(new FieldNode(Opcodes.ACC_PRIVATE,"lb$payloadValid","Z",null,null));
  MethodNode enc=new MethodNode(Opcodes.ACC_PUBLIC,"encodeToUniversalPacket","("+t(UNIVERSAL)+")V",null,null);enc.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));enc.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));enc.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,TRANSPORT,"encode","("+t(PACKET)+t(UNIVERSAL)+")V",false));enc.instructions.add(new InsnNode(Opcodes.RETURN));n.methods.add(enc);
  MethodNode dec=new MethodNode(Opcodes.ACC_PUBLIC,"decodeFromUniversalPacket","("+t(UNIVERSAL)+")V",null,null);dec.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));dec.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));dec.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));dec.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,TRANSPORT,"decode","("+t(PACKET)+t(UNIVERSAL)+")Z",false));dec.instructions.add(new FieldInsnNode(Opcodes.PUTFIELD,n.name,"lb$payloadValid","Z"));dec.instructions.add(new InsnNode(Opcodes.RETURN));n.methods.add(dec);
  for(String side:n.name.endsWith("PacketSendStamina")?new String[]{"Server","Client"}:new String[]{"Client"}){MethodNode recv=new MethodNode(Opcodes.ACC_PUBLIC,"handle"+side+"Env","("+t(CONTEXT)+")V",null,null);recv.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));recv.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));recv.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));recv.instructions.add(new FieldInsnNode(Opcodes.GETFIELD,n.name,"lb$payloadValid","Z"));recv.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,TRANSPORT,side.toLowerCase(java.util.Locale.ROOT)+"Receive","("+t(PACKET)+t(CONTEXT)+"Z)V",false));recv.instructions.add(new InsnNode(Opcodes.RETURN));n.methods.add(recv);}
 }
 private static void hudMethods(ClassNode n){
  MethodNode vis=new MethodNode(Opcodes.ACC_PUBLIC,"isVisible","()Z",null,null);vis.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));vis.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,MC,"getMinecraft","()"+t(MC),false));vis.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,n.name,"isVisible","("+t(MC)+")Z",false));vis.instructions.add(new InsnNode(Opcodes.IRETURN));n.methods.add(vis);
  MethodNode draw=new MethodNode(Opcodes.ACC_PUBLIC,"render","("+t(GUI+"GuiIngame")+"IIF)V",null,null);draw.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));draw.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,MC,"getMinecraft","()"+t(MC),false));draw.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));draw.instructions.add(new VarInsnNode(Opcodes.ILOAD,2));draw.instructions.add(new VarInsnNode(Opcodes.ILOAD,3));draw.instructions.add(new VarInsnNode(Opcodes.FLOAD,4));draw.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,n.name,"render","("+t(MC)+t(GUI+"GuiIngame")+"IIF)V",false));draw.instructions.add(new InsnNode(Opcodes.RETURN));n.methods.add(draw);
 }
 private static boolean clientRewrite(ClassNode n){String name=n.name;boolean changed=false;
  if(name.equals(OPTIONS_MIXIN)){


    n.fields.clear();n.methods.clear();n.interfaces.clear();MethodNode init=new MethodNode(Opcodes.ACC_PRIVATE|Opcodes.ACC_STATIC,"lb$runningOptions","(Ljava/io/File;"+t(CI)+")V",null,null);init.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,CLIENT_HELP,"initializeDeferred","()V",false));init.instructions.add(new InsnNode(Opcodes.RETURN));AnnotationNode a=new AnnotationNode(INJECT),at=new AnnotationNode(AT);at.values=new ArrayList<>(List.of("value","HEAD"));a.values=new ArrayList<>(List.of("method",new ArrayList<>(List.of("init(Ljava/io/File;)V")),"at",new ArrayList<>(List.of(at)),"require",1));init.visibleAnnotations=new ArrayList<>(List.of(a));n.methods.add(init);return true;
  }
  if(name.equals(BAR)){hudMethods(n);changed=true;}
  if(name.equals(MM)){n.fields.removeIf(f->f.name.equals("gameSettings")&&f.desc.equals(t(SETTINGS)));changed=true;}
  for(MethodNode m:n.methods){
   if(name.equals(MAIN)&&m.name.equals("onInitialize")){for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&c.owner.equals(ROOT+"hud/HudManager")&&c.name.equals("onInitialize")){var field=prior(c);if(!(field instanceof FieldInsnNode f&&f.name.equals("hudManager")))throw new IllegalStateException("Unexpected source HUD call");m.instructions.remove(field);m.instructions.remove(c);}var call=new MethodInsnNode(Opcodes.INVOKESTATIC,CLIENT_HELP,"defer","(Ljava/lang/Class;)V",false);InsnList p=new InsnList();p.add(new LdcInsnNode(Type.getObjectType(MAIN)));p.add(call);m.instructions.insert(p);changed=true;}
   if(name.equals(BAR)&&m.name.equals("getAnchorY")){m.name="getTrueAnchorY";changed=true;}
   if(name.equals(MM)&&m.name.equals("displayGuiScreen")){m.name="displayScreen";changed=true;}
   if(name.equals(MM)&&m.name.equals("startOfGameInit")){

    AbstractInsnNode put=null;for(var insn:m.instructions.toArray())if(insn instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.PUTSTATIC&&f.owner.equals(MAIN)&&f.name.equals("options")){put=f;break;}
    if(put==null)throw new IllegalStateException("Missing original source settings assignment");for(AbstractInsnNode insn=m.instructions.getFirst();insn!=put;){var next=insn.getNext();m.instructions.remove(insn);insn=next;}m.instructions.remove(put);m.localVariables.clear();changed=true;
   }
   if(name.equals(SETUP)&&m.name.equals("drawScreen")){

    AbstractInsnNode text=null;for(var insn:m.instructions.toArray())if(insn instanceof MethodInsnNode c&&c.owner.equals("net/minecraft/core/lang/I18n")&&c.name.equals("getInstance")){text=c;break;}
    if(text==null)throw new IllegalStateException("Missing source first-run text path");for(AbstractInsnNode insn=m.instructions.getFirst();insn!=text;){var next=insn.getNext();m.instructions.remove(insn);insn=next;}InsnList p=new InsnList();p.add(new VarInsnNode(Opcodes.ALOAD,0));p.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,name,"renderTexturedBackground","()V",false));m.instructions.insert(p);m.name="render";m.localVariables.clear();changed=true;
   }
   for(AbstractInsnNode i:m.instructions.toArray()){
    if(i instanceof FieldInsnNode f){
     if(name.equals(BAR)&&f.owner.equals("net/minecraft/core/player/gamemode/Gamemode")&&f.name.equals("survival")){f.owner="net/minecraft/core/player/gamemode/Gamemodes";f.name="SURVIVAL";changed=true;}
     if(f.owner.equals(HUD+"HudComponents")&&f.desc.equals(t(HUD+"HudComponent"))){switch(f.name){case "HOTBAR":f.desc=t(HC+"HudComponentHotbar");changed=true;break;case "HEALTH_BAR":f.desc=t(HC+"HudComponentHealthBar");changed=true;break;case "ARMOR_BAR":f.name="BOOTS_BAR";f.desc=t(HC+"HudComponentArmorBar");changed=true;break;}}
     if((name.equals(BAR)||name.equals(SETUP))&&f.owner.equals(MC)&&f.name.equals("renderEngine")){f.name="textureManager";f.desc=t("net/minecraft/client/render/TextureManager");changed=true;}
     if(name.equals(BAR)&&f.owner.equals(SETTINGS)&&f.name.equals("immersiveMode")){AbstractInsnNode mc=prior(f),load=prior(mc);if(!(mc instanceof FieldInsnNode x&&x.name.equals("gameSettings")))throw new IllegalStateException("Unexpected source immersive expression");m.instructions.remove(mc);m.instructions.remove(load);f.setOpcode(Opcodes.GETSTATIC);f.name="IMMERSIVE_MODE";f.desc=t("net/minecraft/client/option/OptionImmersiveMode");changed=true;}
     if(name.equals(SETUP)&&f.owner.equals(name)&&f.name.equals("controlList")){f.name="buttons";changed=true;}
    }else if(i instanceof LdcInsnNode ldc&&"assets/staminamod/textures/gui/stamina_bar.png".equals(ldc.cst)){ldc.cst="/assets/staminamod/textures/gui/stamina_bar.png";changed=true;}
    else if(i instanceof MethodInsnNode c){
     if(name.equals(BAR)&&c.owner.equals(HUD+"Layout")&&(c.name.equals("getComponentX")||c.name.equals("getComponentY"))){var extra=prior(prior(prior(c)));if(!(extra instanceof VarInsnNode load&&load.var==1))throw new IllegalStateException("Unexpected source HUD position expression");m.instructions.remove(extra);c.desc="("+t(HUD+"HudComponent")+"I)I";changed=true;}
     if(name.equals(BAR)&&c.owner.equals(MC)&&c.name.equals("getMinecraft")&&c.desc.equals("(Ljava/lang/Object;)"+t(MC))){var extra=prior(c);if(!(extra instanceof VarInsnNode v&&v.getOpcode()==Opcodes.ALOAD&&v.var==0))throw new IllegalStateException("Unexpected source Minecraft getter argument");m.instructions.remove(extra);c.desc="()"+t(MC);changed=true;}
     if(name.equals(BAR)&&c.owner.equals(HUD+"MovableHudComponent")&&c.name.equals("getAnchorY")){c.name="getTrueAnchorY";changed=true;}
     if(name.equals(BAR)&&c.owner.equals("net/minecraft/client/render/RenderEngine")&&c.name.equals("getTexture")){c.owner="net/minecraft/client/render/TextureManager";c.name="loadTexture";c.desc="(Ljava/lang/String;)Lnet/minecraft/client/render/texture/Texture;";m.instructions.insert(c,new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"net/minecraft/client/render/texture/Texture","id","()I",false));changed=true;}
     if((name.equals(MM)||name.equals(SETUP))&&c.name.equals("displayGuiScreen")){c.name="displayScreen";changed=true;}
     if(name.equals(SETUP)&&c.owner.equals(GUI+"GuiScreen")&&c.name.equals("drawScreen")){c.name="render";changed=true;}
     if(name.equals(SETUP)&&c.name.equals("drawStringCentered")){c.name="drawStringCenteredShadow";c.desc="(Lnet/minecraft/client/render/font/FontRenderer;Ljava/lang/CharSequence;III)V";changed=true;}
     if(name.equals(SETUP)&&c.owner.equals(SETTINGS)&&c.name.equals("saveOptions")){var g=prior(c);var mc=prior(g);var load=prior(mc);m.instructions.remove(g);m.instructions.remove(mc);m.instructions.remove(load);m.instructions.remove(c);changed=true;}
     if(name.equals(SETUP)&&c.owner.equals(OLD_OPTION)&&c.name.equals("set")){m.instructions.insert(c,new MethodInsnNode(Opcodes.INVOKESTATIC,SETTINGS,"saveOptions","()V",false));changed=true;}
    }
   }
  }
  return changed;
 }
 public static byte[] rewrite(String entry,byte[] raw,boolean server){
  if(!entry.startsWith(ROOT))return raw;ClassNode n=new ClassNode();new ClassReader(raw).accept(n,0);String name=n.name;boolean changed=false;
  for(MethodNode m:n.methods){
   if((name.equals(PLAYER)||name.equals(SERVER))&&m.name.equals("hurt")){sourceDamage(m,name);changed=true;continue;}
   if(name.equals(SERVER)&&m.name.equals("onDeath")){

    m.access=Opcodes.ACC_PUBLIC;m.desc="(Lnet/minecraft/core/entity/Entity;)V";m.visibleAnnotations=null;m.localVariables.clear();m.parameters=null;
    InsnList p=new InsnList();p.add(new VarInsnNode(Opcodes.ALOAD,0));p.add(new VarInsnNode(Opcodes.ALOAD,1));p.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,OLD_PLAYER,"onDeath","(Lnet/minecraft/core/entity/Entity;)V",false));m.instructions.insert(p);changed=true;
   }
   if((name.equals(SERVER)||name.equals(CLIENT))&&m.name.equals("func_6420_o")){m.access=Opcodes.ACC_PRIVATE|Opcodes.ACC_SYNTHETIC;m.name="lb$unusedOldAbstract";changed=true;}
   if(name.equals(LOGIN)&&m.name.equals("doLogin"))for(var a:m.visibleAnnotations==null?List.<AnnotationNode>of():m.visibleAnnotations)if(a.desc.equals(INJECT)){
    for(int k=0;k<a.values.size();k+=2)if(a.values.get(k).equals("at"))for(var at:(List<AnnotationNode>)a.values.get(k+1))for(int j=0;j<at.values.size();j+=2)if(at.values.get(j).equals("target"))at.values.set(j+1,"L"+NEW_SERVER+";setupCraftingInventoryListener()V");
    a.values.add("require");a.values.add(1);changed=true;
   }
   if(name.startsWith(ROOT+"network/Packet")){
    String replacement=switch(m.name){case "readPacketData"->"read";case "writePacketData"->"write";case "processPacket"->"handlePacket";case "getPacketSize"->"getEstimatedSize";default->null;};if(replacement!=null){m.name=replacement;changed=true;}
   }
   if(server&&name.equals(MAIN))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&c.owner.equals(ROOT+"hud/HudManager")){
    if(m.name.equals("onInitialize")&&c.name.equals("onInitialize")){var x=prior(c);if(!(x instanceof FieldInsnNode f&&f.name.equals("hudManager")))throw new IllegalStateException("Unexpected source HUD init");m.instructions.remove(x);m.instructions.remove(c);changed=true;}
    else if(m.name.equals("<clinit>")&&c.name.equals("<init>")){var dup=prior(c);var start=prior(dup);if(!(start instanceof TypeInsnNode t&&t.desc.equals(ROOT+"hud/HudManager")))throw new IllegalStateException("Unexpected source HUD allocation");m.instructions.set(start,new InsnNode(Opcodes.ACONST_NULL));m.instructions.remove(dup);m.instructions.remove(c);changed=true;}
   }
  }


  for(MethodNode m:n.methods)for(AbstractInsnNode insn:m.instructions.toArray())if(insn instanceof MethodInsnNode c){
    if(name.equals(ROOT+"network/NetManager")&&c.owner.equals("turniplabs/halplibe/helper/NetworkHelper")&&c.name.equals("register")){c.owner=TRANSPORT;changed=true;}
    else if((name.equals(SERVER)||name.equals(LOGIN))&&c.owner.equals(OLD_SERVER_NET)&&c.name.equals("sendPacket")&&c.desc.equals("("+t(PACKET)+")V")){
      AbstractInsnNode field=prior(prior(c));if(!(field instanceof FieldInsnNode f&&f.name.equals("playerNetServerHandler")))throw new IllegalStateException("Unexpected source packet send expression "+name);m.instructions.remove(field);c.setOpcode(Opcodes.INVOKESTATIC);c.owner=TRANSPORT;c.name="sendPlayer";c.desc="("+t(NEW_PLAYER)+t(MESSAGE)+")V";c.itf=false;changed=true;
    }else if(name.equals(CLIENT)&&c.owner.equals(OLD_CLIENT_NET)&&c.name.equals("addToSendQueue")){
      AbstractInsnNode q=prior(c);while(q!=null&&!(q instanceof MethodInsnNode sendq&&sendq.name.equals("getSendQueue")))q=prior(q);if(!(q instanceof MethodInsnNode get))throw new IllegalStateException("Unexpected source client send expression");AbstractInsnNode field=prior(q),load=prior(field);if(!(field instanceof FieldInsnNode f&&f.name.equals("mc")))throw new IllegalStateException("Unexpected source client connection expression");m.instructions.remove(load);m.instructions.remove(field);m.instructions.remove(q);c.setOpcode(Opcodes.INVOKESTATIC);c.owner=TRANSPORT;c.name="sendServer";c.desc="("+t(MESSAGE)+")V";c.itf=false;changed=true;
    }
  }
  if(name.equals(ROOT+"network/PacketSendStamina")||name.equals(ROOT+"network/PacketAddStamina")){networkMethods(n);changed=true;}
  if(name.equals(MAIN)){if(n.methods.stream().anyMatch(m->m.name.equals("initNamespaces")))throw new IllegalStateException("Unexpected source namespace lifecycle");MethodNode empty=new MethodNode(Opcodes.ACC_PUBLIC,"initNamespaces","()V",null,null);empty.instructions.add(new InsnNode(Opcodes.RETURN));n.methods.add(empty);changed=true;}
  if(!server)changed|=clientRewrite(n);

  ClassWriter writer=new ClassWriter(changed&&(name.equals(PLAYER)||name.equals(SERVER)||name.equals(SETUP)||name.equals(MM))?ClassWriter.COMPUTE_FRAMES:ClassWriter.COMPUTE_MAXS){@Override protected String getCommonSuperClass(String a,String b){if(a.equals(b))return a;return "java/lang/Object";}};
  Map<String,String> aliases=new HashMap<>(TYPES);if(!server)aliases.putAll(CLIENT_TYPES);n.accept(new ClassRemapper(writer,new SimpleRemapper(aliases)));return writer.toByteArray();
 }
 public static byte[] config(byte[] bytes){var j=com.google.gson.JsonParser.parseString(new String(bytes,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();var mix=j.getAsJsonArray("mixins");var keep=new com.google.gson.JsonArray();for(var v:mix)if(!v.getAsString().equals("EntityMixin")&&!v.getAsString().equals("GameSettingsMixin"))keep.add(v);j.add("mixins",keep);j.getAsJsonArray("client").add("GameSettingsMixin");return j.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);}
}
