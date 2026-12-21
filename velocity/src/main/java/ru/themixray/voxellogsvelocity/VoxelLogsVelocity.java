package ru.themixray.voxellogsvelocity;

import com.bivashy.auth.api.AuthPlugin;
import com.bivashy.auth.api.AuthPluginProvider;
import com.bivashy.auth.api.event.AccountLinkEvent;
import com.bivashy.auth.api.event.AccountTryChangePasswordEvent;
import com.bivashy.auth.api.event.AccountUnlinkEvent;
import com.bivashy.auth.lib.io.github.revxrsal.eventbus.EventBus;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Dependency;
import com.velocitypowered.api.proxy.ProxyServer;
import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.messages.ChannelIdentifier;
import com.velocitypowered.api.proxy.messages.LegacyChannelIdentifier;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import me.mastercapexd.auth.velocity.VelocityAuthPluginBootstrap;
import org.slf4j.Logger;

import java.util.List;

@Plugin(
        id = "voxellogs",
        name = "VoxelLogsVelocity",
        version = BuildConstants.VERSION,
        dependencies = {
            @Dependency(id = "mcauth")
        }
)
public class VoxelLogsVelocity {
    private final ProxyServer server;
    private final Logger logger;

    private SocketMessaging messaging;

    @Inject
    public VoxelLogsVelocity(ProxyServer server, Logger logger) {
        this.server = server;
        this.logger = logger;
    }

    @Subscribe
    public void onProxyInitialize(ProxyInitializeEvent event) {
        AuthPlugin authPlugin = VelocityAuthPluginBootstrap.getInstance().getAuthPlugin();
        EventBus eventBus = authPlugin.getEventBus();
        eventBus.registerListener(o -> {
            if (o instanceof AccountTryChangePasswordEvent e) {
                VoxelLogsVelocity.this.onChangePassword(e);
            } else if (o instanceof AccountLinkEvent e) {
                VoxelLogsVelocity.this.onLink(e);
            } else if (o instanceof AccountUnlinkEvent e) {
                VoxelLogsVelocity.this.onUnlink(e);
            }
        });
        messaging = new SocketMessaging(SocketMessaging.VELOCITY_PORT) {
            public String onRecv(List<String> msg) {
                return "";
            }
        };
    }

    public void sendLinkMessage(String player, boolean revoke, String id) {
        messaging.sendMessage(SocketMessaging.SERVER_PORT, SocketMessaging.PASSWORD, "link_vk", player, revoke ? "1" : "0", id);
    }

    public void sendChangePassword(String player) {
        messaging.sendMessage(SocketMessaging.SERVER_PORT, SocketMessaging.PASSWORD, "change_password", player);
    }

    public void onChangePassword(AccountTryChangePasswordEvent event) {
        sendChangePassword(event.getAccount().getName());
    }

    public void onLink(AccountLinkEvent event) {
        sendLinkMessage(event.getAccount().getName(), false, event.getIdentificator().asString());
    }

    public void onUnlink(AccountUnlinkEvent event) {
        sendLinkMessage(event.getAccount().getName(), true, event.getIdentificator().asString());
    }
}
