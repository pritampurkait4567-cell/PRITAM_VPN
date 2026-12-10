package com.pritam.vpn;

import android.content.Context;
import android.content.Intent;
import android.net.VpnService;

import com.wireguard.android.backend.GoBackend;
import com.wireguard.android.backend.Tunnel;
import com.wireguard.config.Config;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class WireGuardEngine {

    public interface Listener {
        void onResult(boolean success, String message);
        void onStateChanged(Tunnel.State state);
    }

    private final Context context;
    private final GoBackend backend;
    private final ExecutorService worker =
            Executors.newSingleThreadExecutor();

    private volatile Listener listener;

    private final Tunnel tunnel = new Tunnel() {
        @Override
        public String getName() {
            return "PritamVPN";
        }

        @Override
        public void onStateChange(State state) {
            Listener callback = listener;
            if (callback != null) {
                callback.onStateChanged(state);
            }
        }
    };

    public WireGuardEngine(Context context) {
        this.context = context.getApplicationContext();
        this.backend = new GoBackend(this.context);
    }

    public Intent prepareVpn() {
        return VpnService.prepare(context);
    }

    public void connect(Config config, Listener callback) {
        listener = callback;

        worker.execute(() -> {
            try {
                backend.setState(
                        tunnel,
                        Tunnel.State.UP,
                        config
                );

                notifyResult(true, "WireGuard started");

            } catch (Exception e) {
                notifyResult(false, String.valueOf(e.getMessage()));
            }
        });
    }

    public void disconnect(Listener callback) {
        listener = callback;

        worker.execute(() -> {
            try {
                backend.setState(
                        tunnel,
                        Tunnel.State.DOWN,
                        null
                );

                notifyResult(true, "Disconnected");

            } catch (Exception e) {
                notifyResult(false, String.valueOf(e.getMessage()));
            }
        });
    }

    private void notifyResult(boolean success, String message) {
        Listener callback = listener;
        if (callback != null) {
            callback.onResult(success, message);
        }
    }

    public void shutdown() {
        worker.shutdown();
    }
}
