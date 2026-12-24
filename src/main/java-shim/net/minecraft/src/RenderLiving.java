package net.minecraft.src;

import com.legacybridge.bridge.LegacyEntityBridge;
import com.legacybridge.gl.LegacyGL11;

import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;

   
                                                                             
                                                                        
                                                                            
                                                                      
   
public class RenderLiving extends Render {

                                    
        protected ModelBase mainModel;
                                          
        protected ModelBase renderPassModel;

                                       
        public RenderLiving(ModelBase model, float shadowSize) {
                this.mainModel = model;
                this.shadowSize = shadowSize;
        }

                                                
        public void setRenderPassModel(ModelBase model) {
                this.renderPassModel = model;
        }

        @Override
        public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTick) {
                if (entity instanceof Mob) {
                        doRenderLiving((Mob) entity, x, y, z, yaw, partialTick);
                }
        }

                                                                                       
        public void doRenderLiving(Mob mob, double x, double y, double z, float yaw, float partialTick) {
                LegacyGL11.glPushMatrix();
                                                                           
                                                                             
                                                                             
                LegacyGL11.glTranslatef((float) x, (float) y, (float) z);
                LegacyGL11.glDisable(LegacyGL11.GL_CULL_FACE);
                float swingAmount = LegacyEntityBridge.getLimbYaw(mob, partialTick);
                float swingPos = LegacyEntityBridge.getLimbSwing(mob, partialTick);
                float age = LegacyEntityBridge.getAge(mob, partialTick);
                float bodyYaw = LegacyEntityBridge.getBodyYaw(mob, partialTick);
                float headYaw = LegacyEntityBridge.getHeadYaw(mob, partialTick);
                float headPitch = LegacyEntityBridge.getHeadPitch(mob, partialTick);
                if (mainModel != null) {
                        mainModel.onGround = swingAmount;
                        if (renderPassModel != null) renderPassModel.onGround = mainModel.onGround;
                        mainModel.isRiding = LegacyEntityBridge.isRiding(mob);
                        if (renderPassModel != null) renderPassModel.isRiding = mainModel.isRiding;
                }
                if (com.legacybridge.gl.LegacyGL11.ENT_TRACE < 30) {
                        com.legacybridge.gl.LegacyGL11.ENT_TRACE++;
                        com.legacybridge.Logger.info("[entrl] doRenderLiving " + mob.getClass().getSimpleName()
                                        + " xyz=" + String.format("%.1f/%.1f/%.1f", x, y, z)
                                        + " mainModel=" + (mainModel == null ? "NULL" : mainModel.getClass().getSimpleName())
                                        + " tex=" + com.legacybridge.bridge.LegacyEntityBridge.modEntityTexture(this, mob));
                }
                passSpecialRender(mob, x, y, z);
                rotateCorpse(mob, age, bodyYaw, partialTick);
                float scale = 0.0625F;
                LegacyGL11.glScalef(-1.0F, -1.0F, 1.0F);
                preRenderCallback(mob, partialTick);
                LegacyGL11.glTranslatef(0.0F, -24F * scale - 0.0078125F, 0.0F);
                if (headYaw - bodyYaw > 1.0F) bodyYaw = headYaw - 1.0F;
                String texture = LegacyEntityBridge.modEntityTexture(this, mob);
                if(mob instanceof net.minecraft.core.entity.player.Player player)LegacyEntityBridge.bindLegacyPlayerSkin(player);
                else if (texture != null) loadTexture(texture);
                LegacyGL11.glEnable(LegacyGL11.GL_ALPHA_TEST);
                if (mainModel != null) {
                        mainModel.setLivingAnimations(mob, swingPos, swingAmount, partialTick);
                        mainModel.render(swingPos, swingAmount, age, headYaw - bodyYaw, headPitch, scale);
                                              
                        for (int pass = 0; pass < 4; pass++) {
                                if (shouldRenderPass(mob, pass, partialTick)) {
                                        if (renderPassModel != null) {
                                                renderPassModel.render(swingPos, swingAmount, age,
                                                                headYaw - bodyYaw, headPitch, scale);
                                        }
                                        LegacyGL11.glDisable(LegacyGL11.GL_BLEND);
                                        LegacyGL11.glEnable(LegacyGL11.GL_ALPHA_TEST);
                                }
                        }
                        if(mob.getClass().getName().equals("EntityVillager")&&getClass().getName().equals("RenderVillager"))renderEquippedItems(mob,partialTick);
                }
                LegacyGL11.glEnable(LegacyGL11.GL_CULL_FACE);
                LegacyGL11.glDisable(LegacyGL11.GL_BLEND);
                LegacyGL11.glEnable(LegacyGL11.GL_ALPHA_TEST);
                LegacyGL11.glPopMatrix();
        }

                                                                      
        protected void rotateCorpse(Mob mob, float age, float bodyYaw, float partialTick) {
                LegacyGL11.glTranslatef(0.0F, 0.0F, 0.0F);
                if (mob.deathTime > 0) {
                        float death = ((float) mob.deathTime + partialTick - 1.0F) / 20.0F * 1.6F;
                        if (death < 0.0F) death = 0.0F;
                        if (death > 1.0F) death = 1.0F;
                        LegacyGL11.glRotatef(death * getDeathMaxRotation(mob), 0.0F, 0.0F, 1.0F);
                }
                LegacyGL11.glRotatef(180.0F - bodyYaw, 0.0F, 1.0F, 0.0F);
        }

                                                
        protected void preRenderCallback(Mob mob, float partialTick) {
        }

                                                
        protected boolean shouldRenderPass(Mob mob, int pass, float partialTick) {
                return false;
        }

                                                  
        protected int getColorMultiplier(Mob mob, float brightness, float partialTick) {
                return 0xFFFFFF;
        }

                                                  
        protected void renderEquippedItems(Mob mob, float partialTick) {
        }

                                                           
        protected void passSpecialRender(Mob mob, double x, double y, double z) {
        }

                                                 
        protected float getDeathMaxRotation(Mob mob) {
                return 90.0F;
        }

                                                                     
        protected void renderLivingLabel(Mob mob, String label, double x, double y, double z, int maxDist) {
        }

                                                                            

                                                                          
        protected void func_22012_b(net.minecraft.core.entity.Mob mob, double x, double y, double z) {
                passSpecialRender(mob, x, y, z);
        }

                                                                 
        protected boolean func_27005_b(net.minecraft.core.entity.Mob mob, int pass, float partialTick) {
                return false;
        }

                                                               
        protected float func_170_d(net.minecraft.core.entity.Mob mob, float partialTick) {
                return 0.0F;
        }

                                                                         
        protected float func_167_c(net.minecraft.core.entity.Mob mob, float partialTick) {
                return 0.0F;
        }

}
