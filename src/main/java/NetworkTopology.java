import java.util.HashMap;
import java.util.Map;

public class NetworkTopology {
    private Map<String, Router> routers;

    public NetworkTopology() {
        routers = new HashMap<>();
        initializeNetwork();
    }

    // 初始化网络拓扑（6个路由器）
    private void initializeNetwork() {
        // 创建路由器
        Router r1 = new Router("R1");
        Router r2 = new Router("R2");
        Router r3 = new Router("R3");
        Router r4 = new Router("R4");
        Router r5 = new Router("R5");
        Router r6 = new Router("R6");
        Router r7 = new Router("R7");



        // 设置邻居关系
        r1.addNeighbor(r2);
        r1.addNeighbor(r3);

        r2.addNeighbor(r1);
        r2.addNeighbor(r4);
        r2.addNeighbor(r5);

        r3.addNeighbor(r1);
        r3.addNeighbor(r6);

        r4.addNeighbor(r2);
        r4.addNeighbor(r5);

        r5.addNeighbor(r2);
        r5.addNeighbor(r4);
        r5.addNeighbor(r6);

        r6.addNeighbor(r3);
        r6.addNeighbor(r5);

        // 添加到网络
        routers.put(r1.getName(), r1);
        routers.put(r2.getName(), r2);
        routers.put(r3.getName(), r3);
        routers.put(r4.getName(), r4);
        routers.put(r5.getName(), r5);
        routers.put(r6.getName(), r6);
        routers.put(r7.getName(), r7);
    }

    // 启动RIP协议更新
    public void startRIPUpdates() {
        // 从R1开始发送更新，触发全网更新
        if (!routers.isEmpty()) {
            Router firstRouter = routers.values().iterator().next();
            firstRouter.sendUpdates();
        }
    }

    // 获取所有路由器
    public Map<String, Router> getRouters() {
        return routers;
    }
}

