package org.example.presentation.mockup;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/** Separate temporary desktop planning tool. All Swing creation and updates occur on the EDT. */
public final class LayoutMockupMain {
    public static void main(String[] args) { SwingUtilities.invokeLater(LayoutMockupMain::open); }
    private static void open() {
        LayoutModel model=new LayoutModel();
        JFrame frame=new JFrame("Project Fantasy - layout planning only");
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        JLabel metrics=new JLabel();
        JSplitPane split = createSplit(model, metrics);
        frame.add(split);
        frame.add(metrics, BorderLayout.SOUTH);
        frame.pack(); // Realize window decorations before sizing the outer frame.
        GraphicsConfiguration display = frame.getGraphicsConfiguration();
        Rectangle screen = display.getBounds();
        Insets reserved = Toolkit.getDefaultToolkit().getScreenInsets(display);
        int usableWidth = screen.width - reserved.left - reserved.right;
        int usableHeight = screen.height - reserved.top - reserved.bottom;
        frame.setMinimumSize(new Dimension(Math.min(800, usableWidth), Math.min(480, usableHeight)));
        int width = Math.min(1400, usableWidth);
        int height = Math.min(900, usableHeight);
        frame.setBounds(screen.x + reserved.left + (usableWidth - width) / 2,
                screen.y + reserved.top + (usableHeight - height) / 2, width, height);
        frame.validate();
        placeInitialDivider(split);
        frame.setVisible(true);
    }

    // Use the laid-out split's interior; later divider movements belong to the user.
    static void placeInitialDivider(JSplitPane split) {
        int desired = split.getWidth() - split.getInsets().right - split.getDividerSize()
                - split.getRightComponent().getPreferredSize().width;
        split.setDividerLocation(Math.max(split.getInsets().left, desired));
    }

    static JSplitPane createSplit(LayoutModel model, JLabel metrics) {
        Preview preview=new Preview(model,metrics);
        InspectorPanel inspector = new InspectorPanel();
        inspector.addControl(new JLabel("Layout inspector (reference units)"));
        JComboBox<String> selection=new JComboBox<>(model.guides().stream().map(LayoutModel.Guide::role).toArray(String[]::new));
        inspector.addControl(selection);
        JTextArea details = inspector.addText("");
        JSpinner[] fields=new JSpinner[4];
        String[] names={"X — from left","Y — from top","Width","Height"};
        String[] tips = {"Move the top-left corner right as X increases.",
                "Move the top-left corner down as Y increases.",
                "Extend right from the same X.", "Extend down from the same Y."};
        for(int i=0;i<4;i++) {
            fields[i]=new JSpinner(new SpinnerNumberModel(i<2?0:1,i<2?0:1,i%2==0?1920:1080,1));
            JLabel label = new JLabel(names[i]);
            label.setLabelFor(fields[i]);
            label.setToolTipText(tips[i]);
            fields[i].setToolTipText(tips[i]);
            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.add(label, BorderLayout.WEST);
            row.add(fields[i], BorderLayout.CENTER);
            inspector.addControl(row);
        }
        boolean[] updating={false};
        Runnable sync=()->{
            updating[0]=true;
            var guide=model.guides().get(selection.getSelectedIndex());
            var b=guide.bounds();
            details.setText(guide.role()+"\n"+b.width()+" x "+b.height()+" reference pixels; X "+b.x()+", Y "+b.y());
            int[] values={b.x(),b.y(),b.width(),b.height()};
            var area=LayoutModel.editArea(selection.getSelectedIndex());
            int[] minima={area.x(),area.y(),1,1};
            int[] maxima={area.x()+area.width()-b.width(),area.y()+area.height()-b.height(),area.x()+area.width()-b.x(),area.y()+area.height()-b.y()};
            for(int i=0;i<4;i++) {
                SpinnerNumberModel n=(SpinnerNumberModel)fields[i].getModel();
                n.setMinimum(minima[i]); n.setMaximum(maxima[i]); n.setValue(values[i]);
            }
            preview.selected=selection.getSelectedIndex(); updating[0]=false; preview.repaint();
        };
        for(JSpinner field:fields) field.addChangeListener(e->{
            if(updating[0]) return;
            model.update(selection.getSelectedIndex(),new LayoutModel.Bounds(
                    (int)fields[0].getValue(),(int)fields[1].getValue(),(int)fields[2].getValue(),(int)fields[3].getValue()));
            sync.run();
        });
        selection.addActionListener(e->sync.run());
        JButton reset=new JButton("Reset to default layout"); reset.addActionListener(e->{model.reset();sync.run();}); inspector.addControl(reset);
        for(boolean saving:new boolean[]{true,false}) {
            JButton button=new JButton(saving?"Save layout...":"Load layout...");
            button.addActionListener(e->{
                JFileChooser chooser=new JFileChooser();
                int answer=saving?chooser.showSaveDialog(inspector):chooser.showOpenDialog(inspector);
                if(answer!=JFileChooser.APPROVE_OPTION) return;
                var path=chooser.getSelectedFile().toPath();
                if(saving && java.nio.file.Files.exists(path) && JOptionPane.showConfirmDialog(inspector,
                        "Replace this layout file?", "Confirm save", JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
                try {
                    if(saving) LayoutFiles.save(path,model); else { LayoutFiles.load(path,model);sync.run(); }
                    JOptionPane.showMessageDialog(inspector,saving?"Layout saved.":"Layout loaded.");
                } catch(java.io.IOException | IllegalArgumentException error) {
                    JOptionPane.showMessageDialog(inspector,error.getMessage(),"Layout file error",JOptionPane.ERROR_MESSAGE);
                }
            }); inspector.addControl(button);
        }
        JCheckBox guides=new JCheckBox("Dimensions and layout guides",true);
        guides.addActionListener(e->{preview.labels=guides.isSelected();preview.repaint();}); inspector.addControl(guides);
        inspector.addText("X and Y locate the top-left corner on the reference canvas. Width grows right and height grows down from that corner. Window borders, preview margins and the inspector are outside the canvas.");
        JScrollPane controls = inspector.scrollPane();
        JSplitPane split=new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,preview,controls); split.setResizeWeight(1);
        sync.run();
        return split;
    }
    private static final class Preview extends JPanel {
        private final LayoutModel model;
        private final JLabel metrics;
        private boolean labels=true;
        private int selected;
        Preview(LayoutModel model,JLabel metrics) {
            this.model=model; this.metrics=metrics;
            setMinimumSize(new Dimension(0,0)); setBackground(new Color(35,40,50));
            addComponentListener(new ComponentAdapter(){@Override public void componentResized(ComponentEvent e){updateMetrics();}});
        }
        private void updateMetrics() {
            var v=LayoutModel.fit(getWidth(),getHeight());
            metrics.setText(String.format(" Reference: 1920 x 1080 | Scale: %.1f%% | Canvas preview: %.1f x %.1f Java UI coordinates | Source artwork: undecided",
                    v.scale()*100,1920*v.scale(),1080*v.scale()));
        }
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            var v=LayoutModel.fit(getWidth(),getHeight());
            if(v.scale()==0) return;
            Graphics2D g=(Graphics2D)graphics.create();
            g.translate(v.x(),v.y());g.scale(v.scale(),v.scale());g.clipRect(0,0,1920,1080);
            g.setColor(new Color(239,242,247));g.fillRect(0,0,1920,1080);
            g.setFont(new Font(Font.SANS_SERIF,Font.PLAIN,24));
            box(g,40,30,1840,90,"PROJECT FANTASY / SAMPLE LAYOUT ONLY","Round 2 | Active: Saria | Source artwork resolution undecided");
            box(g,120,140,740,65,"PLAYER SIDE - 2 sample allies");
            box(g,1370,140,400,65,"OPPOSING SIDE");
            unit(g,180,"Ifrit",90,100,"2 / 3 SP","Effect: none");
            unit(g,540,"Saria",50,140,"1 / 3 SP","Effect: Shielding (sample)");
            unit(g,1430,"Training Enemy",38,60,"2 / 3 SP","Effect: none");
            box(g,40,740,1190,300,"Selected: Saria | SAMPLE controls");
            String[] actions={"First Aid","Shielding","Action 3: layout-only","Action 4: layout-only"};
                        for(int i=0;i<4;i++) {
                var slot=LayoutModel.actionSlot(i);
                box(g,slot.x(),slot.y()+80,slot.width(),slot.height()-80,actions[i],"No interaction");
            }
            box(g,1260,740,620,135,"Description / target feedback","Sample: Shielding - self target","Temporary effect duration preview");
            box(g,1260,900,620,140,"Combat log (sample text)","Saria activated Shielding.","Training Enemy: 3 -> 1 damage.");
            for(int i=0;i<model.guides().size();i++) {
                var asset=model.guides().get(i);var b=asset.bounds();
                g.setColor(Color.WHITE);g.fillRect(b.x(),b.y(),b.width(),b.height());
                g.setColor(asset.color());g.setStroke(new BasicStroke(i==selected?5:3));g.drawRect(b.x(),b.y(),b.width(),b.height());
                Graphics2D text=(Graphics2D)g.create();text.clipRect(b.x(),b.y(),b.width(),b.height());
                int fontSize=Math.max(1,Math.min(21,Math.min(b.height()/3,(int)(b.width()/(asset.id().length()*.6)))));
                text.setFont(new Font(Font.SANS_SERIF,Font.BOLD,fontSize));
                text.drawString(asset.id(),b.x()+2,b.y()+fontSize+2);
                if(labels && b.width()>=160 && b.height()>=60) text.drawString(b.width()+" x "+b.height()+" ref px",b.x()+2,b.y()+fontSize*2+4);
                text.dispose();
            }
            if(labels) {g.setColor(Color.GRAY);g.setStroke(new BasicStroke(1));g.drawLine(960,120,960,710);g.drawRect(40,130,1840,580);}
            g.dispose();
        }
        private void unit(Graphics2D g,int x,String name,int hp,int max,String sp,String effect) {
            box(g,x,560,300,150,name+" | "+hp+" / "+max+" HP",sp,effect);
            g.setColor(Color.LIGHT_GRAY);g.fillRect(x+10,690,280,10);
            g.setColor(new Color(30,135,85));g.fillRect(x+10,690,280*hp/max,10);
        }
        private void box(Graphics2D g,int x,int y,int w,int h,String... lines) {
            g.setColor(Color.WHITE);g.fillRect(x,y,w,h);g.setColor(new Color(65,80,100));g.setStroke(new BasicStroke(2));g.drawRect(x,y,w,h);
            Font previous=g.getFont();
            for(int i=0;i<lines.length;i++) {
                int size=Math.min(24,(int)((w-24)/(Math.max(1,lines[i].length())*.6)));
                g.setFont(previous.deriveFont((float)Math.max(1,size)));
                g.drawString(lines[i],x+12,y+30+i*32);
            }
            g.setFont(previous);
        }
    }
}



