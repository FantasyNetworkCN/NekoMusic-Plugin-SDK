package com.example.helloplugin;

import com.neko.music.plugin.api.NekoPlugin;
import com.neko.music.plugin.api.PluginContext;
import com.neko.music.plugin.api.ServerStartedEvent;

/** 最小插件示例：注册一个公开路由并订阅服务启动事件。 */
public final class HelloPlugin implements NekoPlugin {

    private PluginContext context;

    @Override
    public void onLoad(PluginContext context) throws Exception {
        this.context = context;
        context.logger().info("HelloPlugin 已加载");

        context.routes().get("/hello", (request, response) -> {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"message\":\"hello neko\"}");
        });

        context.events().subscribe(ServerStartedEvent.class,
                event -> context.logger().info("HelloPlugin 收到服务启动事件: {}", event.startedAt()));
    }

    @Override
    public void onDisable() {
        if (context != null) {
            context.logger().info("HelloPlugin 已停用");
        }
    }
}
