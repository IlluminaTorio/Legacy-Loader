package net.minecraft.src;

                                                                                  
public interface IProgressUpdate extends net.minecraft.core.world.ProgressListener {
    void displayProgressMessage(String text);
    void displayLoadingString(String stage);
    void setLoadingProgress(int percent);

    default void progressStart(String message) { displayProgressMessage(message); }
    default void progressStage(String stage) { displayLoadingString(stage); }
    default void progressStagePercentage(int percent) { setLoadingProgress(percent); }
    default void progressStop() { setLoadingProgress(100); }
}
