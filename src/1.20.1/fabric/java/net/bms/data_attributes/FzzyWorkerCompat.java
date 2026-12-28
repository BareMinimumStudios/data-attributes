package net.bms.data_attributes;

import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import me.fzzyhmstrs.fzzy_config.util.ThreadingUtils;
import net.fabricmc.loader.api.FabricLoader;

final class FzzyWorkerCompat {
    private FzzyWorkerCompat() {}

    static void onServerStopped() {
        var config = FabricLoader.getInstance().getModContainer("fzzy_config");
        if (config.isEmpty() || !"0.7.7+1.20.1".equals(config.get().getMetadata().getVersion().getFriendlyString())) return;

        // This build closes its file watcher but leaves non-daemon config writers running.
        // Let idle workers retire without rejecting queued or late config saves.
        if (ThreadingUtils.INSTANCE.getEXECUTOR$fzzy_config() instanceof ThreadPoolExecutor pool) {
            pool.setKeepAliveTime(2, TimeUnit.SECONDS);
            pool.allowCoreThreadTimeOut(true);
        }
    }
}
