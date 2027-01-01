package p1.journal;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import net.runelite.api.Quest;
import net.runelite.client.ui.PluginPanel;

final class JournalPanel extends PluginPanel
{
    private static final Color ACCENT = new Color(0xffda86), BG = new Color(0x131e20),
        TILE = new Color(0x142325), TEXT = new Color(0xf1e7ce), MUTED = new Color(0xacbeb5),
        BRASS = new Color(0xa88750), STONE = new Color(0x273436), INK = new Color(0x3c281c);
    private static final Font DISPLAY = new Font("Serif", Font.BOLD, 20);
    private final JTextArea note = new JTextArea();
    private final JButton track = button("Track");
    private final JButton pause = button("Pause");
    private final JLabel status = new JLabel("Ready");

    JournalPanel(Consumer<Quest> select)
    {
        super(false);
        setLayout(new BorderLayout(0, 10));
        setBorder(new EmptyBorder(8, 8, 10, 8));
        setBackground(BG);
        JPanel header = new JPanel(new BorderLayout(0, 8));
        header.setOpaque(false);
        JLabel title = new JLabel("Field Journal", new ImageIcon(crest(29, 33)), JLabel.LEFT);
        title.setIconTextGap(9);
        title.setForeground(ACCENT);
        title.setFont(DISPLAY);
        header.add(title, BorderLayout.NORTH);
        JComponent banner = new JComponent()
        {
            private final BufferedImage landscape = FieldArt.landscape();

            @Override
            protected void paintComponent(Graphics g)
            {
                g.drawImage(landscape, 0, 0, getWidth(), getHeight(), null);
            }
        };
        banner.setPreferredSize(new Dimension(200, 64));
        header.add(banner, BorderLayout.CENTER);

        Quest[] quests = Quest.values();
        Arrays.sort(quests, Comparator.comparing(Quest::getName));
        JComboBox<Quest> picker = new JComboBox<>(quests);
        picker.setSelectedItem(Quest.RUNE_MYSTERIES);
        picker.setPreferredSize(new Dimension(200, 30));
        picker.setMaximumRowCount(14);
        picker.setBackground(TILE);
        picker.setForeground(TEXT);
        picker.setBorder(BorderFactory.createLineBorder(BRASS));
        picker.setRenderer(new DefaultListCellRenderer()
        {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                boolean selected, boolean focus)
            {
                return super.getListCellRendererComponent(list,
                    value instanceof Quest ? ((Quest) value).getName() : "", index, selected, focus);
            }
        });
        header.add(picker, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JPanel paper = framePanel(true);
        JLabel heading = new JLabel("Field notes");
        heading.setFont(DISPLAY.deriveFont(17f));
        heading.setForeground(INK);
        paper.add(heading, BorderLayout.NORTH);
        note.setOpaque(false);
        note.setEditable(false);
        note.setLineWrap(true);
        note.setWrapStyleWord(true);
        note.setForeground(INK);
        note.setFont(font(13, false));
        note.setPreferredSize(new Dimension(170, 190));
        paper.add(note, BorderLayout.CENTER);
        add(paper, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(0, 8));
        footer.setOpaque(false);
        JPanel buttons = new JPanel(new GridLayout(1, 2, 6, 0));
        buttons.setOpaque(false);
        track.setBackground(ACCENT);
        buttons.add(track);
        buttons.add(pause);
        footer.add(buttons, BorderLayout.NORTH);
        status.setForeground(MUTED);
        status.setFont(font(11, false));
        footer.add(status, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);
        picker.addActionListener(e -> {
            select.accept(null);
            ready((Quest) picker.getSelectedItem());
        });
        track.addActionListener(e -> {
            select.accept((Quest) picker.getSelectedItem());
            display("Waiting for game data…", true);
        });
        pause.addActionListener(e -> {
            select.accept(null);
            display("Paused. Previous readings cleared. Select Track to start again.", false);
        });
        ready(Quest.RUNE_MYSTERIES);
    }

    private void ready(Quest quest)
    {
        display(quest.getName() + "\n\n" + (quest == Quest.RUNE_MYSTERIES
            ? "Select Track before starting the quest to watch for a change in stage and one new air talisman."
            : "Select Track to follow this quest’s status. Tracking stops when the quest is complete."), false);
    }

    void display(String text, boolean active)
    {
        note.setText(text);
        track.setEnabled(!active);
        pause.setEnabled(active);
        status.setText(active ? "Tracking  •  This session only" : "Idle  •  This session only");
    }

    private static Font font(int size, boolean bold)
    {
        return new Font("Dialog", bold ? Font.BOLD : Font.PLAIN, size);
    }
    static BufferedImage crest(int w,int h){
        BufferedImage image=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=image.createGraphics();
        int[] x={1,w-2,w-2,w*82/100,w/2,w*18/100,1};
        int[] y={1,1,h*58/100,h*79/100,h-2,h*79/100,h*58/100};
        g.setColor(new Color(0xa53d30));g.fillPolygon(x,y,7);
        g.setColor(BRASS);g.setStroke(new BasicStroke(w>=28?2f:1f));g.drawPolygon(x,y,7);
        g.setFont(DISPLAY.deriveFont(w*.52f));g.setColor(ACCENT);
        g.drawString("P1",(w-g.getFontMetrics().stringWidth("P1"))/2,h*61/100);
        g.dispose();return image;
    }
    private static JButton button(String text){
        JButton b=new JButton(text){
            protected void paintComponent(Graphics graphics){
                Graphics2D g=(Graphics2D)graphics.create();
                int w=getWidth(),h=getHeight();
                boolean accent=ACCENT.equals(getBackground());
                Color base=accent?new Color(0xc08c43):new Color(0x3a4e4e);
                if(!isEnabled())base=new Color(0x303c3c);
                else if(getModel().isPressed())base=base.darker();
                else if(getModel().isRollover())base=base.brighter();
                g.setPaint(new GradientPaint(0,0,base.brighter(),0,h,base.darker()));
                g.fillRect(0,0,w,h);g.setColor(new Color(0x121b1d));g.drawRect(0,0,w-1,h-1);
                g.setColor(hasFocus()?ACCENT:accent?BRASS:new Color(0x5d7370));g.drawRect(1,1,w-3,h-3);
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g.setFont(getFont());FontMetrics fm=g.getFontMetrics();
                g.setColor(!isEnabled()?new Color(0xbdc6be):accent?new Color(0x201907):TEXT);
                g.drawString(getText(),(w-fm.stringWidth(getText()))/2,(h-fm.getHeight())/2+fm.getAscent());
                g.dispose();
            }
        };
        b.setBackground(TILE); b.setFont(font(11,true));
        b.setPreferredSize(new Dimension(text.equals("▼")?24:82,28));
        b.setContentAreaFilled(false);b.setBorderPainted(false);b.setOpaque(false);
        b.setRolloverEnabled(true);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));return b;
    }
    private static JPanel framePanel(boolean paper){
        JPanel box=new JPanel(){
            protected void paintComponent(Graphics graphics){
                Graphics2D g=(Graphics2D)graphics.create();int w=getWidth(),h=getHeight();
                g.setPaint(new GradientPaint(0,0,paper?new Color(0xe2c184):STONE,0,h,paper?new Color(0xfae3ae):new Color(0x1e292b)));
                g.fillRect(0,0,w,h);
                Random random=new Random(14);
                for(int i=0;i<w*h/36;i++){
                    g.setColor(new Color(55,28,10,random.nextInt(23)+3));
                    g.fillRect(random.nextInt(w),random.nextInt(h),random.nextInt(4)+1,1);
                }
                g.setColor(BRASS);g.drawRect(0,0,w-1,h-1);
                g.setColor(paper?new Color(0xb38852):new Color(0x52605b));g.drawRect(4,4,w-9,h-9);
                for(int x:new int[]{4,w-5})for(int y:new int[]{4,h-5}){
                    g.setColor(new Color(0x463e2c));g.fillRect(x-3,y-3,7,7);
                    g.setColor(BRASS);g.fillRect(x-2,y-2,5,5);
                    g.setColor(ACCENT);g.fillRect(x-1,y-1,2,2);
                }
                g.dispose();
            }
        };
        box.setLayout(new BorderLayout(0,6));box.setBorder(new EmptyBorder(11,11,11,11));
        return box;
    }
}
