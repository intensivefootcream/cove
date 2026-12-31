package io.github.intensivefootcream.cove;

/** One continuously evolving channel. No file loops or per-sample allocations. */
final class Sound {
    static final int RATE=48000;
    static final String[] colors={"Brown","Pink","White","Green","Grey","Blue","Violet","Velvet","Black"};
    static final String[] notes={
        "Deep, soft rumble. Power falls about 6 dB per octave. Named for Brownian motion. Try it if hiss bothers you.",
        "Warm, even wash. Roughly equal power per octave, about 3 dB less per doubling of frequency. A gentle starting point.",
        "Bright, steady static. Equal power per hertz gives the treble more presence. Try it for masking small, sudden noises.",
        "A leafy midrange wash centred near 500 Hz. Green is an informal name and varies between apps.",
        "A soft scoop in the mids with more bass and air. A listening preset inspired by loudness curves, without hearing calibration.",
        "Fine spray. Power rises roughly 3 dB per octave. Kept low here because it can sound sharp.",
        "Very bright hiss, also called purple noise. Power rises about 6 dB per octave. Try a low level first.",
        "A soft, sparse patter made from scattered, filtered impulses. A texture from audio engineering.",
        "Silence in this layer. Black has no single definition. Use it for nature or music alone."};
    private int seed;
    private float old,prev,brown,p0,p1,p2,p3,p4,p5,p6,mid,lo,velvet;
    private final float[] mix=new float[8];
    private final float[] goal=new float[8];
    private final float[] delta=new float[8];
    static final int RAMP=384; // exactly 8 ms at 48 kHz
    private int ramp;
    Sound(int seed){this.seed=seed;}
    private float random(){
        int x=seed; x^=x<<13; x^=x>>>17; seed=x^(x<<5);
        return seed*4.656613e-10f;
    }
    void levels(int color,float base){
        // Retarget from the current sample. A mute reaches digital zero in finite time.
        boolean changed=false;
        for(int i=0;i<8;i++){
            float target=i==color?base:0f;
            if(goal[i]!=target){goal[i]=target;changed=true;}
        }
        if(changed){
            for(int i=0;i<8;i++)delta[i]=(goal[i]-mix[i])/RAMP;
            ramp=RAMP;
        }
    }
    float next(){
        if(ramp>0){
            if(--ramp==0)System.arraycopy(goal,0,mix,0,mix.length);
            else for(int i=0;i<8;i++)mix[i]+=delta[i];
        }
        float w=random();
        // Parallel leaky integrators approximate pink noise at audio frequencies.
        p0=.99886f*p0+w*.0555179f; p1=.99332f*p1+w*.0750759f;
        p2=.969f*p2+w*.153852f; p3=.8665f*p3+w*.3104856f;
        p4=.55f*p4+w*.5329522f; p5=-.7616f*p5-w*.016898f;
        float pink=(p0+p1+p2+p3+p4+p5+p6+w*.5362f)*.214f;
        p6=w*.115926f;
        brown=.996f*brown+w*.089f;
        mid+=.115f*(w-mid); lo+=.034f*(mid-lo);
        velvet=.85f*velvet+(w>.987f||w<-.987f?w:0);
        float b=brown*1.3f*mix[0]+pink*mix[1]+w*.65f*mix[2]+(mid-lo)*4*mix[3]
            +(.65f*brown+.4f*w)*mix[4]+(pink-old)*.69f*mix[5]+(w-prev)*.22f*mix[6]+velvet*.94f*mix[7];
        old=pink;prev=w;
        return b*.205f;
    }
    static short pcm(float level){return (short)(32767*level/(1+Math.abs(level)));}
}
