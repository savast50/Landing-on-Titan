package project1_2.odegui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;

public class LineGraph extends JPanel{
    private List<List<DoublePoint>> lines = new ArrayList<>();
    private boolean loglogEnabled = false;

    Color[] variableColors = new Color[0];
    boolean[] variableVisibility = new boolean[0];

    double tMin;
    double tMax;
    double yMin;
    double yMax;

    public LineGraphMode mode = LineGraphMode.Normal;

    public enum LineGraphMode{
        Normal,
        SolverCompare
    }
    public class DoublePoint {
        public double x, y;
        public DoublePoint(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }
    public void clear(){
        lines.clear();
        tMin = Double.POSITIVE_INFINITY;
        tMax = Double.NEGATIVE_INFINITY;
        yMin = Double.POSITIVE_INFINITY;
        yMax = Double.NEGATIVE_INFINITY;

        repaint();
    }
    public void updateGraph(){
        repaint();
    }
    public void setVarColors(Color[] variableColors){
        this.variableColors = variableColors;
    }
    public void setVarVisibility(boolean[] variableVisibility){
        this.variableVisibility = variableVisibility;
    }
    public void addMultiVar(ArrayList<Double>[] data){
        for (int i = 1; i < data.length; i++){
            addSingleVar(data, i-1);
        }
    }
    public void setLoglog(boolean enabled){
        loglogEnabled = enabled;
    }
    public void addSingleVar(ArrayList<Double>[] data, int variableId){
        List<DoublePoint> line = new ArrayList<>();
        int pointsLen = data[0].size();
        for (int i = 0; i < pointsLen; i++){
            double t = data[0].get(i);
            double y = data[variableId+1].get(i);
            if (loglogEnabled){
                if (t <= 0 || y <= 0){
                    continue;
                }
                t = Math.log(t);
                y = Math.log(y);
            }
            tMin = Math.min(tMin, t);
            tMax = Math.max(tMax, t);
            yMin = Math.min(yMin, y);
            yMax = Math.max(yMax, y);

            line.add(new DoublePoint(t, y));
        }
        lines.add(line);
        repaint();
    }
    public void addLine(ArrayList<double[]> line){
        ArrayList<Double>[] points = new ArrayList[2];
        points[0] = new ArrayList<>();
        points[1] = new ArrayList<>();
        for (double[] p : line) {
            points[0].add(p[0]);
            points[1].add(p[1]);
        }
        addSingleVar(points, 0);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        //System.out.println()
        Graphics2D g2d = (Graphics2D) g;
        int width = getWidth();
        int height = getHeight();
        int margin = 30;

        //Paint the axis
        g.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(1));

        g.drawLine(margin, margin, width - margin, margin);
        g.drawLine(width - margin, margin, width - margin, height - margin);
        g.drawLine(width - margin, height - margin, margin, height - margin);
        g.drawLine(margin, height - margin, margin, margin);

        double tScale = tMax - tMin;
        double yScale = yMax - yMin;

        for (int i = 0; i < lines.size(); i++) {
            if (i < variableVisibility.length){
                if (!variableVisibility[i]){
                    continue;
                }
            }

            List<DoublePoint> line = lines.get(i);

            List<Point> scaledPoints = new ArrayList<>();
            for (DoublePoint point : line) {
                int scaledX =          (int) ((point.x - tMin) / tScale * (double) (width - margin * 2) ) + margin;
                int scaledY = height - (int) ((point.y - yMin) / yScale * (double) (height - margin * 2)) - margin;
                scaledPoints.add(new Point(scaledX, scaledY));
            }
            Color col = Color.BLACK;
            if (i < variableColors.length){
                col = variableColors[i];
            }
            g.setColor(col);
            g2d.setStroke(new BasicStroke(2));
            for (int j = 1; j < scaledPoints.size(); j++) {
                Point p1 = scaledPoints.get(j - 1);
                Point p2 = scaledPoints.get(j);
                g.drawLine(p1.x, p1.y, p2.x, p2.y);
            }
        }
    }
}
