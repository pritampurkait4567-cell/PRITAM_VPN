package com.pritam.vpn;

import android.content.Context;
import android.content.Intent;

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

    private final GoBackend backend;
    private final ExecutorService worker =
            Executors.newSingleThreadExecutor();

    private final Tunnel tunnel = new Tunnel() {
        @Override
        public String getName() {
            return "PritamVPN";
        }

        @Override
        public void onStateChange(State state) {
            if (listener != null) {
                listener.onStateChanged(state);
            }
        }
    };

    private Listener listener;

    public WireGuardEngine(Context context) {
        backend = new GoBackend(context.getApplicationContext());
    }

    public Intent prepareVpn() {
        return GoBackend.VpnService.prepare(
                getContext()
        );
    }

    private Context context;

    private Context getContext() {
        return context;
    }

    public void initialize(Context context) {
        this.context = context.getApplicationContext();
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

                if (listener != null) {
                    listener.onResult(true, "WireGuard started");
                }

            } catch (Exception e) {
                if (listener != null) {
                    listener.onResult(false, e.getMessage());
                }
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

                if (listener != null) {
                    listener.onResult(true, "Disconnected");
                }

            } catch (Exception e) {
                if (listener != null) {
                    listener.onResult(false, e.getMessage());
                }
            }
        });
    }
}
