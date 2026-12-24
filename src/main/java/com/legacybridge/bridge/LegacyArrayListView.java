package com.legacybridge.bridge;

import java.util.*;
import java.util.function.*;

                                                                       
                                                                          
                                                                            
                                                                              
final class LegacyArrayListView<E> extends ArrayList<E> {
    private final List<E> backing;
    LegacyArrayListView(List<E> backing){this.backing=Objects.requireNonNull(backing);}
    boolean wraps(List<?> list){return backing==list;}
    @Override public int size(){return backing.size();}
    @Override public boolean isEmpty(){return backing.isEmpty();}
    @Override public boolean contains(Object o){return backing.contains(o);}
    @Override public int indexOf(Object o){return backing.indexOf(o);}
    @Override public int lastIndexOf(Object o){return backing.lastIndexOf(o);}
    @Override public E get(int i){return backing.get(i);}
    @Override public E set(int i,E e){return backing.set(i,e);}
    @Override public boolean add(E e){return backing.add(e);}
    @Override public void add(int i,E e){backing.add(i,e);}
    @Override public boolean addAll(Collection<? extends E> c){return backing.addAll(c);}
    @Override public boolean addAll(int i,Collection<? extends E> c){return backing.addAll(i,c);}
    @Override public E remove(int i){return backing.remove(i);}
    @Override public boolean remove(Object o){return backing.remove(o);}
    @Override public boolean removeAll(Collection<?> c){return backing.removeAll(c);}
    @Override public boolean retainAll(Collection<?> c){return backing.retainAll(c);}
    @Override public boolean containsAll(Collection<?> c){return backing.containsAll(c);}
    @Override public void clear(){backing.clear();}
    @Override protected void removeRange(int start,int end){backing.subList(start,end).clear();}
    @Override public Object[] toArray(){return backing.toArray();}
    @Override public <T> T[] toArray(T[] a){return backing.toArray(a);}
    @Override public Iterator<E> iterator(){return backing.iterator();}
    @Override public ListIterator<E> listIterator(){return backing.listIterator();}
    @Override public ListIterator<E> listIterator(int i){return backing.listIterator(i);}
    @Override public List<E> subList(int start,int end){return backing.subList(start,end);}
    @Override public Spliterator<E> spliterator(){return backing.spliterator();}
    @Override public void forEach(Consumer<? super E> a){backing.forEach(a);}
    @Override public boolean removeIf(Predicate<? super E> p){return backing.removeIf(p);}
    @Override public void replaceAll(UnaryOperator<E> u){backing.replaceAll(u);}
    @Override public void sort(Comparator<? super E> c){backing.sort(c);}
    @Override public void ensureCapacity(int n){}
    @Override public void trimToSize(){}
    @Override public Object clone(){return new ArrayList<>(backing);}
    @Override public boolean equals(Object other){return other==this||backing.equals(other);}
    @Override public int hashCode(){return backing.hashCode();}
    @Override public String toString(){return backing.toString();}
    private Object writeReplace(){return new ArrayList<>(backing);}
}
