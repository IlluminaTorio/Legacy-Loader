package net.minecraft.src;

import com.legacybridge.bridge.LegacyEntityBridge;
import com.legacybridge.gl.LegacyGL11;

import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;







public class RenderLiving extends Render {


        protected ModelBase mainModel;

        protected ModelBase renderPassModel;
        public boolean legacyDefaultSkin;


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
                float age = func_170_d(mob, partialTick);
                float bodyYaw = LegacyEntityBridge.getBodyYaw(mob, partialTick);
                float headYaw = LegacyEntityBridge.getHeadYaw(mob, partialTick);
                float headPitch = LegacyEntityBridge.getHeadPitch(mob, partialTick);
                float relativeHeadYaw = com.legacybridge.LegacyAngles.shortestDelta(bodyYaw, headYaw);
                if (mainModel != null) {
                        mainModel.onGround = func_167_c(mob, partialTick);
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
                String texture = LegacyEntityBridge.modEntityTexture(this, mob);


                if(texture!=null&&texture.startsWith("/assets/minecraft/textures/entity/char/"))texture="/mob/char.png";
                if(legacyDefaultSkin&&(texture==null||texture.isBlank()||LegacyEntityBridge.resolveModTexture(texture)==null))texture="/mob/char.png";
                if(mob instanceof net.minecraft.core.entity.player.Player player)LegacyEntityBridge.bindLegacyPlayerSkin(player);
                else if (texture != null) loadTexture(texture);
                LegacyGL11.glEnable(LegacyGL11.GL_ALPHA_TEST);
                if (mainModel != null) {
                        mainModel.setLivingAnimations(mob, swingPos, swingAmount, partialTick);
                        mainModel.render(swingPos, swingAmount, age, relativeHeadYaw, headPitch, scale);

                        for (int pass = 0; pass < 4; pass++) {
                                if (shouldRenderPass(mob, pass, partialTick)) {
                                        if (renderPassModel != null) {
                                                renderPassModel.render(swingPos, swingAmount, age,
                                                                relativeHeadYaw, headPitch, scale);
                                        }
                                        LegacyGL11.glDisable(LegacyGL11.GL_BLEND);
                                        LegacyGL11.glEnable(LegacyGL11.GL_ALPHA_TEST);
                                }
                        }
                        if(mob.getClass().getName().equals("EntityVillager")&&getClass().getName().equals("RenderVillager"))renderEquippedItems(mob,partialTick);


                        float brightness = mob.getBrightness(partialTick);
                        int tint = getColorMultiplier(mob, brightness, partialTick);
                        boolean hurt = mob.hurtTime > 0 || mob.deathTime > 0;
                        if (hurt || (tint >>> 24) != 0) {
                                LegacyGL11.glDisable(LegacyGL11.GL_TEXTURE_2D);
                                LegacyGL11.glDisable(LegacyGL11.GL_ALPHA_TEST);
                                LegacyGL11.glEnable(LegacyGL11.GL_BLEND);
                                LegacyGL11.glBlendFunc(LegacyGL11.GL_SRC_ALPHA, LegacyGL11.GL_ONE_MINUS_SRC_ALPHA);
                                LegacyGL11.glDepthFunc(LegacyGL11.GL_EQUAL);
                                try {
                                        if (hurt) renderTintPass(mob, swingPos, swingAmount, age, relativeHeadYaw, headPitch, scale, partialTick, brightness, 0, 0, .4f);
                                        if ((tint >>> 24) != 0) renderTintPass(mob, swingPos, swingAmount, age, relativeHeadYaw, headPitch, scale, partialTick,
                                                ((tint >>> 16) & 255) / 255f, ((tint >>> 8) & 255) / 255f, (tint & 255) / 255f, (tint >>> 24) / 255f);
                                } finally {
                                        LegacyGL11.glDepthFunc(LegacyGL11.GL_LEQUAL);
                                        LegacyGL11.glDisable(LegacyGL11.GL_BLEND);
                                        LegacyGL11.glEnable(LegacyGL11.GL_ALPHA_TEST);
                                        LegacyGL11.glEnable(LegacyGL11.GL_TEXTURE_2D);
                                        LegacyGL11.glColor4f(1,1,1,1);
                                }
                        }
                }
                LegacyGL11.glEnable(LegacyGL11.GL_CULL_FACE);
                LegacyGL11.glDisable(LegacyGL11.GL_BLEND);
                LegacyGL11.glEnable(LegacyGL11.GL_ALPHA_TEST);
                LegacyGL11.glPopMatrix();
        }

        private void renderTintPass(Mob mob, float swingPos, float swingAmount, float age, float headYaw, float headPitch, float scale, float partialTick, float r, float g, float b, float a) {
                LegacyGL11.glColor4f(r,g,b,a);
                mainModel.render(swingPos,swingAmount,age,headYaw,headPitch,scale);
                for(int pass=0;pass<4;pass++) if(func_27005_b(mob,pass,partialTick) && renderPassModel!=null) {
                        LegacyGL11.glColor4f(r,g,b,a);
                        renderPassModel.render(swingPos,swingAmount,age,headYaw,headPitch,scale);
                }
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
                return 0;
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
                LegacyGL11.glTranslatef((float) x, (float) y, (float) z);
        }


        protected boolean func_27005_b(net.minecraft.core.entity.Mob mob, int pass, float partialTick) {
                return shouldRenderPass(mob, pass, partialTick);
        }


        protected float func_170_d(net.minecraft.core.entity.Mob mob, float partialTick) {
                return LegacyEntityBridge.getAge(mob, partialTick);
        }


        protected float func_167_c(net.minecraft.core.entity.Mob mob, float partialTick) {
                return mob.getSwingProgress(partialTick);
        }

}
