package org.example.presentation.mockup;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class LayoutFilesTest {
    @TempDir Path directory;
    @Test void roundTripAndResetDoNotAlterSavedFile() throws Exception {
        LayoutModel model=new LayoutModel(); model.update(0,new LayoutModel.Bounds(20,30,120,140));
        Path file=directory.resolve("layout.txt"); LayoutFiles.save(file,model);
        var saved=model.guides(); String bytes=Files.readString(file);
        model.reset(); assertEquals(bytes,Files.readString(file));
        LayoutFiles.load(file,model); assertEquals(saved,model.guides());
    }
    @Test void everyInvalidLoadIsAtomic() throws Exception {
        LayoutModel model=new LayoutModel(); model.update(0,new LayoutModel.Bounds(1,2,3,4));
        Path file=directory.resolve("layout.txt"); LayoutFiles.save(file,model);
        String valid=Files.readString(file); var before=model.guides();
        List<String> invalid=List.of("",valid.replace("LAYOUT 1","LAYOUT 2"),
                valid+"A,1,2,3,4\n",valid.replace("A,1,2,3,4","Z,1,2,3,4"),
                valid.replace("A,1,2,3,4", "A,1,2,0,4"),valid.replace("A,1,2,3,4","A,1920,2,3,4"),
                valid.replace("A,1,2,3,4","A,no,2,3,4"),valid.replace("A,1,2,3,4","A,1,2"),
                valid.replaceAll("(?m)^A,.*\\R", ""));
        for(String bad:invalid) {
            Files.writeString(file,bad);
            assertThrows(IllegalArgumentException.class,()->LayoutFiles.load(file,model));
            assertEquals(before,model.guides());
        }
        assertThrows(java.io.IOException.class,()->LayoutFiles.load(directory.resolve("absent"),model));
        assertEquals(before,model.guides());
    }
    @Test void allDefaultActionSlotsAndIconsFitInsidePanelWithoutOverlap() {
        var panel=LayoutModel.ACTION_PANEL; var model=new LayoutModel();
        int previousRight=panel.x()+198;
        for(int i=0;i<4;i++) {
            var slot=LayoutModel.actionSlot(i); var icon=model.guides().get(i+4).bounds();
            assertTrue(slot.x()>previousRight);
            assertTrue(slot.x()+slot.width()<panel.x()+panel.width());
            assertTrue(slot.y()>=panel.y() && slot.y()+slot.height()<=panel.y()+panel.height());
            assertTrue(icon.x()>=slot.x() && icon.x()+icon.width()<=slot.x()+slot.width());
            assertTrue(icon.y()+icon.height()<=slot.y()+80);
            previousRight=slot.x()+slot.width();
        }
    }
}
