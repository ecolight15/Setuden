
package jp.minecraftuser.setuden.command;

import jp.minecraftuser.ecoframework.CommandFrame;
import jp.minecraftuser.ecoframework.PluginFrame;
import static jp.minecraftuser.ecoframework.Utl.sendPluginMessage;
import jp.minecraftuser.setuden.config.SetudenConfig;
import jp.minecraftuser.setuden.managers.WarpManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * エントランス設定コマンドクラス
 *
 * @author ecolight
 */
public class SetEntCommand extends CommandFrame {
    private static SetudenConfig ecaConf = null;

    /**
     * コンストラクタ
     *
     * @param plg_  プラグインインスタンス
     * @param name_ コマンド名
     */
    public SetEntCommand(PluginFrame plg_, String name_) {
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
        return "setuden.setentrance";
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
        if (!ecaConf.isLocalEntrance()) {
            WarpManager.sendSetWarp(player, "entrance", player.getLocation(), false, true);
        } else if (ecaConf.saveLocalEntrance(player.getLocation())) {
            sendPluginMessage(plg, player, "エントランスを現在地に設定しました");
        } else {
            sendPluginMessage(plg, player, "エントランスを保存できませんでした。サーバーログを確認してください");
        }
        return true;
    }

}
