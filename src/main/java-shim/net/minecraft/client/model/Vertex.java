package net.minecraft.client.model;

import net.minecraft.src.Vec3D;

                                                                            
public class Vertex {
        public float x;
        public float y;
        public float z;
        public Vec3D vector3D;
        public float texturePositionX;
        public float texturePositionY;

        public Vertex() {
        }

        public Vertex(float x, float y, float z) {
                this(x, y, z, 0.0F, 0.0F);
        }

        public Vertex(float x, float y, float z, float u, float v) {
                this.x = x;
                this.y = y;
                this.z = z;
                this.vector3D = new Vec3D(x, y, z);
                this.texturePositionX = u;
                this.texturePositionY = v;
        }

                                                                                  
        public Vertex(Vertex copy, float u, float v) {
                this.x = copy.x;
                this.y = copy.y;
                this.z = copy.z;
                this.vector3D = copy.vector3D;
                this.texturePositionX = u;
                this.texturePositionY = v;
        }

           
                                                                           
                                                                          
                                                                              
                                                                         
                                                                       
                                                                           
                                                                        
                                                                           
                                                                             
                                                                  
           
        public Vertex setTexturePosition(float u, float v) {
                return new Vertex(this, u, v);
        }
}
