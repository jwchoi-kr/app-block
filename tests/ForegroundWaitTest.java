package kr.jwchoi.appblock;

public final class ForegroundWaitTest {
    private static void expect(long actual,long expected){
        if(actual!=expected)throw new AssertionError(actual+" != "+expected);
    }
    public static void main(String[] args){
        ForegroundWait wait=new ForegroundWait();
        expect(wait.remaining(0,false),600000);
        expect(wait.remaining(123,true),600000);
        expect(wait.remaining(600122,true),1);
        expect(wait.remaining(600123,false),600000);
        expect(wait.remaining(1800123,true),600000);
        expect(wait.remaining(2400122,true),1);
        expect(wait.remaining(2400123,true),0);
        expect(wait.remaining(2400124,false),600000);
        expect(wait.remaining(2400125,true),600000);
        wait.reset();
        expect(wait.remaining(2600000,true),600000);
        expect(new ForegroundWait().remaining(9000000,true),600000);
        System.out.println("PASS foreground countdown");
    }
}
