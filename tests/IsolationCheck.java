package io.github.intensivefootcream.cove;
import java.io.*;

/** Feed the same samples to the actual mix and a reference with no noise layer. */
public class IsolationCheck {
    public static void main(String[] args) throws Exception {
        int compared=0;
        for(int seed:new int[]{45671231,3891217}){
            Sound mix=new Sound(seed),wind=new Sound(seed),white=new Sound(seed);
            for(int block=0;block<560;block++){
                int color=block<275?0:2;
                float base=block<100?.7f:block<370?0:.57f;
                float pine=block<137?.28f:block<455?.84f:0;
                double time=block*512.0/48000;
                mix.levels(color,2,base,pine,time);
                wind.levels(8,2,0,pine,time);
                white.levels(2,5,.57f,0,time);
                for(int i=0;i<512;i++){
                    float y=mix.next(),w=wind.next(),z=white.next();
                    if(block>=100&&block<370&&(block!=100||i>=Sound.RAMP)){
                        if(y!=w)throw new AssertionError("Muted noise leaked at "+block+"/"+i);
                        compared++;
                    }
                    if(block>=456&&y!=z)throw new AssertionError("Not white alone");
                }
            }
            mix.levels(0,0,0,0,6);
            for(int i=0;i<2048;i++)if(mix.next()!=0&&i>=Sound.RAMP)throw new AssertionError("Residual output");
            for(int c=0;c<8;c++){
                Sound reference=new Sound(seed),switching=new Sound(seed);
                reference.levels(c,5,.5f,0,0);
                switching.levels((c+1)%8,5,.5f,0,0);
                boolean different=false;
                for(int j=0;j<8000;j++){
                    if(j==4000)switching.levels(c,5,.5f,0,.1);
                    float a=reference.next(),b=switching.next();
                    if(j<4000&&a!=b)different=true;
                    if(j>=4000+Sound.RAMP&&a!=b)throw new AssertionError("Old color at "+c);
                }
                if(!different)throw new AssertionError("Indistinguishable color "+c);
            }
        }
        System.out.println(compared+" identical wind samples with noise muted. Colour changes and total silence passed.");
    }
}
