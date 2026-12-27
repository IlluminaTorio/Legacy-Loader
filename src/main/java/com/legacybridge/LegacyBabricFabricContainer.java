package com.legacybridge;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.zip.ZipFile;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.fabricmc.loader.api.metadata.ModOrigin;

public final class LegacyBabricFabricContainer extends LegacyModMenuBridge.LegacyModContainerImpl implements AutoCloseable {
    private final LegacyModContainer container;
    private final ModMetadata originalMetadata;
    private final URI archiveUri;
    private FileSystem fileSystem;
    private boolean ownsFileSystem;
    private boolean closed;

    public LegacyBabricFabricContainer(LegacyModContainer container) throws IOException {
        super(container);
        if(container.loadedJar==null) throw new IOException("Unprepared Babric archive");
        this.container=container;
        originalMetadata=readMetadata(container);
        archiveUri=URI.create("jar:"+container.loadedJar.toPath().toAbsolutePath().normalize().toUri());
    }

    public LegacyModContainer legacyContainer() { return container; }
    public boolean ownsClass(String binaryName) {return container.classLoader instanceof LegacyClassLoader loader&&loader.ownerOf(binaryName)==container;}
    @Override public ModMetadata getMetadata() { return originalMetadata; }

    private static ModMetadata readMetadata(LegacyModContainer container) throws IOException {
        try(ZipFile zip=LegacyArchiveLayout.open(container.jar)) {
            var entry=zip.getEntry("fabric.mod.json");
            if(entry==null||entry.getSize()<0||entry.getSize()>(1<<20)) throw new IOException("Missing or invalid original Fabric metadata");
            try(InputStream in=zip.getInputStream(entry)) {
                var method=net.fabricmc.loader.impl.metadata.ModMetadataParser.class.getDeclaredMethod("readModMetadata",InputStream.class,boolean.class);
                method.setAccessible(true);
                byte[] raw=in.readNBytes((1<<20)+1);if(raw.length>1<<20||raw.length!=entry.getSize())throw new IOException("Changed/oversized original Fabric metadata");
                byte[] projected=com.legacybridge.bridge.LegacyRetroBlocksDependency.project(container.jar,raw);
                Object result=method.invoke(null,new java.io.ByteArrayInputStream(projected),false);
                if(!(result instanceof ModMetadata metadata)||!container.id.equals(metadata.getId())) throw new IOException("Original Fabric metadata ID mismatch");
                return metadata;
            }
        } catch(ReflectiveOperationException e) {throw new IOException("Cannot parse original Fabric metadata",e.getCause()==null?e:e.getCause());}
    }

    private synchronized Path root() throws IOException {
        if(closed) throw new IOException("Babric provider closed");
        if(fileSystem==null||!fileSystem.isOpen()) {
            try {fileSystem=FileSystems.newFileSystem(archiveUri,Map.of());ownsFileSystem=true;}
            catch(java.nio.file.FileSystemAlreadyExistsException exists) {fileSystem=FileSystems.getFileSystem(archiveUri);ownsFileSystem=false;}
        }
        return fileSystem.getPath("/");
    }

    @Override public List<Path> getRootPaths() {
        try {return List.of(root());} catch(IOException|RuntimeException failure) {Logger.warn("Cannot open Babric resource root for "+container.id+": "+failure);return List.of();}
    }
    @Override public Path getRoot() {return getRootPath();}
    @Override public Path getRootPath() {try{return root();}catch(IOException e){throw new IllegalStateException(e);}}
    @Override public Optional<Path> findPath(String name) {
        try {Path p=resolve(name); return Files.exists(p)?Optional.of(p):Optional.empty();}
        catch(RuntimeException|IOException failure){return Optional.empty();}
    }
    @Override public Path getPath(String name) {try{return resolve(name);}catch(IOException e){throw new IllegalArgumentException(e);}}
    private Path resolve(String name) throws IOException {
        if(name==null||name.indexOf('\0')>=0||name.indexOf(':')>=0) throw new IOException("Invalid Babric resource path");
        String normalized=name.replace('\\','/');
        for(String component:normalized.split("/")) if(component.equals("..")) throw new IOException("Invalid Babric resource traversal");
        Path base=root();Path file=base.resolve(normalized).normalize();
        if(!file.startsWith(base)) throw new IOException("Resource outside Babric root");
        return file;
    }

    @Override public ModOrigin getOrigin() {
        return new ModOrigin() {
            @Override public Kind getKind(){ return container.babricParentId==null?Kind.PATH:Kind.NESTED; }
            @Override public List<Path> getPaths(){if(getKind()!=Kind.PATH)throw new UnsupportedOperationException();return List.of(container.jar.toPath());}
            @Override public String getParentModId(){if(getKind()!=Kind.NESTED)throw new UnsupportedOperationException();return container.babricParentId;}
            @Override public String getParentSubLocation(){if(getKind()!=Kind.NESTED)throw new UnsupportedOperationException();return container.babricParentLocation;}
        };
    }
    @Override public Optional<ModContainer> getContainingMod(){return container.babricParentId==null?Optional.empty():FabricLoader.getInstance().getModContainer(container.babricParentId);}
    @Override public Collection<ModContainer> getContainedMods(){
        List<ModContainer> result=new ArrayList<>();
        for(ModContainer mod:FabricLoader.getInstance().getAllMods()) if(mod instanceof LegacyBabricFabricContainer child&&container.id.equals(child.container.babricParentId))result.add(child);
        return List.copyOf(result);
    }
    @Override public synchronized void close() {
        closed=true;
        if(fileSystem!=null&&ownsFileSystem&&fileSystem.isOpen())try{fileSystem.close();}catch(IOException e){Logger.warn("Cannot close Babric resource root: "+e);}
        fileSystem=null;
    }
}
