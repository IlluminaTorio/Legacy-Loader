package net.minecraft.src;
import java.util.function.Supplier;
import java.util.function.Consumer;
public class WatchableObject{
 private final int objectType,dataValueId;
 private Object watchedObject;
 private boolean isWatching=true;
 private final Supplier<Object> reader;
 private final Consumer<Object> writer;
 public WatchableObject(int type,int id,Object value){this(type,id,value,null,null);}
 WatchableObject(int type,int id,Object value,Supplier<Object> reader,Consumer<Object> writer){
  objectType=type;dataValueId=id;watchedObject=value;this.reader=reader;this.writer=writer;
 }
 public int getDataValueId(){return dataValueId;}
 public void setObject(Object value){watchedObject=value;if(writer!=null)writer.accept(value);}
 public Object getObject(){return reader==null?watchedObject:reader.get();}
 public int getObjectType(){return objectType;}
 public void setWatching(boolean value){isWatching=value;}
}
