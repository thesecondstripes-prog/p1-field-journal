package p1.journal;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.image.BufferedImage;
import java.util.Random;

/** Original pixel landscape for the journal. */
final class FieldArt {
    static final int WIDTH = 448, HEIGHT = 146;
    private final Random rng = new Random(712);
    private final Graphics2D p;

    private FieldArt(Graphics2D graphics) {
        p = graphics;
    }

    /** Each caller owns its image. Render once and reuse it across repaints. */
    static BufferedImage landscape() {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            new FieldArt(graphics).paintLandscape();
        } finally {
            graphics.dispose();
        }
        return image;
    }

    private void box(int x,int y,int w,int h,int c){
        p.setColor(new Color(c));p.fillRect(x,y,w,h);
    }
    private void poly(int c,int... xy){
        Polygon q=new Polygon();
        for(int i=0;i<xy.length;i+=2)q.addPoint(xy[i],xy[i+1]);
        p.setColor(new Color(c));p.fillPolygon(q);
    }
    private void tower(int x,int floor,int r,int height,boolean roof){
        int y=floor-height;
        box(x-r,y,2*r+1,height,0x253749);
        box(x-r+1,y+1,2*r-1,height-1,0x72818b);
        box(x-r+1,y+1,r,height-1,0xb7aea1);
        box(x-r+1,y+1,2,height-1,0xe4c59c);
        for(int i=0;i<height/3;i++)box(x-r+2+rng.nextInt(2*r-3),y+1+rng.nextInt(height-3),2,1,0x8c8986);
        for(int j=7;j<height-3;j+=10){
            box(x-2,y+j-1,3,5,0x3b4051);box(x-2,y+j,1,3,0xffcb79);
            if(r>=7)box(x+4,y+j,2,4,0x394052);
        }
        box(x-r-2,y,2*r+5,3,0x38495c);
        box(x-r-2,y,2*r+5,1,0xe2c99f);
        if(roof){
            int cap=y-r*2-5;
            poly(0x293e54,x-r-2,y,x,cap,x+r+2,y);
            poly(0x526581,x-r-2,y,x,cap,x+1,y-1);
            poly(0xb07468,x-r-2,y,x,cap,x-3,y-6);
            box(x,cap-8,1,10,0x34394a);
            poly(0xa43d36,x+1,cap-8,x+14,cap-6,x+9,cap-4,x+11,cap-2,x+1,cap-3);
            box(x+1,cap-8,7,1,0xee7941);
        }else for(int k=x-r-1;k<=x+r;k+=4){
            box(k,y-3,3,4,0x6b7180);box(k,y-3,2,3,0xd0b793);
        }
    }
    private void tree(int x,int y,int h,boolean dark){
        int w=Math.max(2,h/5);
        box(x-1,y-h/2,2,h/2,0x273934);
        for(int i=0;i<4;i++){
            int yy=y-h+i*h/6,rx=w*(i+2)/5+1;
            poly(dark?0x102829:0x1a4740,x,yy,x-rx-1,yy+h/3+1,x+rx,yy+h/3);
            poly(dark?0x224538:0x376b4d,x,yy,x-rx-1,yy+h/3,x,yy+h/4);
        }
    }
    private void hut(int x,int y,int s){
        box(x-s,y-s,2*s,s,0x915d46);box(x-s,y-s,s,s,0xe3bd81);
        poly(0x4e3940,x-s-3,y-s+1,x-s/2,y-2*s-2,x+s/2,y-2*s-2,x+s+3,y-s+1);
        poly(0xb75533,x-s-2,y-s,x-s/2,y-2*s-1,x+s/2,y-2*s-1,x+s+1,y-s);
        poly(0xef9051,x-s-1,y-s,x-s/2,y-2*s-1,x,y-s);
        box(x-s+2,y-4,3,4,0x543b34);box(x+2,y-4,2,2,0xffca59);
    }
    private void paintLandscape(){
        p.setPaint(new GradientPaint(0,0,new Color(0x59879c),0,68,new Color(0xffd59b)));
        p.fillRect(0,0,WIDTH,HEIGHT);
        p.setColor(new Color(0xffdf90));p.fillOval(258,17,40,40);
        p.setColor(new Color(0xffedb2));p.fillOval(261,20,34,34);
        for(int i=0;i<35;i++){
            int x=rng.nextInt(450),y=rng.nextInt(40)+4;
            box(x,y,rng.nextInt(28)+7,1,0xf7dcb4);
            if(i%4==1)box(x+3,y-2,10,2,0xedc39d);
        }
        for(int x=-6;x<475;x+=26+rng.nextInt(26)){
            int y=13+rng.nextInt(33),w=30+rng.nextInt(34);
            poly(0x627489,x-w,69,x-7,y+6,x,y,x+8,y+10,x+17,y+15,x+w,70);
            poly(0x8fa1a2,x-w,69,x,y,x-5,y+20,x+2,y+27,x-7,y+40);
            poly(0xeadac5,x-13,y+13,x,y,x+10,y+12,x+3,y+8,x+2,y+13,x-4,y+8);
        }
        for(int i=0;i<3;i++)for(int x=0;x<WIDTH;x++){
            int top=(int)(51+i*10+5*Math.cos(x*0.06+4*i)+8*Math.sin(x*0.025-i))+rng.nextInt(4);
            box(x,top,1,HEIGHT-top,new int[]{0x4c7373,0x477459,0x779348}[i]);
        }
        for(int i=0;i<570;i++){
            int x=rng.nextInt(WIDTH),y=rng.nextInt(62)+78;
            box(x,y,1+rng.nextInt(6),1,i%2==0?0x94a94b:0x658e45);
        }
        for(int y=65;y<HEIGHT;y++){
            int winding=(int)(245+Math.sin((y-60)*.08)*(y-59)*1.55);
            int w=(int)((y-60)*0.48);
            box(winding-w-3,y,w*2+6,1,0xc8b679);
            box(winding-w-1,y,w*2+2,1,0x456f65);
            box(winding-w,y,w*2,1,0x488b90);
            box(winding-w+1,y,Math.max(1,w/4),1,0x60adb0);
            for(int k=0;k<3;k++)box(winding-w+rng.nextInt(w*2),y,1+rng.nextInt(4),1,0x92c9bd);
        }
        for(int i=0;i<60;i++)tree(3+rng.nextInt(172),75+rng.nextInt(19),12+rng.nextInt(19),false);
        poly(0x465856,285,95,304,68,319,66,348,62,375,67,390,80,421,87,448,97);
        poly(0x7a765f,286,94,308,69,341,64,327,80,313,80,308,95);
        poly(0x7c914d,279,93,302,72,317,66,358,64,392,83,448,94,448,100);
        tower(324,68,6,25,true);tower(342,66,9,34,true);tower(364,72,6,27,true);
        box(315,56,57,16,0x596472);box(315,56,36,16,0xb3a184);
        for(int x=315;x<370;x+=5)box(x,53,3,5,0xb8ac9c);
        tower(313,73,6,21,false);tower(373,74,6,21,false);
        tower(334,74,5,17,false);tower(350,74,5,17,false);
        box(339,65,7,9,0x353744);box(340,63,5,2,0x353744);
        poly(0xebc273,337,74,345,74,328,86,317,86);
        for(int i=0;i<55;i++)tree(389+rng.nextInt(62),75+rng.nextInt(30),13+rng.nextInt(32),false);
        hut(113,87,9);hut(139,88,6);hut(98,94,6);
        for(int i=0;i<62;i++)tree(rng.nextInt(80),91+rng.nextInt(35),25+rng.nextInt(47),true);
        for(int i=0;i<40;i++)tree(353+rng.nextInt(97),101+rng.nextInt(39),18+rng.nextInt(37),true);
        for(int x=0;x<WIDTH;x++){
            int top=(int)(117+6*Math.sin(x*.04)+5*Math.cos(x*.01))+rng.nextInt(3);
            box(x,top,1,HEIGHT-top,0x234333);
        }
        for(int i=0;i<80;i++){
            int x=rng.nextInt(WIDTH),y=117+rng.nextInt(28);
            box(x,y,2,2,i%3==0?0xc69744:0x50703d);
        }
        for(int i=0;i<5;i++){
            int x=155+i*14,y=28+(i%2)*4;
            poly(0x374856,x,y,x+3,y+1,x+6,y-1,x+3,y+3);
        }
    }
}
