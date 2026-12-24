                                       
  
                                                                            
                                                                   
                                                                            
                                                                         
                                                                         
                                                                     
                                                                        
public class ACPage {

    public ACPage(String title) {
        com.legacybridge.Logger.info("[shim] ACPage stub created: " + title);
    }

    public void addAchievements(net.minecraft.src.Achievement[] achievements) {
        com.legacybridge.Logger.info("[shim] ACPage.addAchievements: " + (achievements == null ? 0 : achievements.length) + " entries (stubbed)");
    }
}
