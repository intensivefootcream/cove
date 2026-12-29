package io.github.intensivefootcream.cove;
import java.io.*;
/** Run without an Android device. Optional output path receives float samples. */
public class AudioCheck {
    public static void main(String[] args) throws Exception {
        DataOutputStream out=args.length==0?null:new DataOutputStream(new BufferedOutputStream(new FileOutputStream(args[0])));
        for(int i=0;i<15;i++){
            Sound s=new Sound(2819283);
            double squares=0,peak=0;int samples=Sound.RATE*12;
            for(int j=0;j<samples;j++){
                if(j%512==0)s.levels(i<9?i:8,i<9?5:i-9,1,1,(double)j/Sound.RATE);
                float y=s.next();
                squares+=y*y;peak=Math.max(peak,Math.abs(y));
                if(!Float.isFinite(y)||Math.abs(Sound.pcm(y))>=32767)throw new AssertionError(i);
                if(out!=null)out.writeFloat(y);
            }
            double rms=Math.sqrt(squares/samples);
            System.out.printf("%s %.4f rms %.4f peak%n",i<9?Sound.colors[i]:Sound.places[i-9],rms,peak);
            if(i==8||i==14?rms!=0:rms<.01||rms>.30)throw new AssertionError(i);
        }
        if(out!=null)out.close();
    }
}
