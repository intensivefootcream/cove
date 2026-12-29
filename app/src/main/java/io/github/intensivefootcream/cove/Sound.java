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
    static final String[] places={"Soft rain","Ocean","Pine wind","Campfire","Stream","Off"};
    static final String[] details={"Fine rain with scattered drops","Slow breakers and receding foam","Low gusts through branches","Soft rumble with little crackles","Bubbling water over stones","Just noise or music"};
    private int seed;
    private float old,brown,p0,p1,p2,p3,p4,p5,p6,mid,lo,velvet;
    private float wind,rain,deep,drop,prev,crackle,u,v,k,life,stream;
    private final float[] mix=new float[14];
    private final float[] goal=new float[14];
    private float foam,gust;
    Sound(int seed){this.seed=seed;}
    private float random(){
        int x=seed; x^=x<<13; x^=x>>>17; seed=x^(x<<5);
        return seed*4.656613e-10f;
    }
    void levels(int color,int scene,float base,float nature,double sec){
        for(int i=0;i<14;i++)goal[i]=i==color?base:i==9+scene?nature:0;
        foam=(float)(.54+.32*Math.sin(sec*.76+.64*Math.sin(sec*.27))+.115*Math.sin(sec*1.52));
        gust=(float)(.62+.23*Math.sin(sec*.91)+.13*Math.sin(sec*.47));
    }
    float next(){
        for(int i=0;i<14;i++) mix[i]+=(goal[i]-mix[i])*.00032f;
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
            +(.65f*brown+.4f*w)*mix[4]+(pink-old)*.24f*mix[5]+(w-prev)*.22f*mix[6]+velvet*.94f*mix[7];
        old=pink;prev=w;
        float x=random(),t=random();
        wind+=.026f*(x-wind); deep+=.0065f*(wind-deep);
        rain+=.4f*(x-rain); stream+=.17f*(x-stream);
        drop=.993f*drop+(t>.998f?x:0);
        crackle=.996f*crackle+(t<-.9997f?x:0);
        // Damped, upward-sweeping resonator for a water bubble.
        if(t>.99945f){u=x;v=0;life=1;k=.04f+.13f*Math.abs(x);}
        if(life>.0001f){u-=v*k;v+=u*k;life*=.998f;k+=.000033f;}else{u=v=0;}
        float n=(rain*1.32f+wind*3+drop*x*1.35f)*mix[9]
            +((wind*6+deep*9)*foam+rain*foam*foam*1.34f)*mix[10]
            +(wind*4+deep*18)*gust*mix[11]
            +(deep*10+crackle*(1.9f*x+1.3f)+drop*rain*.57f)*mix[12]
            +(stream*1.9f+life*v*.63f+wind*1.7f)*mix[13];
        return (b+n)*.205f;
    }
    static short pcm(float level){return (short)(32767*level/(1+Math.abs(level)));}
}
