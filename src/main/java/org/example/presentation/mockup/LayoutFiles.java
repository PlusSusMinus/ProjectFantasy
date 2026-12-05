package org.example.presentation.mockup;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
/** Strict UTF-8 layout-only format. Parse and validate before model mutation. */
public final class LayoutFiles {
    private LayoutFiles() { }
    public static void save(Path path, LayoutModel model) throws IOException {
        List<String> lines=new ArrayList<>(); lines.add("PROJECT_FANTASY_LAYOUT 1");
        for(var guide:model.guides()) {
            var b=guide.bounds();
            lines.add(guide.id()+","+b.x()+","+b.y()+","+b.width()+","+b.height());
        }
        Files.write(path,lines,StandardCharsets.UTF_8);
    }
    public static void load(Path path, LayoutModel model) throws IOException {
        model.apply(parse(Files.readAllLines(path,StandardCharsets.UTF_8)));
    }
    static Map<String,LayoutModel.Bounds> parse(List<String> lines) {
        if(lines.isEmpty() || !lines.get(0).equals("PROJECT_FANTASY_LAYOUT 1"))
            throw new IllegalArgumentException("Invalid header or unsupported version (expected 1).");
        Map<String,LayoutModel.Bounds> result=new LinkedHashMap<>();
        for(int i=1;i<lines.size();i++) {
            String[] p=lines.get(i).split(",",-1);
            if(p.length!=5) throw new IllegalArgumentException("Malformed rectangle at line "+(i+1));
            try {
                var b=new LayoutModel.Bounds(Integer.parseInt(p[1]),Integer.parseInt(p[2]),Integer.parseInt(p[3]),Integer.parseInt(p[4]));
                if(result.putIfAbsent(p[0],b)!=null) throw new IllegalArgumentException("Duplicate ID: "+p[0]);
            } catch(NumberFormatException e) { throw new IllegalArgumentException("Invalid integer at line "+(i+1),e); }
        }
        return result;
    }
}
