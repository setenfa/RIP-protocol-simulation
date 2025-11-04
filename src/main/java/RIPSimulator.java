import javax.swing.*;
import java.awt.*;

public class RIPSimulator extends JFrame {
    private NetworkTopology topology;
    private JComboBox<String> routerSelector;
    private JTextArea routingTableArea;
    private JTextArea logArea;
    private JButton updateButton;
    private JButton clearButton;
    private TopologyPanel topologyPanel; // 新增拓扑面板

    public RIPSimulator() {
        topology = new NetworkTopology();
        initUI();
        setTitle("RIP协议仿真器");
        setSize(1000, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());

        // 顶部控制面板
        JPanel controlPanel = new JPanel();
        routerSelector = new JComboBox<>();
        for (String routerName : topology.getRouters().keySet()) {
            routerSelector.addItem(routerName);
        }

        updateButton = new JButton("执行RIP更新");
        clearButton = new JButton("清除日志");

        controlPanel.add(new JLabel("选择路由器: "));
        controlPanel.add(routerSelector);
        controlPanel.add(updateButton);
        controlPanel.add(clearButton);

        // 创建分割面板
        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT);

        // 顶部：拓扑图
        topologyPanel = new TopologyPanel(topology);
        mainSplit.setTopComponent(new JScrollPane(topologyPanel));

        // 底部：信息面板
        JPanel infoPanel = new JPanel(new GridLayout(1, 2));

        routingTableArea = new JTextArea();
        routingTableArea.setEditable(false);
        infoPanel.add(new JScrollPane(routingTableArea));

        logArea = new JTextArea();
        logArea.setEditable(false);
        infoPanel.add(new JScrollPane(logArea));

        mainSplit.setBottomComponent(infoPanel);
        mainSplit.setDividerLocation(400); // 设置初始分割位置

        mainPanel.add(controlPanel, BorderLayout.NORTH);
        mainPanel.add(mainSplit, BorderLayout.CENTER);

        add(mainPanel);

        // 添加事件监听器
        routerSelector.addActionListener(e -> updateDisplay());
        updateButton.addActionListener(e -> performRIPUpdate());
        clearButton.addActionListener(e -> logArea.setText(""));

        // 初始显示
        updateDisplay();
    }

    private void updateDisplay() {
        String selectedRouter = (String) routerSelector.getSelectedItem();
        if (selectedRouter != null) {
            Router router = topology.getRouters().get(selectedRouter);
            routingTableArea.setText(router.getRoutingTableString());

            // 显示更新日志
            StringBuilder log = new StringBuilder();
            for (String entry : router.getUpdateLog()) {
                log.append(entry).append("\n");
            }
            logArea.setText(log.toString());

            // 重绘拓扑图，突出显示选中的路由器
            topologyPanel.setSelectedRouter(selectedRouter);
            topologyPanel.repaint();

        }
    }

    private void performRIPUpdate() {
        // 执行RIP更新
        topology.startRIPUpdates();

        // 更新显示
        updateDisplay();

        // 在日志中添加更新完成信息
        logArea.append("\n=== RIP更新完成 ===\n");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new RIPSimulator().setVisible(true);
        });
    }
}