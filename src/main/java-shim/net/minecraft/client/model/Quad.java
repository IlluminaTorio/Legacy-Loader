package net.minecraft.client.model;

import com.legacybridge.gl.LegacyGL11;

   
                                                                        
                                                                            
                                            
   
public class Quad {
        public Vertex[] vertexPositions = new Vertex[0];
        public int nVertices;
        public boolean invertNormal;

        public Quad() {
        }

        public Quad(Vertex[] vertices) {
                this.vertexPositions = vertices;
                this.nVertices = vertices.length;
        }

           
                                                                             
                                                                                
                                      
           
        public Quad(Vertex[] verts, int u, int v, int u2, int v2) {
                this(verts, u, v, u2, v2, 64.0F, 32.0F);
        }

        public Quad(Vertex[] verts, int u, int v, int u2, int v2, float texW, float texH) {
                this(verts);
                float insetU = 0.0015625F / (64.0F / texW);
                float insetV = 0.003125F / (32.0F / texH);
                verts[0] = verts[0].setTexturePosition(u2 / texW - insetU, v / texH + insetV);
                verts[1] = verts[1].setTexturePosition(u / texW + insetU, v / texH + insetV);
                verts[2] = verts[2].setTexturePosition(u / texW + insetU, v2 / texH - insetV);
                verts[3] = verts[3].setTexturePosition(u2 / texW - insetU, v2 / texH - insetV);
        }

                                                                           
        public void flipFace() {
                Vertex[] flipped = new Vertex[vertexPositions.length];
                for (int i = 0; i < vertexPositions.length; i++) {
                        flipped[i] = vertexPositions[vertexPositions.length - 1 - i];
                }
                vertexPositions = flipped;
        }

                                                                                 
        public void draw(net.minecraft.src.Tessellator tessellator, float scale) {
                if (vertexPositions == null || vertexPositions.length < 3) return;
                LegacyGL11.glBegin(LegacyGL11.GL_QUADS);
                lb$emitFace(scale);
                LegacyGL11.glEnd();
        }

                                                                                         
        public void lb$emitFace(float scale) {
                                                      
                Vertex v0 = vertexPositions[0];
                Vertex v1 = vertexPositions[1];
                Vertex v2 = vertexPositions[2];
                float ex = v1.x - v0.x, ey = v1.y - v0.y, ez = v1.z - v0.z;
                float fx = v2.x - v0.x, fy = v2.y - v0.y, fz = v2.z - v0.z;
                float nx = ey * fz - ez * fy;
                float ny = ez * fx - ex * fz;
                float nz = ex * fy - ey * fx;
                float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
                if (len > 1.0E-4F) {
                        nx /= len;
                        ny /= len;
                        nz /= len;
                } else {
                        nx = 0;
                        ny = 1;
                        nz = 0;
                }
                if (invertNormal) {
                        nx = -nx;
                        ny = -ny;
                        nz = -nz;
                }
                LegacyGL11.glNormal3f(nx, ny, nz);
                for (Vertex v : vertexPositions) {
                        LegacyGL11.glTexCoord2f(v.texturePositionX, v.texturePositionY);
                        LegacyGL11.glVertex3f(v.x * scale, v.y * scale, v.z * scale);
                }
        }
}
