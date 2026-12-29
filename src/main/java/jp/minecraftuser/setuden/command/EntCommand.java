
package jp.minecraftuser.setuden.command;

import jp.minecraftuser.ecoframework.CommandFrame;
import jp.minecraftuser.ecoframework.PluginFrame;
import static jp.minecraftuser.ecoframework.Utl.sendPluginMessage;
import jp.minecraftuser.setuden.config.SetudenConfig;
import jp.minecraftuser.setuden.managers.WarpManager;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

/**
 * エントランス移動コマンドクラス
 *
 * @author ecolight
 */
public class EntCommand extends CommandFrame {
    private static SetudenConfig ecaConf = null;

    /**
     * コンストラクタ
     *
     * @param plg_  プラグインインスタンス
     * @param name_ コマンド名
     */
    public EntCommand(PluginFrame plg_, String name_) {
        super(plg_, name_);
        ecaConf = (SetudenConfig) conf;
    }

    /**
     * コマンド権限文字列設定
     *
     * @return 権限文字列
     */
    @Override
    public String getPermissionString() {
        return "setuden.entrance";
    }

    /**
     * 処理実行部
     *
     * @param sender コマンド送信者
     * @param args   パラメタ
     * @return コマンド処理成否
     */
    @Override
    public boolean worker(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sendPluginMessage(plg, sender, "プレイヤー以外は使用できません");
            return true;
        }
        Player player = (Player) sender;
        if (ecaConf.isLocalEntrance()) {
            teleportToLocalEntrance(player);
        } else {
            WarpManager.sendWarpPlayer(player, player.getName(), "entrance", true, true);
        }
        return true;
    }

    /**
     * BungeeCordを使わず、configの座標へテレポートする
     *
     * @param player 移動するプレイヤー
     */
    private void teleportToLocalEntrance(Player player) {
        World eventWorld = ecaConf.getEventWorld();
        if (ecaConf.getEventFlag()
                && (eventWorld == null || eventWorld.getName().equalsIgnoreCase(player.getWorld().getName()))) {
            sendPluginMessage(plg, player, "現在特定イベントのためent(entrance)コマンドは抑止されています");
            return;
        }

        // /setuden reload後の値を使うため、保持せず毎回取得する
        FileConfiguration config = ecaConf.getConf();
        String worldName = config.getString("entrance.world");
        World world = plg.getServer().getWorld(worldName);
        Location destination;
        if (world == null) {
            plg.getLogger().warning("entrance.worldのワールドが見つからないため先頭ワールドのスポーンへ移動します: " + worldName);
            destination = plg.getServer().getWorlds().get(0).getSpawnLocation();
        } else if (world.equals(player.getWorld())) {
            sendPluginMessage(plg, player, "エントランスではこのコマンドは使用できません");
            return;
        } else {
            destination = new Location(world,
                    config.getDouble("entrance.x"),
                    config.getDouble("entrance.y"),
                    config.getDouble("entrance.z"),
                    (float) config.getDouble("entrance.yaw"),
                    (float) config.getDouble("entrance.pitch"));
        }
        if (!player.teleport(destination)) {
            sendPluginMessage(plg, player, "エントランスへ移動できませんでした");
        }
    }

}
