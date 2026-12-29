
package jp.minecraftuser.setuden.config;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;
import jp.minecraftuser.ecoframework.PluginFrame;
import jp.minecraftuser.ecoframework.ConfigFrame;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;

/**
 *
 * @author ecolight
 */
public class SetudenConfig extends ConfigFrame {
    private static boolean eventflag = false;
    private static boolean plzombie = true; 
    private static String plzombie_player = ""; 
    private static HashMap<Player, Zombie> plzombies = null;

    public SetudenConfig(PluginFrame plg_) {
        super(plg_);
        plg.registerNotifiable(this);
    }

    @Override
    public void reloadNotify(boolean base) {
        if (base) {
            super.reload();
        } else {
            plzombies = new HashMap<>();
            String mode = getEntranceMode();
            if (!mode.equalsIgnoreCase("local") && !mode.equalsIgnoreCase("bungee")) {
                log.warning("entrance.modeの値が不正なためbungeeとして扱います: " + mode);
            }
        }
    }

    private String getEntranceMode() {
        return conf.getString("entrance.mode", "bungee").trim();
    }

    /**
     * BungeeCordを使わずにサーバー内でエントランスを扱うかを返す
     */
    public boolean isLocalEntrance() {
        return getEntranceMode().equalsIgnoreCase("local");
    }

    /**
     * プロキシから届くワープ(座標へのテレポート)を受け付けるかを返す
     * bungeeモードでは常に受け付ける。localモードではaccept-proxy-warpがtrueの場合だけ。
     */
    public boolean acceptsProxyWarp() {
        return !isLocalEntrance() || conf.getBoolean("entrance.accept-proxy-warp");
    }

    /**
     * localモードのエントランス座標を保存する
     * reloadしていない手編集を消さないよう、ファイルを読み直して座標だけを書き換える。
     * 書き込みの失敗で元のファイルが壊れないよう、一時ファイルを経由して置き換える。
     * @param loc 保存する座標
     * @return 保存に成功した場合はtrue
     */
    public boolean saveLocalEntrance(Location loc) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("entrance.world", loc.getWorld().getName());
        values.put("entrance.x", loc.getX());
        values.put("entrance.y", loc.getY());
        values.put("entrance.z", loc.getZ());
        values.put("entrance.yaw", (double) loc.getYaw());
        values.put("entrance.pitch", (double) loc.getPitch());
        File temp = null;
        try {
            // シンボリックリンクの場合は、リンクを残してリンク先を置き換える
            File target = file.toPath().toRealPath().toFile();
            temp = new File(target.getPath() + ".tmp");
            YamlConfiguration latest = new YamlConfiguration();
            latest.load(file);
            values.forEach(latest::set);
            // 置き換え後も元のファイルの権限が変わらないようにする
            Files.copy(target.toPath(), temp.toPath(),
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
            latest.save(temp);
            Files.move(temp.toPath(), target.toPath(),
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException | InvalidConfigurationException e) {
            if (temp != null) {
                temp.delete();
            }
            log.log(Level.WARNING, "エントランス座標を保存できませんでした", e);
            return false;
        }
        values.forEach(conf::set);
        return true;
    }

    public void setPlayerZombie(String player, boolean flag) {
        plzombie = flag;
        plzombie_player = player;
    }
    public String getPlayerZombieLastSettingUser() {
        return plzombie_player;
    }
    public boolean getPlayerZombieFlag() {
        return plzombie;
    }

    public HashMap<Player, Zombie> getPlayerZombies() {
        return plzombies;
    }

    public void setEventFlag(boolean b) {
        eventWorld = null;
        eventflag = b;
    }
    private static World eventWorld = null;
    public void setEventFlag(boolean b, World w) {
        if (b) {
            eventWorld = w;
        } else {
            eventWorld = null;
        }
        eventflag = b;
    }
    public boolean getEventFlag() {
        return eventflag;
    }
    public World getEventWorld() {
        return eventWorld;
    }
    
}
