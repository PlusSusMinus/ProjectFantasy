package org.example.presentation.mockup;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class LayoutModelTest {
    @Test void fitPreservesAspectAndCentersLetterboxing() {
        for(int[] area:new int[][]{{1000,1000},{1600,500},{0,0}}) {
            var v=LayoutModel.fit(area[0],area[1]);
            assertEquals(area[0],2*v.x()+1920*v.scale(),.00001);
            assertEquals(area[1],2*v.y()+1080*v.scale(),.00001);
            assertTrue(v.x()>=0 && v.y()>=0);
            assertTrue(v.x()<.00001 || v.y()<.00001);
        }
    }
    @Test void invalidBoundsCannotChangeModelAndResetRestoresEdits() {
        LayoutModel m=new LayoutModel();var original=m.guides();
        assertThrows(IllegalArgumentException.class,()->m.update(0,new LayoutModel.Bounds(1900,0,30,10)));
        assertThrows(IllegalArgumentException.class,()->new LayoutModel.Bounds(0,0,0,10));
        assertThrows(IllegalArgumentException.class,()->new LayoutModel.Bounds(Integer.MAX_VALUE,0,10,10));
        assertEquals(original,m.guides());
        m.update(0,new LayoutModel.Bounds(1,2,100,200));
        LayoutModel.fit(800,600);assertEquals(100,m.guides().get(0).bounds().width());
        m.reset();assertEquals(original,m.guides());
    }
}

