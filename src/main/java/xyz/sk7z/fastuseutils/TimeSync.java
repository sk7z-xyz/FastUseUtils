package xyz.sk7z.fastuseutils;


import org.bukkit.plugin.Plugin;


import java.util.Calendar;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;


public class TimeSync implements Runnable {

    private Plugin plg;
    //時刻を変更できないと分かったワールド
    private final Set<UUID> unsupportedWorlds = new HashSet<>();
    private static boolean enabled = true;

    public TimeSync(Plugin plg) {
        this.plg = plg;
    }

    @Override
    public void run() {
        if (!enabled) {
            return;
        }
        sync();
    }

    /**
     * 有効/無効に関わらず､1回だけ時刻を同期する
     */
    public void sync() {
        Calendar calendar = Calendar.getInstance();
        long time = (calendar.get(Calendar.MILLISECOND) + calendar.get(Calendar.SECOND) * 1000 + (calendar.get(Calendar.MINUTE) % 20) * 60 * 1000) / 50;
        plg.getServer().getWorlds().forEach(world -> {
            if (unsupportedWorlds.contains(world.getUID())) {
                return;
            }
            if (world.getTime() < time) {
                try {
                    world.setTime(time);
                } catch (IllegalArgumentException e) {
                    //26.x以降のネザーなど､時計を持たないワールドは例外になるため､以降は対象から外す
                    unsupportedWorlds.add(world.getUID());
                    plg.getLogger().info("時刻を変更できないワールドのため､時刻同期の対象から外します: " + world.getName());
                }
            }
        });
    }

    public static void setEnabled(boolean enabled) {
        TimeSync.enabled = enabled;
    }

    public static boolean isEnabled() {
        return enabled;
    }
}
