package net.minecraft.client.model;

import java.util.ArrayList;
import java.util.List;

import com.legacybridge.gl.LegacyGL11;

import net.minecraft.src.Tessellator;

   
                                                                           
                                                                          
                                                                        
                                                                       
                                                                   
   
public class ModelPart {
        public float textureWidth = 64.0F;
        public float textureHeight = 32.0F;
        public int textureOffsetX;
        public int textureOffsetY;
        public float rotationPointX;
        public float rotationPointY;
        public float rotationPointZ;
        public float rotateAngleX;
        public float rotateAngleY;
        public float rotateAngleZ;
        public boolean mirror;
        public boolean showModel = true;
        public boolean isHidden;
        public float offsetX;
        public float offsetY;
        public float offsetZ;

        public final List<ModelPart> childModels = new ArrayList<ModelPart>();
        public final List<Quad> quads = new ArrayList<Quad>();

        public ModelPart() {
        }

        public ModelPart(int textureOffsetX, int textureOffsetY) {
                this.textureOffsetX = textureOffsetX;
                this.textureOffsetY = textureOffsetY;
        }

        public ModelPart setTextureSize(int w, int h) {
                this.textureWidth = w;
                this.textureHeight = h;
                return this;
        }

        public void setRotationPoint(float x, float y, float z) {
                this.rotationPointX = x;
                this.rotationPointY = y;
                this.rotationPointZ = z;
        }

        public void addBox(String name, float x, float y, float z, int w, int h, int d, float extra) {
                addBox(x, y, z, w, h, d, extra);
        }

        public void addBox(float x, float y, float z, int w, int h, int d) {
                addBox(x, y, z, w, h, d, 0.0F);
        }

           
                                                                               
                                                                   
           
        public void addBox(float x, float y, float z, int w, int h, int d, float extra) {
                float x2 = x + w;
                float y2 = y + h;
                float z2 = z + d;
                x -= extra;
                y -= extra;
                z -= extra;
                x2 += extra;
                y2 += extra;
                z2 += extra;
                if (mirror) {
                        float t = x2;
                        x2 = x;
                        x = t;
                }
                Vertex v0 = new Vertex(x, y, z);
                Vertex v1 = new Vertex(x2, y, z);
                Vertex v2 = new Vertex(x2, y2, z);
                Vertex v3 = new Vertex(x, y2, z);
                Vertex v4 = new Vertex(x, y, z2);
                Vertex v5 = new Vertex(x2, y, z2);
                Vertex v6 = new Vertex(x2, y2, z2);
                Vertex v7 = new Vertex(x, y2, z2);
                int tu = textureOffsetX;
                int tv = textureOffsetY;
                quads.add(boxQuad(new Vertex[]{v5, v1, v2, v6},
                        tu + d + w, tv + d, tu + d + w + d, tv + d + h));               
                quads.add(boxQuad(new Vertex[]{v0, v4, v7, v3},
                        tu, tv + d, tu + d, tv + d + h));                               
                quads.add(boxQuad(new Vertex[]{v5, v4, v0, v1},
                        tu + d, tv, tu + d + w, tv + d));                                     
                quads.add(boxQuad(new Vertex[]{v2, v3, v7, v6},
                        tu + d + w, tv, tu + d + w + w, tv + d));                                              
                                                                                 
                                                                                    
                                                                                
                                                                                          
                quads.add(boxQuad(new Vertex[]{v1, v0, v3, v2},
                        tu + d, tv + d, tu + d + w, tv + d + h));                               
                quads.add(boxQuad(new Vertex[]{v4, v5, v6, v7},
                        tu + d + w + d, tv + d, tu + d + w + d + w, tv + d + h));               
        }

        private Quad boxQuad(Vertex[] verts, int u, int v, int u2, int v2) {
                return new Quad(verts, u, v, u2, v2, textureWidth, textureHeight);
        }

        public void addChild(ModelPart child) {
                childModels.add(child);
        }

                                                                              
        public void render(float scale) {
                if (isHidden || !showModel) return;
                if (quads.isEmpty() && childModels.isEmpty()) return;
                LegacyGL11.glPushMatrix();
                boolean rotated = rotateAngleX != 0.0F || rotateAngleY != 0.0F || rotateAngleZ != 0.0F;
                if (rotated) {
                        LegacyGL11.glTranslatef(rotationPointX * scale, rotationPointY * scale, rotationPointZ * scale);
                        if (rotateAngleZ != 0.0F) LegacyGL11.glRotatef(rotateAngleZ * 57.29578F, 0.0F, 0.0F, 1.0F);
                        if (rotateAngleY != 0.0F) LegacyGL11.glRotatef(rotateAngleY * 57.29578F, 0.0F, 1.0F, 0.0F);
                        if (rotateAngleX != 0.0F) LegacyGL11.glRotatef(rotateAngleX * 57.29578F, 1.0F, 0.0F, 0.0F);
                } else {
                        LegacyGL11.glTranslatef(rotationPointX * scale, rotationPointY * scale, rotationPointZ * scale);
                }
                if (offsetX != 0.0F || offsetY != 0.0F || offsetZ != 0.0F) {
                        LegacyGL11.glTranslatef(offsetX, offsetY, offsetZ);
                }
                lb$drawQuads(scale);
                for (ModelPart child : childModels) {
                        child.render(scale);
                }
                LegacyGL11.glPopMatrix();
        }

                                                                          
                                                                              
                                                                                
        private void lb$drawQuads(float scale) {
                if (!LegacyGL11.canBatchLegacyEntityQuads()) {
                        for (Quad q : quads) q.draw(Tessellator.instance, scale);
                        return;
                }
                boolean open = false;
                try {
                        for (Quad q : quads) {
                                if (q != null && q.getClass() == Quad.class && q.vertexPositions != null && q.vertexPositions.length == 4) {
                                        if (!open) { LegacyGL11.glBegin(LegacyGL11.GL_QUADS); open = true; }
                                        q.lb$emitFace(scale);
                                } else {
                                        if (open) { open = false; LegacyGL11.glEnd(); }
                                        if (q != null) q.draw(Tessellator.instance, scale);
                                }
                        }
                } finally {
                        if (open) LegacyGL11.glEnd();
                }
        }

                                                                            
        public void renderWithRotation(float scale) {
                if (isHidden || !showModel) return;
                LegacyGL11.glPushMatrix();
                LegacyGL11.glTranslatef(rotationPointX * scale, rotationPointY * scale, rotationPointZ * scale);
                if (rotateAngleZ != 0.0F) LegacyGL11.glRotatef(rotateAngleZ * 57.29578F, 0.0F, 0.0F, 1.0F);
                if (rotateAngleY != 0.0F) LegacyGL11.glRotatef(rotateAngleY * 57.29578F, 0.0F, 1.0F, 0.0F);
                if (rotateAngleX != 0.0F) LegacyGL11.glRotatef(rotateAngleX * 57.29578F, 1.0F, 0.0F, 0.0F);
                lb$drawQuads(scale);
                LegacyGL11.glPopMatrix();
        }

                                                                               
                                                                                
        public void postRender(float scale) {
                if (isHidden) return;
                LegacyGL11.glTranslatef(rotationPointX * scale, rotationPointY * scale, rotationPointZ * scale);
                if (rotateAngleZ != 0.0F) LegacyGL11.glRotatef(rotateAngleZ * 57.29578F, 0.0F, 0.0F, 1.0F);
                if (rotateAngleY != 0.0F) LegacyGL11.glRotatef(rotateAngleY * 57.29578F, 0.0F, 1.0F, 0.0F);
                if (rotateAngleX != 0.0F) LegacyGL11.glRotatef(rotateAngleX * 57.29578F, 1.0F, 0.0F, 0.0F);
        }

        public void renderAll(float scale) {
                render(scale);
        }

        public void setPositionAndRotation(float x, float y, float z, float rx, float ry, float rz) {
                this.rotationPointX = x;
                this.rotationPointY = y;
                this.rotationPointZ = z;
                this.rotateAngleX = rx;
                this.rotateAngleY = ry;
                this.rotateAngleZ = rz;
        }

        public void setTextureOffset(int x, int y) {
                this.textureOffsetX = x;
                this.textureOffsetY = y;
        }
}
