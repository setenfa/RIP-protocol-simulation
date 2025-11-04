import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.*;
import java.util.List;

// 路由条目类
public class RouteEntry {
    private String destination;  // 目的网络
    private String nextHop;      // 下一跳路由器
    private int metric;          // 度量值(跳数)
    private int timer;           // 定时器

    public RouteEntry(String destination, String nextHop, int metric) {
        this.destination = destination;
        this.nextHop = nextHop;
        this.metric = metric;
        this.timer = 0;
    }

    // getter和setter方法
    public String getDestination() { return destination; }
    public String getNextHop() { return nextHop; }
    public int getMetric() { return metric; }
    public int getTimer() { return timer; }
    public void setMetric(int metric) { this.metric = metric; }
    public void setNextHop(String nextHop) { this.nextHop = nextHop; }
    public void setTimer(int timer) { this.timer = timer; }

    @Override
    public String toString() {
        return String.format("%-10s %-10s %d", destination, nextHop, metric);
    }
}

