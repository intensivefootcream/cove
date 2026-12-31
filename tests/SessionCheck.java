package io.github.intensivefootcream.cove;
public class SessionCheck {
    static void test(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        Session s=new Session();long m=60000;
        s.start(25,5,4,0);s.pause(m);test(s.elapsed(5*m)==m);
        s.resume(6*m);s.extend();test(s.left(6*m)==29*m);
        test(s.advance(35*m)&&s.onBreak()&&s.round()==1);
        test(s.advance(125*m)&&s.onBreak()&&s.last()&&s.left(125*m)==15*m);
        test(!s.advance(140*m));
        s.start(10,2,3,0);test(s.next(m)&&s.left(m)==2*m);test(!s.advance(27*m));
        s.start(0,0,1,0);s.extend();test(s.advance(500*m)&&s.elapsed(500*m)==500*m&&s.span==0);
        s.start(1,0,1,0);test(!s.advance(m));
        for(int i=0;i<=12000;i++){
            float a=Cross.tail(i/12000f),b=Cross.head(i/12000f);
            test(Math.abs(a*a+b*b-1)<.000001);
        }
        test(Cross.head(0)==0&&Cross.tail(1)==0);
        System.out.println("Timers and equal-power curve passed.");
    }
}
