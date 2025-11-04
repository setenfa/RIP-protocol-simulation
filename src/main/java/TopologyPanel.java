import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

// 网络拓扑图绘制面板
class TopologyPanel extends JPanel {
    private Map<String, Point> routerPositions; // 路由器位置
    private NetworkTopology topology;
    private String selectedRouter;

    public void setSelectedRouter(String routerName) {
        this.selectedRouter = routerName;
        repaint();
    }

    public TopologyPanel(NetworkTopology topology) {
        this.topology = topology;
        this.routerPositions = new HashMap<>();
        initializeRouterPositions();
        setPreferredSize(new Dimension(800, 600));
        setBackground(Color.WHITE);
    }

    // 初始化路由器位置
    private void initializeRouterPositions() {
        // 为每个路由器设置固定位置，形成美观的拓扑结构
        routerPositions.put("R1", new Point(400, 100));
        routerPositions.put("R2", new Point(200, 250));
        routerPositions.put("R3", new Point(600, 250));
        routerPositions.put("R4", new Point(100, 400));
        routerPositions.put("R5", new Point(300, 400));
        routerPositions.put("R6", new Point(500, 400));
        routerPositions.put("R7", new Point(700, 500));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 绘制连接线
        g2.setColor(Color.BLUE);
        g2.setStroke(new BasicStroke(2));

        for (Router router : topology.getRouters().values()) {
            Point from = routerPositions.get(router.getName());
            if (from == null) continue;

            for (Router neighbor : router.getNeighbors().values()) {
                Point to = routerPositions.get(neighbor.getName());
                if (to == null) continue;

                // 避免重复绘制
                if (router.getName().compareTo(neighbor.getName()) < 0) {
                    g2.drawLine(from.x, from.y, to.x, to.y);
                }
            }
        }

        // 绘制路由器节点
        g2.setColor(Color.GREEN);
        int radius = 30;

        for (Map.Entry<String, Point> entry : routerPositions.entrySet()) {
            String name = entry.getKey();
            Point p = entry.getValue();

            // 绘制节点 - 如果是选中的路由器则使用不同颜色
            if (name.equals(selectedRouter)) {
                g2.setColor(Color.RED);
            } else {
                g2.setColor(Color.GREEN);
            }
            g2.fillOval(p.x - radius, p.y - radius, radius * 2, radius * 2);

            // 绘制名称
            g2.setColor(Color.BLACK);
            FontMetrics fm = g2.getFontMetrics();
            int textWidth = fm.stringWidth(name);
            int textHeight = fm.getAscent();
            g2.drawString(name, p.x - textWidth / 2, p.y + textHeight / 2);
        }
    }


}