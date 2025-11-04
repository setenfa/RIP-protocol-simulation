import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// 路由器类
public class Router {
    private String name;  // 路由器名称
    private Map<String, Router> neighbors;  // 邻居路由器
    private Map<String, RouteEntry> routingTable;  // 路由表
    private List<String> updateLog;  // 更新日志

    public Router(String name) {
        this.name = name;
        this.neighbors = new HashMap<>();
        this.routingTable = new HashMap<>();
        this.updateLog = new ArrayList<>();

        // 初始路由表包含自身
        addRouteEntry(name, name, 0);
    }

    // 添加邻居
    public void addNeighbor(Router neighbor) {
        neighbors.put(neighbor.getName(), neighbor);
        // 添加到邻居的路由
        addRouteEntry(neighbor.getName(), neighbor.getName(), 1);
    }

    // 添加路由条目
    public void addRouteEntry(String destination, String nextHop, int metric) {
        routingTable.put(destination, new RouteEntry(destination, nextHop, metric));
    }

    // 获取路由更新信息（仅向邻居发送）
    public Map<String, Integer> getRoutingUpdates() {
        Map<String, Integer> updates = new HashMap<>();
        for (RouteEntry entry : routingTable.values()) {
            updates.put(entry.getDestination(), entry.getMetric());
        }
        return updates;
    }

    // 处理来自邻居的路由更新
    public boolean processUpdate(String neighborName, Map<String, Integer> updates) {
        boolean updated = false;
        for (Map.Entry<String, Integer> entry : updates.entrySet()) {
            String destination = entry.getKey();
            int newMetric = entry.getValue() + 1;  // 跳数加1

            // RIP协议最大跳数为15
            if (newMetric > 15) continue;

            // 检查是否已有该目的网络的路由
            if (!routingTable.containsKey(destination)) {
                // 新路由，添加到路由表
                routingTable.put(destination, new RouteEntry(destination, neighborName, newMetric));
                updateLog.add("添加路由: " + destination + " -> " + neighborName + " (" + newMetric + ")");
                updated = true;
            } else {
                // 已有路由，检查是否需要更新
                RouteEntry existingEntry = routingTable.get(destination);
                if (neighborName.equals(existingEntry.getNextHop())) {
                    // 相同下一跳，直接更新度量值
                    if (existingEntry.getMetric() != newMetric) {
                        existingEntry.setMetric(newMetric);
                        updateLog.add("更新路由: " + destination + " -> " + neighborName + " (" + newMetric + ")");
                        updated = true;
                    }
                } else if (newMetric < existingEntry.getMetric()) {
                    // 不同下一跳，但度量值更小
                    existingEntry.setNextHop(neighborName);
                    existingEntry.setMetric(newMetric);
                    updateLog.add("更新路由: " + destination + " -> " + neighborName + " (" + newMetric + ")");
                    updated = true;
                }
            }
        }
        return updated;
    }

    // 发送更新到所有邻居
    public void sendUpdates() {
        Map<String, Integer> updates = getRoutingUpdates();
        for (Router neighbor : neighbors.values()) {
            boolean neighborUpdated = neighbor.processUpdate(name, updates);
            if (neighborUpdated) {
                // 如果邻居更新了路由表，让邻居也发送更新
                neighbor.sendUpdates();
            }
        }
    }

    // 获取路由表示字符串
    public String getRoutingTableString() {
        StringBuilder sb = new StringBuilder();
        sb.append("目的网络   下一跳     跳数\n");
        sb.append("-------------------------\n");
        for (RouteEntry entry : routingTable.values()) {
            sb.append(entry.toString()).append("\n");
        }
        return sb.toString();
    }

    // 重置更新日志
    public void clearUpdateLog() {
        updateLog.clear();
    }

    // getter方法
    public String getName() { return name; }
    public Map<String, Router> getNeighbors() { return neighbors; }
    public Map<String, RouteEntry> getRoutingTable() { return routingTable; }
    public List<String> getUpdateLog() { return updateLog; }
}
