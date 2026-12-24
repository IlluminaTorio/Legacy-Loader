package net.minecraft.src;

import com.mojang.nbt.tags.CompoundTag;

   
                                                                          
                                                                          
                                                                         
                                     
  
                                                                       
                                                                           
                                                                   
                                                                     
                                           
   
public class Packet230ModLoader extends net.minecraft.core.net.packet.Packet {

        public int packetType;
                                                                                    
        public int[] dataInt = new int[0];
        public float[] dataFloat = new float[0];
        public String[] dataString = new String[0];
        public int modId;
        public boolean k;
        public int[] intData = new int[0];
        public float[] floatData = new float[0];
        public String[] stringData = new String[0];
        public boolean isCompressed;
        public int chunkDataX;
        public int chunkDataY;
        public int chunkDataZ;
        public byte[] chunk1data;
        public byte[] chunk2data;
        public byte[] chunk3data;
        public byte[] chunk4data;
        public CompoundTag metadataTag;

        public Packet230ModLoader() {
        }

        public Packet230ModLoader(int packetType) {
                this.packetType = packetType;
        }

                                                                                  

        @Override
        public void read(java.io.DataInputStream in) throws java.io.IOException {
        }

        @Override
        public void write(java.io.DataOutputStream out) throws java.io.IOException {
        }

        @Override
        public void handlePacket(net.minecraft.core.net.handler.PacketHandler handler) {
        }

        @Override
        public int getEstimatedSize() {
                return size();
        }

        public int size() {
                int size = 1;
                size += 4 * intData.length;
                size += 4 * floatData.length;
                for (String s : stringData) {
                        size += 2 + (s == null ? 0 : s.length());
                }
                return size;
        }

        @Override
        public String toString() {
                return "Packet230ModLoader{type=" + packetType
                        + ", ints=" + intData.length
                        + ", floats=" + floatData.length
                        + ", strings=" + stringData.length + "}";
        }
}
