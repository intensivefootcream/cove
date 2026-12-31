package io.github.intensivefootcream.cove;

/** Equal power for two uncorrelated sections of a field recording. */
final class Cross {
    static float head(float t){return t<=0?0:t>=1?1:(float)Math.sin(t*Math.PI/2);}
    static float tail(float t){return head(1-t);}
}
