package kr.jwchoi.appblock;

// A countdown belongs to one visible dialog. No elapsed time survives recreation.
final class ForegroundWait {
    static final long DURATION=10*60_000L;
    private long started=-1;

    void reset(){started=-1;}

    long remaining(long now,boolean focused){
        if(!focused)reset();
        else if(started<0)started=now;
        return started<0?DURATION:Math.max(0,DURATION-(now-started));
    }
}
