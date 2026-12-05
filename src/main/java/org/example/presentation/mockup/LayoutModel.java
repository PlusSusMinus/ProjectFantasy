package org.example.presentation.mockup;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/** Reference-space configuration only; no combat data or asset files. */
public final class LayoutModel {
    public static final int WIDTH = 1920, HEIGHT = 1080;
    public static final Bounds ACTION_PANEL = new Bounds(40,740,1190,300);
    public static Bounds actionSlot(int index) {
        if(index<0 || index>=4) throw new IllegalArgumentException("Invalid slot");
        int left=ACTION_PANEL.x()+210, gap=16;
        int width=(ACTION_PANEL.width()-210-20-3*gap)/4;
        return new Bounds(left+index*(width+gap),780,width,190);
    }
    public record Bounds(int x, int y, int width, int height) {
        public Bounds {
            if (x < 0 || y < 0 || width < 1 || height < 1 || (long)x + width > WIDTH || (long)y + height > HEIGHT)
                throw new IllegalArgumentException("Rectangle must be positive and inside the reference canvas.");
        }
    }
    public record Guide(String role, Color color, Bounds bounds) {
        public String id() { return role.split(":",2)[0]; }
        @Override public String toString() { return role; }
    }
    public record Viewport(double scale, double x, double y) { }
    private final List<Guide> guides = new ArrayList<>();
    public LayoutModel() { reset(); }
    public List<Guide> guides() { return List.copyOf(guides); }
    /** Icons stay in their action column; portrait stays in its reserved panel region. */
    public static Bounds editArea(int index) {
        if(index>=4) { var s=actionSlot(index-4); return new Bounds(s.x(),s.y(),s.width(),80); }
        if(index==3) return new Bounds(60,780,170,240);
        return new Bounds(0,0,WIDTH,HEIGHT);
    }
    private static void validateArea(int index,Bounds b) {
        var a=editArea(index);
        if(b.x()<a.x() || b.y()<a.y() || b.x()+b.width()>a.x()+a.width() || b.y()+b.height()>a.y()+a.height())
            throw new IllegalArgumentException("Portrait/icon must fit its reserved panel area.");
    }
    public void update(int index, Bounds bounds) {
        validateArea(index,bounds);
        Guide old = guides.get(index);
        guides.set(index, new Guide(old.role(), old.color(), bounds));
    }
    /** Complete validation before mutation; IDs are stable A/B/C/P/I1-I4. */
    public void apply(java.util.Map<String,Bounds> configuration) {
        var expected=guides.stream().map(Guide::id).collect(java.util.stream.Collectors.toSet());
        if(!configuration.keySet().equals(expected) || configuration.values().stream().anyMatch(java.util.Objects::isNull))
            throw new IllegalArgumentException("Missing or unknown rectangle IDs.");
        for(int i=0;i<guides.size();i++) validateArea(i,configuration.get(guides.get(i).id()));
        for(int i=0;i<guides.size();i++) update(i,configuration.get(guides.get(i).id()));
    }
    public void reset() {
        guides.clear();
        add("A: Ifrit combat artwork", Color.RED, 180, 220, 280, 320);
        add("B: Saria combat artwork", new Color(0,125,100), 540, 220, 280, 320);
        add("C: Training Enemy artwork", new Color(130,50,190), 1430, 220, 280, 320);
        add("P: Selected portrait", Color.BLUE, 70, 810, 128, 128);
        for (int i=0;i<4;i++) add("I"+(i+1)+": Skill icon", new Color(170,90,0), actionSlot(i).x()+12, 790, 64,64);
    }
    private void add(String label, Color color, int x,int y,int w,int h) {
        guides.add(new Guide(label,color,new Bounds(x,y,w,h)));
    }
    /** Fit in Java UI coordinates, not physical display pixels. Zero available space yields zero scale. */
    public static Viewport fit(int width,int height) {
        if(width<0 || height<0) throw new IllegalArgumentException("Negative preview size");
        double scale=Math.min(width/(double)WIDTH,height/(double)HEIGHT);
        return new Viewport(scale,Math.max(0,(width-WIDTH*scale)/2),Math.max(0,(height-HEIGHT*scale)/2));
    }
}



