package com.relay.actionchat;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CommandParser {
    private CommandParser() {}
    public static class Action {
        public final String destination, query, url;
        Action(String destination,String query,String url) {
            this.destination=destination; this.query=query; this.url=url;
        }
    }
    private static String encode(String s) {
        try { return URLEncoder.encode(s, StandardCharsets.UTF_8.name()); }
        catch (java.io.UnsupportedEncodingException e) { throw new AssertionError(e); }
    }
    public static Action youtube(String query) {
        String q=query.trim();
        return new Action("YouTube",q.isEmpty()?"Home":q,
            q.isEmpty()?"https://www.youtube.com/":"https://www.youtube.com/results?search_query="+encode(q));
    }
    public static Action parse(String command) {
        if(command==null) return null;
        String s=command.trim();
        if(s.length()>500||s.isEmpty()) return null;
        Matcher pre=Pattern.compile("^(?:please\\s+)?(?:play|bajao|sunao|chalao)\\s+(.+)$",Pattern.CASE_INSENSITIVE).matcher(s);
        Matcher suf=Pattern.compile("^(.+?)\\s+(?:bajao|sunao|chalao)[.!]?$",Pattern.CASE_INSENSITIVE).matcher(s);
        String title=null;
        if(pre.matches())title=pre.group(1);else if(suf.matches())title=suf.group(1);
        if(title!=null) {
            title=title.replaceFirst("(?i)^(?:the\\s+)?song\\s+","")
                .replaceFirst("(?i)\\s+(?:on|par|pe)\\s+youtube[.!]?$","").trim();
            return title.isEmpty()?null:youtube(title);
        }
        if(Pattern.compile("(?i)\\byoutube\\b").matcher(s).find()) {
            String q=s.replaceAll("(?i)\\b(open|youtube|search|find|on|par|pe|karo|please|and)\\b"," ").trim().replaceAll("\\s+"," ");
            return youtube(q);
        }
        if(Pattern.compile("(?i)\\b(google|search|find)\\b").matcher(s).find()){
            String q=s.replaceAll("(?i)\\b(open|google|search|find|on|for|par|pe|karo|please)\\b"," ").trim().replaceAll("\\s+"," ");
            return new Action("Google",q.isEmpty()?"Home":q,q.isEmpty()?"https://www.google.com/":"https://www.google.com/search?q="+encode(q));
        }
        String l=s.toLowerCase(Locale.ROOT);
        if(l.equals("open instagram")||l.equals("instagram"))return new Action("Instagram","Home","https://www.instagram.com/");
        return null;
    }
}
