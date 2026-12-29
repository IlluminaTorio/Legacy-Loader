package net.minecraft.src;



public class MapColor {
        public static final MapColor[] mapColorArray = new MapColor[64];
        public static final MapColor airColor=known(0,0),grassColor=known(1,8368696),
                sandColor=known(2,16247203),clothColor=known(3,10987431),
                tntColor=known(4,16711680),iceColor=known(5,10526975),
                ironColor=known(6,10987431),foliageColor=known(7,31744),
                snowColor=known(8,16777215),clayColor=known(9,10791096),
                dirtColor=known(10,12020271),stoneColor=known(11,7368816),
                waterColor=known(12,4210943),woodColor=known(13,6837042);
        public final int colorValue;
        public final int colorIndex;
        static {


                for (int i=14;i<mapColorArray.length;i++)mapColorArray[i]=new MapColor(i,i);
        }
        private static MapColor known(int index,int rgb){
                MapColor c=new MapColor(index,rgb);mapColorArray[index]=c;return c;
        }
        public MapColor(int colorIndex,int colorValue){
                this.colorIndex=colorIndex;this.colorValue=colorValue;
        }
        static net.minecraft.core.block.material.MaterialColor nativeColor(MapColor color){
                if(color==null||color.colorIndex<0||color.colorIndex>13||mapColorArray[color.colorIndex]!=color)return null;
                return switch(color.colorIndex){
                        case 0->net.minecraft.core.block.material.MaterialColor.none;
                        case 1->net.minecraft.core.block.material.MaterialColor.grass;
                        case 2->net.minecraft.core.block.material.MaterialColor.sand;
                        case 3->net.minecraft.core.block.material.MaterialColor.wool;
                        case 4->net.minecraft.core.block.material.MaterialColor.fire;
                        case 5->net.minecraft.core.block.material.MaterialColor.ice;
                        case 6->net.minecraft.core.block.material.MaterialColor.metal;
                        case 7->net.minecraft.core.block.material.MaterialColor.plant;
                        case 8->net.minecraft.core.block.material.MaterialColor.snow;
                        case 9->net.minecraft.core.block.material.MaterialColor.clay;
                        case 10->net.minecraft.core.block.material.MaterialColor.dirt;
                        case 11->net.minecraft.core.block.material.MaterialColor.stone;
                        case 12->net.minecraft.core.block.material.MaterialColor.water;
                        case 13->net.minecraft.core.block.material.MaterialColor.wood;
                        default->null;
                };
        }
}
