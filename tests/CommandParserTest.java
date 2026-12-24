import com.relay.actionchat.CommandParser;
public class CommandParserTest {
    static void check(String cmd,String query) {
        CommandParser.Action a=CommandParser.parse(cmd);
        if(a==null||!a.destination.equals("YouTube")||!a.query.equals(query))throw new AssertionError(cmd);
        System.out.println(cmd+" => "+a.url);
    }
    public static void main(String[] args){
        check("Play Brown Rang","Brown Rang");
        check("Brown Rang bajao","Brown Rang");
        check("Play song Brown Rang on YouTube","Brown Rang");
        check("Open YouTube search new song","new song");
        if(CommandParser.parse("hello")!=null)throw new AssertionError();
        System.out.println("All five parser checks passed.");
    }
}
